package edulink.controller;

import edulink.model.entity.event.Evenement;
import edulink.model.entity.sell.Produit;
import edulink.model.entity.user.UserEdulink;
import edulink.model.request.CreateEvenementFromPresetFieldsRequest;
import edulink.model.request.EvenementRequest;
import edulink.service.EvenementService;
import edulink.service.PresetService;
import edulink.service.ProduitService;
import edulink.service.implementation.UserService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

@Path("/api/evenements")
@Produces("application/json")
@Authenticated
public class EvenementController {
    EvenementService evenementService;
    ProduitService produitService;

    SecurityIdentity securityIdentity;

    UserService userService;
    PresetService presetService;

    @Inject
    public EvenementController(EvenementService evenementService, ProduitService produitService, UserService userService,
            PresetService presetService, SecurityIdentity securityIdentity) {
        this.evenementService = evenementService;
        this.produitService = produitService;
        this.userService = userService;
        this.securityIdentity = securityIdentity;
        this.presetService = presetService;
    }

    private Response validateEvenement(Evenement evenement) {
        if (evenement == null) return Response.status(400).entity("L'événement ne peut pas être null").build();
        if (evenement.getNom() == null || evenement.getNom().isEmpty()) return Response.status(400).entity("Le nom de l'événement ne peut pas être vide").build();
        if (evenement.getBeginDate() == null || evenement.getEndDate() == null) return Response.status(400).entity("Les dates de l'événement ne peuvent pas être null").build();
        if (evenement.getBeginDate().isAfter(evenement.getEndDate())) return Response.status(400).entity("La date de début ne peut pas être après la date de fin").build();
        if (evenement.getVente() == null) return Response.status(400).entity("La vente ne peut pas être null").build();
        if (evenement.getVente().getDebutVente() == null || evenement.getVente().getFinVente() == null || evenement.getVente().getFinPaiement() == null) return Response.status(400).entity("Les dates de la vente ne peuvent pas être null").build();
        if (evenement.getVente().getDebutVente().isAfter(evenement.getVente().getFinVente()) || evenement.getVente().getDebutVente().isAfter(evenement.getVente().getFinPaiement()) || evenement.getVente().getFinVente().isAfter(evenement.getVente().getFinPaiement()))
            return Response.status(400).entity("La date de début de la vente ne peut pas être après la date de fin de la vente ou la date de fin de paiement").build();
        if (evenement.getVente().getDebutVente().isBefore(evenement.getBeginDate())) return Response.status(400).entity("La date de début de la vente ne peut pas être avant la date de début de l'événement").build();
        return null;
    }
    @POST
    @APIResponse(responseCode = "400", description = "Donnée evenement invalide")
    @APIResponse(responseCode = "201", description = "Evenement créé")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Créer un événement")
    public Response createEvenement(EvenementRequest evenementRequest, @QueryParam("schoolClassesIds") List<Long> schoolClassesIds) {
        Response response;
        Evenement evenement = evenementRequest.toEvenement();
        if ((response = addVente(evenement,evenementRequest)) !=null) return response;
        response = validateEvenement(evenement);
        if (response != null) return response;
        Evenement newEvenement = evenementService.createEvenement(evenement, schoolClassesIds);
        return Response.status(201).entity(newEvenement).build();
    }
    @PUT
    @APIResponse(responseCode = "400", description = "Donnée evenement invalide")
    @APIResponse(responseCode = "404", description = "Evenement non trouvé")
    @APIResponse(responseCode = "204", description = "Evenement mis à jour")
    @Path("/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Mettre à jour un événement")
    public Response updateEvenement(@PathParam("id") long id, EvenementRequest evenementRequest) {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        Evenement evenement = evenementRequest.toEvenement();
        Response response;
        if ((response = addVente(evenement,evenementRequest)) !=null) return response;
        if ((response = validateEvenement(evenement)) != null) return response;
        Evenement oldEvenement = evenementService.getEvenement(id,user);
        if (oldEvenement == null) return Response.status(404).build();
        Evenement updatedEvenement = evenementService.updateEvenement(evenement, oldEvenement);
        return Response.status(204).entity(updatedEvenement).build();
    }
    @GET
    @Path("/{id}")
    @APIResponse(responseCode = "404", description = "Evenement non trouvé")
    @Operation(summary = "Récupérer un événement par son id")
    public Response getEvenement(@PathParam("id") long id) {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        Evenement evenement = evenementService.getEvenement(id,user);
        if (evenement == null) return Response.status(404).build();
        return Response.ok(evenement).build();
    }
    @DELETE
    @APIResponse(responseCode = "404", description = "Evenement non trouvé")
    @APIResponse(responseCode = "204", description = "Evenement supprimé")
    @Operation(summary = "Supprimer un événement par son id")
    @Path("/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response deleteEvenement(@PathParam("id") long id) {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        Evenement evenement = evenementService.getEvenement(id,user);
        if (evenement == null) return Response.status(404).build();
        evenementService.deleteEvenement(id);
        return Response.status(204).build();
    }

    @GET
    @Operation(summary = "Récupérer tous les événements")
    public Response getEvenements() {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        return Response.ok(evenementService.getAllEvenements(user)).build();
    }
    @GET
    @Path("/search")
    @Operation(summary = "Récupérer tous les événements avec une recherche dans le nom et la description")
    public Response getEvenementsWithSearch(@QueryParam("search") String search) {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        return Response.ok(evenementService.getEvenementWithSearch(search, user)).build();
    }
    @GET
    @Path("/date")
    @APIResponse(responseCode = "400", description = "Les dates ne sont pas valides")
    @Operation(summary = "Récupérer tous les événements dans une période donnée")
    public Response getEvenementsByDate(@QueryParam("beginDate") String beginDateStr, @QueryParam("endDate") String endDateStr) {
        UserEdulink user = userService.getUserByUsername(securityIdentity.getPrincipal().getName());
        try {
            LocalDateTime beginDate = LocalDateTime.parse(beginDateStr);
            LocalDateTime endDate = LocalDateTime.parse(endDateStr);
            return Response.ok(evenementService.getEvenementByDate(beginDate, endDate,user)).build();
        }
        catch (DateTimeParseException e) {
            return Response.status(400).entity("Les dates ne sont pas valides").build();
        }
    }
    private Response addVente(Evenement evenement,EvenementRequest evenementRequest){
        if(evenementRequest.getVente()!=null){
            for (Long id : evenementRequest.getVente().getProduitsId()) {
                Produit produit = produitService.getProduit(id);
                if (produit != null) evenement.addProduit(produit);
                else return Response.status(400).entity("Le produit avec l'id " + id + " n'existe pas").build();
            }
        }
        return null;
    }

    @POST
    @Path("/from-preset")
    @APIResponse(responseCode = "400", description = "Paramètre invalide")
    @APIResponse(responseCode = "201", description = "Preset créé")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Créer un événement à partir d'un id preset")
    public Response createEvenementFromPresetId(@QueryParam("id_preset") long idPreset) {
        Evenement newEvenement = presetService.createEvenementFromPresetId(idPreset);
        return Response.status(201).entity(newEvenement).build();
    }

    @POST
    @Path("/from-preset-with-fields")
    @APIResponse(responseCode = "400", description = "Paramètre invalide")
    @APIResponse(responseCode = "201", description = "Preset créé")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Créer un événement à partir d'un id preset, et change les champs selon l'objet du body")
    public Response createEvenementFromPresetIdAndFieldsRequest(@QueryParam("id_preset") long idPreset, CreateEvenementFromPresetFieldsRequest createEvenementFromPresetFieldsRequest) {
        Evenement newEvenement = presetService.createEvenementFromPresetIdAndFieldsRequest(idPreset, createEvenementFromPresetFieldsRequest);
        return Response.status(201).entity(newEvenement).build();
    }
}
