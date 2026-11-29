package edulink.model.response;

import edulink.model.entity.user.UserRole;
import lombok.Data;

@Data
public class AuthenticateResponse {
    private String token;
    private Long id;
    private String username;
    private UserRole[] roles;
}
