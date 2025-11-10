package org.example.test;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Test;
import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class MainTest extends BaseTest {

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
