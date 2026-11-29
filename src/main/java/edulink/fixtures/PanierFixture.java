package edulink.fixtures;

import edulink.model.entity.child.Child;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.model.request.PanierRequest;
import edulink.model.request.SchoolClassRequest;
import edulink.model.request.UserRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.*;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PanierFixture extends Fixture {
    @Inject
    @ConfigProperty(name = "quarkus.fixtures.fake.enabled", defaultValue = "false")
    boolean isFakeFixturesEnabled;
    @Inject
    FakerService fakerService;
    @Inject
    PanierService panierService;
    @Inject
    EntityManager em;

    @Inject
    EvenementService evenementService;

    @Inject
    CommandeService commandeService;
    @Override
    public void generateRealData() {
        // generateRealData is not used in this fixture
    }

    private Set<UserEdulink> userHasPanier = new HashSet<>();


    @Inject
    ChildService childService;

    @Inject
    ProduitService produitService;

    @Inject
    SchoolClassService schoolClassService;

    @Inject
    UserService userService;

    @Override
    @Transactional
    public void generateFakeData() {
        /**Query query = em.createQuery("SELECT e, sc, s, r, p FROM Evenement e Join e.classesConcerned sc Join sc.students s Join s.responsibles r Join e.vente v Join v.produits p WHERE e.id IN (:ids)")
                .setParameter("ids", EvenementFixture.generatedCurrentEvenements.stream().map(Evenement::getId).toList());
        List<Object[]> results =  query.getResultList();
        System.out.println("results = " + results);
        for (Object[] result : results) {
            if (fakerService.get().bool().bool()) {
                continue;
            }
            Evenement evenement = (Evenement) result[0];
            UserEdulink parent = (UserEdulink) result[3];
            Produit produit = (Produit) result[4];
            PanierRequest panierRequest = new PanierRequest();
            panierRequest.setUsername(parent.getUsername());
            panierRequest.setQuantite(evenement.getVente().isVenteSeule() ? 1 : fakerService.get().number().numberBetween(1, 5));
            panierRequest.setIdProduit(produit.getId());
            panierService.addProduit(panierRequest);
            userHasPanier.add(parent);


        }**/
        for (Evenement evenement : EvenementFixture.generatedCurrentEvenements) {
            for (SchoolClass schoolClass : evenement.getClassesConcerned()) {
                for (Child child : schoolClass.getStudents()) {
                    for (UserEdulink user : child.getResponsibles()) {
                        for (Produit produit : evenement.getVente().getProduits()) {
                            if (fakerService.get().number().numberBetween(1, 10) > 8) {
                                continue;
                            }
                            PanierRequest panierRequest = new PanierRequest();
                            panierRequest.setUsername(user.getUsername());
                            panierRequest.setQuantite(evenement.getVente().isVenteSeule() ? 1 : fakerService.get().number().numberBetween(1, 5));
                            panierRequest.setIdProduit(produit.getId());
                            panierRequest.setIdEvenement(evenement.getId());
                            panierService.addProduit(panierRequest);
                            userHasPanier.add(user);
                        }
                    }
                }
            }
        }
        for (UserEdulink user : userHasPanier) {
            if (fakerService.get().number().numberBetween(1, 10) < 9) {
                panierService.validatePanier(user.getUsername());
            }
        }
    }

    @Transactional
    public  void generateRealPanier() {
        if (!isFakeFixturesEnabled) {
            return;
        }
        UserRequest yoni = new UserRequest();
        yoni.setUsername("yoni.ducroq");
        yoni.setFirstName("Yoni");
        yoni.setLastName("Ducroq");
        yoni.setRoles(new UserRole[]{UserRole.PRESIDENT, UserRole.VISITEUR});
        yoni.setPhoneNumber("123456789");
        yoni.setMail("yoni.ducroq@gmail.com");
        yoni.setAddress("123 Street St");
        yoni.setCity("Cityville");
        yoni.setPostcode(12345);
        yoni.setSex(UserSex.HOMME);
        LoginCredentialsResponse yoniLoginCred = userService.addUser(yoni);
        Log.info(yoniLoginCred);

        UserRequest celine = new UserRequest();
        celine.setUsername("celine.hu@gmail.com");
        celine.setFirstName("Céline");
        celine.setLastName("Hu");
        celine.setRoles(new UserRole[]{UserRole.PRESIDENT, UserRole.VISITEUR, UserRole.PARENT, UserRole.ADMIN});
        celine.setPhoneNumber("123456789");
        celine.setMail("celine@gmail.com");
        celine.setAddress("123 Street St");
        celine.setCity("Cityville");
        celine.setPostcode(12345);
        celine.setSex(UserSex.FEMME);
        LoginCredentialsResponse celineLoginCred = userService.addUser(celine);
        Log.info(celineLoginCred);


        /*********************************************************
         ****************** Enfants  ******************************
         ************************************************************/

        ChildRequest alice = new ChildRequest();
        alice.setFirstName("Alice");
        alice.setLastName("Smith");
        alice.setAge(7);
        alice.setSex(UserSex.FEMME);
        List<Long> aliceIdsResponsibles = Arrays.asList(celineLoginCred.getId());
        alice.setIdsResponsibles(aliceIdsResponsibles);
        Child aliceChild = childService.addChild(alice);
        Log.info(aliceChild);

        ChildRequest bob = new ChildRequest();
        bob.setFirstName("Bob");
        bob.setLastName("Johnson");
        bob.setAge(5);
        bob.setSex(UserSex.HOMME);
        List<Long> bobIdsResponsibles = Arrays.asList(yoniLoginCred.getId(), celineLoginCred.getId());
        bob.setIdsResponsibles(bobIdsResponsibles);
        Child bobChild = childService.addChild(bob);
        Log.info(bobChild);


        ChildRequest emma = new ChildRequest();
        emma.setFirstName("Emma");
        emma.setLastName("Brown");
        emma.setAge(6);
        emma.setSex(UserSex.FEMME);
        List<Long> emmaIdsResponsibles = Arrays.asList(yoniLoginCred.getId());
        emma.setIdsResponsibles(emmaIdsResponsibles);
        Child emmaChild = childService.addChild(emma);
        Log.info(emmaChild);

        ChildRequest william = new ChildRequest();
        william.setFirstName("William");
        william.setLastName("Davis");
        william.setAge(8);
        william.setSex(UserSex.HOMME);
        List<Long> williamIdsResponsibles = Arrays.asList(yoniLoginCred.getId());
        william.setIdsResponsibles(williamIdsResponsibles);
        Child williamChild = childService.addChild(william);
        Log.info(williamChild);
        /*********************************************************
         **************** Niveau et classes  ***********************
         **********************************************************/
        SchoolClassRequest schoolClassRequestCp = new SchoolClassRequest();
        schoolClassRequestCp.setClassLevelName(SchoolClassFixture.generatedSchoolClasses.get(0).getClassLevel().toString());
        schoolClassRequestCp.setSchoolClassName(SchoolClassFixture.generatedSchoolClasses.get(0).getClassName());
        List<Long> cp1Ids = new java.util.ArrayList<>(SchoolClassFixture.generatedSchoolClasses.get(0).getStudents().stream().map(Child::getId).toList());
        cp1Ids.add(aliceChild.getId());
        schoolClassRequestCp.setListExistantStudents(cp1Ids);
        SchoolClass cp1 = schoolClassService.createOrUpdateSchoolClass(SchoolClassFixture.generatedSchoolClasses.get(0).getId(), schoolClassRequestCp);
        schoolClassRequestCp.setSchoolClassName(SchoolClassFixture.generatedSchoolClasses.get(1).getClassName());
        List<Long> cp2Ids = new java.util.ArrayList<>(SchoolClassFixture.generatedSchoolClasses.get(1).getStudents().stream().map(Child::getId).toList());
        cp2Ids.add(bobChild.getId());
        cp2Ids.add(emmaChild.getId());
        cp2Ids.add(williamChild.getId());
        schoolClassRequestCp.setListExistantStudents(cp2Ids);
        SchoolClass cp2 = schoolClassService.createOrUpdateSchoolClass(SchoolClassFixture.generatedSchoolClasses.get(1).getId(), schoolClassRequestCp);
        /** **********************************************************
         ********************Evénements****************************
         *********************************************************/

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

        event.setClassesConcerned(Set.of(cp1));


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

        event = evenementService.createEvenement(event,null);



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

        event2.setClassesConcerned(Set.of(cp2));

        event2 = evenementService.createEvenement(event2,null);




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

        event3.setClassesConcerned(Set.of(cp1, cp2));

        event3 = evenementService.createEvenement(event3,null);





        Produit tartiflette = new Produit(10.5, "Tartiflette", "La tartiflette hihi");
        tartiflette = produitService.createProduit(tartiflette);

        Produit soupe = new Produit(200.00, "Sousoupe", "La sousoupe à 200 balles ptdr");
        soupe = produitService.createProduit(soupe);

        Evenement event4 = new Evenement();
        event4.setNom("La vente test bientôt fini pour avoir la notif");
        event4.setDescription("Miam miam la description");
        d = LocalDateTime.now().minusDays(1);
        event4.setBeginDate(d);
        event4.setEndDate(d.plusDays(5));

        CreneauReservation creneau1Tartiflette = new CreneauReservation();
        creneau1Tartiflette.setLieu("Salle de la Montagne");
        creneau1Tartiflette.setEvenement(event4);
        creneau1Tartiflette.setBeginDate(LocalDateTime.now().minusSeconds(10));
        creneau1Tartiflette.setEndDate(LocalDateTime.now().plusDays(2));
        event4.setCreneaux(List.of(creneau1Tartiflette));

        vente = new Vente();
        vente.setVenteSeule(false);
        vente.setEvenement(event4);
        vente.setDebutVente(d);
        vente.setFinVente( LocalDateTime.now().plusDays(2).minusSeconds(100));
        vente.setFinPaiement( LocalDateTime.now().plusDays(2).minusSeconds(60));
        vente.setProduits(Set.of(tartiflette, soupe));
        event4.setVente(vente);

        event4.setClassesConcerned(Set.of(cp1, cp2));

        event4 = evenementService.createEvenement(event4,null);


        PanierRequest panierRequest = new PanierRequest();
        panierRequest.setUsername(yoniLoginCred.getUsername());
        panierRequest.setIdEvenement(event4.getId());
        panierRequest.setIdProduit(tartiflette.getId());
        panierRequest.setQuantite(2);
        panierService.addProduit(panierRequest);

        panierService.validatePanier(yoniLoginCred.getUsername());
        List<Commande> listCommandesYoni = commandeService.getCommandesByUser(yoniLoginCred.getUsername());
        commandeService.payerCommande(listCommandesYoni.get(0).getId(), true);

        PanierRequest panierRequest2 = new PanierRequest();
        panierRequest2.setUsername(yoniLoginCred.getUsername());
        panierRequest2.setIdEvenement(event4.getId());
        panierRequest2.setIdProduit(soupe.getId());
        panierRequest2.setQuantite(2);
        panierService.addProduit(panierRequest2);
        panierService.validatePanier(yoniLoginCred.getUsername());
    }
}
