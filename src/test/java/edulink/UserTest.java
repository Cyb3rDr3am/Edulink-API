package edulink;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.request.LoginRequest;
import edulink.model.request.UserRequest;
import edulink.model.request.UserRoleRequest;
import edulink.model.response.AuthenticateResponse;
import edulink.model.response.LoginCredentialsResponse;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Arrays;


@QuarkusTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserTest {

    private static final String USERNAME = "ethan";
    private static final String PASSWORD = "hunt";
    private static String token;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    @BeforeEach
    void authenticate() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(USERNAME);
        loginRequest.setPassword(PASSWORD);
        token =
            given()
                .contentType("application/json")
                .body(loginRequest)
                .when().post("/api/connection/authenticate")
                .then()
                    .statusCode(200)
                    .extract().as(AuthenticateResponse.class).getToken();
        assertNotNull(token);
    }
    @BeforeAll
    void setUp() throws SQLException, IOException {
        objectMapper.registerModule(new JavaTimeModule());
    }
    @AfterAll
    void cleanUp() throws SQLException, IOException {
        //sharedVarTest.destroyDataScript();
    }

    @Test
    void testGetUsers() throws IOException {
        String listUsersStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .when().get("/api/users")
                .then()
                    .statusCode(200)
                    .extract().asString();
        List<UserEdulink> listUsers = transformJsonIntoListUsers(listUsersStr);
        assertEquals(6, listUsers.size());

        Long id = listUsers.get(0).getId();
        String userTestStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .when().get("/api/users/" + id)
                .then()
                    .statusCode(200)
                    .extract().asString();
        UserEdulink userTest = transformJsonIntoUser(userTestStr);
        assertEquals(listUsers.get(0).getUsername(), userTest.getUsername());
        assertEquals(id, userTest.getId());
    }

    @Test
    void testSearchUsers() throws IOException {
        String listUsersStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .param("search", " eTHan ")
                .when().get("/api/users/search")
                .then()
                    .statusCode(200)
                    .extract().asString();
        List<UserEdulink> listUsers = transformJsonIntoListUsers(listUsersStr);
        assertEquals(1, listUsers.size());
        listUsersStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .param("search", " M ")
                .when().get("/api/users/search")
                .then()
                    .statusCode(200)
                    .extract().asString();
        listUsers = transformJsonIntoListUsers(listUsersStr);
        assertEquals(2, listUsers.size());
    }

    @Test
    void testAddUpdateDeleteUser() throws IOException {
        // Add
        UserRequest userRequest = new UserRequest();
        userRequest.setFirstName("Vito");
        userRequest.setLastName("Corleone");
        userRequest.setUsername("vito.corleone");
        // userRequest.setPassword("vito.corleone");
        userRequest.setMail("vito.corleone@gmail.com");
        userRequest.setPhoneNumber("1234567890");
        userRequest.setRoles(new UserRole[]{UserRole.PARENT});
        String newCredentialsStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .contentType("application/json")
                .body(userRequest)
                .when().post("/api/users")
                .then()
                    .statusCode(200)
                    .extract().asString();
        LoginCredentialsResponse newCredentials = transformJsonIntoLoginCredentials(newCredentialsStr);
        assertNotNull(newCredentials.getId());
        assertEquals(userRequest.getUsername(), newCredentials.getUsername());

        // Update infos
        userRequest.setAddress("Little Italy");
        userRequest.setCity("New York");
        userRequest.setPostcode(10001);
        String newUserStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .contentType("application/json")
                .body(userRequest)
                .when().put("/api/users/update-infos/" + newCredentials.getId())
                .then()
                    .statusCode(200)
                    .extract().asString();
        UserEdulink newUser = transformJsonIntoUser(newUserStr);
        assertEquals(userRequest.toStringWithoutPassword(), newUser.toStringWithoutId());

        // Add roles
        UserRoleRequest userRoleRequest = new UserRoleRequest();
        userRoleRequest.setRoles(new UserRole[]{UserRole.ORGANISATEUR});
        newUserStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .contentType("application/json")
                .body(userRoleRequest)
                .when().put("/api/users/add-roles/" + newUser.getId())
                .then()
                    .statusCode(200)
                    .extract().asString();
        newUser = transformJsonIntoUser(newUserStr);
        assertTrue(compareUserRolesArrays(
            new UserRole[]{UserRole.PARENT, UserRole.ORGANISATEUR}, 
            newUser.getRoles())
        );
        
        // Remove roles
        newUserStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .contentType("application/json")
                .body(userRoleRequest)
                .when().put("/api/users/remove-roles/" + newUser.getId())
                .then()
                    .statusCode(200)
                    .extract().asString();
        newUser = transformJsonIntoUser(newUserStr);
        assertTrue(compareUserRolesArrays(
            new UserRole[]{UserRole.PARENT}, 
            newUser.getRoles())
        );

        // Set roles
        newUserStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .contentType("application/json")
                .body(userRoleRequest)
                .when().put("/api/users/set-roles/" + newUser.getId())
                .then()
                    .statusCode(200)
                    .extract().asString();
        newUser = transformJsonIntoUser(newUserStr);
        assertTrue(compareUserRolesArrays(
            new UserRole[]{UserRole.ORGANISATEUR}, 
            newUser.getRoles())
        );

        // Reset roles
        newUserStr = 
            given()
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .when().delete("/api/users/reset-roles/" + newUser.getId())
                .then()
                    .statusCode(200)
                    .extract().asString();
        newUser = transformJsonIntoUser(newUserStr);
        assertTrue(compareUserRolesArrays(
            new UserRole[]{}, 
            newUser.getRoles())
        );

        // Delete
        given()
            .header("Authorization", "Bearer " + token)
            .accept(ContentType.JSON)
            .body(userRequest)
            .when().delete("/api/users/" + newUser.getId())
            .then()
                .statusCode(200);

        // Get but inexistant
        given()
            .header("Authorization", "Bearer " + token)
            .accept(ContentType.JSON)
            .when().get("/api/users/" + newUser.getId())
            .then()
                .statusCode(500);
    }

    private static List<UserEdulink> transformJsonIntoListUsers(String json) throws IOException {
        try {
            return objectMapper.readValue(json, new TypeReference<List<UserEdulink>>(){});
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException(e);
        }
    }
    private static UserEdulink transformJsonIntoUser(String json) throws IOException {
        try {
            return objectMapper.readValue(json, new TypeReference<UserEdulink>(){});
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException(e);
        }
    }

    private LoginCredentialsResponse transformJsonIntoLoginCredentials(String json) throws IOException {
        try {
            return objectMapper.readValue(json, new TypeReference<LoginCredentialsResponse>(){});
        } catch (IOException e) {
            e.printStackTrace();
            throw new IOException(e);
        }
    }

    private boolean compareUserRolesArrays(UserRole[] excpected, UserRole[] actual) {
        List<UserRole> expectedRoles = Arrays.asList(excpected);
        List<UserRole> actualRoles = Arrays.asList(actual);
        return expectedRoles.equals(actualRoles);
    }
}
