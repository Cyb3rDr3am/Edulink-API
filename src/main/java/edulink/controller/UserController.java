package edulink.controller;

import java.util.List;

import io.quarkus.security.identity.SecurityIdentity;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.user.UserEdulink;
import edulink.model.request.UserRequest;
import edulink.model.request.UserRoleRequest;
import edulink.model.response.LoginCredentialsResponse;
import edulink.service.implementation.UserService;
import edulink.service.implementation.ConnectionService;
import io.quarkus.logging.Log;
import io.quarkus.security.Authenticated;
import io.vertx.ext.web.handler.HttpException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/users")
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs et des rôles")
@Authenticated
public class UserController {
    @Inject
    private UserService userService;
    @Inject
    private ConnectionService connectionService;
    @Inject
    private SecurityIdentity identity;

    @GET
    @RolesAllowed({"${roles.admin}", "${roles.president}", "${roles.organisateur}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir la liste des utilisateurs")
    @APIResponse(responseCode = "200", description = "Utilisateurs récupérés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllUsers() {
        return Response.ok(userService.getAllUsers()).build();
    }

    @GET
    @Path("/me")
    @Operation(summary = "Permet d'obtenir l'utilisateur qui a fait la requête")
    @APIResponse(responseCode = "200", description = "Utilisateur récupéré", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getCurrentUser() {
        String username = identity.getPrincipal().getName();
        return Response.ok(userService.getUserByUsername(username)).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir un utilisateur en fonction de son id")
    @APIResponse(responseCode = "200", description = "Utilisateur récupéré", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUserById(@PathParam("id") Long id, @Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        connectionService.checkIdSameAsTokenId(id, token);
        return Response.ok(userService.getUserById(id)).build();
    }
    @GET
    @Path("/by-username/{username}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir un utilisateur en fonction de son username")
    @APIResponse(responseCode = "200", description = "Utilisateur récupéré", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUserByUsername(@PathParam("username") String username, @Context HttpHeaders headers) {
        return Response.ok(userService.getUserByUsername(username)).build();
    }

    @GET
    @Path("/search")
    @RolesAllowed({"${roles.admin}", "${roles.president}", "${roles.organisateur}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir une liste d'utilisateurs selon la recherche du prenom-nom")
    @APIResponse(responseCode = "200", description = "Utilisateurs récupérés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUsersBySearch(@QueryParam("search") String search) {
        return Response.ok(userService.getUserBySearchingName(search)).build();
    }

    @POST
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Créer un utilisateur")
    @APIResponse(responseCode = "200", description = "Utilisateur créé", content = @Content(schema = @Schema(implementation = LoginCredentialsResponse.class)))
    @APIResponse(responseCode = "400", description = "Body invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response addUser(UserRequest userRequest) {
        return Response.ok(userService.addUser(userRequest)).build();
    }

    @PUT
    @Path("/update-infos/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Mettre à jour les informations d'un utilisateur (sauf les rôles)")
    @APIResponse(responseCode = "200", description = "Utilisateur modifié", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response updateUser(@PathParam("id") Long id, UserRequest userRequest, @Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        connectionService.checkIdSameAsTokenId(id, token);
        return Response.ok(userService.updateUser(id, userRequest)).build();
    }

    @PUT
    @Path("/add-roles/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Ajouter des rôles à un utilisateur")
    @APIResponse(responseCode = "200", description = "Rôles ajoutés à l'utilisateur", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response addUserRoles(@PathParam("id") Long id, UserRoleRequest userRoleRequest) {
        return Response.ok(userService.addUserRoles(id, userRoleRequest)).build();
    }

    @PUT
    @Path("/set-roles/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Set les rôles à un utilisateur")
    @APIResponse(responseCode = "200", description = "Rôles set à l'utilisateur", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response setUserRoles(@PathParam("id") Long id, UserRoleRequest userRoleRequest) {
        return Response.ok(userService.setUserRoles(id, userRoleRequest)).build();
    }

    @DELETE
    @Path("/reset-roles/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Reset tous les rôles d'un utilisateur (les supprime)")
    @APIResponse(responseCode = "200", description = "Rôles reset", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response resetUserRoles(@PathParam("id") Long id) {
        return Response.ok(userService.resetUserRoles(id)).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Supprimer un utilisateur")
    @APIResponse(responseCode = "200", description = "Utilisateur supprimé", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeUser(@PathParam("id") Long id) {
        return Response.ok(userService.removeUser(id)).build();
    }

    @PUT
    @Path("/remove-roles/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Supprimer des rôles d'un utilisateur")
    @APIResponse(responseCode = "200", description = "Utilisateur supprimé", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Body ou paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeUserRoles(@PathParam("id") Long id, UserRoleRequest userRoleRequest) {
        return Response.ok(userService.removeUserRoles(id, userRoleRequest)).build();
    }

    @GET
    @Path("/teachers")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"${roles.admin}", "${roles.president}", "${roles.organisateur}"})
    @Operation(summary = "Permet d'obtenir la liste des enseignants")
    @APIResponse(responseCode = "200", description = "Enseignants récupérés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getTeachers() {
        return Response.ok(userService.getTeachers()).build();
    }

    @GET
    @Path("/users-by-school-classes")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"${roles.admin}", "${roles.president}", "${roles.organisateur}"})
    @Operation(summary = "Permet d'obtenir la liste des users en fonction du/des id(s) du/des classes en paramètre")
    @APIResponse(responseCode = "200", description = "Users récupérés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUsersBySchoolClasses(@QueryParam("id_class") List<Long> ids) {
        return Response.ok(userService.getUsersBySchoolClasses(ids)).build();
    }
}
