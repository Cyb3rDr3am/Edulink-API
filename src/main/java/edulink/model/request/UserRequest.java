package edulink.model.request;


import edulink.model.entity.user.UserRole;
import edulink.model.entity.user.UserSex;
import lombok.Data;
import lombok.ToString;

import java.util.Arrays;

/*** Création et mise à jour de champs */

@Data
public class UserRequest {
    private String username;
    private String firstName;
    private String lastName;
    private UserRole[] roles;
    private String phoneNumber;
    private String mail;
    private String address;
    private String city;
    private int postcode;
    private UserSex sex;

    public String toStringWithoutPassword() {
    return "User{" +
        "username='" + username + '\'' +
        ", firstName='" + firstName + '\'' +
        ", lastName='" + lastName + '\'' +
        ", roles=" + Arrays.toString(roles) +
        ", phoneNumber='" + phoneNumber + '\'' +
        ", mail='" + mail + '\'' +
        ", adress='" + address + '\'' +
        ", city='" + city + '\'' +
        ", postcode=" + postcode +
        ", sex=\'" + sex+ "\'" +
    '}';
}
}
