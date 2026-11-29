package edulink.model.entity.child;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import edulink.model.entity.school.SchoolClass;
import edulink.model.entity.user.UserEdulink;
import edulink.model.entity.user.UserSex;

@Entity(name = "child")
@Table(name = "child")
@Data
public class Child {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="first_name")
    private String firstName;

    @Column(name="last_name")
    private String lastName;

    @Column(name="age")
    private int age;

    @Column(name="sex")
    private UserSex sex;

    @ManyToMany(mappedBy = "children", fetch = FetchType.EAGER)
    @JsonIgnore
    private Set<UserEdulink> responsibles;

    @ManyToOne
    @JoinColumn(name="school_class_id")
    @JsonIgnore
    private SchoolClass schoolClass;

    @Override
    public String toString() {
        return "Child{" +
            "id=" + id +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", age=" + age +
            ", sex=\'" + sex + "\'" +
        '}';
    }

    public String toStringWithoutId() {
        return "Child{" +
            "firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", age=" + age +
            ", sex=\'" + sex + "\'" +
        '}';
    }

    @PreRemove
    private void removeChildFromAssociation() {
        for (UserEdulink user: this.responsibles) {
            user.getChildren().remove(this);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, age, sex);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Child child = (Child) o;
        return age == child.age &&
                Objects.equals(id, child.id) &&
                Objects.equals(firstName, child.firstName) &&
                Objects.equals(lastName, child.lastName) &&
                sex == child.sex;
    }
}
