package edulink.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.entity.event.Evenement;
import edulink.model.entity.sell.Commande;
import edulink.model.response.CommandeCreneauResponse;
import edulink.model.response.ReminderInfoUserEvenementResponse;
import edulink.service.CommandeService;
import edulink.service.EvenementService;
import io.quarkus.security.Authenticated;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/*** Classe qui gère l'envoi de multiples infos grâce aux autres services */

@Path("/api/remind-info")
@Tag(name = "Reminder Info", description = "Toutes les informations de rappel concernant les événements auquels les users ont participé")
@Authenticated
public class ReminderInfoController {

    @Inject
    private CommandeService commandeService;
    @Inject
    private EvenementService evenementService;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Récupérer les infomrations pour un user concernant les événements (Nouvels événements, événements bientôt finis, "
        + "rappel des paiements, et créneau pour aller chercher la commande)")
    @APIResponse(responseCode = "200", description = "Infos récupérés", content = @Content(schema = @Schema(implementation = ReminderInfoUserEvenementResponse.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response getRemindInfosUserEvenements(@PathParam("id") Long idUser) {
        ReminderInfoUserEvenementResponse resp = new ReminderInfoUserEvenementResponse();
        
        Map<Long, String> newEventsMap = evenementService.getNewEvenementsByUser(idUser)
            .stream().collect(Collectors.toMap(Evenement::getId, Evenement::getNom));
        resp.setNewEvents(newEventsMap);

        Map<Long, String> eventsSellsAlmostFinishedMap = evenementService.getEvenementsByUserAndNoCommandesYetAndSellAlmostFinished(idUser)
            .stream().collect(Collectors.toMap(Evenement::getId, Evenement::getNom));
        resp.setEventsSellsAlmostFinished(eventsSellsAlmostFinishedMap);

        Map<Long, String> commandsEventsToPayMap = commandeService.getCommandesByUserAndHasNotPaidAndMustPaid(idUser)
            .stream().collect(Collectors.toMap(Commande::getId, (Commande c) -> c.getEvenement().getNom()));
        resp.setCommandsEventsToPay(commandsEventsToPayMap);
        
        Map<Long, CommandeCreneauResponse> commandsCreneauxMap = commandeService.getCommandesCreneauxByUser(idUser)
            .stream().collect(Collectors.toMap(
                (CommandeCreneauResponse ccr) -> ccr.getIdCommande(), 
                ccr -> ccr
            ));
        resp.setCommandsCreneaux(commandsCreneauxMap);

        return Response.ok(resp).build();
    }
}
