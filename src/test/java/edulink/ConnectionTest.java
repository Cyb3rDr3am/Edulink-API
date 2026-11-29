package edulink;

import static org.junit.jupiter.api.Assertions.assertNotNull;


import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import edulink.model.request.LoginRequest;
import edulink.model.response.AuthenticateResponse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

import static io.restassured.RestAssured.given;


@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ConnectionTest {

    private final String USERNAME = "admin";
    private final String PASSWORD = "admin";
    private String token;

    @BeforeEach
    void authenticate() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(USERNAME);
        loginRequest.setPassword(PASSWORD);
        token =
            given()
                .contentType("application/json")
                .body(loginRequest)
                .when().post("/api/connection/authenticate")
                .then()
                    .statusCode(200)
                    .extract().as(AuthenticateResponse.class).getToken();
        assertNotNull(token);
    }

    @Test
    void testLogout() {
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/connection/logout")
            .then()
                .statusCode(200);
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/connection/logout")
            .then()
                .statusCode(401);
    }

    @Test
    void testRefreshToken() {
        String newToken = 
            given()
                .header("Authorization", "Bearer " + token)
                .when().post("/api/connection/refresh")
                .then()
                    .statusCode(200)
                    .extract().asString();
        given()
            .header("Authorization", "Bearer " + newToken)
            .when().post("/api/connection/refresh")
            .then()
                .statusCode(200);
        given()
            .header("Authorization", "Bearer " + newToken)
            .when().post("/api/connection/logout")
            .then()
                .statusCode(200);
        given()
            .header("Authorization", "Bearer " + newToken)
            .when().post("/api/connection/logout")
            .then()
                .statusCode(401);
    }
}

