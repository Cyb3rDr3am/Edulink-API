package edulink.fixtures;

import io.quarkus.logging.Log;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.jose4j.jwk.Use;

@Startup
@ApplicationScoped
public class FixtureInitializer {
    UserFixture userFixture;
    ChildFixture childFixture;
    SchoolClassFixture schoolClassFixture;
    ProduitFixture produitFixture;
    EvenementFixture evenementFixture;
    PanierFixture panierFixture;
    @Inject
    FixtureInitializer(UserFixture userFixture, ChildFixture childFixture, SchoolClassFixture schoolClassFixture, ProduitFixture produitFixture, EvenementFixture evenementFixture, PanierFixture panierFixture) {
        this.userFixture = userFixture;
        this.childFixture = childFixture;
        this.schoolClassFixture = schoolClassFixture;
        this.produitFixture = produitFixture;
        this.evenementFixture = evenementFixture;
        this.panierFixture = panierFixture;
        this.generate();
    }
    public void generate() {
        Log.info("Generating fixtures");
        Log.info("Generating user fixtures");
        userFixture.generate();
        Log.info("Generating child fixtures");
        childFixture.generate();
        Log.info("Generating school class fixtures");
        schoolClassFixture.generate();
        panierFixture.generateRealPanier();
        Log.info("Generating produit fixtures");
        produitFixture.generate();
        Log.info("Generating evenement fixtures");
        evenementFixture.generate();
        Log.info("Generating panier fixtures");
        panierFixture.generate();
    }

}