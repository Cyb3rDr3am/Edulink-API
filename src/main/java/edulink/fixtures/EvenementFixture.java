package edulink.fixtures;

import edulink.model.entity.child.Child;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.model.request.SchoolClassRequest;
import edulink.model.request.UserRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.EvenementService;
import edulink.service.ProduitService;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class EvenementFixture extends Fixture {
    @Inject
    FakerService fakerService;

    @Inject
    EvenementService evenementService;

    @Inject
    EntityManager em;
    public static List<Evenement> generatedCurrentEvenements = new ArrayList<>();

    @Override
    public void generateRealData() {
        // generateRealData is not used in this fixture
    }

    @Override
    @Transactional
    public void generateFakeData() {
        for (int i = 0; i < 1; i++) {
            generatePastEvent();
        }
        for (int i = 0; i < 6; i++) {
            generateCurrentEvent();
        }
        for (int i = 0; i < 1; i++) {
            generateFutureEvent();
        }
    }
    @Transactional
    void generatePastEvent() {
        Evenement evenement = new Evenement();
        evenement.setNom(fakerService.get().lorem().sentence());
        evenement.setDescription(fakerService.get().lorem().sentence());
        LocalDateTime startDate = LocalDateTime.now().minusDays(fakerService.get().number().numberBetween(50, 300));
        LocalDateTime endDate = startDate.plusDays(fakerService.get().number().numberBetween(40, 100));
        evenement.setBeginDate(startDate);
        evenement.setEndDate(endDate);
        Vente vente = new Vente();
        vente.setDebutVente(startDate.plusDays(fakerService.get().number().numberBetween(1, 10)));
        vente.setFinVente(vente.getDebutVente().plusDays(fakerService.get().number().numberBetween(1, 10)));
        LocalDateTime finPaiement = vente.getFinVente().plusDays(fakerService.get().number().numberBetween(1, 10));
        vente.setFinPaiement(finPaiement);
        vente.setVenteSeule(fakerService.get().bool().bool());
        vente.setEvenement(evenement);
        List<CreneauReservation> creneaux = new ArrayList<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            LocalDateTime startCreneau = startDate.plusDays(fakerService.get().number().numberBetween(1, 10));
            LocalDateTime endCreneau = startCreneau.plusHours(fakerService.get().number().numberBetween(1, 10));
            CreneauReservation creneau = new CreneauReservation();
            creneau.setBeginDate(startCreneau);
            creneau.setEndDate(endCreneau);
            creneau.setLieu(fakerService.get().address().fullAddress());
            creneau.setEvenement(evenement);
            creneaux.add(creneau);
        }
        Set< Produit> produits = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            produits.add(em.merge(ProduitFixture.generatedProduits.get(fakerService.get().number().numberBetween(0, ProduitFixture.generatedProduits.size()))));
        }
        evenement.setCreneaux(creneaux);
        evenement.setVente(vente);
        vente.setProduits(produits);
        Set<SchoolClass> schoolClasses = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            schoolClasses.add(em.merge(SchoolClassFixture.generatedSchoolClasses.get(fakerService.get().number().numberBetween(0, SchoolClassFixture.generatedSchoolClasses.size()))));
        }
        evenement.setClassesConcerned(schoolClasses);
        em.persist(evenement);
    }
    @Transactional
    void generateCurrentEvent() {
        Evenement evenement = new Evenement();
        evenement.setNom(fakerService.get().lorem().sentence());
        evenement.setDescription(fakerService.get().lorem().sentence());
        LocalDateTime startDate = LocalDateTime.now().minusDays(fakerService.get().number().numberBetween(1, 10));
        LocalDateTime endDate = startDate.plusDays(fakerService.get().number().numberBetween(40, 100));
        evenement.setBeginDate(startDate);
        evenement.setEndDate(endDate);
        Vente vente = new Vente();
        vente.setDebutVente(LocalDateTime.now().minusDays(fakerService.get().number().numberBetween(1, 10)));
        vente.setFinVente(LocalDateTime.now().plusDays(fakerService.get().number().numberBetween(1, 10)));
        LocalDateTime finPaiement = vente.getFinVente().plusDays(fakerService.get().number().numberBetween(1, 10));
        vente.setFinPaiement(finPaiement);
        vente.setVenteSeule(fakerService.get().bool().bool());
        List<CreneauReservation> creneaux = new ArrayList<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            LocalDateTime startCreneau = startDate.plusDays(fakerService.get().number().numberBetween(1, 10));
            LocalDateTime endCreneau = startCreneau.plusHours(fakerService.get().number().numberBetween(1, 10));
            CreneauReservation creneau = new CreneauReservation();
            creneau.setBeginDate(startCreneau);
            creneau.setEndDate(endCreneau);
            creneau.setLieu(fakerService.get().address().fullAddress());
            creneaux.add(creneau);
            creneau.setEvenement(evenement);
        }
        evenement.setCreneaux(creneaux);
        Set< Produit> produits = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 5); j++) {
            produits.add(em.merge(ProduitFixture.generatedProduits.get(fakerService.get().number().numberBetween(0, ProduitFixture.generatedProduits.size()))));
        }
        evenement.setVente(vente);
        vente.setProduits(produits);
        vente.setEvenement(evenement);
        Set<SchoolClass> schoolClasses = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 4); j++) {
            schoolClasses.add(em.merge(SchoolClassFixture.generatedSchoolClasses.get(fakerService.get().number().numberBetween(0, SchoolClassFixture.generatedSchoolClasses.size()))));
        }
        evenement.setClassesConcerned(schoolClasses);
        em.persist(evenement);
        EvenementFixture.generatedCurrentEvenements.add(evenement);
    }
    @Transactional
    void generateFutureEvent() {
        Evenement evenement = new Evenement();
        evenement.setNom(fakerService.get().lorem().sentence());
        evenement.setDescription(fakerService.get().lorem().sentence());
        LocalDateTime startDate = LocalDateTime.now().plusDays(fakerService.get().number().numberBetween(1, 10));
        LocalDateTime endDate = startDate.plusDays(fakerService.get().number().numberBetween(40, 100));
        evenement.setBeginDate(startDate);
        evenement.setEndDate(endDate);
        Vente vente = new Vente();
        vente.setDebutVente(startDate.plusDays(fakerService.get().number().numberBetween(1, 10)));
        vente.setFinVente(endDate.plusDays(fakerService.get().number().numberBetween(1, 10)));
        LocalDateTime finPaiement = vente.getFinVente().plusDays(fakerService.get().number().numberBetween(1, 10));
        vente.setFinPaiement(finPaiement);
        vente.setVenteSeule(fakerService.get().bool().bool());
        Set< Produit> produits = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            produits.add(em.merge(ProduitFixture.generatedProduits.get(fakerService.get().number().numberBetween(0, ProduitFixture.generatedProduits.size()))));
        }
        List<CreneauReservation> creneaux = new ArrayList<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            LocalDateTime startCreneau = startDate.plusDays(fakerService.get().number().numberBetween(1, 10));
            LocalDateTime endCreneau = startCreneau.plusHours(fakerService.get().number().numberBetween(1, 10));
            CreneauReservation creneau = new CreneauReservation();
            creneau.setBeginDate(startCreneau);
            creneau.setEndDate(endCreneau);
            creneau.setLieu(fakerService.get().address().fullAddress());
            creneaux.add(creneau);
            creneau.setEvenement(evenement);
        }
        evenement.setCreneaux(creneaux);
        evenement.setVente(vente);
        vente.setProduits(produits);
        vente.setEvenement(evenement);
        Set<SchoolClass> schoolClasses = new HashSet<>();
        for (int j = 0; j < fakerService.get().number().numberBetween(1, 2); j++) {
            schoolClasses.add(em.merge(SchoolClassFixture.generatedSchoolClasses.get(fakerService.get().number().numberBetween(0, SchoolClassFixture.generatedSchoolClasses.size()))));
        }
        evenement.setClassesConcerned(schoolClasses);
        em.persist(evenement);
    }
}
