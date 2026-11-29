package edulink;

import edulink.model.entity.sell.Produit;
import edulink.model.request.EvenementRequest;
import edulink.model.request.LoginRequest;
import edulink.model.response.AuthenticateResponse;
import edulink.service.implementation.UserService;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PanierCommandeTest {
    @Inject
    private  UserService userService;
    private final static String USERNAME = "admin";
    private final static String PASSWORD = "admin";
    private static String token;

    private static int idEvenementVenteSeule;
    private static int idEvenementNonVenteSeule;

    private static int idProduit;
    private static int idChild;

    private static long idResponsable;
    @BeforeEach
    void setUp() throws Exception {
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
        Produit produit = new Produit(1.5, "Pain au chocolat", "Pain au chocolat");
        idProduit = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType("multipart/form-data")
                .multiPart("produit", produit, "application/json")
                .when().post("/api/produit")
                .then()
                .extract()
                .path("id");
        LocalDateTime beginDate = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endDate = beginDate.plusDays(1).truncatedTo(ChronoUnit.SECONDS);
        EvenementRequest evenement = EvenementTest.createEvenement("Event Name", "This is a test event.", beginDate, endDate,true,"Location 1",new Long[]{(long) idProduit});
        idEvenementVenteSeule = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .statusCode(201)
                .body("nom", org.hamcrest.Matchers.equalTo("Event Name"))
                .extract()
                .path("id");
        //evenementJson = EvenementTest.createEvenementJson("Event Name", "This is a test event.", beginDate, endDate,false,"Location 1",new Long[]{(long) idProduit});
        evenement = EvenementTest.createEvenement("Event Name", "This is a test event.", beginDate, endDate,false,"Location 1",new Long[]{(long) idProduit});
        idEvenementNonVenteSeule = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .statusCode(201)
                .body("nom", org.hamcrest.Matchers.equalTo("Event Name"))
                .extract()
                .path("id");
    }
    @Test
    @Order(1)
    void testPanier() throws Exception {
        idResponsable = userService.getUserByUsername(USERNAME).getId();
        String childJson = """
                {
                    "firstName": "string",
                    "lastName": "string",
                    "age": 0,
                    "sex": "HOMME",
                    "idsResponsibles": [
                        %d
                    ]
                 }
                """.formatted(idResponsable);
        idChild = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(childJson).when().post("/api/children").then().statusCode(200).extract().path("id");
        String json = """
                {
                    "idEvenement": %d,
                    "idProduit": %d,
                    "quantite": 1
                }
                """.formatted(idEvenementVenteSeule, idProduit);
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(201);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier/")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(400);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete(("/api/panier/delete"+ "?idEvenement=%d&idProduit=%d").formatted(idEvenementVenteSeule, idProduit))
                .then()
                .statusCode(204);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(0));
        json = """
                {
                    "idEvenement": %d,
                    "idProduit": %d,
                    "quantite": 1
                }
                """.formatted(idEvenementNonVenteSeule, idProduit);
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(201);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(201);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1))
                .body("[0].quantite", org.hamcrest.Matchers.equalTo(2));
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .put("/api/panier/update")
                .then()
                .statusCode(204);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1))
                .body("[0].quantite", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier/evenement/"+idEvenementNonVenteSeule)
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1))
                .body("[0].quantite", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete(("/api/panier/delete"+ "?idEvenement=%d&idProduit=%d").formatted(idEvenementNonVenteSeule, idProduit))
                .then()
                .statusCode(204);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(0));
    }
    @Test
    @Order(2)
    void testValidCommande() {
        String json = """
                {
                    "idEvenement": %d,
                    "idProduit": %d,
                    "quantite": 1
                }
                """.formatted(idEvenementNonVenteSeule, idProduit);
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(201);
        json = """
                {
                    "idChild": %d,
                    "idEvenement": %d,
                    "idProduit": %d,
                    "quantite": 1
                }
                """.formatted(idChild, idEvenementVenteSeule, idProduit);
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/panier/add")
                .then()
                .statusCode(201);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier/validate")
                .then()
                .statusCode(200);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/panier")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(0));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(2));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande/all")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(2));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande/byEvenement/"+idEvenementVenteSeule)
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande/byEvenement/"+idEvenementNonVenteSeule)
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande/byUser/"+idResponsable)
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(2));
        given().header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande/1")
                .then()
                .statusCode(200)
                .body("paid", org.hamcrest.Matchers.equalTo(false))
                .body("delivered", org.hamcrest.Matchers.equalTo(false));
        given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.TEXT)
                .body("true")
                .when()
                .put("/api/commande/livrer/1")
                .then()
                .statusCode(204);
        given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.TEXT)
                .body("true")
                .when()
                .put("/api/commande/payer/1")
                .then()
                .statusCode(204);
        given().header("Authorization", "Bearer " + token)
                        .when()
                        .get("/api/commande/1")
                        .then()
                        .statusCode(200)
                        .body("paid", org.hamcrest.Matchers.equalTo(true))
                        .body("delivered", org.hamcrest.Matchers.equalTo(true));
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/commande/annuler/"+1)
                .then()
                .statusCode(204);
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/commande")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(1));
    }

}
