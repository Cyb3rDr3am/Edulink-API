package edulink.model.response;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class LoginCredentialsResponse {
    private Long id;
    private String username;
    private String password;
}
