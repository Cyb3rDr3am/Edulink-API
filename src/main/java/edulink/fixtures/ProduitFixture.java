package edulink.fixtures;

import edulink.model.entity.sell.Produit;
import edulink.service.ProduitService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ProduitFixture extends Fixture {
    public static List<Produit> generatedProduits = new ArrayList<>();
    @Inject
    ProduitService produitService;
    @Inject
    FakerService fakerService;
    @Override
    public void generateRealData() {
        // generateRealData is not used in this fixture
    }

    @Override
    @Transactional
    public void generateFakeData() {
        for (int i = 0; i < 50; i++) {
            Produit produit = new Produit();
            produit.setNom(fakerService.get().food().dish());
            produit.setPrix(fakerService.get().number().randomDouble(2, 1, 100));
            produit.setDescription(fakerService.get().lorem().sentence());
            generatedProduits.add(produitService.createProduit(produit));
        }
    }
}
