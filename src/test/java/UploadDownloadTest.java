import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class UploadDownloadTest extends BaseTest {

    @BeforeEach
    void setUp() {
        createFolder(YandexDiskPathsTest.TEST_FOLDER);
    }

    @Test
    @DisplayName("Получение upload-URL для нового файла возвращает 200 и href")
    void getUploadUrlValidPathShouldReturn200WithHref() {
        authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FILE)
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
    @DisplayName("Получение upload-URL без параметра path возвращает 400")
    void getUploadUrlMissingPathShouldReturn400() {
        authorized()
                .when()
                .get("/resources/upload")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Загрузка файла по внешнему URL возвращает 202 или 200")
    void uploadFromUrlValidUrlShouldReturn202Or200() {
        authorized()
                .queryParam("url", "https://yastatic.net/s3/home-static/_/37/37109b766af7cedef8e4ac46d2bbbd21.png")
                .queryParam("path", YandexDiskPathsTest.UPLOADED_FROM_URL)
                .when()
                .post("/resources/upload")
                .then()
                .statusCode(anyOf(is(202), is(200)))
                .body("href", notNullValue());
    }

    @Test
    @DisplayName("Загрузка без параметра url возвращает 400")
    void uploadFromUrlMissingUrlShouldReturn400() {
        authorized()
                .queryParam("path", YandexDiskPathsTest.UPLOADED_FROM_URL)
                .when()
                .post("/resources/upload")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Получение download-URL для существующего ресурса возвращает 200 и href")
    void getDownloadUrlExistingFolderShouldReturn200WithHref() {
        authorized()
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER)
                .when()
                .get("/resources/download")
                .then()
                .statusCode(200)
                .body("href", notNullValue())
                .body("method", equalTo("GET"));
    }

    @Test
    @DisplayName("Получение download-URL для несуществующего пути возвращает 404")
    void getDownloadUrlNotFoundShouldReturn404() {
        authorized()
                .queryParam("path", "disk:/nonexistent-file-xyz.txt")
                .when()
                .get("/resources/download")
                .then()
                .statusCode(404);
    }
}