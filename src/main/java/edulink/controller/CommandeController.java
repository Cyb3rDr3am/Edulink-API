package edulink.controller;

import edulink.service.CommandeService;
import edulink.service.implementation.CommandeServiceImpl;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/api/commande")
@Authenticated
public class CommandeController {
    CommandeService commandeService;
    SecurityIdentity identity;
    @Inject
    public CommandeController(CommandeServiceImpl commandeService, SecurityIdentity identity) {
        this.commandeService = commandeService;
        this.identity = identity;
    }
    @PUT
    @Path("/payer/{idCommande}")
    @Operation(summary = "Modifier le statut de paiement d'une commande")
    @APIResponse(responseCode = "204", description = "Statut de paiement modifié")
    @APIResponse(responseCode = "404", description = "Commande non trouvée")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response payerCommande(long idCommande, boolean paid) {
        commandeService.payerCommande(idCommande, paid);
        return Response.noContent().build();
    }
    @PUT
    @Path("/livrer/{idCommande}")
    @Operation(summary = "Modifier le statut de livraison d'une commande")
    @APIResponse(responseCode = "204", description = "Statut de livraison modifié")
    @APIResponse(responseCode = "404", description = "Commande non trouvée")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response livrerCommande(long idCommande, boolean delivered) {
        commandeService.livrerCommande(idCommande, delivered);
        return Response.noContent().build();
    }
    @DELETE
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Path("/annuler/{idCommande}")
    @Operation(summary = "Annuler une commande")
    @APIResponse(responseCode = "204", description = "Command annulée")
    @APIResponse(responseCode = "404", description = "Commande non trouvée")
    public Response annulerCommande(long idCommande) {
        commandeService.annulerCommande(idCommande);
        return Response.noContent().build();
    }
    @GET
    @Operation(summary = "Récupérer les commandes de l'utilisateur connecté")
    @APIResponse(responseCode = "200", description = "Commandes récupérées")
    public Response getCommandesByUser() {
        return Response.ok(commandeService.getCommandesByUser(identity.getPrincipal().getName())).build();
    }
    @GET
    @Path("/all")
    @Operation(summary = "Récupérer toutes les commandes")
    @APIResponse(responseCode = "200", description = "Commandes récupérées")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response getAllCommandes() {
        return Response.ok(commandeService.getAllCommandes()).build();
    }
    @GET
    @Path("/byUser/{idUser}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Récupérer les commandes d'un utilisateur")
    @APIResponse(responseCode = "200", description = "Commandes récupérées")
    public Response getCommandesByUser(long idUser) {
        return Response.ok(commandeService.getCommandesByUser(idUser)).build();
    }
    @GET
    @Path("/byEvenement/{idEvenement}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Récupérer les commandes d'un événement")
    @APIResponse(responseCode = "200", description = "Commandes récupérées")
    public Response getCommandesByEvenement(long idEvenement) {
        return Response.ok(commandeService.getCommandesByEvenement(idEvenement)).build();
    }
    @GET
    @Path("/{idCommande}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    @Operation(summary = "Récupérer une commande par son id")
    @APIResponse(responseCode = "200", description = "Commande récupérée")
    @APIResponse(responseCode = "404", description = "Commande non trouvée")
    public Response getCommandeById(long idCommande) {
        return Response.ok(commandeService.getCommandeById(idCommande)).build();
    }
}
