package edulink.service;

import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import edulink.model.entity.child.Child;
import edulink.model.entity.school.ClassLevel;
import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.request.ChildRequest;
import edulink.model.request.SchoolClassRequest;
import edulink.model.response.ChildSchoolClassResponse;
import edulink.service.implementation.ChildService;
import edulink.service.implementation.UserService;
import edulink.utility.CheckField;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

/*** Cette classe gère les classes d'école ET les niveaux */

@Singleton
public class SchoolClassService {
    @Inject
    private EntityManager entityManager;
    @Inject
    private ChildService childService;
    @Inject
    private UserService userService;


    public SchoolClass getSchoolClassById(Long id) {
        if (id == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        SchoolClass schoolClass = entityManager.find(SchoolClass.class, id);
        if (schoolClass == null) {
            Log.error("School class with id " + id + " does not exist");
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "School class with id " + id + " inexistant");
        }
        return schoolClass;
    }

    public SchoolClass getSchoolClassByClassName(String className) {
        if (CheckField.isEmptyField(className)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT sc FROM school_class sc WHERE sc.className = :className ", SchoolClass.class)
                .setParameter("className", className)
                .getSingleResult();
        } catch (Exception e) {
            Log.error("Error when getting school level by class name", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting school level by class name");
        }
    }

    public ClassLevel getClassLevelById(Long id) {
        if (id == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        ClassLevel cl = entityManager.find(ClassLevel.class, id);
        if (cl == null) {
            Log.error("Class level with id " + id + " does not exist");
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Class level with id " + id + " inexistant");
        }
        return cl;
    }

    public ClassLevel getClassLevelByLevelName(String levelName) {
        if (CheckField.isEmptyField(levelName)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT cl FROM class_level cl WHERE cl.levelName = :levelName", ClassLevel.class)
                .setParameter("levelName", levelName)
                .getSingleResult();
        } catch (Exception e) {
            // Log.error("Error when getting class level by level", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting class level by level");
        }
    }

    public List<SchoolClass> getAllSchoolClasses() {
        try {
            return entityManager
                .createQuery("SELECT sc FROM school_class sc", SchoolClass.class)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all school classes", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all school classes");
        }
    }

    public List<ClassLevel> getAllClassLevels() {
        try {
            return entityManager
                .createQuery("SELECT cl FROM class_level cl", ClassLevel.class)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all class levels", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all class levels");
        }
    }

    /*** Permet d'obtenir les classes en fonction du niveau (CM2, CM1...) */
    public List<SchoolClass> getSchoolClassesByLevelName(String levelName) {
        if (CheckField.isEmptyField(levelName)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT cl.schoolClasses FROM class_level cl WHERE cl.levelName = :levelName ", SchoolClass.class)
                .setParameter("levelName", levelName)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all school classes by level", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all school classes by level");
        }
    }

    /*** Créer un niveau de classe */
    @Transactional
    public ClassLevel createClassLevel(String levelName) {
        if (CheckField.isEmptyField(levelName)) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        }
        try {
            ClassLevel classLevel = new ClassLevel();
            classLevel.setLevelName(levelName);
            entityManager.persist(classLevel);
            return classLevel;
        } catch (Exception e) {
            Log.error("Error when creating level", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when creating level");
        }
    }


    /*** Créer OU met à jour (selon si le paramètre idClass est à null) une classe, 
     * avec des nouveaux enfants et/ou des enfants existants 
     */
    @Transactional
    public SchoolClass createOrUpdateSchoolClass(Long idClass, SchoolClassRequest schoolClassRequest) {
        if (schoolClassRequest == null || CheckField.isEmptyField(schoolClassRequest.getClassLevelName())
            || CheckField.isEmptyField(schoolClassRequest.getSchoolClassName())) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid body");
        }
        try {
            SchoolClass schoolClass = idClass == null ? new SchoolClass() : getSchoolClassById(idClass);
            schoolClass.setClassName(schoolClassRequest.getSchoolClassName());
            ClassLevel classLevel;
            try {
                classLevel = getClassLevelByLevelName(schoolClassRequest.getClassLevelName());
                classLevel.getSchoolClasses().add(schoolClass);
            } catch (Exception e) {
                classLevel = createClassLevel(schoolClassRequest.getClassLevelName());
                Set<SchoolClass> schoolClassSet = new HashSet<>();
                schoolClassSet.add(schoolClass);
                classLevel.setSchoolClasses(schoolClassSet);
            }
            schoolClass.setClassLevel(classLevel);

            // Liste des enfants de la classe
            Set<Child> listStudents = new HashSet<>();
            if (schoolClassRequest.getListNewStudents() != null) { // Les nouveaux à créer
                for (ChildRequest childRequest: schoolClassRequest.getListNewStudents()) {
                    try {
                        Child child = childService.addChild(childRequest);
                        child.setSchoolClass(schoolClass);
                        listStudents.add(child);
                    } catch (Exception e) {}
                }
            }
            if (schoolClassRequest.getListExistantStudents() != null) { // Les nouveaux à créer
                for (Long idChild: schoolClassRequest.getListExistantStudents()) {
                    try {
                        Child child = childService.getChildById(idChild);
                        if (child.getSchoolClass() != null && child.getSchoolClass().getStudents() != null) {
                            child.getSchoolClass().getStudents().remove(child);
                        }
                        child.setSchoolClass(schoolClass);
                        listStudents.add(child);
                    } catch (Exception e) {}
                }
            }
            schoolClass.setStudents(listStudents);

            if (schoolClassRequest.getIdTeacher() != null) {
                UserEdulink teacher = userService.getUserById(schoolClassRequest.getIdTeacher());
                if (List.of(teacher.getRoles()).contains(UserRole.ENSEIGNANT)) {
                    schoolClass.setTeacher(teacher);
                } else {
                    throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Cannot assign this user as teacher");
                }
            }

            if (idClass == null) entityManager.persist(schoolClass);
            else entityManager.merge(schoolClass);
            
            return schoolClass;
        } catch (Exception e) {
            String w = idClass == null ? "creating" : "updating";
            Log.error("Error when " + w +" class", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when " + w +" class", e);
        }
    }

    /*** Modifier le nom d'un niveau de classe */
    @Transactional
    public ClassLevel updateClassLevel(Long id, String levelName) {
        try {
            ClassLevel cl = getClassLevelById(id);
            cl.setLevelName(levelName);
            entityManager.merge(cl);
            return cl;
        } catch (Exception e) {
            Log.error("Error when updating level name");
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when updating level name", e);
        }
    }

    /***************************************************************
     **************************************************************
     ***************************************************************/

    /*** Supprimer une classe par son nom */
    @Transactional
    public SchoolClass removeSchoolClassByClassName(String className) {
        if (CheckField.isEmptyField(className))
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            SchoolClass sc = getSchoolClassByClassName(className);
            entityManager.remove(sc);
            return sc;
        } catch (Exception e) {
            Log.error("Error when removing school class", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing school class", e);
        }
    }

    /*** Supprimer un niveau de classe par son nom */
    @Transactional
    public ClassLevel removeClassLevelByLevelName(String levelName) {
        if (CheckField.isEmptyField(levelName))
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            ClassLevel cl = getClassLevelByLevelName(levelName);
            entityManager.remove(cl);
            return cl;
        } catch (Exception e) {
            Log.error("Error when removing class level", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing class level", e);
        }
    }

    /*** Supprimer une classe par son id */
    @Transactional
    public SchoolClass removeSchoolClassById(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            SchoolClass sc = getSchoolClassById(id);
            entityManager.remove(sc);
            return sc;
        } catch (Exception e) {
            Log.error("Error when removing school class", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing school class", e);
        }
    }

    /*** Supprimer un niveau de classe par son id */
    @Transactional
    public ClassLevel removeClassLevelById(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            ClassLevel cl = getClassLevelById(id);
            entityManager.remove(cl);
            return cl;
        } catch (Exception e) {
            Log.error("Error when removing class level", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing class level", e);
        }
    }

    /***
     * Permet d'obtenir toutes les classes selon leurs ids
     */
    public List<SchoolClass> getSchoolClassesByIds(List<Long> ids) {
        try {
            return entityManager
                .createQuery("SELECT sc FROM school_class sc WHERE sc.id in :ids", SchoolClass.class)
                .setParameter("ids", ids)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting School classes by id", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting School classes by id");
        }
    }


    public List<ChildSchoolClassResponse> getSchoolClassesByChildrenIds(List<Long> childrenIds) {
        if (childrenIds == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            List<Child> listChilds = entityManager
                .createQuery("SELECT c FROM child c "+
                    "WHERE c.id IN :childrenIds", Child.class)
                .setParameter("childrenIds", childrenIds)
                .getResultList();
            List<ChildSchoolClassResponse> listResponse = new ArrayList<>();
            for (Child child : listChilds) {
                listResponse.add(new ChildSchoolClassResponse(child.getId(), child.getSchoolClass()));
            }
            return listResponse;
        } catch (Exception e) {
            Log.error("Error when getting school classes by children ids", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting school classes by children ids");
        }
    }
}
