package edulink.fixtures;

import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

public abstract class Fixture {
    @Inject
    @ConfigProperty(name = "quarkus.fixtures.real.enabled", defaultValue = "false")
    boolean isRealFixturesEnabled;

    @Inject
    @ConfigProperty(name = "quarkus.fixtures.fake.enabled", defaultValue = "false")
    boolean isFakeFixturesEnabled;
    public abstract void generateRealData();
    public abstract void generateFakeData();

    public void generate() {
        if (isRealFixturesEnabled) generateRealData();
        if (isFakeFixturesEnabled) generateFakeData();
    }
}
