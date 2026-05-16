import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

public class FilesListTest extends BaseTest {

    @Test
    @DisplayName("Получение плоского списка файлов возвращает 200 с items и мета-полями")
    void getFilesListValidRequestShouldReturn200WithItems() {
        authorized()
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
    @DisplayName("Параметр media_type=image фильтрует файлы, возвращает 200")
    void getFilesListWithMediaTypeShouldReturn200() {
        authorized()
                .queryParam("media_type", "image")
                .queryParam("limit", 5)
                .when()
                .get("/resources/files")
                .then()
                .statusCode(200)
                .body("items", notNullValue());
    }

    @Test
    @DisplayName("Нечисловой limit возвращает 400")
    void getFilesListNonNumericLimitShouldReturn400() {
        authorized()
                .queryParam("limit", "abc")
                .when()
                .get("/resources/files")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Получение последних загруженных файлов возвращает 200 с items")
    void getLastUploadedValidRequestShouldReturn200WithItems() {
        authorized()
                .queryParam("limit", 5)
                .when()
                .get("/resources/last-uploaded")
                .then()
                .statusCode(200)
                .body("items", notNullValue())
                .body("limit", notNullValue());
    }

    @Test
    @DisplayName("limit=0 возвращает пустой список items")
    void getLastUploadedZeroLimitShouldReturnEmptyList() {
        authorized()
                .queryParam("limit", 0)
                .when()
                .get("/resources/last-uploaded")
                .then()
                .statusCode(200)
                .body("items", hasSize(0));
    }
}