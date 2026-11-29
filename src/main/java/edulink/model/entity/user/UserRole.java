package edulink.model.entity.user;

import com.fasterxml.jackson.annotation.JsonValue;

public enum UserRole {
    ADMIN("ADMIN"),
    PRESIDENT("PRESIDENT"),
    ORGANISATEUR("ORGANISATEUR"),
    PARENT("PARENT"),
    ENSEIGNANT("ENSEIGNANT"),
    VISITEUR("VISITEUR");

    private final String roleName;

    @JsonValue
    public String getValue() {
        return roleName;
    }

    UserRole(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleName() {
        return roleName;
    }
    
    public boolean equals(UserRole otherRole) {
        return this.roleName.equals(otherRole.getRoleName());
    }
}