package edulink.fixtures;

import com.github.javafaker.Faker;
import edulink.model.entity.child.Child;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class ChildFixture extends Fixture {
    @Inject
    UserService userService;
    @Inject
    ChildService childService;

    public static List<Child> generatedChildren = new ArrayList<>();

    public static Child alice;

    @Inject
    FakerService fakerService;
    @Override
    public void generateRealData() {
        UserEdulink miles = userService.getUserByUsername("miles");
        ChildRequest childRequest = new ChildRequest();
        childRequest.setFirstName("Alice");
        childRequest.setLastName("Smith");
        childRequest.setAge(7);
        childRequest.setSex(UserSex.FEMME);
        List<Long> aliceIdsResponsibles = Arrays.asList(miles.getId());
        childRequest.setIdsResponsibles(aliceIdsResponsibles);
        alice = childService.addChild(childRequest);
    }

    @Override
    @Transactional
    public void generateFakeData() {
        Faker faker = fakerService.get();
        for (int i = 0; i < 50; i++) {
            ChildRequest childRequest = new ChildRequest();
            childRequest.setFirstName(faker.name().firstName());
            childRequest.setAge(faker.number().numberBetween(1, 18));
            childRequest.setSex(faker.bool().bool() ? UserSex.HOMME : UserSex.FEMME);
            List<Long> idsResponsibles = new ArrayList<>();
            for (int j = 0; j < faker.number().numberBetween(1, 2); j++) {
                var responsible = UserFixture.generatedParents.get(faker.number().numberBetween(0, UserFixture.generatedParents.size()));
                idsResponsibles.add(responsible.getId());
                if (j == 0) childRequest.setLastName(responsible.getLastName());
            }
            childRequest.setIdsResponsibles(idsResponsibles);
            generatedChildren.add(childService.addChild(childRequest));
        }
    }
}
