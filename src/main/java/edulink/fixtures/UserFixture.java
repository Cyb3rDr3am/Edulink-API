package edulink.fixtures;

import com.github.javafaker.Faker;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.UserRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.implementation.UserService;
import io.quarkus.logging.Log;
import io.quarkus.security.jpa.Username;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class UserFixture extends Fixture {

    @Inject
    UserService userService;

    @Inject
    EntityManager em;

    @Inject
    FakerService fakerService;

    public static UserEdulink president;
    public static UserEdulink admin;
    public static UserEdulink orga;
    public static List<UserEdulink> teachers = new ArrayList<>();
    public static List<UserEdulink> generatedParents = new ArrayList<>();

    private static Set<String> usernames = new HashSet<>();

    @Override
    @Transactional
    public void generateRealData() {
        UserRequest userRequest1 = new UserRequest();
        userRequest1.setUsername("ethan");
        userRequest1.setFirstName("Ethan");
        userRequest1.setLastName("Hunt");
        userRequest1.setRoles(new UserRole[]{UserRole.PRESIDENT, UserRole.VISITEUR});
        userRequest1.setPhoneNumber("1234567890");
        userRequest1.setMail("liam.mayeux62@gmail.com");
        userRequest1.setAddress("123 Street St");
        userRequest1.setCity("Cityville");
        userRequest1.setPostcode(12345);
        userRequest1.setSex(UserSex.HOMME);
        var userId1= userService.addUser(userRequest1).getId();
        Log.info(userId1);

        UserRequest userRequest2 = new UserRequest();
        userRequest2.setUsername("admin");
        userRequest2.setFirstName("admin");
        userRequest2.setLastName("admin");
        userRequest2.setRoles(new UserRole[]{UserRole.PARENT, UserRole.VISITEUR, UserRole.PRESIDENT, UserRole.ADMIN});
        userRequest2.setPhoneNumber("123456789");
        userRequest2.setMail("admin@example.com");
        userRequest2.setAddress("123 Street St");
        userRequest2.setCity("Cityville");
        userRequest2.setPostcode(12345);
        userRequest2.setSex(UserSex.FEMME);
        var userId2= userService.addUser(userRequest2).getId();
        Log.info(userId2);

        UserRequest userRequest3 = new UserRequest();
        userRequest3.setUsername("miles");
        userRequest3.setFirstName("miles");
        userRequest3.setLastName("morales");
        userRequest3.setRoles(new UserRole[]{UserRole.PARENT});
        userRequest3.setPhoneNumber("123456789");
        userRequest3.setMail("miles.morales@example.com");
        userRequest3.setAddress("123 Street St");
        userRequest3.setCity("Cityville");
        userRequest3.setPostcode(12345);
        userRequest3.setSex(UserSex.HOMME);
        var userId3= userService.addUser(userRequest3).getId();
        Log.info(userId3);

        UserRequest userRequest4 = new UserRequest();
        userRequest4.setUsername("orga1");
        userRequest4.setFirstName("orga1");
        userRequest4.setLastName("orga1");
        userRequest4.setRoles(new UserRole[]{UserRole.ORGANISATEUR});
        userRequest4.setPhoneNumber("123456789");
        userRequest4.setMail("orga1@example.com");
        userRequest4.setAddress("123 Street St");
        userRequest4.setCity("Cityville");
        userRequest4.setPostcode(12345);
        userRequest4.setSex(UserSex.FEMME);
        var userId4= userService.addUser(userRequest4).getId();
        Log.info(userId4);

        UserRequest teacherRequest1 = new UserRequest();
        teacherRequest1.setUsername("s.grenier");
        teacherRequest1.setFirstName("Sébastien");
        teacherRequest1.setLastName("Grenier");
        teacherRequest1.setRoles(new UserRole[]{UserRole.ENSEIGNANT, UserRole.VISITEUR});
        teacherRequest1.setPhoneNumber("123456789");
        teacherRequest1.setMail("s.grenier@gmail.com");
        teacherRequest1.setAddress("123 Street St");
        teacherRequest1.setCity("Cityville");
        teacherRequest1.setPostcode(12345);
        teacherRequest1.setSex(UserSex.HOMME);
        Log.info(userService.addUser(teacherRequest1));
        
        UserRequest teacherRequest2 = new UserRequest();
        teacherRequest2.setUsername("n.grenier");
        teacherRequest2.setFirstName("Nicolas");
        teacherRequest2.setLastName("Grenier");
        teacherRequest2.setRoles(new UserRole[]{UserRole.ENSEIGNANT, UserRole.VISITEUR});
        teacherRequest2.setPhoneNumber("123456789");
        teacherRequest2.setMail("n.grenier@gmail.com");
        teacherRequest2.setAddress("123 Street St");
        teacherRequest2.setCity("Cityville");
        teacherRequest2.setPostcode(12345);
        teacherRequest2.setSex(UserSex.HOMME);
        LoginCredentialsResponse teacherRequest2LoginCred = userService.addUser(teacherRequest2);
        userService.getUserById(teacherRequest2LoginCred.getId());
        Log.info(teacherRequest2LoginCred);
        
        em.find(UserEdulink.class, userId1).setPassword("hunt");
        em.find(UserEdulink.class, userId2).setPassword("admin");
        em.find(UserEdulink.class, userId3).setPassword("morales");
        em.find(UserEdulink.class, userId4).setPassword("orga1");
    }
    @Override
    @Transactional
    public void generateFakeData() {
        president = generateUser(UserRole.PRESIDENT);
        admin = generateUser(UserRole.ADMIN);
        orga = generateUser(UserRole.ORGANISATEUR);
        for (int i = 0; i < 10; i++) {
            teachers.add(generateUser(UserRole.ENSEIGNANT));
        }
        for (int i = 0; i < 50; i++) {
            generatedParents.add(generateUser(UserRole.PARENT));
        }
    }

    private UserEdulink generateUser(UserRole roles) {
        Faker faker = fakerService.get();
        UserRequest userRequest = new UserRequest();
        do {
            userRequest.setFirstName(faker.name().firstName());
            userRequest.setLastName(faker.name().lastName());
            userRequest.setUsername(userRequest.getFirstName().toLowerCase().charAt(0) + "." + userRequest.getLastName().toLowerCase());
        } while (usernames.contains(userRequest.getUsername()));
        usernames.add(userRequest.getUsername());
        userRequest.setRoles(new UserRole[]{roles});
        userRequest.setPhoneNumber(faker.phoneNumber().cellPhone());
        String fullEmail = faker.internet().emailAddress();
        userRequest.setMail(userRequest.getUsername() + fullEmail.substring(fullEmail.indexOf('@')));
        userRequest.setAddress(faker.address().streetAddress());
        userRequest.setCity(faker.address().city());
        userRequest.setPostcode(faker.number().numberBetween(10000, 99999));
        userRequest.setSex(faker.bool().bool() ? UserSex.HOMME : UserSex.FEMME);

        LoginCredentialsResponse loginCredentialsResponse = userService.addUser(userRequest);
        Log.info(loginCredentialsResponse + "  " + "roles = " + roles);
        return userService.getUserById(loginCredentialsResponse.getId());
    }
}
