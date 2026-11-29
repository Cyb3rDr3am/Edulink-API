package edulink.fixtures;

import edulink.model.entity.child.Child;
import edulink.model.entity.school.ClassLevel;
import edulink.model.entity.school.SchoolClass;
import edulink.model.request.SchoolClassRequest;
import edulink.service.SchoolClassService;
import edulink.service.implementation.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.*;

@ApplicationScoped
public class SchoolClassFixture extends Fixture {
    @Inject
    SchoolClassService schoolClassService;

    @Inject
    UserService userService;

    @Inject
    FakerService fakerService;

    @Inject
    EntityManager em;
    public static SchoolClass gs1;
    public static SchoolClass gs2;

    private static final String[] classLevels = {"CP", "CE1", "CE2", "CM1", "CM2"};

    public static List<SchoolClass> generatedSchoolClasses = new ArrayList<>();


    @Override
    public void generateRealData() {
        SchoolClassRequest schoolClassRequest = new SchoolClassRequest();
        schoolClassRequest.setClassLevelName("GS");
        schoolClassRequest.setSchoolClassName("gs1");
        schoolClassRequest.setIdTeacher(userService.getUserByUsername("s.grenier").getId());
        schoolClassRequest.setListExistantStudents(
                Arrays.asList( ChildFixture.alice.getId()));
        gs1 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest);
        schoolClassRequest.setSchoolClassName("gs2");
        schoolClassRequest.setListExistantStudents(
                Arrays.asList());
        schoolClassRequest.setIdTeacher(userService.getUserByUsername("n.grenier").getId());
        gs2 = schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest);
        System.out.println("gs2 = " + gs2);
    }

    @Override
    @Transactional
    public void generateFakeData() {
        int j = 0;
        int id_teacher = 0;
        for (String classLevel : classLevels) {
            ClassLevel level = new ClassLevel();
            level.setLevelName(classLevel);
            em.persist(level);
            for (int i = 0; i < 2; i++) {
                SchoolClass schoolClass = new SchoolClass();
                schoolClass.setClassLevel(level);
                schoolClass.setClassName(classLevel + "-" + (i + 1));
                schoolClass.setTeacher(UserFixture.teachers.get(id_teacher++));
                schoolClass.setStudents(new HashSet<>());
                for (int k = 0; k < 5; k++) {
                    schoolClass.getStudents().add(ChildFixture.generatedChildren.get(j));
                    ChildFixture.generatedChildren.get(j).setSchoolClass(schoolClass);
                    j++;
                }
                em.persist(schoolClass);
                generatedSchoolClasses.add(schoolClass);
                for (Child  c :  schoolClass.getStudents()) {
                    em.merge(c);
                }
            }
        }
    }
}
