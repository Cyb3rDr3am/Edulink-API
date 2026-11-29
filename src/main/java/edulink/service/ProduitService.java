package edulink.service;

import edulink.model.entity.sell.Produit;

import java.util.List;

public interface ProduitService {
    Produit createProduit(Produit produit);
    Produit getProduit(long id);
    List<Produit> getAllProduits();
    Produit updateProduit(Long idProduitToUpdate,Produit produitToUpdate);
    void deleteProduit(long id);
}
