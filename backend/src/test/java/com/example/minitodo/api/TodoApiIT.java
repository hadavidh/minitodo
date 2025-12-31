package com.example.minitodo.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoApiIT {

  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18")
      .withDatabaseName("minitodo")
      .withUsername("minitodo")
      .withPassword("minitodo");

  @DynamicPropertySource
  static void registerProps(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @LocalServerPort
  int port;

  @BeforeEach
  void setUp() {
    RestAssured.baseURI = "http://localhost";
    RestAssured.port = port;
  }

  @Test
  void create_then_list_contains_item() {
    var createdId = RestAssured
        .given()
        .contentType(JSON)
        .body(Map.of("title", "Buy milk"))
        .when()
        .post("/api/todos")
        .then()
        .statusCode(201)
        .body("id", notNullValue())
        .body("title", equalTo("Buy milk"))
        .extract()
        .path("id");

    RestAssured
        .when()
        .get("/api/todos")
        .then()
        .statusCode(200)
        .body("id", hasItem(createdId))
        .body("title", hasItem("Buy milk"));
  }

  @Test
  void delete_returns_204() {
    var id = RestAssured
        .given()
        .contentType(JSON)
        .body(Map.of("title", "Temp"))
        .post("/api/todos")
        .then()
        .extract()
        .path("id");

    RestAssured
        .when()
        .delete("/api/todos/{id}", id)
        .then()
        .statusCode(204);

    RestAssured
        .when()
        .delete("/api/todos/{id}", id)
        .then()
        .statusCode(404);
  }
}
