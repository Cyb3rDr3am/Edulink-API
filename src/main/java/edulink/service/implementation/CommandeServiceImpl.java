package edulink.service.implementation;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.sell.Commande;
import edulink.model.response.CommandeCreneauResponse;
import edulink.service.CommandeService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.HttpURLConnection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CommandeServiceImpl implements CommandeService {
    EntityManager em;
    UserService userService;
    ApplicationConfiguration applicationConfiguration;
    @Inject
    public CommandeServiceImpl(EntityManager em, UserService userService, ApplicationConfiguration applicationConfiguration) {
        this.em = em;
        this.userService = userService;
        this.applicationConfiguration = applicationConfiguration;
    }
    @Override
    @Transactional
    public void payerCommande(long idCommande, boolean paid) {
        Commande commande = em.find(Commande.class, idCommande);
        if (commande == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        commande.setPaid(paid);
        em.merge(commande);
    }

    @Override
    @Transactional
    public void livrerCommande(long idCommande, boolean delivered) {
        Commande commande = em.find(Commande.class, idCommande);
        if (commande == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        commande.setDelivered(delivered);
        em.merge(commande);
    }

    @Override
    @Transactional
    public void annulerCommande(long idCommande) {
        Commande commande = em.find(Commande.class, idCommande);
        if (commande == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        em.remove(commande);
        commande.getUser().getCommandes().remove(commande);
        em.merge(commande.getUser());
    }

    @Override
    public List<Commande> getCommandesByUser(String username) {
        return em.createQuery("SELECT u.commandes FROM user_edulink u WHERE u.username = :username", Commande.class)
                .setParameter("username", username)
                .getResultList();
    }

    @Override
    public List<Commande> getCommandesByUser(Long idUser) {
        return em.createQuery("SELECT u.commandes FROM user_edulink u WHERE u.id = :idUser", Commande.class)
                .setParameter("idUser", idUser)
                .getResultList();
    }
    public Commande getCommandeById(long idCommande) {
        Commande commande  = em.createQuery("SELECT c FROM Commande c WHERE c.id = :idCommande", Commande.class)
                .setParameter("idCommande", idCommande)
                .getSingleResult();
        if (commande == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        return commande;
    }
    @Override
    public List<Commande> getCommandesByEvenement(long idEvenement) {
        return em.createQuery("SELECT c FROM Commande c WHERE c.evenement.id = :idEvenement", Commande.class)
                .setParameter("idEvenement", idEvenement)
                .getResultList();
    }

    @Override
    public List<Commande> getAllCommandes() {
        return em.createQuery("SELECT c FROM Commande c", Commande.class).getResultList();
    }
    @Override
    public List<Commande> getCommandesByUserAndHasNotPaidAndMustPaid(Long idUser) {
        userService.getUserById(idUser);
        try {
            LocalDateTime minTimeEndPayment = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate())
                .minusSeconds(applicationConfiguration.getIntervalsNbSeconds());
            LocalDateTime maxTimeEndPayment = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate());
            return em.createQuery(
                    "SELECT DISTINCT c FROM Commande c JOIN c.evenement e JOIN e.vente v JOIN c.user " +
                        "WHERE c.user.id = :userId AND c.paid = false AND c.delivered = false " +
                            "AND :minTimeEndPayment <= e.vente.finPaiement AND e.vente.finPaiement <= :maxTimeEndPayment",
                        Commande.class)
                .setParameter("userId", idUser)
                .setParameter("minTimeEndPayment", minTimeEndPayment)
                .setParameter("maxTimeEndPayment", maxTimeEndPayment)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting commandes by user id  " + idUser + " and has not paid yet", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting commandes by user id  " + idUser + " and has not paid yet");
        }
    }
    
    @Override
    public List<CommandeCreneauResponse> getCommandesCreneauxByUser(Long idUser) {
        userService.getUserById(idUser);
        try {
            List<Commande> listCommandes = em.createQuery(
                    "SELECT DISTINCT c FROM Commande c JOIN c.evenement e JOIN e.vente v JOIN c.user " +
                        "WHERE c.user.id = :userId AND c.paid = true AND c.delivered = false ",
                        Commande.class)
                .setParameter("userId", idUser)
                .getResultList();

            LocalDateTime now = LocalDateTime.now();
            List<CommandeCreneauResponse> commandesCreneaux = new ArrayList<>();
            
            for (Commande commande : listCommandes) {
                List<CreneauReservation> listCreneauxAssociated = commande.getEvenement().getCreneaux()
                    .stream().filter((CreneauReservation cr) -> 
                        cr.getBeginDate().isBefore(now) 
                        && cr.getBeginDate().isAfter(now.minusSeconds(applicationConfiguration.getIntervalsNbSeconds()))
                    ).toList();
                if (listCreneauxAssociated.size() > 0) {
                    CommandeCreneauResponse commandeCreneauResponse = new CommandeCreneauResponse();
                    commandeCreneauResponse.setIdCommande(commande.getId());
                    commandeCreneauResponse.setCreneauAssociated(listCreneauxAssociated);
                    commandeCreneauResponse.setIdEvenement(commande.getEvenement().getId());
                    commandeCreneauResponse.setNomEvenement(commande.getEvenement().getNom());
                    commandesCreneaux.add(commandeCreneauResponse);
                }
            }
            return commandesCreneaux;
        } catch (Exception e) {
            Log.error("Error when getting commandes by user id  " + idUser + " and just arrived", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting commandes by user id  " + idUser + " and just arrived");
        }
    }
}
