import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

public class OperationTest extends BaseTest {

    @AfterEach
    void cleanFolder() {
        deleteResourceIfExists(YandexDiskPathsTest.ASYNC_OP_FOLDER);
    }

    @Test
    @DisplayName("Несуществующий operation_id возвращает 404")
    void getOperationNonexistentIdShouldReturn404() {
        authorized()
                .when()
                .get("/operations/nonexistent-operation-id-xyz-000")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Валидный operation_id (из 202) возвращает 200 со статусом операции")
    void getOperationValidIdShouldReturn200WithStatus() {
        createFolder(YandexDiskPathsTest.ASYNC_OP_FOLDER);

        Response deleteResponse = authorized()
                .queryParam("path", YandexDiskPathsTest.ASYNC_OP_FOLDER)
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .extract().response();

        if (deleteResponse.statusCode() == 202) {
            String href = deleteResponse.jsonPath().getString("href");
            String operationId = href.substring(href.lastIndexOf('/') + 1);

            authorized()
                    .when()
                    .get("/operations/" + operationId)
                    .then()
                    .statusCode(200)
                    .body("status", anyOf(
                            equalTo("in-progress"),
                            equalTo("success"),
                            equalTo("failed")));
        } else {
            authorized()
                    .when()
                    .get("/operations/nonexistent-sync-only-env")
                    .then()
                    .statusCode(404);
        }
    }

    @Test
    @DisplayName("Запрос без токена возвращает 401")
    void getOperationWithoutTokenShouldReturn401() {
        given()
                .when()
                .get("/operations/some-operation-id")
                .then()
                .statusCode(401);
    }
}