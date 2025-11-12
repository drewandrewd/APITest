package org.example.test;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Entity API")
@Feature("CRUD")
@Owner("Andrei")
@Tag("api")
public class MainTest extends BaseTest {

    @Story("Создание сущности")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("POST /api/create")
    @Test
    void createCheck() {
        String id = given(spec)
                .body(new File("src/test/resources/request/request.json"))
                .when()
                .post("/create")
                .then()
                .statusCode(HttpStatus.SC_OK)
                .extract().asString();

        given(spec)
                .when()
                .get("/get/{id}", id)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("id", equalTo(Integer.valueOf(id)))
                .body("title", equalTo("Заголовок сущности"))
                .body("verified", equalTo(true));
    }

    @Story("Обновление сущности")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("PATCH /api/patch/{id}")
    @Test
    void patchCheck() {
        String id = given(spec)
                .body(new File("src/test/resources/request/request.json"))
                .when().post("/create")
                .then().statusCode(HttpStatus.SC_OK)
                .extract().asString();

        given(spec)
                .body(new File("src/test/resources/request/patch.json"))
                .when().patch("/patch/{id}", id)
                .then().statusCode(HttpStatus.SC_NO_CONTENT);

        given(spec).when().get("/get/{id}", id)
                .then().statusCode(HttpStatus.SC_OK)
                .body("title", equalTo("Новый заголовок"))
                .body("verified", equalTo(false))
                .body("important_numbers", contains(7, 8, 9))
                .body("addition.additional_info", equalTo("Обновлённые сведения"))
                .body("addition.additional_number", equalTo(321));
    }

    @Story("Удаление сущности")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("DELETE /api/delete/{id}")
    @Test
    void deleteCheck() {
        String id = given(spec)
                .body(new File("src/test/resources/request/request.json"))
                .when().post("/create")
                .then().statusCode(HttpStatus.SC_OK)
                .extract().asString();

        given(spec).when().delete("/delete/{id}", id)
                .then().statusCode(HttpStatus.SC_NO_CONTENT);

        given(spec).when().get("/get/{id}", id)
                .then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
    }

    @Story("Список сущностей")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("GET /api/getAll")
    @Test
    void getAllCheck() {
        given(spec).body(new File("src/test/resources/request/request.json"))
                .when().post("/create").then().statusCode(HttpStatus.SC_OK);
        given(spec).body(new File("src/test/resources/request/request.json"))
                .when().post("/create").then().statusCode(HttpStatus.SC_OK);
        given(spec).when().get("/getAll")
                .then().statusCode(HttpStatus.SC_OK)
                .body("entity", hasSize(greaterThanOrEqualTo(2)))
                .body("entity[0].id", notNullValue());
    }
}
