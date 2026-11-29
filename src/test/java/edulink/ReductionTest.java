package edulink;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserEdulink;
import edulink.model.request.LoginRequest;
import edulink.model.request.PanierRequest;
import edulink.model.response.AuthenticateResponse;
import edulink.service.CommandeService;
import edulink.service.EvenementService;
import edulink.service.PanierService;
import edulink.service.ProduitService;
import edulink.service.ReductionService;
import io.quarkus.logging.Log;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ReductionTest {
    private final static String USERNAME = "ethan";
    private final static String PASSWORD = "hunt";
    private static String token;
    @Inject
    private SharedVarTest sharedVarTest;

    @Inject
    private ReductionService reductionService;
    @Inject
    private ProduitService produitService;
    @Inject
    private EvenementService evenementService;
    @Inject
    private PanierService panierService;
    @Inject
    private CommandeService commandeService;
    @Inject
    private ApplicationConfiguration applicationConfiguration;

    private static UserEdulink user;
    private static Evenement event;
    private static Produit produit;
    private static Vente vente;
    private static Commande commande;


    @BeforeAll
    void setUp() throws Exception {
        produit = new Produit(10.0, "Tartiflette", "La tartiflette hihi");
        produit = produitService.createProduit(produit);

        event = new Evenement();
        event.setNom("Evenement vive l'hiver");
        event.setDescription("Miam miam la description");
        LocalDateTime now = LocalDateTime.now().minusDays(1);
        event.setBeginDate(now);
        event.setEndDate(now.plusDays(5));

        CreneauReservation creneau1Tartiflette = new CreneauReservation();
        creneau1Tartiflette.setLieu("Salle de la Montagne");
        creneau1Tartiflette.setEvenement(event);
        creneau1Tartiflette.setBeginDate(now.plusDays(10));
        creneau1Tartiflette.setEndDate(now.plusDays(12));
        event.setCreneaux(List.of(creneau1Tartiflette));

        vente = new Vente();
        vente.setVenteSeule(false);
        vente.setEvenement(event);
        vente.setDebutVente(now);
        vente.setFinVente(now.plusDays(2));
        vente.setFinPaiement(now.plusDays(3));
        vente.setProduits(Set.of(produit));
        event.setVente(vente);

        event = evenementService.createEvenement(event,null);
    }

    @BeforeEach
    void authenticate() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(USERNAME);
        loginRequest.setPassword(PASSWORD);
        token = given()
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
    void testUserHasNotReductionInitially() {
        user = given()
            .header("Authorization", "Bearer " + token)
            .when().get("/api/users/by-username/" + USERNAME)
            .then()
            .statusCode(200)
            .body("username", org.hamcrest.Matchers.equalTo(USERNAME))
            .extract().as(UserEdulink.class);
        
            
        reductionService.resetSpinRouletteReduction(user.getId());

        // Roulette à false de base
        given()
            .header("Authorization", "Bearer " + token)
            .when().get("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("false"))
            .extract().as(Boolean.class);
    }

    @Test
    @Order(2)
    void testSpinRouletteReduction() {
        // On lance la roulette, toujours à false (dans les tests, grâce à la valeur dans application.propreties)
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("false"));

        // Et impossible de la relancer
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(429);

        /***
         * Pour les tests UNIQUEMENT, si le user a commandé dans les 3 derniers mois,
         * alors il a forcément un bon
         */
        
        // Reset
        reductionService.resetSpinRouletteReduction(user.getId());

        // On met une commande au user
        PanierRequest panierRequest = new PanierRequest();
        panierRequest.setUsername(user.getUsername());
        panierRequest.setIdEvenement(event.getId());
        panierRequest.setIdProduit(produit.getId());
        panierRequest.setQuantite(2);
        panierService.addProduit(panierRequest);
        panierService.validatePanier(user.getUsername());

        // Toujours false car pas payé
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("false"));
        

        // On la paie
        commande = commandeService.getCommandesByUser(user.getUsername()).get(0);
        commandeService.payerCommande(commande.getId(), true);

        // Maintenant le user peut avoir un bon sur sa prochaine commande
        reductionService.resetSpinRouletteReduction(user.getId());
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("true"));
        given()
            .header("Authorization", "Bearer " + token)
            .when().get("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("true"))
            .extract().as(Boolean.class);

        // Impossible de relancer car il a déjà un bon
        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(409);
        
        // Mais sur cette commande, la réduction n'est pas prise en compte
        assertEquals(0, commande.getReductionValue());
    }

    @Test
    @Order(3)
    void testReductionApplied() {
        // Maintenant qu'il a une réduction, il refait une commande
        PanierRequest panierRequest = new PanierRequest();
        panierRequest.setUsername(user.getUsername());
        panierRequest.setIdEvenement(event.getId());
        panierRequest.setIdProduit(produit.getId());
        panierRequest.setQuantite(2);
        panierService.addProduit(panierRequest);
        panierService.validatePanier(user.getUsername());
        commande = commandeService.getCommandesByUser(user.getUsername()).get(1);
        commandeService.payerCommande(commande.getId(), true);

        given()
            .header("Authorization", "Bearer " + token)
            .when().get("/api/reduction/" + user.getId())
            .then()
            .statusCode(200)
            .body(equalTo("false"))
            .extract().as(Boolean.class);

        double reductionValue = produit.getPrix() * panierRequest.getQuantite() * applicationConfiguration.getCommandVoucherPercentageValue();
        double finalPrice =  (produit.getPrix() * panierRequest.getQuantite()) - reductionValue;
        assertEquals(reductionValue, commande.getReductionValue());
        assertEquals(finalPrice, commande.getCommandPrice());

        given()
            .header("Authorization", "Bearer " + token)
            .when().post("/api/reduction/" + user.getId())
            .then()
            .statusCode(429);
    }
}
