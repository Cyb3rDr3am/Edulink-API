package edulink.controller;

import java.net.HttpURLConnection;

import io.smallrye.common.annotation.Blocking;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import edulink.model.request.LoginRequest;
import edulink.service.implementation.ConnectionService;
import edulink.model.response.AuthenticateResponse;
import edulink.service.implementation.ConnectionService;
import edulink.utility.RequestInformation;
import io.quarkus.security.Authenticated;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;


@Path("/api/connection")
@Tag(name = "-> Connexion", description = "Gestion de la connexion utilisateur")
public class ConnectionController {
    @Inject
    ConnectionService connectionService;

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/authenticate")
    @Operation(summary = "Permet de se connecter")
    @APIResponse(responseCode = "200", description = "Connexion effectuée", content = @Content(schema = @Schema(implementation = AuthenticateResponse.class)))
    @APIResponse(responseCode = "400", description = "Body invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "403", description = "Aucun compte trouvé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response authenticate(LoginRequest loginRequest, @Context HttpHeaders headers) {
        boolean isMobileAndNotBrowser = RequestInformation.isFromMobileDeviceAndNotOnBrowser(headers);
        return Response.ok(connectionService.authenticate(loginRequest.getUsername(), loginRequest.getPassword(), isMobileAndNotBrowser)).build();
    }

    @POST
    @Path("/logout")
    @Authenticated
    @Operation(summary = "Permet de se déconnecter")
    @APIResponse(responseCode = "200", description = "Déconnexion effectuée", content = @Content(schema = @Schema(implementation = Void.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "403", description = "Aucun compte trouvé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response logout(@Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        connectionService.logout(token);
        return Response.ok().build();
    }

    @POST
    @Path("/refresh")
    @Authenticated
    @Operation(summary = "Permet de refresh le token (blacklist l'ancien et en créer un nouveau)")
    @APIResponse(responseCode = "200", description = "Rafraichissement effectuée", content = @Content(schema = @Schema(implementation = String.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "403", description = "Aucun compte trouvé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response refresh(@Context HttpHeaders headers) {
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        return Response.ok(connectionService.refresh(token)).build();
    }

    @POST
    @Path("/mobile-valid-token")
    @Authenticated
    @Operation(summary = "Sur mobile, permet de vérifier si le token enregistré dans le store est bien valide")
    @APIResponse(responseCode = "200", description = "Token valide", content = @Content(schema = @Schema(implementation = Boolean.class)))
    @APIResponse(responseCode = "401", description = "Pas authorisé", content = @Content(schema = @Schema(implementation = HttpException.class)))
    @APIResponse(responseCode = "403", description = "Pas sur le bon appareil ou token invalide", content = @Content(schema = @Schema(implementation = HttpException.class)))
    public Response checkValidityTokenOnMobile(@Context HttpHeaders headers) {
        boolean isMobileAndNotBrowser = RequestInformation.isFromMobileDeviceAndNotOnBrowser(headers);
        if (!isMobileAndNotBrowser) {
            throw new HttpException(HttpURLConnection.HTTP_FORBIDDEN, "This resource is not available for mobile application");
        }
        String token = headers.getHeaderString(HttpHeaders.AUTHORIZATION).split("Bearer ")[1];
        try {
            connectionService.getTokenByValue(token);
            return Response.ok(Boolean.valueOf(true)).build();
        } catch (HttpException h) {
            return Response.ok(Boolean.valueOf(false)).build();
        }
    }
}
