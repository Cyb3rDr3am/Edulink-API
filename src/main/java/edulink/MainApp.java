package edulink;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.child.Child;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.model.request.PanierRequest;
import edulink.model.request.SchoolClassRequest;
import edulink.model.request.UserRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.CommandeService;
import edulink.service.EvenementService;
import edulink.service.PanierService;
import edulink.service.PresetService;
import edulink.service.ProduitService;
import edulink.service.SchoolClassService;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import io.quarkus.logging.Log;


@QuarkusMain
public class MainApp implements QuarkusApplication {
    
    private final String PATH_SCRIPT = "script.sql";

    @Inject
    private EntityManager em;
    @Inject
    private ApplicationConfiguration applicationConfiguration;
    @Inject
    private EvenementService evenementService;
    @Inject
    private UserService userService;
    @Inject
    private ChildService childService;
    @Inject
    private SchoolClassService schoolClassService;
    @Inject
    private PanierService panierService;
    @Inject
    private ProduitService produitService;
    @Inject
    private CommandeService commandeService;
    //@Inject
    //private PresetService presetService;

    @Override
    public int run(String... args) throws Exception {
        executeScriptOnStartup();
        Quarkus.waitForExit();
        return 0;
    }

    @Transactional
    public void executeScriptOnStartup() throws Exception {
        if ("create-drop".trim().equals(applicationConfiguration.getDatabaseGeneration())) {
            /**
            /**InputStream inputStream = getClass().getClassLoader().getResourceAsStream(PATH_SCRIPT);
            String scriptContent = new BufferedReader(new InputStreamReader(inputStream))
                    .lines().collect(Collectors.joining("\n"));
            Log.info(scriptContent);
            em.createNativeQuery(scriptContent).executeUpdate();**/

            /*********************************************************
            ****************** Users / parents **********************
             ********************************************************/

            /**UserRequest yoni = new UserRequest();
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
/*            celine.setPhoneNumber("123456789");
            celine.setMail("celine@gmail.com");
            celine.setAddress("123 Street St");
            celine.setCity("Cityville");
            celine.setPostcode(12345);
            celine.setSex(UserSex.FEMME);
            LoginCredentialsResponse celineLoginCred = userService.addUser(celine);
            Log.info(celineLoginCred);

            // Prof
            UserRequest leberre = new UserRequest();
            leberre.setUsername("daniel.leberre");
            leberre.setFirstName("Daniel");
            leberre.setLastName("Le Berre");
            leberre.setRoles(new UserRole[]{UserRole.ENSEIGNANT, UserRole.VISITEUR});
            leberre.setPhoneNumber("123456789");
            leberre.setMail("dany@gmail.com");
            leberre.setAddress("123 Street St");
            leberre.setCity("Cityville");
            leberre.setPostcode(12345);
            leberre.setSex(UserSex.HOMME);
            LoginCredentialsResponse leberreLoginCred = userService.addUser(leberre);
            Log.info(leberreLoginCred);

            UserRequest koitka = new UserRequest();
            koitka.setUsername("johan.koitka");
            koitka.setFirstName("Johan");
            koitka.setLastName("Koitka");
            koitka.setRoles(new UserRole[]{UserRole.ENSEIGNANT, UserRole.VISITEUR});
            koitka.setPhoneNumber("123456789");
            koitka.setMail("koitka@gmail.com");
            koitka.setAddress("123 Street St");
            koitka.setCity("Cityville");
            koitka.setPostcode(12345);
            koitka.setSex(UserSex.HOMME);
            LoginCredentialsResponse koitkaLoginCred = userService.addUser(koitka);
            Log.info(koitkaLoginCred);


            /*********************************************************
            ****************** Enfants  ******************************
            **********************************************************//*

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


            *//*********************************************************
            **************** Niveau et classes  ***********************
            **********************************************************//*

            //schoolClassService.createClassLevel("CP");

            SchoolClassRequest schoolClassRequestCp = new SchoolClassRequest();
            schoolClassRequestCp.setClassLevelName("CP");
            schoolClassRequestCp.setSchoolClassName("cp1");
            schoolClassRequestCp.setIdTeacher(leberreLoginCred.getId());
            schoolClassRequestCp.setListExistantStudents(
                    Arrays.asList( aliceChild.getId()));
            SchoolClass cp1 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequestCp);
            
            schoolClassRequestCp.setSchoolClassName("cp2");
            schoolClassRequestCp.setListExistantStudents(
                Arrays.asList(bobChild.getId(), emmaChild.getId(), williamChild.getId()));
            schoolClassRequestCp.setIdTeacher(koitkaLoginCred.getId());
            SchoolClass cp2 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequestCp);
            *//*********************************************************
             ********************Evénements****************************
             ********************************************************//*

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

            
            *//**************************************************
             ******************** PRESETS *********************
             *************************************************//*
            //PresetResponse preset1 = presetService.createPresetFromEvenementId(event3.getId());


            *//**************************************************
             ***************** INFOS USER EVENT ****************
             *************************************************//*
            //System.out.println("\n"+evenementService.getNewEvenementsByUser(yoniLoginCred.getId()));
            
            //System.out.println("\n"+evenementService.getEvenementsByUserAndNoCommandesYetAndSellAlmostFinished(yoniLoginCred.getId()));

            //System.out.println("\n"+commandeService.getCommandesByUserAndHasNotPaidAndMustPaid(yoniLoginCred.getId()));
            //System.out.println(commandeService.getCommandesByUserAndHasNotPaidAndMustPaid(celineLoginCred.getId()));

            //System.out.println("\n"+commandeService.getCommandesCreneauxByUser(yoniLoginCred.getId()));*/
        }
    }

    public static void main(String... args) {
        Quarkus.run(MainApp.class, args);
    }
}
