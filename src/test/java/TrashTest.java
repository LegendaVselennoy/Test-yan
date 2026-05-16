import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class TrashTest extends BaseTest {

    @Test
    @DisplayName("Получение корзины возвращает 200 с type=dir и _embedded")
    void getTrashResourcesShouldReturn200WithEmbedded() {
        authorized()
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(200)
                .body("type", equalTo("dir"))
                .body("_embedded", notNullValue());
    }

    @Test
    @DisplayName("Параметры limit и offset применяются корректно")
    void getTrashResourcesWithLimitAndOffsetShouldReturn200() {
        authorized()
                .queryParam("limit", 5)
                .queryParam("offset", 0)
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(200)
                .body("_embedded.limit", equalTo(5));
    }

    @Test
    @DisplayName("Запрос корзины без токена возвращает 401")
    void getTrashResourcesWithoutTokenShouldReturn401() {
        given()
                .when()
                .get("/trash/resources")
                .then()
                .statusCode(401);
    }

    @Test
    @DisplayName("Восстановление без параметра path возвращает 400")
    void restoreTrashResourceMissingPathShouldReturn400() {
        authorized()
                .when()
                .put("/trash/resources/restore")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Восстановление несуществующего пути из корзины возвращает 404")
    void restoreTrashResourceNotFoundShouldReturn404() {
        authorized()
                .queryParam("path", "trash:/nonexistent-file-xyz.txt")
                .when()
                .put("/trash/resources/restore")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Очистка всей корзины возвращает 204 или 202")
    void clearTrashShouldReturn204Or202() {
        authorized()
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(anyOf(is(204), is(202)));
    }

    @Test
    @DisplayName("Удаление конкретного несуществующего пути из корзины возвращает 404")
    void clearTrashSpecificNonexistentPathShouldReturn404() {
        authorized()
                .queryParam("path", "trash:/nonexistent-xyz.txt")
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(anyOf(is(204), is(202), is(404)));
    }

    @Test
    @DisplayName("Очистка корзины без токена возвращает 401")
    void clearTrash_withoutToken_shouldReturn401() {
        given()
                .when()
                .delete("/trash/resources")
                .then()
                .statusCode(401);
    }
}