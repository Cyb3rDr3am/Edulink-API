package edulink.controller;

import jakarta.ws.rs.*;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.child.Child;
import edulink.model.entity.user.UserEdulink;
import edulink.model.request.ChildRequest;
import edulink.model.request.ExistantChildRequest;
import edulink.service.implementation.ChildService;
import io.quarkus.security.Authenticated;
import io.vertx.ext.web.handler.HttpException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/children")
@Tag(name = "Enfants", description = "Gestion des enfants / écoliers")
@Authenticated
public class ChildController {
    @Inject
    private ChildService childService;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir l'enfant par id")
    @APIResponse(responseCode = "200", description = "Enfant récupéré", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getChildById(@PathParam("id") Long id) {
        return Response.ok(childService.getChildById(id)).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir tous les enfants")
    @APIResponse(responseCode = "200", description = "Enfant récupéré", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllChildren() {
        return Response.ok(childService.getAllChildren()).build();
    }

    @GET
    @Path("/search")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir une liste d'enfants selon la recherche du prenom-nom")
    @APIResponse(responseCode = "200", description = "Enfants récupérés", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUsersBySearch(@QueryParam("search") String search) {
        return Response.ok(childService.getChildrenBySearchingName(search)).build();
    }

    @GET
    @Path("/under-responsability-of/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir tous les enfants qui sont sous la responsabilité du user en fonction de son id")
    @APIResponse(responseCode = "200", description = "List des enfants récupérés", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getChildrenByResponsibleId(@PathParam("id") Long id) {
        return Response.ok(childService.getChildrenByResponsibleId(id)).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Operation(summary = "Crée un enfant, et ajoute l'objet aux responsables associés (si indiqué dans le body)")
    @APIResponse(responseCode = "200", description = "Enfant créé", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "400", description = "Body invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response addChild(ChildRequest child) {
        return Response.ok(childService.addChild(child)).build();
    }

    @PUT
    @Path("/update-infos/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Operation(summary = "Modifie un enfant")
    @APIResponse(responseCode = "200", description = "Enfant mis à jour", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "400", description = "Paramètre ou body invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response updateChild(@PathParam("id") Long id, ChildRequest child) {
        return Response.ok(childService.updateChild(id, child)).build();
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Operation(summary = "Supprime un enfant")
    @APIResponse(responseCode = "200", description = "Enfant supprimé", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeChild(@PathParam("id") Long id) {
        return Response.ok(childService.removeChild(id)).build();
    }
    /***************************************************************
     **************************************************************
     ***************************************************************/
    @GET
    @Path("/responsibles/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir une liste d'utilisateurs en fonction de s'ils sont responsables de l'enfant en path")
    @APIResponse(responseCode = "200", description = "Utilisateurs récupérés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getUsersByChildId(@PathParam("id") Long childId) {
        return Response.ok(childService.getUsersByChildId(childId)).build();
    }

    @PUT
    @Path("/add-existant-to-responsible")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'ajouter des enfants (déjà en base) à un user")
    @APIResponse(responseCode = "200", description = "Enfants affectés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response addExistantChildrenToUser(ExistantChildRequest existantChildRequest) {
        return Response.ok(childService.addExistantChildrenToUser(existantChildRequest)).build();
    }

    @PUT
    @Path("/remove-existant-from-responsible")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet de retirer des enfants (déjà en base) à un user")
    @APIResponse(responseCode = "200", description = "Enfants désaffectés", content = @Content(schema = @Schema(implementation = UserEdulink.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeExistantChildrenToUser(ExistantChildRequest existantChildRequest) {
        return Response.ok(childService.removeExistantChildrenToUser(existantChildRequest)).build();
    }

    /***************************************************************
     **************************************************************
     ***************************************************************/


    @GET
    @Path("/class")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet la liste des enfants selon le nom d'une classe")
    @APIResponse(responseCode = "200", description = "Enfants récupérés", content = @Content(schema = @Schema(implementation = Child.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getChildrenByClassName(@QueryParam("name") String name) {
        return Response.ok(childService.getAllStudentsByClassName(name)).build();
    }
}
