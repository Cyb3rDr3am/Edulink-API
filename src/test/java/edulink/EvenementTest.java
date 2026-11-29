package edulink;

import edulink.fixtures.SchoolClassFixture;
import edulink.model.entity.child.Child;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.*;
import edulink.model.response.AuthenticateResponse;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.EvenementService;
import edulink.service.SchoolClassService;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import io.quarkus.logging.Log;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;

import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;



@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EvenementTest {
    @Inject
    ChildService childService;
    @Inject
    SchoolClassService schoolClassService;

    @Inject
    UserService userService;

    @Inject
    EvenementService evenementService;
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


    @Test
    @Order(1)
    public void testCreateEvenementSuccess() {
        LocalDateTime beginDate = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endDate = beginDate.plusDays(1).truncatedTo(ChronoUnit.SECONDS);
        EvenementRequest evenement = createEvenement("Event Name", "This is a test event.", beginDate, endDate, false, "Location 1", new Long[] {});
        int eventId = RestAssured.given()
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
                
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/evenements/" + eventId)
                .then()
                .statusCode(200)
                .body("id", org.hamcrest.Matchers.equalTo(eventId))
                .body("nom", org.hamcrest.Matchers.equalTo("Event Name"))
                .body("description", org.hamcrest.Matchers.equalTo("This is a test event."))
                .body("beginDate", org.hamcrest.Matchers.equalTo(beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .body("endDate", org.hamcrest.Matchers.equalTo(endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .body("vente.venteSeule", org.hamcrest.Matchers.equalTo(false))
                .body("creneaux[0].lieu", org.hamcrest.Matchers.equalTo("Location 1"));
    }

    @Test
    @Order(2)
    void testCreateEvenementFailure() {
        Evenement evenement = new Evenement("", "", null, null, null, null);
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(3)
    void testUpdateEvenementSuccess() {
        LocalDateTime beginDate = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endDate = beginDate.plusDays(2).truncatedTo(ChronoUnit.SECONDS);
        EvenementRequest evenement = createEvenement("Initial Name", "Initial description.", beginDate, endDate, true, "Location 1", new Long[] {});
        int eventId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        evenement = createEvenement("Updated Name", "Updated description.", beginDate.plusDays(1), endDate.plusDays(1), false, "Location 2", new Long[] {});
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .pathParam("id", eventId)
                .when()
                .put("/api/evenements/{id}")
                .then()
                .statusCode(204);
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/evenements/" + eventId)
                .then()
                .statusCode(200)
                .body("id", org.hamcrest.Matchers.equalTo(eventId))
                .body("nom", org.hamcrest.Matchers.equalTo("Updated Name"))
                .body("description", org.hamcrest.Matchers.equalTo("Updated description."))
                .body("beginDate", org.hamcrest.Matchers.equalTo(beginDate.plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .body("endDate", org.hamcrest.Matchers.equalTo(endDate.plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .body("vente.venteSeule", org.hamcrest.Matchers.equalTo(false))
                .body("creneaux[0].lieu", org.hamcrest.Matchers.equalTo("Location 2"));
    }
    @Test
    @Order(4)
    public void testUpdateEvenementFailure() {
        LocalDateTime beginDate = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endDate = beginDate.plusDays(2).truncatedTo(ChronoUnit.SECONDS);
        EvenementRequest evenement = createEvenement("Initial Name", "Initial description.", beginDate, endDate, false, "school", new Long[] {});

        int eventId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .extract()
                .path("id");

        evenement = createEvenement("", "", null, null, false, "school", new Long[] {});

        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .pathParam("id", eventId)
                .when()
                .put("/api/evenements/{id}")
                .then()
                .statusCode(400);
    }
    @Order(5)
    @Test
    public void testGetEvenement() {
        LocalDateTime beginDate = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endDate = beginDate.plusDays(3).truncatedTo(ChronoUnit.SECONDS);
        EvenementRequest evenement = createEvenement("Event Name", "This is a test event.", beginDate, endDate, false, "school", new Long[] {});
        int eventId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .extract()
                .path("id");

        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/evenements/" + eventId)
                .then()
                .statusCode(200)
                .body("id", org.hamcrest.Matchers.equalTo(eventId))
                .body("nom", org.hamcrest.Matchers.equalTo("Event Name"))
                .body("description", org.hamcrest.Matchers.equalTo("This is a test event."))
                .body("beginDate", org.hamcrest.Matchers.equalTo(beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .body("endDate", org.hamcrest.Matchers.equalTo(endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
    }
    @Test
    @Order(6)
    public void testGetEvenements() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/evenements")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(7)
    public void testGetEvenementsByDate() {
        LocalDateTime beginDate = LocalDateTime.now().minusDays(5);
        LocalDateTime endDate = LocalDateTime.now().plusDays(5);
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .queryParam("beginDate", beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .queryParam("endDate", endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .when()
                .get("/api/evenements/date")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.greaterThan(0));
    }

    @Test
    @Order(8)
    public void testGetEvenementsWithSearch() {
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .queryParam("search", "test")
                .when()
                .get("/api/evenements/search")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.greaterThan(0));
    }
    @Test
    @Order(9)
    public void testDeleteEvenement() {
        LocalDateTime beginDate = LocalDateTime.now();
        LocalDateTime endDate = beginDate.plusDays(2);
        EvenementRequest evenement = createEvenement("Initial Name", "Initial description.", beginDate, endDate, false, "school", new Long[] {});

        int eventId = RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(evenement)
                .when()
                .post("/api/evenements")
                .then()
                .extract()
                .path("id");

        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/evenements/" + eventId)
                .then()
                .statusCode(204);
    }
    @Test
    @Order(10)
    public void testRestrictionEvenement() {
        Evenement event = new Evenement();
        event.setNom("Vente de petits pains");
        LocalDateTime now = LocalDateTime.now();
        event.setDescription("Miam miam la description");
        event.setBeginDate(now);
        event.setEndDate(now.plusDays(7));

        Vente vente = new Vente();
        vente.setVenteSeule(true);
        vente.setEvenement(event);
        vente.setDebutVente(now.plusDays(1));
        vente.setFinVente(now.plusDays(5));
        vente.setFinPaiement(now.plusDays(6));
        event.setVente(vente);

        event.setClassesConcerned(Set.of(SchoolClassFixture.gs1, SchoolClassFixture.gs2));


        CreneauReservation creneau1 = new CreneauReservation();
        creneau1.setBeginDate(now.plusDays(14));
        creneau1.setEndDate(now.plusDays(16));
        creneau1.setEvenement(event);
        creneau1.setLieu("P305");

        CreneauReservation creneau2 = new CreneauReservation();
        creneau2.setBeginDate(now.plusDays(20));
        creneau2.setEndDate(now.plusDays(22));
        creneau2.setEvenement(event);
        creneau2.setLieu("G310");

        event.setCreneaux(List.of(creneau1, creneau2));
        evenementService.createEvenement(event,null);
        Evenement event2 = new Evenement();
        event2.setNom("Vente de pizzas");
        event2.setDescription("Miam miam la description");
        LocalDateTime d = LocalDateTime.of(2024, 3, 20, 0, 0, 0);
        event2.setBeginDate(d);
        event2.setEndDate(d.plusDays(14));

        vente = new Vente();
        vente.setVenteSeule(false);
        vente.setEvenement(event2);
        vente.setDebutVente(d.plusDays(1));
        vente.setFinVente(d.plusDays(8));
        vente.setFinPaiement(d.plusDays(10));
        event2.setVente(vente);

        CreneauReservation creneau3 = new CreneauReservation();
        creneau3.setBeginDate(d.plusDays(20));
        creneau3.setEndDate(d.plusDays(22));
        creneau3.setEvenement(event2);
        creneau3.setLieu("G16");

        event2.setClassesConcerned(Set.of(SchoolClassFixture.gs1));

        Evenement event3 = new Evenement();
        event3.setNom("La vente lambda");
        event3.setDescription("Miam miam la description");
        d = LocalDateTime.of(2024, 3, 2, 0, 0, 0);
        event3.setBeginDate(d);
        event3.setEndDate(d.plusDays(5));

        vente = new Vente();
        vente.setVenteSeule(false);
        vente.setEvenement(event3);
        vente.setDebutVente(d.plusDays(1));
        vente.setFinVente(d.plusDays(3));
        vente.setFinPaiement(d.plusDays(4));
        event3.setVente(vente);

        CreneauReservation creneau4 = new CreneauReservation();
        creneau4.setBeginDate(d.plusDays(20));
        creneau4.setEndDate(d.plusDays(22));
        creneau4.setEvenement(event3);
        creneau4.setLieu("E10");

        evenementService.createEvenement(event3,null);

        evenementService.createEvenement(event2,null);
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("miles");
        loginRequest.setPassword("morales");
        token =
                given()
                        .contentType("application/json")
                        .body(loginRequest)
                        .when().post("/api/connection/authenticate")
                        .then()
                        .statusCode(200)
                        .extract().as(AuthenticateResponse.class).getToken();
        assertNotNull(token);
        RestAssured.given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/evenements")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(2));
    }

    public static EvenementRequest createEvenement(String nom, String description, LocalDateTime beginDate, LocalDateTime endDate, boolean estVenteSeule, String lieu, Long[] idsProduits) {
        EvenementRequest evenement = new EvenementRequest();
        evenement.setNom(nom);
        evenement.setDescription(description);
        evenement.setBeginDate(beginDate);
        evenement.setEndDate(endDate);
        VenteRequest vente = new VenteRequest();
        vente.setEstVenteSeule(estVenteSeule);
        vente.setDebutVente(beginDate);
        vente.setFinVente(endDate);
        vente.setFinPaiement(endDate);
        vente.setProduitsId(Arrays.asList(idsProduits));
        CreneauReservation creneau = new CreneauReservation();
        creneau.setBeginDate(beginDate);
        creneau.setEndDate(endDate);
        creneau.setLieu(lieu);
        evenement.setVente(vente);
        evenement.setCreneaux(List.of(creneau));
        return evenement;
    }

    public static String createEvenementJson(String nom, String description, LocalDateTime beginDate, LocalDateTime endDate,boolean estVenteSeule,String lieu, Long[] idsProduits) {
        return "{\n" +
                "\"nom\": \"" + nom + "\",\n" +
                "\"description\": \"" + description + "\",\n" +
                "\"beginDate\": \"" + (beginDate != null ? beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"endDate\": \"" + (endDate != null ? endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"vente\": {\n" +
                "\"estVenteSeule\": \"" + estVenteSeule + "\",\n" +
                "\"produitsId\": " + Arrays.toString(idsProduits) + ",\n" +
                "\"debutVente\": \"" + (beginDate != null ? beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"finVente\": \"" + (endDate != null ? endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"finPaiement\": \"" + (endDate != null ? endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\"\n" +
                "},\n" +
                "\"creneaux\": [\n" +
                "{\n" +
                "\"beginDate\": \"" + (beginDate != null ? beginDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"endDate\": \"" + (endDate != null ? endDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "") + "\",\n" +
                "\"lieu\": \"" + lieu + "\"\n" +
                "}\n" +
                "]\n" +
                "}";
    }

}
