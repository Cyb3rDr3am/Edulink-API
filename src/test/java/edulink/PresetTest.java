package edulink;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.request.LoginRequest;
import edulink.model.response.AuthenticateResponse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;


@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PresetTest {
    private final static String USERNAME = "admin";
    private final static String PASSWORD = "admin";
    private static String token;
    private Evenement evenement;
    private int idPreset;
    
    @BeforeAll
    void setUp() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        evenement = new Evenement();
        evenement.setNom("Vente de p'tits pains");
        evenement.setDescription("Ceci est une description");
        evenement.setBeginDate(now.truncatedTo(ChronoUnit.SECONDS));
        evenement.setEndDate(now.plusDays(7).truncatedTo(ChronoUnit.SECONDS));
        Vente vente = new Vente();
        vente.setVenteSeule(true);
        vente.setEvenement(evenement);
        vente.setDebutVente(now.plusDays(1).truncatedTo(ChronoUnit.SECONDS));
        vente.setFinVente(now.plusDays(5).truncatedTo(ChronoUnit.SECONDS));
        vente.setFinPaiement(now.plusDays(6).truncatedTo(ChronoUnit.SECONDS));
        evenement.setVente(vente);
        CreneauReservation creneau = new CreneauReservation();
        creneau.setBeginDate(now.plusDays(20).truncatedTo(ChronoUnit.SECONDS));
        creneau.setEndDate(now.plusDays(22).truncatedTo(ChronoUnit.SECONDS));
        creneau.setEvenement(evenement);
        creneau.setLieu("E10");
        creneau.setEvenement(evenement);
        evenement.setCreneaux(List.of(creneau));
    }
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
    @Order(1)
    void testCreationPresetFromEvenement() {
        // Création de l'événement
        String body = EvenementTest.createEvenementJson(evenement.getNom(), evenement.getDescription(), evenement.getBeginDate(), 
            evenement.getEndDate(), evenement.getVente().isVenteSeule(), evenement.getCreneaux().get(0).getLieu(), new Long[]{});
        int idEvenement = RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .post("/api/evenements")
            .then()
            .statusCode(201)
            .body("nom", Matchers.equalTo(evenement.getNom()))
            .extract()
            .path("id");
        evenement.setId(idEvenement);

        // Création du preset à partir de l'événement
        idPreset = RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .post("/api/presets?id_event=" + idEvenement)
            .then()
            .statusCode(201)
            .body("nom", Matchers.equalTo(evenement.getNom()))
            .body("description", Matchers.equalTo(evenement.getDescription()))
            .body("beginDate", Matchers.equalTo(evenement.getBeginDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("endDate", Matchers.equalTo(evenement.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("vente.venteSeule", Matchers.equalTo(evenement.getVente().isVenteSeule()))
            .extract()
            .path("id");

        //Vérification de si il est bien en base
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .when()
            .get("/api/presets/" + idPreset)
            .then()
            .statusCode(200)
            .body("id", Matchers.equalTo(idPreset));

        // Vérification de si le preset est bien lié à l'événement
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .get("/api/presets/by-event/" + idEvenement)
            .then()
            .statusCode(200)
            .body("id", Matchers.equalTo(idPreset));

        // Impossible de créer 2 fois le même événement associé
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .post("/api/presets?id_event=" + idEvenement)
            .then()
            .statusCode(500);
    }

    @Test
    @Order(2)
    void testUpdatePreset() {
        evenement.setNom("Vente de p'tits pains 2");
        evenement.setBeginDate(evenement.getBeginDate().minusDays(1).truncatedTo(ChronoUnit.SECONDS));
        evenement.getVente().setVenteSeule(!evenement.getVente().isVenteSeule());
        String body = EvenementTest.createEvenementJson(evenement.getNom(), evenement.getDescription(), evenement.getBeginDate(), 
            evenement.getEndDate(), evenement.getVente().isVenteSeule(), evenement.getCreneaux().get(0).getLieu(), new Long[]{});
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .body(body)
            .when()
            .put("/api/evenements/" + evenement.getId())
            .then()
            .statusCode(204);

        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .when()
            .get("/api/presets/" + idPreset)
            .then()
            .statusCode(200)
            .body("id", Matchers.equalTo(idPreset))
            .body("nom", Matchers.not(Matchers.equalTo(evenement.getNom())))
            .body("beginDate", Matchers.not(Matchers.equalTo(evenement.getBeginDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))))
            .body("vente.venteSeule", Matchers.not(Matchers.equalTo(evenement.getVente().isVenteSeule())));
        
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .put("/api/presets?id_event=" + evenement.getId())
            .then()
            .statusCode(204);

        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .when()
            .get("/api/presets/" + idPreset)
            .then()
            .statusCode(200)
            .body("id", Matchers.equalTo(idPreset))
            .body("nom", Matchers.equalTo(evenement.getNom()))
            .body("description", Matchers.equalTo(evenement.getDescription()))
            .body("beginDate", Matchers.equalTo(evenement.getBeginDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("endDate", Matchers.equalTo(evenement.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("vente.venteSeule", Matchers.equalTo(evenement.getVente().isVenteSeule()));
    }

    @Test
    @Order(3)
    void testDeletePreset() {
        // Suppression du preset
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .delete("/api/presets/" + idPreset)
            .then()
            .statusCode(204);
        
        // L'événement associé n'a plus de preset
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .get("/api/evenements/" + evenement.getId())
            .then()
            .statusCode(200)
            .body("preset", Matchers.equalTo(null));

        // Maintenant on va recréer un preset
        idPreset = RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .post("/api/presets?id_event=" + evenement.getId())
            .then()
            .statusCode(201)
            .extract()
            .path("id");
        // et supprimer l'événement
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .delete("/api/evenements/" + evenement.getId())
            .then()
            .statusCode(204);

        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .get("/api/evenements/" + evenement.getId())
            .then()
            .statusCode(500);
        
        // Mais le preset existe toujours
        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .contentType(ContentType.JSON)
            .when()
            .get("/api/presets/" + idPreset)
            .then()
            .statusCode(200)
            .body("id", Matchers.equalTo(idPreset));
    }

    @Test
    @Order(4)
    void testCreateEvenementFromPreset() {
        int idEvent = RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .post("/api/evenements/from-preset?id_preset=" + idPreset)
            .then()
            .statusCode(201)
            .body("nom", Matchers.equalTo(evenement.getNom()))
            .body("description", Matchers.equalTo(evenement.getDescription()))
            .body("beginDate", Matchers.equalTo(evenement.getBeginDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("endDate", Matchers.equalTo(evenement.getEndDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .body("vente.venteSeule", Matchers.equalTo(evenement.getVente().isVenteSeule()))
            .body("preset", Matchers.equalTo(null))
            .extract()
            .path("id");

        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .delete("/api/evenements/" + idEvent)
            .then()
            .statusCode(204);

        RestAssured.given()
            .header("Authorization", "Bearer " + token)
            .when()
            .delete("/api/presets/" + idPreset)
            .then()
            .statusCode(204);
        
    }
    
}
