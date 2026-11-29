package edulink.service.implementation;

import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.sell.Produit;
import edulink.model.request.CreateEvenementFromPresetFieldsRequest;
import edulink.service.EvenementService;
import edulink.service.PresetService;
import edulink.service.SchoolClassService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PresetServiceImpl implements PresetService {

    EntityManager em;
    @Inject 
    private EvenementService evenementService;
    @Inject
    private SchoolClassService schoolClassService;

    @Inject
    public PresetServiceImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<Evenement> getPresets() {
        return em.createQuery("SELECT e FROM Evenement e WHERE e.isPreset = true", Evenement.class)
            .getResultList();
    }

    @Override
    public Evenement getPresetById(long id) {
        return em.createQuery("SELECT e FROM Evenement e WHERE e.isPreset = true AND e.id = :id", Evenement.class)
            .setParameter("id", id)
            .getSingleResult();
    }

    @Override
    public Evenement getPresetByEvenementId(long idEvent) {
        return em.createQuery("SELECT e.presetEventLinked FROM Evenement e WHERE e.id = :id", Evenement.class)
                .setParameter("id", idEvent)
                .getSingleResult();
    }


    /***
     * Créer une copie d'un événement pour en faire un preset
     * @param id de l'événement
     * @param name du preset
     * @return Evenement
     */
    @Override
    @Transactional
    public Evenement createPresetFromEvenementIdWithName(long id, String namePreset) {
        Evenement evenement = evenementService.getEvenementById(id);
        Evenement preset = new Evenement();
        preset.setNom(evenement.getNom());
        preset.setDescription(evenement.getDescription());
        preset.setBeginDate(evenement.getBeginDate());
        preset.setEndDate(evenement.getEndDate());
        if (namePreset != null) {
            preset.setNamePreset(namePreset);
        }
        
        //Classes
        Set<SchoolClass> schoolClasses = new HashSet<>();
        if (evenement.getClassesConcerned() != null) {
            for (SchoolClass sc : evenement.getClassesConcerned()) {
                if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
                sc.getEvents().add(preset);
                schoolClasses.add(sc);
            }
        }
        preset.setClassesConcerned(schoolClasses);

        //Créneaux
        preset.setCreneaux(new ArrayList<>());
        for (int i = 0; i < evenement.getCreneaux().size(); i++) {
            CreneauReservation creaneauEvent = evenement.getCreneaux().get(i);
            CreneauReservation creneauReservation = new CreneauReservation();
            creneauReservation.setBeginDate(creaneauEvent.getBeginDate());
            creneauReservation.setEndDate(creaneauEvent.getEndDate());
            creneauReservation.setLieu(creaneauEvent.getLieu());
            creneauReservation.setEvenement(preset);
            preset.getCreneaux().add(creneauReservation);
        }
        
        //Vente et produits
        Vente vente = new Vente();
        vente.setDebutVente(evenement.getVente().getDebutVente());
        vente.setFinVente(evenement.getVente().getFinVente());
        vente.setFinPaiement(evenement.getVente().getFinPaiement());
        vente.setVenteSeule(evenement.getVente().isVenteSeule());
        Set<Produit> setProduits = new HashSet<>();
        for (Produit produit : evenement.getVente().getProduits()) {
            setProduits.add(produit);
        }
        vente.setProduits(setProduits);
        vente.setEvenement(preset);
        preset.setVente(vente);

        preset.setPresetEventLinked(evenement);
        preset.setIsPreset(true);
        evenement.setPresetEventLinked(preset);
        
        em.persist(preset);
        return preset;
    }

    
    /***
     * Modifie un preset en fonction de l'événement auquel il est lié (recopie et le met à jour)
     * @param idEvent
     * @param newNamePreset
     * @return Evenement
     */
    @Override
    @Transactional
    public Evenement updatePresetFromEvenementId(long idEvent, String newNamePreset) {
        Evenement evenement = evenementService.getEvenementById(idEvent);
        Evenement preset = getPresetByEvenementId(idEvent);
        
        preset.setNom(evenement.getNom());
        preset.setDescription(evenement.getDescription());
        preset.setBeginDate(evenement.getBeginDate());
        preset.setEndDate(evenement.getEndDate());
        if (newNamePreset != null) {
            preset.setNamePreset(newNamePreset);
        }

        // Changement de la vente
        preset.getVente().setDebutVente(evenement.getVente().getDebutVente());
        preset.getVente().setFinVente(evenement.getVente().getFinVente());
        preset.getVente().setFinPaiement(evenement.getVente().getFinPaiement());
        preset.getVente().setVenteSeule(evenement.getVente().isVenteSeule());

        preset.getVente().getProduits().clear();
        for (Produit produit : evenement.getVente().getProduits()) {
            preset.getVente().getProduits().add(produit);
        }
         
        preset.getCreneaux().clear();
        for (int i = 0; i < evenement.getCreneaux().size(); i++) {
            CreneauReservation creaneauEvent = evenement.getCreneaux().get(i);
            CreneauReservation creneauReservation = new CreneauReservation();
            creneauReservation.setBeginDate(creaneauEvent.getBeginDate());
            creneauReservation.setEndDate(creaneauEvent.getEndDate());
            creneauReservation.setLieu(creaneauEvent.getLieu());
            creneauReservation.setEvenement(preset);
            preset.getCreneaux().add(creneauReservation);
        }

        preset.getClassesConcerned().clear();
        for (SchoolClass sc : evenement.getClassesConcerned()) {
            if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
            if (!sc.getEvents().contains(preset)) sc.getEvents().add(preset);
            preset.getClassesConcerned().add(sc);
        }

        preset = em.merge(preset);
        return preset;
    }

    @Override
    @Transactional
    public void deletePreset(long id) {
        if (getPresetById(id) == null) {
            throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND, "Preset with id " + id + " does not exist");
        }
        Evenement p = getPresetById(id);
        if (p.getVente() != null) {
            em.remove(p.getVente());
        }
        p.setVente(null);
        if (p.getPresetEventLinked() != null) {
            p.getPresetEventLinked().setPresetEventLinked(null);
        }
        em.remove(p);
    }

    /***
     * Créer un nouvel événement en fonction d'un preset (auquel lien est fait entre le preset et l'événement)
     * @param idPreset
     * @return Evenement
     */
    @Override
    @Transactional
    public Evenement createEvenementFromPresetId(long idPreset) {
        Evenement preset = getPresetById(idPreset);
        Evenement newEvenement = new Evenement();
        newEvenement.setNom(preset.getNom());
        newEvenement.setDescription(preset.getDescription());
        newEvenement.setBeginDate(preset.getBeginDate());
        newEvenement.setEndDate(preset.getEndDate());

        Set<SchoolClass> schoolClasses = new HashSet<>();
        if (newEvenement.getClassesConcerned() != null) {
            for (SchoolClass sc : preset.getClassesConcerned()) {
                if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
                sc.getEvents().add(newEvenement);
                schoolClasses.add(sc);
            }
        }
        newEvenement.setClassesConcerned(schoolClasses);

        newEvenement.setCreneaux(new ArrayList<>());
        for (int i = 0; i < preset.getCreneaux().size(); i++) {
            CreneauReservation creaneauEvent = preset.getCreneaux().get(i);
            CreneauReservation creneauReservation = new CreneauReservation();
            creneauReservation.setBeginDate(creaneauEvent.getBeginDate());
            creneauReservation.setEndDate(creaneauEvent.getEndDate());
            creneauReservation.setLieu(creaneauEvent.getLieu());
            creneauReservation.setEvenement(newEvenement);
            newEvenement.getCreneaux().add(creneauReservation);
        }
        
        Vente vente = new Vente();
        if (preset.getVente() != null) {
            vente.setDebutVente(preset.getVente().getDebutVente());
            vente.setFinVente(preset.getVente().getFinVente());
            vente.setFinPaiement(preset.getVente().getFinPaiement());
            vente.setVenteSeule(preset.getVente().isVenteSeule());
            Set<Produit> setProduits = new HashSet<>();
            for (Produit produit : preset.getVente().getProduits()) {
                setProduits.add(produit);
            }
            vente.setProduits(setProduits);
        }
        vente.setEvenement(newEvenement);
        newEvenement.setVente(vente);

        em.persist(newEvenement);
        return newEvenement;
    }


    /***
     * Créer un nouvel événement à partir de l'id d'un preset, et en changeant certains champs (dates, créneaux et classes concernées)
     * @param idPreset
     * @param createEvenementFromPresetFieldsRequest
     * @return Evenement
     */
    @Override
    @Transactional
    public Evenement createEvenementFromPresetIdAndFieldsRequest(long idPreset, CreateEvenementFromPresetFieldsRequest createEvenementFromPresetFieldsRequest) {
        if (createEvenementFromPresetFieldsRequest == null) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Body in parameter null");
        }
        Evenement preset = getPresetById(idPreset);

        Evenement newEvenement = new Evenement();
        newEvenement.setNom(createEvenementFromPresetFieldsRequest.getNom());
        newEvenement.setDescription(createEvenementFromPresetFieldsRequest.getDescription());
        newEvenement.setBeginDate(createEvenementFromPresetFieldsRequest.getBeginDate());
        newEvenement.setEndDate(createEvenementFromPresetFieldsRequest.getEndDate());

        Vente vente = new Vente();
        if (preset.getVente() != null) {
            vente.setDebutVente(createEvenementFromPresetFieldsRequest.getDebutVente());
            vente.setFinVente(createEvenementFromPresetFieldsRequest.getFinVente());
            vente.setFinPaiement(createEvenementFromPresetFieldsRequest.getFinPaiement());

            // On conserve uniquement le type de vente et les produits du preset
            vente.setVenteSeule(preset.getVente().isVenteSeule());
            Set<Produit> setProduits = new HashSet<>();
            for (Produit produit : preset.getVente().getProduits()) {
                setProduits.add(produit);
            }
            vente.setProduits(setProduits);
        }
        vente.setEvenement(newEvenement);
        newEvenement.setVente(vente);

        Set<SchoolClass> schoolClasses = new HashSet<>();
        if (createEvenementFromPresetFieldsRequest != null) {
            for (Long idSchoolClass : createEvenementFromPresetFieldsRequest.getSchoolClassesIds()) {
                try {
                    SchoolClass sc =schoolClassService.getSchoolClassById(idSchoolClass);
                    if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
                    sc.getEvents().add(newEvenement);
                    schoolClasses.add(sc);
                } catch (Exception e) {
                    Log.error("Error when adding school class with id " + idSchoolClass + " to evenement from preset");
                }
            }
        }
        newEvenement.setClassesConcerned(schoolClasses);

        newEvenement.setCreneaux(new ArrayList<>());
        for (int i = 0; i < createEvenementFromPresetFieldsRequest.getCreneaux().size(); i++) {
            CreneauReservation creneauReservation = createEvenementFromPresetFieldsRequest.getCreneaux().get(i);
            creneauReservation.setEvenement(newEvenement);
            newEvenement.getCreneaux().add(creneauReservation);
        }

        em.persist(newEvenement);
        return newEvenement;
    }
}
