package edulink.service.implementation;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.event.Vente;
import edulink.model.entity.user.UserRole;
import edulink.service.EvenementService;
import edulink.service.SchoolClassService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import edulink.model.entity.school.SchoolClass;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.HttpURLConnection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@ApplicationScoped
public class EvenementServiceImpl implements EvenementService {

    EntityManager em;
    @Inject
    private UserService userService;
    @Inject
    private SchoolClassService schoolClassService;
    @Inject
    private ApplicationConfiguration applicationConfiguration;

    @Inject
    public EvenementServiceImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional
    public Evenement createEvenement(Evenement evenement, List<Long> schoolClassesIds) {
        Set<SchoolClass> schoolClasses = new HashSet<>();
        if (schoolClassesIds != null) {
            for (SchoolClass sc : schoolClassService.getSchoolClassesByIds(schoolClassesIds)) {
                if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
                sc.getEvents().add(evenement);
                schoolClasses.add(sc);
            }
        }
        if (evenement.getClassesConcerned() != null) {
            for (SchoolClass sc : evenement.getClassesConcerned()) {
                if (sc.getEvents() == null) sc.setEvents(new HashSet<>());
                sc.getEvents().add(evenement);
                schoolClasses.add(em.merge(sc));
            }
        }
        evenement.setClassesConcerned(schoolClasses);

        Vente vente = evenement.getVente();
        vente.setEvenement(evenement);
        for (int i = 0; i < evenement.getCreneaux().size(); i++) {
            evenement.getCreneaux().get(i).setEvenement(evenement);
        }
        Set<Produit> mergedProduits = new HashSet<>();
        for (Produit produit : vente.getProduits()) {
            mergedProduits.add(em.merge(produit));
        }
        vente.setProduits(mergedProduits);
        evenement.setIsPreset(false);
        em.persist(evenement);
        return evenement;
    }

    @Override
    @Transactional
    public Evenement updateEvenement(Evenement evenement, Evenement evenementToUpdate) {
        evenementToUpdate.setNom(evenement.getNom());
        evenementToUpdate.setDescription(evenement.getDescription());
        evenementToUpdate.setBeginDate(evenement.getBeginDate());
        evenementToUpdate.setEndDate(evenement.getEndDate());
        Vente vente = evenement.getVente();
        evenementToUpdate.getVente().setVenteSeule(vente.isVenteSeule());
        evenementToUpdate.getVente().getProduits().clear();
        for (Produit produit : vente.getProduits()) {
            evenementToUpdate.getVente().getProduits().add(em.merge(produit));
        }
        evenementToUpdate.getVente().setProduits(vente.getProduits());
        evenementToUpdate.getCreneaux().clear();
        for (int i = 0; i < evenement.getCreneaux().size(); i++) {
            evenement.getCreneaux().get(i).setEvenement(evenementToUpdate);
            evenementToUpdate.getCreneaux().add(evenement.getCreneaux().get(i));
        }
        if (evenement.getClassesConcerned() != null) {
            for (SchoolClass sc : evenement.getClassesConcerned()) {
                sc.setEvents(Set.of(evenementToUpdate));
                sc.getEvents().add(evenement);
            }
        }
        return em.merge(evenementToUpdate);
    }
    private boolean canSeeAllEvents(UserEdulink user) {
        for (UserRole role : user.getRoles()) {
            if (role == UserRole.ADMIN || role == UserRole.PRESIDENT || role == UserRole.ORGANISATEUR) return true;
        }
        return false;
    }
    @Override
    public Evenement getEvenement(long id, UserEdulink user) {
        if (canSeeAllEvents(user)) {
            return getEvenementById(id);
        }
        try {
            return em.createQuery("SELECT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles r WHERE r.id = :userId AND e.id = :id AND e.isPreset = false",
             Evenement.class)
                    .setParameter("userId", user.getId())
                    .setParameter("id", id)
                    .getSingleResult();
        }
        catch (Exception e) {
            throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND, "Evenement not found");
        }
    }

    @Override
    public Evenement getEvenementById(long id) {
        return em.createQuery("SELECT e FROM Evenement e WHERE e.isPreset = false AND e.id = :id", Evenement.class)
            .setParameter("id", id)
            .getSingleResult();
    }

    @Override
    public List<Evenement> getEvenementByDate(LocalDateTime beginDate, LocalDateTime endDate, UserEdulink user) {
        if (canSeeAllEvents(user)) {
            return em.createQuery("SELECT e FROM Evenement e WHERE e.beginDate <= :endDate AND e.endDate >= :beginDate AND e.isPreset = false", Evenement.class)
                    .setParameter("beginDate", beginDate)
                    .setParameter("endDate", endDate)
                    .getResultList();
        }
        return em.createQuery("SELECT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles r WHERE r.id = :userId AND e.beginDate <= :endDate AND e.endDate >= :beginDate AND e.isPreset = false", Evenement.class)
                .setParameter("userId", user.getId())
                .setParameter("beginDate", beginDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    @Override
    public List<Evenement> getEvenementWithSearch(String search, UserEdulink user) {
        if (canSeeAllEvents(user)) {
            return em.createQuery("SELECT e FROM Evenement e WHERE lower(e.nom) LIKE :search OR lower(e.description) LIKE :search AND e.isPreset = false", Evenement.class)
                    .setParameter("search", "%" + search.toLowerCase() + "%")
                    .getResultList();
        }
        return em.createQuery("SELECT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles r WHERE r.id = :userId AND (lower(e.nom) LIKE :search OR lower(e.description) LIKE :search) AND e.isPreset = false", Evenement.class)
                .setParameter("userId", user.getId())
                .setParameter("search", "%" + search.toLowerCase() + "%")
                .getResultList();
    }

    @Override
    public List<Evenement> getAllEvenements(UserEdulink user) {
        if (canSeeAllEvents(user)) {
            return em.createQuery("SELECT e FROM Evenement e", Evenement.class).getResultList();
        }
        return em.createQuery("SELECT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles r WHERE r.id = :userId AND e.isPreset = false", Evenement.class)
                .setParameter("userId", user.getId())
                .getResultList();
    }
    @Override
    @Transactional
    public void deleteEvenement(long id) {
        em.createQuery("DELETE FROM Vente v WHERE v.evenement.id = :id")
                .setParameter("id", id)
                .executeUpdate();
        Evenement evenement = getEvenementById(id);
        if (evenement.getPresetEventLinked() != null) {
            evenement.getPresetEventLinked().setPresetEventLinked(null);
        }
        em.remove(evenement);
    }

    @Override
    public List<Evenement> getEvenementsByUserAndNoCommandesYet(Long idUser) {
        userService.getUserById(idUser);
        try {
            return em.createQuery("SELECT DISTINCT e FROM Evenement e WHERE e.id NOT IN "+ 
                    "(SELECT c.evenement.id FROM Commande c WHERE c.user.id = :userId) AND e.isPreset = false", Evenement.class)
                .setParameter("userId", idUser)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting events with no orders for user id " + idUser, e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting events with no orders for user id " + idUser);
        }
    }

    @Override
    public List<Evenement> getNewEvenementsByUser(Long idUser) {
        userService.getUserById(idUser);
        try {
            return em.createQuery(
                    "SELECT DISTINCT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles u " +
                    "WHERE :minTimeNewEvents <= e.createdDate AND e.createdDate <= :maxTimeNewEvents AND u.id = :userId AND e.isPreset = false",  // La date est dans le passé
                        Evenement.class)
                .setParameter("minTimeNewEvents", LocalDateTime.now().minusSeconds(applicationConfiguration.getIntervalsNbSeconds()))
                .setParameter("maxTimeNewEvents", LocalDateTime.now())
                .setParameter("userId", idUser)
                    .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting new events by user id  " + idUser, e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting new events by user id " + idUser);
        }
    }

    @Override
    public List<Evenement> getEvenementsByUserAndNoCommandesYetAndSellAlmostFinished(Long idUser) {
        userService.getUserById(idUser);
        try {
            LocalDateTime minTimeEndSell = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate())
                .minusSeconds(applicationConfiguration.getIntervalsNbSeconds());
            LocalDateTime maxTimeEndSell = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate());
            return em.createQuery(
                    "SELECT DISTINCT e FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles u " +
                        "WHERE u.id = :userId  " +
                            "AND e.id NOT IN (SELECT c.evenement.id FROM Commande c WHERE c.user.id = :userId) AND e.isPreset = false " +
                            "AND :minTimeEndSell <= e.vente.finVente AND e.vente.finVente <= :maxTimeEndSell",   // La date est dans le futur
                        Evenement.class)
                .setParameter("userId", idUser)
                .setParameter("minTimeEndSell", minTimeEndSell)
                .setParameter("maxTimeEndSell", maxTimeEndSell)
                    .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting events by user id  " + idUser + " and not commandes yet and sell almost finished", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting events by user id  " + idUser + 
                " and not commandes yet and sell almost finished");
        }
    }
}
