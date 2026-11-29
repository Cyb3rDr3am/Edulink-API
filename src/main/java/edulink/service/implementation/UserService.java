package edulink.service.implementation;

import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.request.UserRequest;
import edulink.model.request.UserRoleRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.utility.CheckField;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;


@Singleton
public class UserService {
    
    @Inject
    private EntityManager entityManager;

    /*** Renvoie le user sous format objet d'origine UserEdulink sans password */
    public UserEdulink getUserById(Long id) {
        if (id == null) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        UserEdulink user = entityManager.find(UserEdulink.class, id);
        if (user == null) {
            Log.error("User with id " + id + " does not exist");
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "User with id " + id + " inexistant");
        }
        return user;
    }

    public List<UserEdulink> getAllUsers() {
        try {
            return entityManager
                .createQuery("SELECT u FROM user_edulink u", UserEdulink.class)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all users", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all users");
        }
    }

    /*** Retourne la liste des users dont la concaténation du prenom et nom font parti de la recherche */
    public List<UserEdulink> getUserBySearchingName(String search) {
        if (CheckField.isEmptyField(search)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            return entityManager
                    .createQuery("SELECT u FROM user_edulink u WHERE CONCAT(LOWER(u.firstName), ' ', LOWER(u.lastName)) "+
                        "LIKE :search", UserEdulink.class)
                    .setParameter("search", "%" + search.trim().toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all users", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all users");
        }
    }

    public UserEdulink getUserByMail(String mail) {
        if (CheckField.isEmptyField(mail)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            UserEdulink user = entityManager
                .createQuery("SELECT u FROM user_edulink u WHERE u.mail=:mail", UserEdulink.class)
                .setParameter("mail", mail.trim().toLowerCase())
                .getSingleResult();
            if (user == null) {
                Log.error("User with mail " + mail + " inexistant");
                throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "User with mail " + mail + " inexistant");
            }
            return user;
        } catch (Exception e) {
            Log.error("Error when getting all users", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all users");
        }
    }
    public UserEdulink getUserByUsername(String username) {
        if (CheckField.isEmptyField(username)) throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            UserEdulink user = entityManager
                .createQuery("SELECT u FROM user_edulink u WHERE u.username = :username", UserEdulink.class)
                .setParameter("username", username.trim().toLowerCase())
                .getSingleResult();
            if (user == null) {
                Log.error("User with username " + username + " inexistant");
                throw new HttpException(HttpURLConnection.HTTP_NOT_FOUND, "User with username " + username + " inexistant");
            }
            return user;
        } catch (Exception e) {
            Log.error("Error when getting user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting user");
        }
    }

    @Transactional
    public LoginCredentialsResponse addUser(UserRequest userRequest) {
        if (CheckField.isEmptyField(userRequest.getUsername()) || CheckField.isEmptyField(userRequest.getMail()))
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid body");
        try {
            UserEdulink user = new UserEdulink();
            user.setUsername(userRequest.getUsername());
            String password = CheckField.generatePassword();
            user.setPassword(password);

            user.setFirstName(userRequest.getFirstName());
            user.setLastName(userRequest.getLastName());
            user.setRoles(userRequest.getRoles());
            user.setPhoneNumber(userRequest.getPhoneNumber());
            user.setMail(userRequest.getMail());
            user.setAddress(userRequest.getAddress());
            user.setCity(userRequest.getCity());
            user.setPostcode(userRequest.getPostcode());
            user.setSex(userRequest.getSex());

            user.setChildren(new HashSet<>());

            entityManager.persist(user);
            LoginCredentialsResponse response = new LoginCredentialsResponse();
            response.setId(user.getId());
            response.setUsername(userRequest.getUsername());
            response.setPassword(password);
            return response;
        } catch (Exception e) {
            Log.error("Error when adding user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when adding user");
        }
    }

    @Transactional
    public UserEdulink updateUser(Long id, UserRequest userRequest) {
        if (id == null || CheckField.isEmptyField(userRequest.getUsername()))
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        try {
            UserEdulink user = getUserById(id);
            user.setUsername(userRequest.getUsername());

            user.setFirstName(userRequest.getFirstName());
            user.setLastName(userRequest.getLastName());
            user.setPhoneNumber(userRequest.getPhoneNumber());
            user.setMail(userRequest.getMail());
            user.setAddress(userRequest.getAddress());
            user.setCity(userRequest.getCity());
            user.setPostcode(userRequest.getPostcode());
            user.setSex(userRequest.getSex());

            entityManager.merge(user);
            return user;
        } catch (Exception e) {
            Log.error("Error when updating user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when updating user");
        }
    }

    @Transactional
    public LoginCredentialsResponse changePassword(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        try {
            UserEdulink user = getUserById(id);
            String password = CheckField.generatePassword();
            user.setPassword(password);
            entityManager.merge(user);
            LoginCredentialsResponse response = new LoginCredentialsResponse();
            response.setId(id);
            response.setUsername(user.getUsername());
            response.setPassword(password);
            return response;
        } catch (Exception e) {
            Log.error("Error when updating user password", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when updating user password");
        }
    }

    /*** Ajoute les rôles d'un user à ceux déjà existants */
    @Transactional
    public UserEdulink addUserRoles(Long id, UserRoleRequest userRoleRequest) {
        if (id == null || userRoleRequest.getRoles() == null) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        }
        try {
            UserEdulink user = getUserById(id);
            List<UserRole> listCurrentRoles = new ArrayList<>(Arrays.asList(user.getRoles()));
            for (UserRole role : userRoleRequest.getRoles()) {
                if (!listCurrentRoles.contains(role)) {
                    listCurrentRoles.add(role);
                }
            }
            UserRole[] rolesArray = new UserRole[listCurrentRoles.size()];
            user.setRoles(listCurrentRoles.toArray(rolesArray));
            entityManager.merge(user);
            return  user;
        } catch (Exception e) {
            Log.error("Error when adding user roles", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when adding user roles");
        }
    }

    /*** Set et remplace les rôles d'un user */
    @Transactional
    public UserEdulink setUserRoles(Long id, UserRoleRequest userRoleRequest) {
        if (id == null || userRoleRequest.getRoles() == null) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        }
        try {
            UserEdulink user = getUserById(id);
            user.setRoles(userRoleRequest.getRoles());
            entityManager.merge(user);
            return user;
        } catch (Exception e) {
            Log.error("Error when setting user roles", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when setting user roles");
        }
    }


    /*** Reset tous les rôles d'un user */
    @Transactional
    public UserEdulink resetUserRoles(Long id) {
        if (id == null) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        }
        try {
            UserEdulink user = getUserById(id);
            user.setRoles(new UserRole[0]);
            entityManager.merge(user);
            return user;
        } catch (Exception e) {
            Log.error("Error when resetting user roles", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when resetting user roles");
        }
    }

    /*** Supprime des rôles d'un user */
    @Transactional
    public UserEdulink removeUserRoles(Long id, UserRoleRequest userRoleRequest) {
        if (id == null) {
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter or body");
        }
        try {
            UserEdulink user = getUserById(id);
            List<UserRole> nextRoles = new ArrayList<>();
            List<UserRole> rolesToDelete = Arrays.asList(userRoleRequest.getRoles());
            for (UserRole role : user.getRoles()){
                if (!rolesToDelete.contains(role)) {
                    nextRoles.add(role);
                }
            }
            UserRole[] rolesArray = new UserRole[nextRoles.size()];
            user.setRoles(nextRoles.toArray(rolesArray));
            entityManager.merge(user);
            return user;
        } catch (Exception e) {
            Log.error("Error when removing user roles", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when removing user roles");
        }
    }

    @Transactional
    public UserEdulink removeUser(Long id) {
        if (id == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try {
            UserEdulink user = getUserById(id);
            entityManager.remove(user);
            return user;
        } catch (Exception e) {
            Log.error("Error when deleting user", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when deleting user");
        }
    }

    /*** Permet d'obtenir la liste des enseignants
     * Impossible de le faire sous forme query request
     */
    public List<UserEdulink> getTeachers() {
        try {
            return getAllUsers().stream()
                .filter((UserEdulink user) -> Arrays.asList(user.getRoles()).contains(UserRole.ENSEIGNANT))
                .toList();
        } catch (Exception e) {
            Log.error("Error when getting all teachers", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all teachers");
        }
    }

    /***
     * Permet d'obtenir la liste des utilisateurs concernés (aka qui ont au moins un enfant dans l'une des classes en param)
     * @param ids : liste des ids des classes
     * @return List<UserEdulink>
     */
    public List<UserEdulink> getUsersBySchoolClasses(List<Long> ids) {
        if (ids == null)
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Invalid parameter");
        try { 
            return entityManager.createQuery(
                "SELECT u FROM user_edulink u JOIN u.children c JOIN c.schoolClass sc WHERE sc.id IN :schoolClassId", UserEdulink.class)
                .setParameter("schoolClassId", ids)
                .getResultList();
        } catch (Exception e) {
            Log.error("Error when getting all users by schoolclass", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when getting all users by schoolclass");
        }
    }
}
