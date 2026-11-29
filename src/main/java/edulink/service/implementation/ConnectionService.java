package edulink.service.implementation;

import java.net.HttpURLConnection;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Objects;

import io.smallrye.common.annotation.Blocking;
import org.apache.commons.codec.binary.Base64;

import edulink.configuration.JwtConfiguration;
import edulink.model.entity.connection.Token;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserRole;
import edulink.model.response.AuthenticateResponse;
import edulink.utility.CheckField;
import io.smallrye.jwt.build.Jwt;
import io.vertx.ext.web.handler.HttpException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import io.quarkus.logging.Log;

@Singleton
public class ConnectionService {
    
    @Inject
    JwtConfiguration jwtConfiguration;
    @Inject
    EntityManager entityManager;

    private Base64 base64Url = new Base64(true);

    public AuthenticateResponse authenticate(String username, String password, boolean isFromMobileDeviceAndNotOnBrowser) {
        if (CheckField.isEmptyField(username) || CheckField.isEmptyField(password)) {
            Log.error("Login or password invalid");
            throw new HttpException(HttpURLConnection.HTTP_BAD_REQUEST, "Login or password invalid");
        }
        UserEdulink user = null;
        try {
            user = entityManager
                .createQuery("SELECT u FROM user_edulink u WHERE u.username = :username AND u.password = :password", UserEdulink.class)
                .setParameter("username", username)
                .setParameter("password", password)
                .getSingleResult();
        } catch (NoResultException e) {
            Log.error("No account found", e);
            throw new HttpException(HttpURLConnection.HTTP_FORBIDDEN, "No account found");
        }
        UserRole[] roles = user.getRoles();

        String tokenValue = generateJwt(user.getId().toString(), username, roles == null ? Set.of() : 
            Arrays.asList(roles).stream().map(r -> r.toString()).collect(Collectors.toSet()), isFromMobileDeviceAndNotOnBrowser);

        addToken(user.getId(), tokenValue);

        AuthenticateResponse authenticationResponse = new AuthenticateResponse();
        authenticationResponse.setToken(tokenValue);
        authenticationResponse.setId(user.getId());
        authenticationResponse.setUsername(username);
        authenticationResponse.setRoles(roles == null ? new UserRole[0] : roles);
        return authenticationResponse;
    }

    @Transactional
    public Token addToken(Long userId, String tokenValue) {
        try {
            Token token = new Token();
            token.setValue(tokenValue);
            token.setUserId(userId);
            entityManager.persist(token);
            return token;
        } catch (Exception e) {
            Log.error("Error when storing token", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error when storing token");
        }
    }

    public String generateJwt(String idStr, String subject, Set<String> rolesSetStr, boolean isInfinite) {
        return Jwt.issuer(jwtConfiguration.getIssuer())
            .subject(subject)
            .claim("userId", idStr)
            .groups(rolesSetStr)
            .expiresAt(isInfinite ? Instant.ofEpochMilli(Long.MAX_VALUE) : 
                Instant.now().plusSeconds(jwtConfiguration.getTokenExpiryTime()))
            .sign();
    }

    /*** Génère un token pour le mail valable 15min, avec le groupe spécial MAIL_RESET_PASSWORD */
    public String generateJwtMail(String mail) {
        String mailToken = Jwt.issuer(jwtConfiguration.getIssuer())
            .subject(mail)
            .groups(Set.of(jwtConfiguration.getRoleMailResetPassword()))
            .expiresAt(Instant.now().plusSeconds(jwtConfiguration.getTokenExpiryTimeMail()))
            .sign();
        addToken(null, mailToken);
        return mailToken;
    }


    @Transactional
    public void logout(String tokenValue) {
        try {
            String idStr = uncodeToken(tokenValue)[1].split("\"userId\":")[1].split(",")[0].replace("\"", "");
            entityManager
                .createQuery("DELETE FROM token t WHERE t.userId = :userId")
                .setParameter("userId", idStr)
                .executeUpdate();
        } catch (NoResultException e) {
            Log.error("Token not in base, so already invalid");
            // Token pas en base, donc rien à faire
        }
    }

    public String refresh(String tokenValue) {
        String uncodedToken = uncodeToken(tokenValue)[1];
        String idStr = uncodedToken.split("\"userId\":")[1].split(",")[0].replace("\"", "");
        String username = uncodedToken.split("\"sub\":")[1].split(",")[0].replace("\"", "");
        String rolesStr = uncodedToken.split("\"groups\":")[1].split("]")[0].split("\\[")[1].replace("\"", "");
        String newTokenValue = generateJwt(idStr, username, Set.of(rolesStr.split(",")), false);
        addToken(Long.valueOf(idStr), newTokenValue);
        return newTokenValue;
    }

    public Token getTokenByValue(String tokenValue) {
        try {
            return entityManager
                .createQuery("SELECT t FROM token t WHERE t.value = :value", Token.class)
                .setParameter("value", tokenValue)
                .getSingleResult();
        } catch (NoResultException e) {
            Log.error("Token not in base, so invalid");
            throw new HttpException(HttpURLConnection.HTTP_FORBIDDEN, "Token not in base, so invalid");
        }
    }

    /***
     * Fonction utilisée dans le batch pour supprimer les tokens expirés
     */
    @Transactional
    public void removeExpiredTokens() {
        try {
            List<Token> tokens = entityManager
                .createQuery("SELECT t FROM token t", Token.class)
                .getResultList();
            List<Long> expiredTokensIds = new ArrayList<>();
            Instant now = Instant.now();
            for (Token t : tokens) {
                String expStr = uncodeToken(t.getValue())[1].split("\"exp\":")[1].split(",")[0];
                if (expStr != null && !expStr.isEmpty() && Instant.ofEpochSecond(Long.valueOf(expStr)).isBefore(now)) {
                    expiredTokensIds.add(t.getId());
                }
            }
            entityManager.createQuery("DELETE FROM token t WHERE t.id IN (?1)")
                .setParameter(1, expiredTokensIds)
                .executeUpdate();
        } catch (Exception e) {
            Log.error("Error during deleting expired tokens", e);
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, "Error during deleting expired tokens"); 
        }
    }

    @Transactional
    public void removeToken(String valueToken) {
        entityManager.createQuery("DELETE FROM token t WHERE t.value = :valueToken")
                .setParameter("valueToken", valueToken)
                .executeUpdate();
    }


    /*** Décode un token JWT
     * @param token
     * @return String[], avec {header, body, signature} 
     */
    public String[] uncodeToken(String jwtToken) {
        String[] tokenSplited = jwtToken.split("\\.");
        String base64EncodedHeader = tokenSplited[0];
        String base64EncodedBody = tokenSplited[1];
        String base64EncodedSignature = tokenSplited[2];
        return new String[]{
            new String(base64Url.decode(base64EncodedHeader)),
            new String(base64Url.decode(base64EncodedBody)),
            new String(base64Url.decode(base64EncodedSignature))
        };
    }

    /***
     * Fonction utilisée pour le mail reset password
     * Check si le body du token décrypté en paramètre est valide, c'est à dire
     * qu'il contient le rôle en paramètre et qu'il n'est pas expiré
     * @param bodyToken
     * @return boolean
     */
    public boolean isTokenValidRolesAndTimeForMail(String bodyToken) {
        String rolesStr = bodyToken.split("\"groups\":")[1].split("]")[0].split("\\[")[1]; 
        if (rolesStr != null && !rolesStr.isEmpty()) {
            String[] roles = rolesStr.replace("\"", "").split(",");
            List<String> listRoles = Arrays.asList(roles);
            if (!listRoles.contains(jwtConfiguration.getRoleMailResetPassword())) {
                return false;
            }
        }
        String expStr = bodyToken.split("\"exp\":")[1].split(",")[0];
        if (expStr != null && !expStr.isEmpty()) {
            return Instant.ofEpochSecond(Long.valueOf(expStr)).isAfter(Instant.now());
        }
        return true;
    }

    /***
     * Vérifie si l'id en paramètre correspond à celui du token (encore encodé)
     * Si ce n'est pas le cas ET que ce user n'a que un rôle simple, une erreur 403 esst renvoyée
     * @param id
     * @param token
     */
    public void checkIdSameAsTokenId(Long id, String token) {
        String uncodedToken = uncodeToken(token)[1];
        String idStr = uncodedToken.split("\"userId\":")[1].split(",")[0].replace("\"", "");
        String rolesStr = uncodedToken.split("\"groups\":")[1].split("]")[0].split("\\[")[1]; 
        
        if (rolesStr != null && !rolesStr.isEmpty()) {
            String[] roles = rolesStr.replace("\"", "").split(",");
            List<String> listRoles = Arrays.asList(roles);
            if (listRoles.contains(UserRole.ADMIN.toString()) || listRoles.contains(UserRole.ORGANISATEUR.toString()) 
                || listRoles.contains(UserRole.PRESIDENT.toString())) {
                return;
            }
        }

        if (idStr == null || ( idStr != null && !Objects.equals(Long.valueOf(idStr), id) ) ) {
            throw new HttpException(HttpURLConnection.HTTP_FORBIDDEN, "Id token does not correpond to id in parameter");
        }
    }
}
