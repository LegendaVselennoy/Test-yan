import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class CopyMoveTest extends BaseTest {

    @BeforeEach
    void setUp() {
        deleteResourceIfExists(YandexDiskPathsTest.TEST_FOLDER_MOVED);
        deleteResourceIfExists(YandexDiskPathsTest.TEST_FOLDER_COPY);
        createFolder(YandexDiskPathsTest.TEST_FOLDER);
    }

    @AfterEach
    void clean() {
        deleteResourceIfExists(YandexDiskPathsTest.TEST_FOLDER_MOVED);
        deleteResourceIfExists(YandexDiskPathsTest.TEST_FOLDER_COPY);
    }

    @Test
    @DisplayName("Копирование существующей папки возвращает 201 или 202 и ссылку")
    void copyResourceExistingSourceShouldReturn201Or202() {
        authorized()
                .queryParam("from", YandexDiskPathsTest.TEST_FOLDER)
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER_COPY)
                .queryParam("overwrite", true)
                .when()
                .post("/resources/copy")
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .body("href", notNullValue());
    }

    @Test
    @DisplayName("Копирование несуществующего источника возвращает 404")
    void copyResourceSourceNotFoundShouldReturn404() {
        authorized()
                .queryParam("from", "disk:/no-such-source-xyz")
                .queryParam("path", "disk:/copy-target")
                .when()
                .post("/resources/copy")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Перемещение существующей папки возвращает 201 или 202 и ссылку")
    void moveResource_existingSource_shouldReturn201Or202() {
        authorized()
                .queryParam("from", YandexDiskPathsTest.TEST_FOLDER)
                .queryParam("path", YandexDiskPathsTest.TEST_FOLDER_MOVED)
                .queryParam("overwrite", true)
                .when()
                .post("/resources/move")
                .then()
                .statusCode(anyOf(is(201), is(202)))
                .body("href", notNullValue());
    }

    @Test
    @DisplayName("Перемещение несуществующего источника возвращает 404")
    void moveResource_sourceNotFound_shouldReturn404() {
        authorized()
                .queryParam("from", "disk:/no-such-source-xyz")
                .queryParam("path", "disk:/move-target")
                .when()
                .post("/resources/move")
                .then()
                .statusCode(404);
    }
}