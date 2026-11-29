package edulink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.util.List;

import edulink.fixtures.FixtureInitializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import edulink.model.entity.child.Child;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.model.request.ExistantChildRequest;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;


@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChildTest {
    @Inject
    private ChildService childService;
    @Inject
    private UserService userService;

    @Test
    void testChild() throws IOException {
        // Création
        ChildRequest childRequest = new ChildRequest();
        childRequest.setFirstName("Frodon");
        childRequest.setLastName("Sacquet");
        childRequest.setAge(10);
        childRequest.setSex(UserSex.HOMME);
        childRequest.setIdsResponsibles(List.of(4L, 2L));
        Child newChild1 = childService.addChild(childRequest);
        assertEquals(childRequest.toString(), newChild1.toStringWithoutId());

        ChildRequest childRequest2 = new ChildRequest();
        childRequest2.setFirstName("Sam");
        childRequest2.setLastName("Gamegie");
        childRequest2.setAge(12);
        childRequest2.setIdsResponsibles(List.of(4L));
        childRequest2.setSex(UserSex.FEMME);
        Child newChild2 = childService.addChild(childRequest2);
        assertEquals(childRequest2.toString(), newChild2.toStringWithoutId());

        // Enfants par id responsable
        assertEquals(3, childService.getAllChildren().size());
        List<Child> listChildrenResponsible = childService.getChildrenByResponsibleId(4L);
        assertEquals(2, listChildrenResponsible.size());

        // Recherche
        assertEquals(3, childService.getChildrenBySearchingName("a").size());
        assertEquals(1, childService.getChildrenBySearchingName("rod").size());
        assertEquals(0, childService.getChildrenBySearchingName("z").size());


        // Modif d'un enfant
        ChildRequest modifChildRequest = new ChildRequest();
        modifChildRequest.setFirstName("Frodon");
        modifChildRequest.setLastName("Sacquet");
        modifChildRequest.setAge(11);
        modifChildRequest.setSex(UserSex.HOMME);
        modifChildRequest.setIdsResponsibles(List.of(4L, 2L, 3L));
        newChild1 = childService.updateChild(newChild1.getId(), modifChildRequest);
        assertEquals(modifChildRequest.toString(), newChild1.toStringWithoutId());
        assertEquals(3, newChild1.getResponsibles().size());
        
        // Responsable par id enfant
        List<UserEdulink> listUsers = childService.getUsersByChildId(newChild1.getId());
        assertEquals(3, listUsers.size());

        // Ajout d'enfants déjà existants à un responsable
        ExistantChildRequest existantChildRequest = new ExistantChildRequest();
        existantChildRequest.setUserId(4L);
        existantChildRequest.setChildrenIds(List.of(newChild1.getId(), newChild2.getId()));
        UserEdulink responsible = childService.addExistantChildrenToUser(existantChildRequest);
        assertEquals(2, responsible.getChildren().size());
        responsible = childService.removeExistantChildrenToUser(existantChildRequest);
        assertEquals(0, responsible.getChildren().size());

        // Suppression des enfants
        childService.removeChild(newChild1.getId());
        assertNotNull(userService.getUserById(4L));
        userService.removeUser(4L);
        assertNotNull(childService.getChildById(newChild2.getId()));
        childService.removeChild(newChild2.getId());
    }
}
