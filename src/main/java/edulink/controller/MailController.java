package edulink.controller;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.service.implementation.MailService;
import io.smallrye.mutiny.Uni;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

@Path("/api/mail")
@Tag(name = "Mail", description = "Gestion des mails")
// @Authenticated
public class MailController {

    @Inject
    private MailService mailService;

    @GET
    @Path("/request-password-reset")
    @Operation(summary = "Envoyer un mail à un utilisateur pour lui faire confirmer sa demande de nouveau mot de passe")
    @APIResponse(responseCode = "204", description = "Mail envoyé", content = @Content(schema = @Schema(implementation = Uni.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Uni<Void> sendMailForgottenPassword(@QueryParam("mail") String mail) {
        return mailService.sendMailForgottenPassword(mail);
    }


    @GET
    @Path("/confirm-password-reset")
    @Operation(summary = "Envoyer un mail à un utilisateur pour lui donner son nouveau mot de passe")
    @APIResponse(responseCode = "204", description = "Mail envoyé", content = @Content(schema = @Schema(implementation = Uni.class)))
    @APIResponse(responseCode = "400", description = "Paramètre invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "500", description = "Erreur de traitement", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Uni<Void> sendMailNewPassword(@QueryParam("mail") String mail, @QueryParam("token") String token) {
        return mailService.sendMailNewPassword(mail, token);
    }
}
