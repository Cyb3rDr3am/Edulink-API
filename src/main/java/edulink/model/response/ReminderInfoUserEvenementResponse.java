package edulink.model.response;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;
import lombok.ToString;


/***
 * Objet renvoyé au mobile pour les notifications
 */

@Data
@ToString
public class ReminderInfoUserEvenementResponse {
    // Nouveaux événements apparus
    private Map<Long, String> newEvents = new HashMap<>(); //{ id nouvel événement : nom }
    
    // Ventes bientôt finis
    private Map<Long, String> eventsSellsAlmostFinished = new HashMap<>(); //{ id événement : nom }
    
    // Commandes dont le délai de paiement va bientôt expirer (car la vente s'est terminée)
    private Map<Long, String> commandsEventsToPay = new HashMap<>(); //{ id commande : nom événement }

    // Commandes qui viennent d'arriver
    private Map<Long, CommandeCreneauResponse> commandsCreneaux = new HashMap<>(); //{ id commande : CommandeCreneauResponse }
}