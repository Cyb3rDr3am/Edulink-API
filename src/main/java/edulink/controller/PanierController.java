package edulink.controller;

import edulink.model.entity.sell.PanierItem;
import edulink.model.request.PanierRequest;
import edulink.model.response.PanierPriceResponse;
import edulink.service.PanierService;
import edulink.service.ReductionService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/api/panier")
@Authenticated
@ApplicationScoped
public class PanierController {
    PanierService panierService;
    ReductionService reductionService;
    SecurityIdentity identity;
    @Inject
    public PanierController(PanierService panierService, ReductionService reductionService, SecurityIdentity identity) {
        this.panierService = panierService;
        this.identity = identity;
        this.reductionService = reductionService;
    }
    @Path("/add/")
    @POST
    @Operation(summary = "Ajouter un produit au panier")
    @APIResponse(responseCode = "201", description = "Produit ajouté au panier")
    @APIResponse(responseCode = "400", description = "Donnée panier invalide, événement terminé ou non commencé, ne respecte pas les contraintes de la vente")
    public Response addProduit(PanierRequest request) {
        request.setUsername(identity.getPrincipal().getName());
        panierService.addProduit(request);
        return Response.status(Response.Status.CREATED).build();
    }
    @Path("/update/")
    @PUT
    @Operation(summary = "Mettre à jour la quantité d'un produit dans le panier si le produit est déjà présent et l'évènement n'est pas une vente seule")
    @APIResponse(responseCode = "204", description = "Quantité mise à jour")
    @APIResponse(responseCode = "400", description = "quantité invalide")
    @APIResponse(responseCode = "404", description = "Produit non trouvé dans le panier")
    public Response updateQuantite(PanierRequest request) {
        request.setUsername(identity.getPrincipal().getName());
        panierService.updateProduit(request);
        return Response.status(Response.Status.NO_CONTENT).build();
    }
    @Path("/delete/")
    @DELETE
    @Operation(summary = "Supprimer un produit du panier")
    @APIResponse(responseCode = "204", description = "Produit supprimé")
    @APIResponse(responseCode = "404", description = "Produit non trouvé dans le panier")
    public Response deleteProduit(@QueryParam("idProduit") long idProduit, @QueryParam("idEvenement") long idEvenement) {
        String username = identity.getPrincipal().getName();
        panierService.removeProduit(idProduit, idEvenement, username);
        return Response.noContent().build();
    }
    @GET
    @Operation(summary = "Récupérer le panier de l'utilisateur connecté")
    @APIResponse(responseCode = "200", description = "Panier récupéré")
    public Response getPanier() {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        return Response.ok(panierService.getPanier(username)).build();
    }
    @GET
    @Path("/evenement/{idEvenement}")
    @Operation(summary = "Récupérer le panier de l'utilisateur connecté pour un événement")
    @APIResponse(responseCode = "200", description = "Panier récupéré")
    public Response getPanierForEvenement(@PathParam("idEvenement") long idEvenement) {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        return Response.ok(panierService.getPanierByEvenement(username, idEvenement)).build();
    }
    @GET
    @Path("/validate")
    @Operation(summary = "Transformer le panier en commande")
    public Response validatePanier() {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        panierService.validatePanier(username);
        return Response.ok().build();
    }

    @GET
    @Path("/validate/evenement/{idEvenement}")
    @Operation(summary = "Transformer le panier d'un événement en commande")
    public Response validatePanierByEvenement(@PathParam("idEvenement") long idEvenement) {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        panierService.validatePanierByEvenement(username, idEvenement);
        return Response.ok().build();
    }

    
    @GET
    @Path("/price")
    @Operation(summary = "Permet d'obtenir le prix de tous les paniers du user connecté, avec et sans réduction")
    @APIResponse(responseCode = "200", description = "Prix des paniers récupéré", content = @Content(schema = @Schema(implementation = PanierPriceResponse.class)))
    @APIResponse(responseCode = "400", description = "Aucun utilisateur trouvé avec l'id en paramètre", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getAllPaniersItemsPrixWithReduction() {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        List<PanierItem> paniersItems = panierService.getPanier(username);
        return Response.ok(reductionService.getPanierPrice(paniersItems, username)).build();
    }

    @GET
    @Path("/price/evenement/{idEvenement}")
    @Operation(summary = "Permet d'obtenir le prix du panier du user connecté en fonction d'un événement, avec et sans réduction")
    @APIResponse(responseCode = "200", description = "Prix du panier récupéré", content = @Content(schema = @Schema(implementation = PanierPriceResponse.class)))
    @APIResponse(responseCode = "400", description = "Aucun utilisateur trouvé avec l'id en paramètre", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getPanierPrixByEvenementWithReduction(@PathParam("idEvenement") long idEvenement) {
        String username = identity.getPrincipal().getName();
        panierService.deleteEndOfEventPanier();
        List<PanierItem> paniersItems = panierService.getPanierByEvenement(username, idEvenement);
        return Response.ok(reductionService.getPanierPrice(paniersItems, username)).build();
    }
}

