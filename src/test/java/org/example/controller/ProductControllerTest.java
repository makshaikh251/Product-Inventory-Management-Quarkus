package org.example.controller;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import jakarta.ws.rs.core.MediaType;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerTest {

    static String createdId;

    @Test
    @Order(1)
    void createProduct_lowStock_shouldReturn201() {
        createdId =
                given()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "name":"Pen",
                                  "description":"Blue gel pen",
                                  "price":10.5,
                                  "stock":3,
                                  "supplierId":"sup-1"
                                }
                                """)
                        .when()
                        .post("/products")
                        .then()
                        .statusCode(201)
                        .body("name", is("Pen"))
                        .body("stock", is(3))
                        .extract().path("id");

        Assertions.assertNotNull(createdId);
    }

    @Test
    @Order(2)
    void getProduct_shouldReturn200() {
        given()
                .when()
                .get("/products/{id}", createdId)
                .then()
                .statusCode(200)
                .body("id", is(createdId))
                .body("name", is("Pen"));
    }

    @Test
    @Order(3)
    void listProducts_shouldReturnArray() {
        given()
                .when()
                .get("/products")
                .then()
                .statusCode(200)
                .body("$", not(empty())); // at least one product exists
    }

    @Test
    @Order(4)
    void updateProduct_shouldReturn200_andReflectChanges() {
        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "name":"Pen Pro",
                          "description":"Blue gel pen (updated)",
                          "price":12.0,
                          "stock":2,
                          "supplierId":"sup-1"
                        }
                        """)
                .when()
                .put("/products/{id}", createdId)
                .then()
                .statusCode(200)
                .body("id", is(createdId))
                .body("name", is("Pen Pro"))
                .body("stock", is(2));
    }

    @Test
    @Order(5)
    void deleteProduct_shouldReturn204() {
        given()
                .when()
                .delete("/products/{id}", createdId)
                .then()
                .statusCode(204);

        // subsequent get -> not found (mapped to 500/404 depending on your mapper; here we expect 500 from GlobalExceptionMapper)
        given()
                .when()
                .get("/products/{id}", createdId)
                .then()
                .statusCode(anyOf(is(404), is(500)));
    }

    @Test
    @Order(6)
    void createProduct_validationError_shouldReturn400() {
        given()
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
            {
              "name":"",
              "price":5.0,
              "stock":1
            }
            """)
                .when()
                .post("/products")
                .then()
                .statusCode(400)
                // RR default body: { "violations": [ { "field": "...", "message": "must not be blank" }, ... ] }
                .body("violations", notNullValue())
                .body("violations", not(empty()))
                .body("violations.message", hasItem(containsString("must not be blank")));
    }

}
