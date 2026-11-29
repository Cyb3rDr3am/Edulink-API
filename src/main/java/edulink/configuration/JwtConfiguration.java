package edulink.configuration;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.Data;

@ApplicationScoped
@Data
public class JwtConfiguration {
    @ConfigProperty(name="mp.jwt.verify.issuer")
    private String issuer;

    @ConfigProperty(name="mp.jwt.token-expiry-time")
    private int tokenExpiryTime;

    @ConfigProperty(name="mp.jwt.token-expiry-time-mail")
    private int tokenExpiryTimeMail;

    @ConfigProperty(name="roles.mail-reset-password")
    private String roleMailResetPassword;
}
