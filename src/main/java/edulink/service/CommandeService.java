package edulink.service;

import edulink.model.entity.sell.Commande;
import edulink.model.response.CommandeCreneauResponse;

import java.util.List;

public interface CommandeService {
    void payerCommande(long idCommande,boolean paid);
    void livrerCommande(long idCommande,boolean delivered);
    void annulerCommande(long idCommande);
    List<Commande> getCommandesByUser(String username);
    List<Commande> getCommandesByUser(Long idUser);
    List<Commande> getCommandesByEvenement(long idEvenement);
    List<Commande> getAllCommandes();
    Commande getCommandeById(long idCommande);

    // Notifs
    List<Commande> getCommandesByUserAndHasNotPaidAndMustPaid(Long idUser);
    List<CommandeCreneauResponse> getCommandesCreneauxByUser(Long idUser);
}
