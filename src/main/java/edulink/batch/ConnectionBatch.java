package edulink.batch;

import edulink.service.implementation.ConnectionService;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class ConnectionBatch {
    @Inject
    private ConnectionService connectionService;

    @Scheduled(every="3m")     
    void removeExpiredTokensFromBase() {
        connectionService.removeExpiredTokens(); 
    }

}
