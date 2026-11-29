package edulink.controller;


import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.event.Evenement;
import edulink.service.PresetService;
import io.vertx.ext.web.handler.HttpException;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

@Path("/api/presets")
@Tag(name = "Preset", description = "Gestion des presets")
@Produces("application/json")
public class PresetController {
    @Inject
    private PresetService presetService;
    @GET
    @Operation(summary = "Permet d'obtenir tous les presets")
    @APIResponse(responseCode = "200", description = "Presets récupérés", content = @Content(schema = @Schema(implementation = Evenement.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllPresets() {
        return Response.ok(presetService.getPresets()).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Permet d'obtenir un preset en fonction de son id")
    @APIResponse(responseCode = "200", description = "Preset récupéré", content = @Content(schema = @Schema(implementation = Evenement.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getPresetById(@PathParam("id") long id) {
        return Response.ok(presetService.getPresetById(id)).build();
    }

    @GET
    @Path("/by-event/{id}")
    @Operation(summary = "Permet d'obtenir le preset associé à un événement")
    @APIResponse(responseCode = "200", description = "Preset récupéré", content = @Content(schema = @Schema(implementation = Evenement.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getPresetByEvenementId(@PathParam("id") long id) {
        return Response.ok(presetService.getPresetByEvenementId(id)).build();
    }

    @POST
    @APIResponse(responseCode = "400", description = "Paramètre invalide")
    @APIResponse(responseCode = "201", description = "Preset créé")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Créer un preset à partir de l'id d'un événement")
    public Response createPresetFromEvenementId(@QueryParam("id_event") long idEvent) {
        Evenement newPreset = presetService.createPresetFromEvenementIdWithName(idEvent, null);
        return Response.status(201).entity(newPreset).build();
    }

    @POST
    @Path("/with-name")
    @APIResponse(responseCode = "400", description = "Paramètre invalide")
    @APIResponse(responseCode = "201", description = "Preset créé")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Créer un preset à partir de l'id d'un événement")
    public Response createPresetFromEvenementIdWithName(@QueryParam("id_event") long idEvent, @QueryParam("name_preset") String namePreset) {
        Evenement newPreset = presetService.createPresetFromEvenementIdWithName(idEvent, namePreset);
        return Response.status(201).entity(newPreset).build();
    }

    @PUT
    @APIResponse(responseCode = "400", description = "Paramètre invalide")
    @APIResponse(responseCode = "204", description = "Preset modifié")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Modifie un preset en fonction de son événement lié")
    public Response updatePresetFromEvenementId(@QueryParam("id_event") long idEvent, @QueryParam("new_name") String newNamePreset) {
        Evenement updatePreset = presetService.updatePresetFromEvenementId(idEvent, newNamePreset);
        return Response.status(204).entity(updatePreset).build();
    }

    @DELETE
    @Path("/{id}")
    @APIResponse(responseCode = "404", description = "Preset non trouvé")
    @APIResponse(responseCode = "204", description = "Preset supprimé")
    @Operation(summary = "Supprimer un Preset par son id")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response deletePreset(@PathParam("id") long id) {
        presetService.deletePreset(id);
        return Response.status(204).build();
    }
}
