package edulink.service;

import edulink.model.request.PanierRequest;
import edulink.model.entity.sell.PanierItem;

import java.util.List;

public interface PanierService {
    void addProduit(PanierRequest panierRequest);
    void removeProduit(long idProduit, long idEvenement, String username);
    void updateProduit(PanierRequest panierRequest);
    List<PanierItem> getPanier(String username);
    PanierItem getPanierProduit(long idProduit, long idEvenement, String username);

    void validatePanier(String username);
    void validatePanierByEvenement(String username, long idEvenement);

    void deleteEndOfEventPanier();

    List<PanierItem> getPanierByEvenement(String username, long idEvenement);
}
