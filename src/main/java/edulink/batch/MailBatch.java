package edulink.batch;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import edulink.configuration.ApplicationConfiguration;
import edulink.controller.ReminderInfoController;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.CommandeItem;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserSex;
import edulink.model.response.CommandeCreneauResponse;
import edulink.model.response.MailsEvenementResponse;
import edulink.model.response.UserCommandeCreneauResponse;
import edulink.model.response.UserCommandeNotPaid;
import edulink.service.CommandeService;
import edulink.service.EvenementService;
import edulink.service.implementation.MailService;
import edulink.utility.FormatDate;
import io.quarkus.logging.Log;
import io.quarkus.scheduler.Scheduled;
import jakarta.inject.Inject;

/***
 * Batch servant à l'envoie automatique de mail
 * On utilise le même procédé que les notifs mobiles, c'est à dire qu'on vérifie les infos
 * souhaitées se situent dans une tranche de période selon la date actuelle 
 * 
 * On envoie un mail pour :
 * - Les nouveaux événements créés
 * - Les ventes qui vont se terminer (2 jours avant la fin)
 * - Les commandes qui n'ont toujours pas été payés (pour chaque user de façon indépendante)
 * - Les commandes qui peuvent être retirées (pour chaque user, selon un créneau)
 */

public class MailBatch {
    @Inject
    private ApplicationConfiguration applicationConfiguration;
    @Inject
    private MailService mailService;
    private final Duration MAX_DURATION = Duration.ofSeconds(30);

    @Scheduled(every="5m") 
    void sendAutomaticMailNewEvents() { 
        if (applicationConfiguration.getEnableMail()) {
            List<MailsEvenementResponse> mailsEvenementsResponses = mailService.getMailsConcernedAndEvenementWithNewEvenements();
            for (MailsEvenementResponse mer : mailsEvenementsResponses) {
                try {
                    mailService.sendMailNewEvent(mer.getEvenement().getNom(), Long.toString(mer.getEvenement().getId()), 
                            mer.getMails().toArray(new String[0]))
                        .await().atMost(MAX_DURATION);
                } catch (Exception e) {
                    Log.error("Error when sending mail new event " + mer.getEvenement().getNom() +
                        " to " + mer.getMails(), e);
                }
            }
        }
    }   

    @Scheduled(every="5m") 
    void sendAutomaticMailSellAlmostFinishedAndNoCommandesYet() { 
        if (applicationConfiguration.getEnableMail()) {
            List<MailsEvenementResponse> mailsEvenementsResponses = 
            mailService.getMailsConcernedAndEvenementWithSellAlmostFinishedAndNoCommandesYet();
            for (MailsEvenementResponse mer : mailsEvenementsResponses) {
                try {
                    mailService.sendMailRemininderEndEvent(mer.getEvenement().getNom(), Long.toString(mer.getEvenement().getId()), 
                            mer.getMails().toArray(new String[0]))
                        .await().atMost(MAX_DURATION);
                } catch (Exception e) {
                    Log.error("Error when sending mail sell almost finished for event " + mer.getEvenement().getNom() +
                        " to " + mer.getMails(), e);
                }
            }
        }
    }

    @Scheduled(every="5m") 
    void sendAutomaticMailsCommandesNotPaidYet() { 
        if (applicationConfiguration.getEnableMail()) {
            List<UserCommandeNotPaid> usersCommandesNotPaid = 
                mailService.getUsersAndCommandesWithCommandesNotPaidYet();
            for (UserCommandeNotPaid ucnp : usersCommandesNotPaid) {
                try {
                    double valueCommand = 0;
                    for (CommandeItem ci : ucnp.getCommande().getCommandeItems()) {
                        valueCommand += (ci.getPriceAtPurchase() * ci.getQuantite());
                    }
                    String name = (UserSex.HOMME.equals(ucnp.getUserEdulink().getSex()) ? "Monsieur " : "Madame ") +
                        ucnp.getUserEdulink().getLastName();
                    mailService.sendMailReminderEndPaymentOrder(name, ucnp.getNomEvenement(), Long.toString(ucnp.getCommande().getId()),
                            Double.toString(valueCommand),  new String[]{ucnp.getUserEdulink().getMail()})
                        .await().atMost(MAX_DURATION);
                } catch (Exception e) {
                    Log.error("Error when sending mail command " + ucnp.getCommande().getId() + "not paid yet for event " 
                        + ucnp.getNomEvenement() + " to " + ucnp.getUserEdulink().getMail(), e);
                }
            }
        }
    }   


    @Scheduled(every="5m") 
    void sendAutomaticMailsCommandesJustArrving() { 
        if (applicationConfiguration.getEnableMail()) {
            List<UserCommandeCreneauResponse> userCommandeCreneauResponse = 
                mailService.getUsersAndCommandesCreneauxWithCommandesJustArrving();
            for (UserCommandeCreneauResponse ccr : userCommandeCreneauResponse) {
                try {
                    String name = (UserSex.HOMME.equals(ccr.getUserEdulink().getSex()) ? "Monsieur " : "Madame ") +
                        ccr.getUserEdulink().getLastName();
                    mailService.sendMailOrderArriving(name, ccr.getNomEvenement(), Long.toString(ccr.getIdCommande()),
                            ccr.getCreneauAssociated().getLieu(), 
                            FormatDate.transformLocalDateTimeIntoFrenchFormat(ccr.getCreneauAssociated().getBeginDate()),
                            FormatDate.transformLocalDateTimeIntoFrenchFormat(ccr.getCreneauAssociated().getEndDate()),
                            new String[]{ccr.getUserEdulink().getMail()})
                        .await().atMost(MAX_DURATION);
                } catch (Exception e) {
                    Log.error("Error when sending mail command " + ccr.getIdCommande() + " arriving for event " + ccr.getNomEvenement() +
                        " to " + ccr.getUserEdulink().getMail(), e);
                }
            }
        }
    }
}
