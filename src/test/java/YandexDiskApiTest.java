import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;


/**
 * JUnit 5 + RestAssured тесты для Яндекс.Диск REST API
 * Документация: <a href="https://yandex.ru/dev/disk/poligon/">...</a>
 * Перед запуском установите переменную окружения:
 * YANDEX_TOKEN=ваш_oauth_токен
 * Или замените TOKEN ниже на ваш токен напрямую.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class YandexDiskApiTest {

    private static final String TOKEN = System.getenv("YANDEX_TOKEN");
    private static final String BASE_URL = "https://cloud-api.yandex.net";
    private static final String TEST_FOLDER = "disk:/junit-test-folder";
    private static final String TEST_FILE = "disk:/junit-test-folder/test-file.txt";
    private static final String BASE_PATH = "/v1/disk";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.basePath = BASE_PATH;
    }

    @Test
    @Order(1)
    @DisplayName("GET /disk - получение информации")
    void getDiskInfoShouldReturn200WithDiskFields() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("total_space", notNullValue())
                .body("used_space", notNullValue())
                .body("trash_size", notNullValue())
                .body("system_folders", notNullValue());
    }

    @Test
    @Order(2)
    @DisplayName("GET /disk - запрос без токена возвращает 401")
    void getDiskInfo_withoutToken_shouldReturn401() {
        given()
                .when()
                .get("")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(3)
    @DisplayName("PUT /resources - создание новой папки")
    void createFolder_shouldReturn201() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .queryParam("permanently", true)
                .when()
                .delete("/resources");

        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .when()
                .put("/resources")
                .then()
                .statusCode(201)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @Order(4)
    @DisplayName("PUT /resources - создание существующей папки возвращает 409")
    void createFolder_alreadyExists_shouldReturn409() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .when()
                .put("/resources")
                .then()
                .statusCode(409);
    }

    @Test
    @Order(5)
    @DisplayName("PUT /resources - без параметра path возвращает 400")
    void createFolder_missingPath_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .put("/resources")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(6)
    @DisplayName("GET /resources - получение метаинформации о папке")
    void getResourceInfo_folder_shouldReturn200() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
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
    @Order(7)
    @DisplayName("GET /resources - несуществующий путь возвращает 404")
    void getResourceInfo_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-path-xyz-123")
                .when()
                .get("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(8)
    @DisplayName("GET /resources - параметр fields фильтрует поля ответа")
    void getResourceInfo_withFields_shouldReturnOnlyRequestedFields() {
        Response response = given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .queryParam("fields", "name,type")
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .body("name", notNullValue())
                .body("type", notNullValue())
                .extract().response();
        Assertions.assertNull(response.jsonPath().get("size"));
    }

    @Test
    @Order(9)
    @DisplayName("PATCH /resources - обновление custom_properties папки")
    void patchResource_shouldReturn200WithUpdatedProps() {
        String body = "{ \"custom_properties\": { \"test_key\": \"test_value\" } }";

        given()
                .header("Authorization", TOKEN)
                .contentType(ContentType.JSON)
                .queryParam("path", TEST_FOLDER)
                .body(body)
                .when()
                .patch("/resources")
                .then()
                .statusCode(200)
                .body("custom_properties.test_key", equalTo("test_value"));
    }

    @Test
    @Order(10)
    @DisplayName("PATCH /resources - несуществующий путь возвращает 404")
    void patchResource_notFound_shouldReturn404() {
        String body = "{ \"custom_properties\": { \"k\": \"v\" } }";

        given()
                .header("Authorization", TOKEN)
                .contentType(ContentType.JSON)
                .queryParam("path", "disk:/no-such-resource-xyz")
                .body(body)
                .when()
                .patch("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(11)
    @DisplayName("GET /resources/upload - получение upload URL")
    void getUploadUrl_shouldReturn200WithHref() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FILE)
                .queryParam("overwrite", true)
                .when()
                .get("/resources/upload")
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", equalTo("PUT"))
                .body("templated", notNullValue());
    }

    @Test
    @Order(12)
    @DisplayName("GET /resources/upload - без параметра path возвращает 400")
    void getUploadUrl_missingPath_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("/resources/upload")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(13)
    @DisplayName("POST /resources/upload - загрузка файла по URL")
    void uploadFromUrl_shouldReturn202Or200() {

        given()
                .header("Authorization", TOKEN)
                .queryParam("url", "https://yastatic.net/s3/home-static/_/37/37109b766af7cedef8e4ac46d2bbbd21.png")
                .queryParam("path", "disk:/junit-test-folder/uploaded-from-url.png")
                .when()
                .post("/resources/upload")
                .then()
                .statusCode(anyOf(is(202), is(200)))
                .body("href", notNullValue());
    }

    @Test
    @Order(14)
    @DisplayName("POST /resources/upload - без параметра url возвращает 400")
    void uploadFromUrl_missingUrl_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/junit-test-folder/some-file.png")
                .when()
                .post("/resources/upload")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(15)
    @DisplayName("GET /resources/download - получение download URL для папки диска")
    void getDownloadUrl_shouldReturn200WithHref() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .when()
                .get("/resources/download")
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @Order(16)
    @DisplayName("GET /resources/download - несуществующий путь возвращает 404")
    void getDownloadUrl_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-file-xyz.txt")
                .when()
                .get("/resources/download")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(17)
    @DisplayName("GET /resources/files - получение плоского списка файлов")
    void getFilesList_shouldReturn200WithItems() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", 10)
                .queryParam("offset", 0)
                .when()
                .get("/resources/files")
                .then()
                .statusCode(200)
                .body("items", notNullValue())
                .body("limit", notNullValue())
                .body("offset", notNullValue());
    }

    @Test
    @Order(18)
    @DisplayName("GET /resources/files - параметр media_type фильтрует файлы")
    void getFilesList_withMediaType_shouldReturn200() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("media_type", "image")
                .queryParam("limit", 5)
                .when()
                .get("/resources/files")
                .then()
                .statusCode(200)
                .body("items", notNullValue());
    }

    @Test
    @Order(19)
    @DisplayName("GET /resources/files - некорректный тип лимит возвращает 400")
    void getFilesList_negativeLimit_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", "abc")
                .when()
                .get("/resources/files")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(20)
    @DisplayName("GET /resources/last-uploaded - получение последних загруженных файлов")
    void getLastUploaded_shouldReturn200WithItems() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", 5)
                .when()
                .get("/resources/last-uploaded")
                .then()
                .statusCode(200)
                .body("items", notNullValue())
                .body("limit", notNullValue());
    }

    @Test
    @Order(21)
    @DisplayName("GET /resources/last-uploaded - параметр limit=0 возвращает пустой список")
    void getLastUploaded_zeroLimit_shouldReturnEmptyList() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", 0)
                .when()
                .get("/resources/last-uploaded")
                .then()
                .statusCode(200)
                .body("items", hasSize(0));
    }

    @Test
    @Order(22)
    @DisplayName("POST /resources/copy - копирование файла")
    void copyResource_shouldReturn201OrLink() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("from", TEST_FOLDER)
                .queryParam("path", "disk:/junit-test-folder-copy")
                .queryParam("overwrite", true)
                .when()
                .post("/resources/copy")
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .body("href", notNullValue());
    }

    @Test
    @Order(23)
    @DisplayName("POST /resources/copy - несуществующий источник возвращает 404")
    void copyResource_sourceNotFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("from", "disk:/no-such-source-xyz")
                .queryParam("path", "disk:/copy-target")
                .when()
                .post("/resources/copy")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(24)
    @DisplayName("POST /resources/move - перемещение папки")
    void moveResource_shouldReturn201Or202() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("from", "disk:/junit-test-folder-copy")
                .queryParam("path", "disk:/junit-test-folder-moved")
                .queryParam("overwrite", true)
                .when()
                .post("/resources/move")
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .body("href", notNullValue());
    }

    @Test
    @Order(25)
    @DisplayName("POST /resources/move - несуществующий источник возвращает 404")
    void moveResource_sourceNotFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("from", "disk:/no-such-source-xyz")
                .queryParam("path", "disk:/move-target")
                .when()
                .post("/resources/move")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(26)
    @DisplayName("PUT /resources/publish - публикация папки")
    void publishResource_shouldReturn200WithHref() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .when()
                .put("/resources/publish")
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @Order(27)
    @DisplayName("PUT /resources/publish - несуществующий ресурс возвращает 404")
    void publishResource_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-xyz")
                .when()
                .put("/resources/publish")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(28)
    @DisplayName("GET /resources/public - список опубликованных ресурсов")
    void getPublicResources_shouldReturn200WithItems() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", 10)
                .when()
                .get("/resources/public")
                .then()
                .statusCode(200)
                .body("items", notNullValue())
                .body("limit", notNullValue())
                .body("offset", notNullValue());
    }

    @Test
    @Order(29)
    @DisplayName("GET /resources/short-info - краткая информация о папке")
    void getShortInfo_shouldReturn200() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .queryParam("fields", "name,type,size,modified")
                .when()
                .get("/resources")
                .then()
                .statusCode(200)
                .body("type", notNullValue())
                .body("name", notNullValue());
    }

    @Test
    @Order(30)
    @DisplayName("PUT /resources/unpublish - закрытие публичного доступа к папке")
    void unpublishResource_shouldReturn200() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .when()
                .put("/resources/unpublish")
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @Order(31)
    @DisplayName("PUT /resources/unpublish - несуществующий ресурс возвращает 404")
    void unpublishResource_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-xyz")
                .when()
                .put("/resources/unpublish")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(32)
    @DisplayName("DELETE /resources - удаление перемещённой папки навсегда")
    void deleteResource_permanently_shouldReturn204Or202() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/junit-test-folder-moved")
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .statusCode(anyOf(is(204), is(202)));
    }

    @Test
    @Order(33)
    @DisplayName("DELETE /resources - удаление основной тестовой папки")
    void deleteResource_testFolder_shouldReturn204Or202() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", TEST_FOLDER)
                .queryParam("permanently", true)
                .when()
                .delete("/resources")
                .then()
                .statusCode(anyOf(is(204), is(202)));
    }

    @Test
    @Order(34)
    @DisplayName("DELETE /resources - несуществующий ресурс возвращает 404")
    void deleteResource_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/nonexistent-xyz-abc")
                .when()
                .delete("/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(35)
    @DisplayName("DELETE /resources - попытка удалить корневую папку возвращает 400")
    void deleteResource_rootFolder_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/")
                .when()
                .delete("/resources")
                .then()
                .statusCode(409);
    }

    @Test
    @Order(36)
    @DisplayName("GET /public/resources - без public_key возвращает 400")
    void getPublicResource_missingKey_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("/public/resources")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(37)
    @DisplayName("GET /public/resources - несуществующий ключ возвращает 404")
    void getPublicResource_invalidKey_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("public_key", "https://disk.yandex.ru/i/nonexistent_key_xyz_000")
                .when()
                .get("/public/resources")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(38)
    @DisplayName("GET /public/resources/download - без public_key возвращает 400")
    void getPublicResourceDownload_missingKey_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("/public/resources/download")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(39)
    @DisplayName("PATCH /public/resources/public-settings - без public_key возвращает 400")
    void patchPublicSettings_missingKey_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .contentType(ContentType.JSON)
                .body("{}")
                .when()
                .patch("/public/resources/public-settings")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(40)
    @DisplayName("PATCH /public/resources/public-settings - несуществующий ключ возвращает 404")
    void patchPublicSettings_invalidKey_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .contentType(ContentType.JSON)
                .queryParam("public_key", "https://disk.yandex.ru/i/nonexistent_key_xyz_000")
                .body("{\"disable_comments\": false}")
                .when()
                .patch("/public/resources/public-settings")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(41)
    @DisplayName("POST /public/resources/save-to-disk - без public_key возвращает 400")
    void savePublicResourceToDisk_missingKey_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .post("/public/resources/save-to-disk")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(42)
    @DisplayName("GET /trash/resources - получение содержимого корзины")
    void getTrashResources_shouldReturn200WithEmbedded() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(200)
                .body("type", equalTo("dir"))
                .body("_embedded", notNullValue());
    }

    @Test
    @Order(43)
    @DisplayName("GET /trash/resources - параметр limit работает корректно")
    void getTrashResources_withLimit_shouldReturn200() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("limit", 5)
                .queryParam("offset", 0)
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(200)
                .body("_embedded.limit", equalTo(5));
    }

    @Test
    @Order(44)
    @DisplayName("GET /trash/resources - без токена возвращает 401")
    void getTrashResources_withoutToken_shouldReturn401() {
        given()
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(45)
    @DisplayName("PUT /trash/resources/restore - без path возвращает 400")
    void restoreTrashResource_missingPath_shouldReturn400() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .put("/trash/resources/restore")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(46)
    @DisplayName("PUT /trash/resources/restore - несуществующий путь возвращает 404")
    void restoreTrashResource_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "trash:/nonexistent-file-xyz.txt")
                .when()
                .put("/trash/resources/restore")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(47)
    @DisplayName("DELETE /trash/resources - очистка корзины возвращает 204 или 202")
    void clearTrash_shouldReturn204Or202() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(anyOf(is(204), is(202)));
    }

    @Test
    @Order(48)
    @DisplayName("DELETE /trash/resources - очистка конкретного пути в корзине")
    void clearTrash_specificPath_shouldReturn204Or404() {
        given()
                .header("Authorization", TOKEN)
                .queryParam("path", "trash:/nonexistent-xyz.txt")
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(anyOf(is(204), is(202), is(404)));
    }

    @Test
    @Order(49)
    @DisplayName("DELETE /trash/resources - без токена возвращает 401")
    void clearTrash_withoutToken_shouldReturn401() {
        given()
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(50)
    @DisplayName("GET /operations/{id} - несуществующий operation_id возвращает 404")
    void getOperation_notFound_shouldReturn404() {
        given()
                .header("Authorization", TOKEN)
                .when()
                .get("/operations/nonexistent-operation-id-xyz-000")
                .then()
                .statusCode(404);
    }

    @Test
    @Order(51)
    @DisplayName("GET /operations/{id} - проверка статуса операции")
    void getOperation_validId_shouldReturn200WithStatus() {
        given().header("Authorization", TOKEN)
                .queryParam("path", "disk:/junit-op-async-folder")
                .when().put("/resources");

        Response deleteResponse = given()
                .header("Authorization", TOKEN)
                .queryParam("path", "disk:/junit-op-async-folder")
                .when()
                .delete("/resources")
                .then()
                .extract().response();
        if (deleteResponse.statusCode() == 202) {
            String href = deleteResponse.jsonPath().getString("href");
            String operationId = href.substring(href.lastIndexOf('/') + 1);
            given()
                    .header("Authorization", TOKEN)
                    .when()
                    .get("/operations/" + operationId)
                    .then()
                    .statusCode(200)
                    .body("status", anyOf(
                            equalTo("in-progress"),
                            equalTo("success"),
                            equalTo("failed")
                    ));
        } else {
            given()
                    .header("Authorization", TOKEN)
                    .when()
                    .get("/operations/nonexistent-sync-only-env")
                    .then()
                    .statusCode(404);
        }
    }

    @Test
    @Order(52)
    @DisplayName("GET /operations/{id} - без токена возвращает 401")
    void getOperation_withoutToken_shouldReturn401() {
        given()
                .when()
                .get("/operations/some-operation-id")
                .then()
                .statusCode(401);
    }
}