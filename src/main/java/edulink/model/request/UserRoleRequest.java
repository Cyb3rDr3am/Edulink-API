package edulink.model.request;

import edulink.model.entity.user.UserRole;
import lombok.Data;

@Data
public class UserRoleRequest {
    private UserRole[] roles;
}
