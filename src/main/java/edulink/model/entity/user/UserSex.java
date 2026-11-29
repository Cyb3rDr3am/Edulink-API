package edulink.model.entity.user;

import com.fasterxml.jackson.annotation.JsonValue;

public enum UserSex {
    HOMME("HOMME"),
    FEMME("FEMME");

    private final String sex;

    @JsonValue
    public String getValue() {
        return sex;
    }

    UserSex(String sex) {
        this.sex = sex;
    }

    public String getSex() {
        return sex;
    }
}