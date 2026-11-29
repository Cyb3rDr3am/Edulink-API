package edulink.security;

import java.net.HttpURLConnection;
import java.util.List;

import edulink.service.implementation.ConnectionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;

@Provider
public class SecurityRequestFilter implements ContainerRequestFilter {

    @Inject
    private ConnectionService connectionService;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        if (!requestContext.getUriInfo().getPath().contains("/api/connection/authenticate") &&
                !requestContext.getUriInfo().getPath().contains("/api/mail")) { // on ne vérifie pas lors de l'authentication
            List<String> headerAuth = requestContext.getHeaders().get(HttpHeaders.AUTHORIZATION);
            // Vérification de si le token existe bien en base (pas de logout entre temps ou de suppression automatique)
            if (headerAuth != null && headerAuth.size() > 0) {
                String tokenValue = headerAuth.get(0).split("Bearer ")[1];
                try {
                    connectionService.getTokenByValue(tokenValue);
                } catch (Exception e) {
                    Log.error("Error: Unauthorized");
                    throw new HttpException(HttpURLConnection.HTTP_UNAUTHORIZED, "Error: Unauthorized");
                }
            }
        }
    }
}
