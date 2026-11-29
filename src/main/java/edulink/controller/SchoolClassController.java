package edulink.controller;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.school.ClassLevel;
import edulink.model.entity.school.SchoolClass;
import edulink.model.request.SchoolClassRequest;
import edulink.model.response.ChildSchoolClassResponse;
import edulink.service.SchoolClassService;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/school")
@Tag(name = "Classe / Niveau")
@Authenticated
public class SchoolClassController {
    @Inject
    private SchoolClassService schoolClassService;

    @GET
    @Path("/classes/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir la classe par id")
    @APIResponse(responseCode = "200", description = "Classe récupérée", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getSchoolClassById(@PathParam("id") Long id) {
        return Response.ok(schoolClassService.getSchoolClassById(id)).build();
    }

    @GET
    @Path("/levels/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir le niveau de classe par id")
    @APIResponse(responseCode = "200", description = "Niveau récupéré", content = @Content(schema = @Schema(implementation = ClassLevel.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getClassLevelById(@PathParam("id") Long id) {
        return Response.ok(schoolClassService.getClassLevelById(id)).build();
    }

    @GET
    @Path("/classes")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir toutes les classes")
    @APIResponse(responseCode = "200", description = "Classes récupérées", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllSchoolClasses() {
        return Response.ok(schoolClassService.getAllSchoolClasses()).build();
    }

    @GET
    @Path("/levels")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir tous les niveaux")
    @APIResponse(responseCode = "200", description = "Niveaux récupérés", content = @Content(schema = @Schema(implementation = ClassLevel.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllClassLevels() {
        return Response.ok(schoolClassService.getAllClassLevels()).build();
    }

    @GET
    @Path("/classes/level-name")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Permet d'obtenir toutes les classes par niveau")
    @APIResponse(responseCode = "200", description = "Classes récupérées", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getSchoolClassesByLevelName(@QueryParam("level") String level) {
        return Response.ok(schoolClassService.getSchoolClassesByLevelName(level)).build();
    }


    @POST
    @Path("/classes")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Créer une classe, avec les enfants associés (si le niveau n'existe pas, il est créé)")
    @APIResponse(responseCode = "200", description = "Classe créée", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response createSchoolClass(SchoolClassRequest schoolClassRequest) {
        return Response.ok(schoolClassService.createOrUpdateSchoolClass(null, schoolClassRequest)).build();
    }

    @POST
    @Path("/levels")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Créer un niveau de classe")
    @APIResponse(responseCode = "200", description = "Niveau créé", content = @Content(schema = @Schema(implementation = ClassLevel.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response createClassLevel(@QueryParam("name") String name) {
        return Response.ok(schoolClassService.createClassLevel(name)).build();
    }

    @PUT
    @Path("/classes/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Met à jour une classe, avec les enfants associés (si le niveau n'existe pas, il est créé)")
    @APIResponse(responseCode = "200", description = "Classe mise à jour", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response updateSchoolClass(@PathParam("id") Long id, SchoolClassRequest schoolClassRequest) {
        return Response.ok(schoolClassService.createOrUpdateSchoolClass(id, schoolClassRequest)).build();
    }

    @PUT
    @Path("/levels/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Met à jour le nom d'un niveau")
    @APIResponse(responseCode = "200", description = "Niveau mis à jour", content = @Content(schema = @Schema(implementation = ClassLevel.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response updateSchoolClass(@PathParam("id") Long id, @QueryParam("name") String name) {
        return Response.ok(schoolClassService.updateClassLevel(id, name)).build();
    }

    @DELETE
    @Path("/classes/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Supprimer une classe par son id")
    @APIResponse(responseCode = "200", description = "Classe supprimée", content = @Content(schema = @Schema(implementation = SchoolClass.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeSchoolClassById(@PathParam("id") Long id) {
        return Response.ok(schoolClassService.removeSchoolClassById(id)).build();
    }

    @DELETE
    @Path("/levels/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.president}"})
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Supprimer un niveau de classe par son id")
    @APIResponse(responseCode = "200", description = "Niveau supprimé", content = @Content(schema = @Schema(implementation = ClassLevel.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response removeClassLevelById(@PathParam("id") Long id) {
        return Response.ok(schoolClassService.removeClassLevelById(id)).build();
    }

    @GET
    @Path("/classes/by-children")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Obtenir la liste associant un élève à une classe")
    @APIResponse(responseCode = "200", description = "Liste obtenue", content = @Content(schema = @Schema(implementation = ChildSchoolClassResponse.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getSchoolClassesByChildrenIds(@QueryParam("id_child") List<Long> childrenIds) {
        return Response.ok(schoolClassService.getSchoolClassesByChildrenIds(childrenIds)).build();
    }
}
