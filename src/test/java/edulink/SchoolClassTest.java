package edulink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import edulink.model.entity.child.Child;
import edulink.model.entity.school.ClassLevel;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import edulink.model.request.ChildRequest;
import edulink.model.request.SchoolClassRequest;
import edulink.model.request.UserRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.implementation.ChildService;
import edulink.service.SchoolClassService;
import edulink.service.implementation.UserService;
import io.quarkus.test.junit.QuarkusTest;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;


@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SchoolClassTest {

    @Inject
    private SchoolClassService schoolClassService;
    @Inject
    private ChildService childService;
    @Inject
    private UserService userService;

    @Test
    void testSchoolClass() {
        ChildRequest childRequest = new ChildRequest();
        childRequest.setFirstName("Frodon");
        childRequest.setLastName("Sacquet");
        childRequest.setAge(6);
        childRequest.setSex(UserSex.HOMME);

        ChildRequest childRequest2 = new ChildRequest();
        childRequest2.setFirstName("Sam");
        childRequest2.setLastName("Gamegie");
        childRequest2.setAge(7);
        childRequest2.setSex(UserSex.FEMME);

        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("Gandalf");
        userRequest.setMail("gandalf@mail.com");
        userRequest.setRoles(new UserRole[]{UserRole.ENSEIGNANT});        
        LoginCredentialsResponse loginCredTeacher = userService.addUser(userRequest);

        SchoolClassRequest schoolClassRequest = new SchoolClassRequest();
        schoolClassRequest.setClassLevelName("CP");
        schoolClassRequest.setSchoolClassName("cp1");
        schoolClassRequest.setListNewStudents(List.of(childRequest));
        SchoolClass cp1 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest);
        assertEquals(cp1, schoolClassService.getSchoolClassByClassName("cp1"));
        assertEquals(1, cp1.getStudents().size());
        assertEquals(1, cp1.getStudents().size());
        assertEquals(1, childService.getAllStudentsByClassName(cp1.getClassName()).size());
        
        SchoolClassRequest schoolClassRequest2 = new SchoolClassRequest();
        schoolClassRequest2.setClassLevelName("CP");
        schoolClassRequest2.setSchoolClassName("cp1");
        schoolClassRequest2.setListNewStudents(List.of(childRequest2));
        schoolClassRequest2.setListExistantStudents(
            List.of(cp1.getStudents().iterator().next().getId()));
        schoolClassRequest2.setIdTeacher(loginCredTeacher.getId());
        assertThrows(HttpException.class, () -> 
            schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest2));
        schoolClassRequest2.setSchoolClassName("cp2");
        
        SchoolClass cp2 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest2);
        assertEquals(cp2, schoolClassService.getSchoolClassByClassName("cp2"));
        assertEquals(loginCredTeacher.getId(), schoolClassService.getSchoolClassByClassName("cp2").getTeacher().getId());
        assertEquals(2, cp2.getStudents().size());
        assertEquals(2, childService.getAllStudentsByClassName(cp2.getClassName()).size());
        assertEquals(0, childService.getAllStudentsByClassName(cp1.getClassName()).size());
        assertEquals(0, schoolClassService.getSchoolClassByClassName(cp1.getClassName())
            .getStudents().size());

        schoolClassRequest2.setListExistantStudents(null);
        schoolClassRequest2.setListNewStudents(null);
        cp2 = schoolClassService.createOrUpdateSchoolClass(cp2.getId(), schoolClassRequest2);
        assertEquals(cp2, schoolClassService.getSchoolClassByClassName("cp2"));
        assertEquals(0, cp2.getStudents().size());

        ClassLevel levelCP = schoolClassService.getClassLevelByLevelName("CP");
        levelCP = schoolClassService.updateClassLevel(levelCP.getId(), "Classe lambda");
        assertEquals(levelCP.getId(), schoolClassService.getClassLevelById(levelCP.getId()).getId());
        assertEquals(2, schoolClassService.getSchoolClassesByLevelName("Classe lambda").size());

        schoolClassService.removeSchoolClassById(cp1.getId());
        assertEquals(1, schoolClassService.getSchoolClassesByLevelName("Classe lambda").size());
        schoolClassService.removeSchoolClassById(cp2.getId());
        assertEquals(0, schoolClassService.getSchoolClassesByLevelName("Classe lambda").size());

        int nbClassLevels = schoolClassService.getAllClassLevels().size();
        schoolClassService.removeClassLevelById(levelCP.getId());
        assertNotEquals(nbClassLevels, schoolClassService.getAllClassLevels().size());


        assertEquals(2, childService.getAllChildren().stream()
            .filter((Child c) -> "Frodon".equals(c.getFirstName()) || "Sam".equals(c.getFirstName()))
            .toList().size());
    }
}
