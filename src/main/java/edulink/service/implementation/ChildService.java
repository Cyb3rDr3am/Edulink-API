package edulink.service.implementation;

import edulink.model.entity.child.Child;
import edulink.model.entity.user.UserEdulink;
import edulink.model.request.ChildRequest;
import edulink.model.request.ExistantChildRequest;
import edulink.utility.CheckField;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.HttpURLConnection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Singleton
public class ChildService {
    @Inject
    private EntityManager entityManager;
    @Inject
    private UserService userService;

    /*** Renvoie l'enfant sous format objet d'origine Child en fonction de son id */
    public Child getChildById(Long id) {
        if (id == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        Child child = entityManager.find(Child.class, id);
        if (child == null) {
            Log.error("Child with id " + id + " does not exist");
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Child with id " + id + " inexistant");
        }
        return child;
    }

    public List<Child> getAllChildren() {
        try {
            return entityManager
                .createQuery("SELECT c FROM child c", Child.class)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all children", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all children");
        }
    }

    public List<Child> getChildrenBySearchingName(String search) {
        if (CheckField.isEmptyField(search)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                    .createQuery("SELECT c FROM child c WHERE CONCAT(LOWER(c.firstName), ' ', LOWER(c.lastName)) "+
                        "LIKE :search", Child.class)
                    .setParameter("search", "%" + search.trim().toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all children by search", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all children by search");
        }
    }

    public List<Child> getChildrenByResponsibleId(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT u.children FROM user_edulink u WHERE u.id=:id", Child.class)
                .setParameter("id", id)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting children by responsible id", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting children by responsible id", e);
        }
    }

    /*** Permet d'ajouter un enfant */
    @Transactional
    public Child addChild(ChildRequest childRequest) {
        Child child = new Child();
        child.setFirstName(childRequest.getFirstName());
        child.setLastName(childRequest.getLastName());
        child.setAge(childRequest.getAge());
        child.setSex(childRequest.getSex());
        
        Set<UserEdulink> listResponsibles = new HashSet<>();
        if (childRequest.getIdsResponsibles() != null) {
            for (Long id : childRequest.getIdsResponsibles()) {
                try {
                    UserEdulink user = userService.getUserById(id);
                    listResponsibles.add(user);
                    user.getChildren().add(child);
                } catch (Exception e) {}
            }
        }
        child.setResponsibles(listResponsibles);
        entityManager.persist(child);
        return child;
    }

    @Transactional
    public Child updateChild(Long id, ChildRequest childRequest) {
        if (id == null || childRequest == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        try {
            Child child = getChildById(id);
            child.setFirstName(childRequest.getFirstName());
            child.setLastName(childRequest.getLastName());
            child.setAge(childRequest.getAge());
            child.setSex(childRequest.getSex());
            Set<UserEdulink> listResponsibles = new HashSet<>();
            if (childRequest.getIdsResponsibles() != null) {
                for (Long idResponsible : childRequest.getIdsResponsibles()) {
                    UserEdulink user = userService.getUserById(idResponsible);
                    listResponsibles.add(user);
                    user.getChildren().add(child);
                }
            }
            child.setResponsibles(listResponsibles);
            entityManager.merge(child);
            return child;
        } catch (Exception e) {
            Log.error("Error when updating child", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when updating child", e);
        }
    }

    @Transactional
    public Child removeChild(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            Child child = getChildById(id);
            entityManager.remove(child);
            return child;
        } catch (Exception e) {
            Log.error("Error when removing child", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing child", e);
        }
    }

    public List<UserEdulink> getUsersByChildId(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT c.responsibles FROM child c WHERE c.id=:id", UserEdulink.class)
                .setParameter("id", id)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting users by child id", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting users by child id");
        }
    }
    
    @Transactional
    public UserEdulink addExistantChildrenToUser(ExistantChildRequest existantChildRequest) {
        Long userId = existantChildRequest.getUserId(); 
        List<Long> childrenIds = existantChildRequest.getChildrenIds();
        if (userId == null || childrenIds == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        try {
            UserEdulink user = userService.getUserById(userId);
            for (Long cid : childrenIds) {
                try {
                    Child child = getChildById(cid);
                    child.getResponsibles().add(user);
                    user.getChildren().add(child);
                } catch (Exception e) {}
            }
            return entityManager.merge(user);
        } catch (Exception e) {
            Log.error("Error when adding existant children to user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when adding existant children to user");
        }
    }

    @Transactional
    public UserEdulink removeExistantChildrenToUser(ExistantChildRequest existantChildRequest) {
        Long userId = existantChildRequest.getUserId(); 
        List<Long> childrenIds = existantChildRequest.getChildrenIds();
        if (userId == null || childrenIds == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        try {
            UserEdulink user = userService.getUserById(userId);
            for (Long cid : childrenIds) {
                try {
                    Child child = getChildById(cid);
                    child.getResponsibles().remove(user);
                    user.getChildren().remove(child);
                } catch (Exception e) {}
            }
            return entityManager.merge(user);
        } catch (Exception e) {
            Log.error("Error when adding existant children to user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when adding existant children to user");
        }
    }

    /**********************************************************
     **********************************************************
     **********************************************************/

    /*** Permet d'obtenir les enfants d'une classe */
    public List<Child> getAllStudentsByClassName(String className) {
        if (CheckField.isEmptyField(className)) 
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                .createQuery("SELECT sc.students FROM school_class sc WHERE sc.className = :className ", Child.class)
                .setParameter("className", className)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all students by class name", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all students by class name");
        }
    }
}
