package edulink;

import edulink.model.entity.sell.Produit;
import edulink.model.request.LoginRequest;
import edulink.model.response.AuthenticateResponse;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProduitTest {
    private final static String USERNAME = "admin";
    private final static String PASSWORD = "admin";
    private static String token;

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

    private static int idProduit;
    @Test
    @Order(1)
    public void testCreateProduit() {
        Produit produit = new Produit(10.0, "Test Product", "Test Description");
        idProduit = given()
                .header("Authorization", "Bearer " + token)
                .contentType("multipart/form-data")
                .multiPart("produit", produit, "application/json")
                .when().post("/api/produit")
                .then()
                .statusCode(201)
                .body("nom", is("Test Product"),
                        "description", is("Test Description"),
                        "prix", is(10.0F))
                .extract()
                .path("id");
    }
    @Test
    @Order(2)
    public void testUpdateProduit() {
        Produit produit = new Produit(15.0, "Updated Product", "Updated Description");
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("multipart/form-data")
                .multiPart("produit", produit, "application/json")
                .pathParam("id", idProduit)
                .when().put("/api/produit/{id}")
                .then()
                .statusCode(200)
                .body("nom", is("Updated Product"),
                        "description", is("Updated Description"),
                        "prix", is(15.0F));
    }

    @Test
    @Order(3)
    public void testGetAllProduits() {
        Produit produit = new Produit(10.0, "Test Product", "Test Description");
        given()
                .header("Authorization", "Bearer " + token)
                .contentType("multipart/form-data")
                .multiPart("produit", produit, "application/json")
                .when().post("/api/produit")
                .then()
                .statusCode(201);
        given()
                .header("Authorization", "Bearer " + token)
                .when().get("/api/produit")
                .then()
                .statusCode(200)
                .body("$.size()",org.hamcrest.Matchers.greaterThanOrEqualTo(1));
    }

    @Test
    @Order(4)
    public void testGetProduitById() {
        given()
                .header("Authorization", "Bearer " + token)
                .pathParam("id", idProduit)
                .when().get("/api/produit/{id}/details")
                .then()
                .statusCode(200)
                .body("id", is(idProduit),
                        "nom", is("Updated Product"),
                        "description", is("Updated Description"),
                        "prix", is(15.0F));
    }

    @Test
    @Order(5)
    public void testDeleteProduit() {
        given()
                .header("Authorization", "Bearer " + token)
                .pathParam("id", idProduit)
                .when().delete("/api/produit/{id}")
                .then()
                .statusCode(204);
    }

}
