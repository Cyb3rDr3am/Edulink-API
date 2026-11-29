package edulink.security;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;

import edulink.service.implementation.ConnectionService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.ext.Provider;

@Provider
public class SecurityResponseFilter implements ContainerResponseFilter {

    @Inject
    private ConnectionService connectionService;

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        if (requestContext.getUriInfo().getPath() != null && !requestContext.getUriInfo().getPath().contains("/api/connection")
            && !requestContext.getUriInfo().getPath().contains("/api/mail")) {
            List<String> headerAuth = requestContext.getHeaders().get(HttpHeaders.AUTHORIZATION);
            if (headerAuth != null && headerAuth.size() > 0) {
                String tokenValue = headerAuth.get(0).split("Bearer ")[1];   
                tokenValue = connectionService.refresh(tokenValue);
                responseContext.getHeaders().putSingle(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValue);
            }
        }
    }
}