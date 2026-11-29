package edulink.fixtures;

import com.github.javafaker.Faker;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class FakerService {
    private final Faker faker;
    public FakerService() {
        faker = new Faker();
    }
    public Faker get() {
        return faker;
    }
}