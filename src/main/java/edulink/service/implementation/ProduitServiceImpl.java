package edulink.service.implementation;

import edulink.service.ProduitService;
import edulink.utility.Result;
import edulink.model.entity.sell.Produit;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.annotations.Filter;

import java.net.HttpURLConnection;
import java.util.List;

import static edulink.utility.Validator.validate;

@ApplicationScoped
public class ProduitServiceImpl implements ProduitService {
    EntityManager em;
    @Inject
    public ProduitServiceImpl(EntityManager em) {
        this.em = em;
    }
    @Override
    @Transactional
    public Produit createProduit(Produit produit) {
        Result result = validate(produit);
        if (result != null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, result.getMessage());
        em.persist(produit);
        return produit;
    }

    @Override
    public Produit getProduit(long id) {
        em.unwrap(Session.class).enableFilter("softDeleteFilter").setParameter("isDeleted", false);
        List<Produit> produits = em.createQuery("SELECT p FROM Produit p WHERE p.id = :id", Produit.class)
                .setParameter("id", id)
                .getResultList();
        Produit produit = produits.isEmpty() ? null : produits.get(0);
        if (produit == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND,"Produit non trouvé avec l'id: " + id);
        return produit;
    }

    @Override
    public List<Produit> getAllProduits() {
        em.unwrap(Session.class).enableFilter("softDeleteFilter").setParameter("isDeleted", false);
        return em.createQuery("SELECT p FROM Produit p", Produit.class).getResultList();
    }

    @Override
    @Transactional
    public Produit updateProduit(Long idProduitToUpdate, Produit produit) {
        Produit produitToUpdate = getProduit(idProduitToUpdate);
        if (produit == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        if (produitToUpdate == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Produit is required");
        Result result = validate(produitToUpdate);
        if (result != null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, result.getMessage());
        produitToUpdate.setNom(produit.getNom());
        produitToUpdate.setDescription(produit.getDescription());
        produitToUpdate.setPrix(produit.getPrix());
        produitToUpdate.setImage(produit.getImage());
        em.merge(produitToUpdate);
        return produitToUpdate;
    }

    @Override
    @Transactional
    public void deleteProduit(long id) {
        Produit produit = getProduit(id);
        if (produit == null) throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        em.createQuery("DELETE FROM Vente v WHERE :id MEMBER OF v.produits")
                .setParameter("id", produit)
                .executeUpdate();
        em.createQuery("DELETE FROM PanierItem pi WHERE pi.produit.id = :id")
                .setParameter("id", id)
                .executeUpdate();
        em.remove(produit);
    }
}
