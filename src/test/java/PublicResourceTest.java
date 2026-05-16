import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class PublicResourceTest extends BaseTest {

    @Test
    @DisplayName("Запрос без public_key возвращает 400")
    void getPublicResourceMissingKeyShouldReturn400() {
        authorized()
                .when()
                .get("/public/resources")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Несуществующий public_key возвращает 404")
    void getPublicResourceInvalidKeyShouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("public_key", "https://disk.yandex.ru/i/nonexistent_key_xyz_000")
                .when()
                .get("/public/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Запрос download без public_key возвращает 400")
    void getPublicResourceDownloadMissingKeyShouldReturn400() {
        authorized()
                .when()
                .get("/public/resources/download")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("PATCH public-settings без public_key возвращает 400")
    void patchPublicSettingsMissingKeyShouldReturn400() {
        authorized()
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .patch("/public/resources/public-settings")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("PATCH public-settings с несуществующим public_key возвращает 400 или 404")
    void patchPublicSettingsInvalidKeyShouldReturn4xx() {
        authorized()
                .contentType(ContentType.JSON)
                .queryParam("public_key", "https://disk.yandex.ru/i/nonexistent_key_xyz_000")
                .body("{\"disable_comments\": false}")
                .when()
                .patch("/public/resources/public-settings")
                .then()
                .statusCode(org.hamcrest.Matchers.anyOf(
                        org.hamcrest.Matchers.is(400),
                        org.hamcrest.Matchers.is(404)));
    }

    @Test
    @DisplayName("Сохранение публичного ресурса без public_key возвращает 400")
    void savePublicResourceToDiskMissingKeyShouldReturn400() {
        authorized()
                .when()
                .post("/public/resources/save-to-disk")
                .then()
                .statusCode(400);
    }
}