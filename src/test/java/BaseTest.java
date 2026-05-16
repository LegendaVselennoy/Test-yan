import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.time.Duration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

/**
 * JUnit 5 + RestAssured тесты для Яндекс.Диск REST API
 * Документация: <a href="https://yandex.ru/dev/disk/poligon/">...</a>
 * Перед запуском установите переменную окружения:
 * YANDEX_TOKEN=ваш_oauth_токен
 * Или замените TOKEN ниже на ваш токен напрямую.
 */
@EnabledIfEnvironmentVariable(named = "YANDEX_TOKEN", matches = ".+")
public abstract class BaseTest {

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(500);
    protected static final String TOKEN = System.getenv("YANDEX_TOKEN");
    protected static final String BASE_URL = "https://cloud-api.yandex.net";
    protected static final String BASE_PATH = "/v1/disk";

    @BeforeAll
    static void globalSetup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.basePath = BASE_PATH;
    }

    protected RequestSpecification authorized() {
        return given().header("Authorization", TOKEN);
    }

    protected void deleteResourceIfExists(String path) {

        Response response = authorized()
                .queryParam("path", path)
                .queryParam("permanently", true)
                .when()
                .delete("/resources");

        int status = response.getStatusCode();
        if (status == 400) {
            return;
        }
        if (status == 202) {
            waitForOperationToFinish(response);
        }
        waitUntilResourceAbsent(path);
    }

    protected void createFolder(String path) {
        deleteResourceIfExists(path);

        authorized()
                .queryParam("path", path)
                .put("/resources")
                .then()
                .statusCode(anyOf(is(201), is(409)));
    }

    private void waitForOperationToFinish(Response operationResponse) {
        String href = operationResponse.jsonPath().getString("href");
        if (href == null || href.isBlank()) {
            return;
        }
        String operationId = href.substring(href.lastIndexOf('/') + 1);
        long deadline = System.currentTimeMillis() + WAIT_TIMEOUT.toMillis();
        while (System.currentTimeMillis() < deadline) {
            String operationStatus = authorized()
                    .when()
                    .get("/operations/" + operationId)
                    .jsonPath()
                    .getString("status");
            if ("success".equals(operationStatus)) {
                return;
            }
            if ("failed".equals(operationStatus)) {
                throw new IllegalStateException("Yandex Disk operation failed: " + operationId);
            }
            pause();
        }
        throw new IllegalStateException("Yandex Disk operation timed out: " + operationId);
    }

    private void waitUntilResourceAbsent(String path) {
        long deadline = System.currentTimeMillis() + WAIT_TIMEOUT.toMillis();

        while (System.currentTimeMillis() < deadline) {
            int status = authorized()
                    .queryParam("path", path)
                    .when()
                    .get("/resources")
                    .getStatusCode();
            if (status == 404) {
                return;
            }
            pause();
        }
        throw new IllegalStateException("Resource still exists after delete: " + path);
    }

    private static void pause() {
        try {
            Thread.sleep(POLL_INTERVAL.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for Yandex Disk API", e);
        }
    }
}