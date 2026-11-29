package edulink.service.implementation;

import java.io.File;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.user.UserEdulink;
import edulink.model.response.CommandeCreneauResponse;
import edulink.model.response.LoginCredentialsResponse;
import edulink.model.response.UserCommandeNotPaid;
import edulink.model.response.MailsEvenementResponse;
import edulink.model.response.UserCommandeCreneauResponse;
import io.quarkus.logging.Log;
import io.quarkus.mailer.Mail;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.net.HttpURLConnection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class MailService {

    @Inject
    private EntityManager em;
    @Inject
    private UserService userService;
    @Inject
    private ApplicationConfiguration applicationConfiguration;
    @Inject
    private ConnectionService connectionService;


    public Uni<Void> sendMailNewEvent(String nameEvent, String idEvent, String[] receiversMails) {
        return MailTemplates.Templates.newEvent(
                applicationConfiguration.getLinkEventFront() + "/" + idEvent, nameEvent)
            .to(receiversMails)    
            .subject("Nouvel événement : " + nameEvent)
            .addInlineAttachment("logo-white.png",
                    new File("src/main/resources/logo-white.png"), "image/png", "<logo-edulink>")
            .send();    
    }

    public Uni<Void> sendMailRemininderEndEvent(String nameEvent, String idEvent, String[] receiversMails) {
        return MailTemplates.Templates.reminderEndEvent(
            applicationConfiguration.getLinkEventFront() + "/" + idEvent, nameEvent)
           .to(receiversMails)  
           .subject("Bientôt la fin de l'événement " + nameEvent)
           .addInlineAttachment("logo-white.png",
                new File("src/main/resources/logo-white.png"),
    "image/png", "<logo-edulink>")
           .send();
    }

    public Uni<Void> sendMailStartPaymentOrder(String name, String nameEvent, String value, String[] receiversMails) {
        return MailTemplates.Templates.startPaymentOrder(
            name, nameEvent, value)
           .to(receiversMails)  
           .subject("Paiement de votre commande")
           .addInlineAttachment("logo-white.png",
                new File("src/main/resources/logo-white.png"),
    "image/png", "<logo-edulink>")
           .send();
    }

    public Uni<Void> sendMailReminderEndPaymentOrder(String name, String nameEvent, 
            String idCommand, String value, String[] receiversMails) {
        return MailTemplates.Templates.reminderEndPaymentOrder(
            name, idCommand, nameEvent, value)
        .to(receiversMails)  
        .subject("Rappel : paiement de votre commande #" + idCommand + " - " + nameEvent)
        .addInlineAttachment("logo-white.png",
                new File("src/main/resources/logo-white.png"),
    "image/png", "<logo-edulink>")
        .send();
    }

    public Uni<Void> sendMailOrderArriving(String name, String nameEvent, String idCommand, String room,
        String startDate, String endDate, String[] receiversMails) {
        return MailTemplates.Templates.orderArriving(
                name, idCommand, nameEvent, room, startDate, endDate)
            .to(receiversMails)  
            .subject("Arrivée de votre commande #" + idCommand + " - " + nameEvent)
            .addInlineAttachment("logo-white.png",
                    new File("src/main/resources/logo-white.png"),
        "image/png", "<logo-edulink>")
            .send();
    }

    /***
     * Envoie un mail à l'adresse en paramètre en indiquant un lien sur lequel il faut cliquer
     * pour réinitialiser le mot de passe
     * Créer aussi un token pour le mail associé, afin de ne faire durer l'action que 15min
     * @param mail
     * @return Uni<Void>
     */
    public Uni<Void> sendMailForgottenPassword(String mail) {
        return Uni.createFrom()
            .item(() -> userService.getUserByMail(mail))
            .runSubscriptionOn(Infrastructure.getDefaultExecutor())
            .onItem().transformToUni((UserEdulink user) -> {
                String token = connectionService.generateJwtMail(mail);
                String linkResetPassword = 
                    "http://" + applicationConfiguration.getHost() + ":" + applicationConfiguration.getPort() + "/api/mail/confirm-password-reset"
                    + "?mail=" + mail + "&" + "token=" + token;
                return MailTemplates.Templates.forgottenPassword(token, mail, linkResetPassword)
                    .to(mail)  
                    .subject("Demande de réinitialisation de mot de passe")
                    .addInlineAttachment("logo-white.png",
                        new File("src/main/resources/logo-white.png"),
                        "image/png", "<logo-edulink>")
                    .send();
            });
    }


    /***
     * Envoie un mail à l'adresse en paramètre en indiquant le nouveau mot de passe
     * On vérifie aussi si le token existe et est valide
     * @param token
     * @param mail
     * @return Uni<Void>
     */
    public Uni<Void> sendMailNewPassword(String mail, String token) {
        return Uni.createFrom()
            .item(() -> userService.getUserByMail(mail))
            .runSubscriptionOn(Infrastructure.getDefaultExecutor()) 
            .onItem().transformToUni((UserEdulink user) -> {

                try {
                    connectionService.getTokenByValue(token);
                } catch (Exception e) {
                    Log.error("Token for resetting mail expired");
                    throw new HttpException(HttpURLConnection.HTTP_FORBIDDEN, "Token for resetting mail expired");
                }
                String[] tokenUncoded = connectionService.uncodeToken(token);
                if (!connectionService.isTokenValidRolesAndTimeForMail(tokenUncoded[1])) {
                    Log.error("Invalid token");
                    throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Invalid token");
                }

                connectionService.removeToken(token);
                LoginCredentialsResponse loginCredentialsResponse = userService.changePassword(user.getId());
                return MailTemplates.Templates.newPassword(
                        user.getFirstName() + " " + user.getLastName(),
                        loginCredentialsResponse.getPassword()
                    )
                    .to(mail)  
                    .subject("Réinitialisation de votre mot de passe")
                    .addInlineAttachment("logo-white.png",
                        new File("src/main/resources/logo-white.png"),
                        "image/png", "<logo-edulink>")
                    .send()
                    .map(success -> null);
            });
    }


    /*******************************************************************************
     ******************* Fonctions liées à l'entité manager ************************
     ******************************************************************************/


    public List<MailsEvenementResponse> getMailsConcernedAndEvenementWithNewEvenements() {
        try {
            List<Evenement> newEvents = em.createQuery(
                    "SELECT DISTINCT e FROM Evenement e " +
                        "WHERE :minTimeNewEvents <= e.createdDate AND e.createdDate <= :maxTimeNewEvents",
                        Evenement.class)
                .setParameter("minTimeNewEvents", LocalDateTime.now().minusSeconds(applicationConfiguration.getIntervalsNbSeconds()))
                .setParameter("maxTimeNewEvents", LocalDateTime.now())
                .getResultList();
            List<MailsEvenementResponse> response = new ArrayList<>();
            for (Evenement e : newEvents) {
                MailsEvenementResponse mer = new MailsEvenementResponse();
                mer.setEvenement(e);
                mer.setMails(
                    em.createQuery(
                        "SELECT DISTINCT u.mail FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles u " +
                            "WHERE e.id = :idEvent",String.class)
                        .setParameter("idEvent", e.getId())
                        .getResultList()
                );
                response.add(mer);
            }
            return response;
        } catch (Exception e) {
            Log.error("Error when getting new events and mails concerned", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting new events and mails concerned");
        }
    }

    public List<MailsEvenementResponse> getMailsConcernedAndEvenementWithSellAlmostFinishedAndNoCommandesYet() {
        try {

            LocalDateTime minTimeEndSell = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate())
                .minusSeconds(applicationConfiguration.getIntervalsNbSeconds());
            LocalDateTime maxTimeEndSell = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate());
            List<Evenement> newEvents = em.createQuery(
                    "SELECT DISTINCT e FROM Evenement e " +
                        "WHERE :minTimeEndSell <= e.vente.finVente AND e.vente.finVente <= :maxTimeEndSell",
                        Evenement.class)
                .setParameter("minTimeEndSell", minTimeEndSell)
                .setParameter("maxTimeEndSell", maxTimeEndSell)
                .getResultList();
                
            List<MailsEvenementResponse> response = new ArrayList<>();
            for (Evenement e : newEvents) {
                MailsEvenementResponse mer = new MailsEvenementResponse();
                mer.setEvenement(e);
                mer.setMails(
                    em.createQuery(
                        "SELECT DISTINCT u.mail FROM Evenement e JOIN e.classesConcerned c JOIN c.students s JOIN s.responsibles u " +
                            "WHERE e.id = :idEvent AND e.id NOT IN (SELECT c.evenement.id FROM Commande c WHERE c.user.mail = u.mail)",
                                String.class)
                        .setParameter("idEvent", e.getId())
                        .getResultList()
                );
                response.add(mer);
            }
            return response;
        } catch (Exception e) {
            Log.error("Error when getting new events and mails concerned", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting new events and mails concerned");
        }
    }

    
    public List<UserCommandeNotPaid> getUsersAndCommandesWithCommandesNotPaidYet() {
        try {
            LocalDateTime minTimeEndPayment = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate())
                .minusSeconds(applicationConfiguration.getIntervalsNbSeconds());
            LocalDateTime maxTimeEndPayment = LocalDateTime.now().plusDays(applicationConfiguration.getNbDaysBeforeEndDate());
            return em.createQuery(
                    "SELECT e.nom AS nom_evenement, u AS user_edulink, c AS commande FROM Commande c JOIN c.evenement e JOIN e.vente v JOIN c.user u " +
                        "WHERE c.paid = false AND c.delivered = false AND :minTimeEndPayment <= e.vente.finPaiement " +
                        "AND e.vente.finPaiement <= :maxTimeEndPayment",
                        UserCommandeNotPaid.class)
                .setParameter("minTimeEndPayment", minTimeEndPayment)
                .setParameter("maxTimeEndPayment", maxTimeEndPayment)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting commandes not paid yet", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting commandes not paid yet");
        }
    }
    
    public List<UserCommandeCreneauResponse> getUsersAndCommandesCreneauxWithCommandesJustArrving() {
        try {
            LocalDateTime minTimeCreneauDateStart = LocalDateTime.now().minusSeconds(applicationConfiguration.getIntervalsNbSeconds());
            LocalDateTime maxTimeCreneauDateStart = LocalDateTime.now();
            return em.createQuery(
                    "SELECT c.id AS id_commande, cr AS creneau_associated, e.id AS id_evenement, e.nom AS nom_evenement, u AS user_edulink " +
                        "FROM Commande c JOIN c.evenement e JOIN e.vente v JOIN c.user u JOIN e.creneaux cr " +
                        "WHERE c.paid = true AND c.delivered = false AND :minTimeCreneauDateStart <= cr.beginDate AND cr.beginDate <= :maxTimeCreneauDateStart",
                        UserCommandeCreneauResponse.class)
                .setParameter("minTimeCreneauDateStart", minTimeCreneauDateStart)
                .setParameter("maxTimeCreneauDateStart", maxTimeCreneauDateStart)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting commandes creneaux just arriving", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting commandes creneaux just arriving");
        }
    }
}
