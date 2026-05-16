import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class DiskInfoTest extends BaseTest {

    @Test
    @DisplayName("Успешный запрос возвращает 200 и основные поля диска")
    void getDiskInfoWithValidTokenShouldReturn200WithDiskFields() {
        authorized()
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
    @DisplayName("Запрос без токена возвращает 401")
    void getDiskInfoWithoutTokenShouldReturn401() {
        given()
                .when()
                .get("")
                .then()
                .statusCode(401);
    }
}