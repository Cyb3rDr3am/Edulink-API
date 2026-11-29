package edulink.model.request;

import edulink.model.entity.user.UserSex;
import lombok.Data;
import java.util.List;


@Data
public class ChildRequest {
    private String firstName;
    private String lastName;
    private int age;
    private UserSex sex;
    public List<Long> idsResponsibles;

    @Override
    public String toString() {
        return "Child{" +
            "firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", age=" + age +
            ", sex=\'" + sex + "\'" +
        '}';
    }
}
