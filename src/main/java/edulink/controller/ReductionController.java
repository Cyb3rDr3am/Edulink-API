package edulink.controller;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.user.UserEdulink;
import edulink.service.ReductionService;
import edulink.service.implementation.ConnectionService;
import io.quarkus.security.Authenticated;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/reduction")
@Tag(name = "Voucher reduction", description = "Gestion des bons de réduction pour les commandes des utilisateurs")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
public class ReductionController {
    @Inject
    private ReductionService reductionService;
    @Inject
    private ConnectionService connectionService;

    @POST
    @Path("/{id}")
    @Operation(summary = "Permet de lancer la roulette pour un user, et savoir s'il a obtenu un bon de réduction")
    @APIResponse(responseCode = "200", description = "Résultat de la roulette récupéré", content = @Content(schema = @Schema(implementation = Boolean.class)))
    @APIResponse(responseCode = "400", description = "Aucun utilisateur trouvé avec l'id en paramètre", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "429", description = "Pas assez d'attente pour relancer la roulette", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "409", description = "Bon de réduction déjà obtenu pour la prochaine commande", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response spinRouletteReductionByUserId(@PathParam("id") Long id, @Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        connectionService.checkIdSameAsTokenId(id, token);
        return Response.ok(reductionService.spinRouletteReduction(id)).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Permet d'obtenir un utilisateur en fonction de son id")
    @APIResponse(responseCode = "200", description = "Résultat de la roulette récupéré", content = @Content(schema = @Schema(implementation = Boolean.class)))
    @APIResponse(responseCode = "400", description = "Aucun utilisateur trouvé avec l'id en paramètre", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getHasReductionOnNextCommandByUserId(@PathParam("id") Long id, @Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        connectionService.checkIdSameAsTokenId(id, token);
        return Response.ok(reductionService.getHasReductionOnNextCommandByUserId(id)).build();
    }
}
