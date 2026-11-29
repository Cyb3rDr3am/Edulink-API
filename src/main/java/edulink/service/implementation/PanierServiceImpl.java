package edulink.service.implementation;

import edulink.model.entity.child.Child;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.user.UserEdulink;
import edulink.model.request.PanierRequest;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.CommandeItem;
import edulink.model.entity.sell.PanierItem;
import edulink.model.entity.sell.Produit;
import edulink.service.EvenementService;
import edulink.service.PanierService;
import edulink.service.ReductionService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.HttpURLConnection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
@Transactional
public class PanierServiceImpl implements PanierService {
    EntityManager em;
    UserService userService;
    EvenementService evenementService;
    ReductionService reductionService;

    @Inject
    public PanierServiceImpl(EntityManager em, UserService userService, EvenementService evenementService, ReductionService reductionService) {
        this.em = em;
        this.userService = userService;
        this.evenementService = evenementService;
        this.reductionService = reductionService;
    }
    private int sizeCommandeItemEvenement(Evenement evenement) {
        var count =  em.createQuery("SELECT SUM(ci.quantite) FROM Commande c JOIN c.commandeItems ci WHERE c.evenement.id = :evenement", Long.class)
                .setParameter("evenement", evenement.getId())
                .getSingleResult();
        return count == null ? 0 : count.intValue();
    }

    @Override
    @Transactional
    public void addProduit(PanierRequest panierRequest) {
        UserEdulink user = userService.getUserByUsername(panierRequest.getUsername());
        if (panierRequest.getQuantite() <= 0) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
        }
        try {
            Produit produit = em.createQuery("SELECT p FROM Vente v JOIN v.produits p WHERE p.id = :idProduit AND v.evenement.id = :idEvenement", Produit.class)
                    .setParameter("idProduit", panierRequest.getIdProduit())
                    .setParameter("idEvenement", panierRequest.getIdEvenement())
                    .getSingleResult();
            System.out.println(produit);
            Evenement evenement = em.find(Evenement.class, panierRequest.getIdEvenement());
            System.out.println(evenement);
            if (evenement.getVente().getFinVente().isBefore(java.time.LocalDateTime.now()) || evenement.getVente().getDebutVente().isAfter(java.time.LocalDateTime.now())) {
                throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
            }
            if ((getPanierProduit(panierRequest.getIdProduit(), panierRequest.getIdEvenement(), panierRequest.getUsername()) != null)) {
                int quantite = panierRequest.getQuantite() + getPanierProduit(panierRequest.getIdProduit(), panierRequest.getIdEvenement(), panierRequest.getUsername()).getQuantite();
                panierRequest.setQuantite(quantite);
                updateProduit(panierRequest);
                return;
            }
            if (evenement.getVente().isVenteSeule() && sizeCommandeItemEvenement(evenement) + panierRequest.getQuantite() > user.getChildren().size()) {
                throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
            }
            PanierItem panierItem = new PanierItem(evenement, produit, panierRequest.getQuantite());
            user.getPanier().add(panierItem);
            em.merge(user);
        }
        catch (HttpException e) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR);
        }
    }

    @Override
    @Transactional
    public void updateProduit(PanierRequest panierRequest) {
        UserEdulink user = userService.getUserByUsername(panierRequest.getUsername());
        PanierItem panierItem = getPanierProduit(panierRequest.getIdProduit(), panierRequest.getIdEvenement(), panierRequest.getUsername());
        if (panierItem != null) {
            if (panierRequest.getQuantite() <= 0) {
                throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
            }
            Evenement evenement = em.find(Evenement.class, panierRequest.getIdEvenement());
            if (evenement.getVente().isVenteSeule() && sizeCommandeItemEvenement(panierItem.getEvenement()) + panierRequest.getQuantite() > user.getChildren().size()) {
                throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST);
            }
            panierItem.setQuantite(panierRequest.getQuantite());
            em.merge(user);
        }
        else {
            throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void removeProduit(long idProduit, long idEvenement, String username) {
        UserEdulink user = userService.getUserByUsername(username);
        PanierItem panierItem = getPanierProduit(idProduit, idEvenement, username);
        if (panierItem != null) {
            user.getPanier().remove(panierItem);
            em.merge(user);
            em.createQuery("DELETE FROM PanierItem pp WHERE pp.evenement.id = :idEvenement AND pp.produit.id = :idProduit AND pp.user = :user")
                    .setParameter("idEvenement", idEvenement)
                    .setParameter("idProduit", idProduit)
                    .setParameter("user", user)
                    .executeUpdate();
        }
        else {
            throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public List<PanierItem> getPanier(String username) {
        UserEdulink user = userService.getUserByUsername(username);
        return  em.createQuery("SELECT pp FROM PanierItem pp WHERE pp.user = :user", PanierItem.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    @Transactional
    public PanierItem getPanierProduit(long idProduit, long idEvenement, String username) {
        UserEdulink user = userService.getUserByUsername(username);
        List<PanierItem> panierItems = em.createQuery("SELECT pp FROM PanierItem pp WHERE pp.evenement.id = :idEvenement AND pp.produit.id = :idProduit AND pp.user = :user", PanierItem.class)
                .setParameter("idEvenement", idEvenement)
                .setParameter("idProduit", idProduit)
                .setParameter("user", user)
                .getResultList();
        return panierItems.isEmpty() ? null : panierItems.get(0);
    }

    @Override
    @Transactional
    public void validatePanier(String username) {
        UserEdulink user = userService.getUserByUsername(username);
        Map<Evenement, List<PanierItem>> panier = user.getPanier().stream().collect(Collectors.groupingBy(PanierItem::getEvenement));
        for (Evenement evenement : panier.keySet()) {
            Commande commande = new Commande();
            commande.setEvenement(evenement);
            double priceCommande = 0;
            for (PanierItem panierItem : panier.get(evenement)) {
                CommandeItem commandeItem = new CommandeItem(panierItem.getProduit(), panierItem.getQuantite(),panierItem.getProduit().getPrix());
                commande.getCommandeItems().add(commandeItem);
                priceCommande += commandeItem.getQuantite() * commandeItem.getPriceAtPurchase();
            }
            // On regarde si le user a son bon de réduction, et on l'applique si oui
            double[] reducAndPriceCommande = reductionService.checkAndApplyReduction(user, priceCommande);
            
            commande.setReductionValue(reducAndPriceCommande[0]);
            commande.setCommandPrice(reducAndPriceCommande[1]);

            em.persist(commande);
            user.getCommandes().add(commande);
        }
        user.getPanier().clear();
        em.merge(user);
    }

    @Override
    @Transactional
    public void validatePanierByEvenement(String username, long idEvenement) {
        UserEdulink user = userService.getUserByUsername(username);
        List<PanierItem> listPanierItems = getPanierByEvenement(username, idEvenement);

        Commande commande = new Commande();
        commande.setEvenement(evenementService.getEvenementById(idEvenement));
        double priceCommande = 0;
        for (PanierItem panierItem : listPanierItems) {
            CommandeItem commandeItem = new CommandeItem(panierItem.getProduit(), panierItem.getQuantite(),panierItem.getProduit().getPrix());
            commande.getCommandeItems().add(commandeItem);
            priceCommande += commandeItem.getQuantite() * commandeItem.getPriceAtPurchase();
        }
        // On regarde si le user a son bon de réduction, et on l'applique si oui
        double[] reducAndPriceCommande = reductionService.checkAndApplyReduction(user, priceCommande);
        
        commande.setReductionValue(reducAndPriceCommande[0]);
        commande.setCommandPrice(reducAndPriceCommande[1]);

        em.persist(commande);
        user.getCommandes().add(commande);
        user.getPanier().removeAll(listPanierItems);
        em.merge(user);
    }

    @Override
    @Transactional
    public void deleteEndOfEventPanier() {
        em.createQuery("DELETE FROM PanierItem pi WHERE EXISTS (SELECT v FROM Vente v WHERE v = pi.evenement.vente AND v.finVente < CURRENT_TIMESTAMP)")
                .executeUpdate();
    }

    @Override
    public List<PanierItem> getPanierByEvenement(String username, long idEvenement) {
        return em.createQuery("SELECT pi FROM PanierItem pi WHERE pi.evenement.id = :idEvenement AND pi.user.username = :username", PanierItem.class)
                .setParameter("idEvenement", idEvenement)
                .setParameter("username", username)
                .getResultList();
    }


}
