import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ResourceTest extends BaseTest {

    @BeforeEach
    void cleanTestFolder() {
        deleteResourceIfExists(YandexDiskPathsTest.TEST_FOLDER);
    }

    @Test
    @DisplayName("PUT - создание новой папки возвращает 201 и ссылку")
    void createFolderNewPathShouldReturn201() {
        authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .when()
                .put("/resources")
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @DisplayName("PUT - создание уже существующей папки возвращает 409")
    void createFolderAlreadyExistsShouldReturn409() {
        createFolder(YandexDiskPathsTest.TEST_FOLDER);

        authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .when()
                .put("/resources")
                .then()
                .statusCode(409);
    }

    @Test
    @DisplayName("PUT - без параметра path возвращает 400")
    void createFolderMissingPathShouldReturn400() {
        authorized()
                .when()
                .put("/resources")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("GET - получение метаинформации о существующей папке")
    void getResourceInfoExistingFolderShouldReturn200() {
        createFolder(YandexDiskPathsTest.TEST_FOLDER);

        authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .body("type", equalTo("dir"))
                .body("name", notNullValue())
                .body("path", notNullValue())
                .body("_embedded", notNullValue());
    }

    @Test
    @DisplayName("GET - несуществующий путь возвращает 404")
    void getResourceInfoNotFoundShouldReturn404() {
        authorized()
                .queryParam("path", "disk:/nonexistent-path-xyz-123")
                .when()
                .get("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("GET - параметр fields фильтрует поля ответа")
    void getResourceInfoWithFieldsShouldReturnOnlyRequestedFields() {
        createFolder(YandexDiskPathsTest.TEST_FOLDER);

        Response response = authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .queryParam("fields", "name,type")
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .body("name", notNullValue())
                .body("type", notNullValue())
                .extract().response();

        Assertions.assertNull(response.jsonPath().get("size"),
                "Поле 'size' не должно присутствовать при fields=name,type");
    }

    @Test
    @DisplayName("PATCH - обновление custom_properties возвращает 200 с обновлёнными значениями")
    void patchResourceExistingFolderShouldReturn200WithUpdatedProps() {
        createFolder(YandexDiskPathsTest.TEST_FOLDER);
        String body = "{ \"custom_properties\": { \"test_key\": \"test_value\" } }";

        authorized()
                .contentType(ContentType.JSON)
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .body(body)
                .when()
                .patch("/resources")
                .then()
                .statusCode(200)
                .body("custom_properties.test_key", equalTo("test_value"));
    }

    @Test
    @DisplayName("PATCH - несуществующий путь возвращает 404")
    void patchResourceNotFoundShouldReturn404() {
        String body = "{ \"custom_properties\": { \"k\": \"v\" } }";

        authorized()
                .contentType(ContentType.JSON)
                .queryParam("path", "disk:/no-such-resource-xyz")
                .body(body)
                .when()
                .patch("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("DELETE - несуществующий ресурс возвращает 404")
    void deleteResourceNotFoundShouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-xyz-abc")
                .when()
                .delete("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("DELETE - попытка удалить корневую папку возвращает 409")
    void deleteResourceRootFolderShouldReturn409() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/")
                .when()
                .delete("/resources")
                .then()
                .statusCode(409);
    }
}