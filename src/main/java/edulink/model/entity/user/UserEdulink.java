package edulink.model.entity.user;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;

import edulink.model.entity.child.Child;
import edulink.model.entity.sell.Commande;
import edulink.model.entity.sell.PanierItem;
import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.PasswordType;
import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity(name = "user_edulink")
@Table(name = "user_edulink")
@Data
public class UserEdulink  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="username", unique = true, nullable = false, updatable = false)
    private String username;

    @Column(name="password", nullable = false)
    @Password(value = PasswordType.CUSTOM, provider = UserPasswordProvider.class)
    @JsonIgnore
    private String password;

    @Column(name="first_name")
    private String firstName;

    @Column(name="last_name")
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(name = "roles")
    private UserRole[] roles;
    
    @Column(name="phone_number")
    private String phoneNumber;

    @Column(name="mail", unique = true, nullable = false)
    private String mail;
    
    @Column(name="address")
    private String address;
    @Column(name="city")
    private String city;
    @Column(name="postcode")
    private int postcode;

    @Enumerated(EnumType.STRING)
    @Column(name = "sex")
    private UserSex sex;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "user_child",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "child_id")
    )
    @JsonIgnore
    private Set<Child> children;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private Set<PanierItem> panier = new HashSet<>();
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private Set<Commande> commandes = new HashSet<>();

    @Column(name="has_reduction_on_next_command")
    private Boolean hasReductionOnNextCommand = false;
    @Column(name="last_time_start_spin_reduction")
    private LocalDateTime lastTimeSpinReduction;

    @Override
    public String toString() {
        return "User{" +
            "id=" + id +
            ", username='" + username + '\'' +
            // ", password='" + password + '\'' +
            ", firstName='" + firstName + '\'' +
            ", lastName='" + lastName + '\'' +
            ", roles=" + Arrays.toString(roles) +
            ", phoneNumber='" + phoneNumber + '\'' +
            ", mail='" + mail + '\'' +
            ", adress='" + address + '\'' +
            ", city='" + city + '\'' +
            ", postcode=" + postcode +
            ", sex=\'" + sex + "\'" +
            ", hasReductionOnNextCommand=" + hasReductionOnNextCommand +
        '}';
    }

    public String toStringWithoutId() {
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
            ", sex=\'" + sex + "\'" +
        '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id, username, password, firstName, lastName, Arrays.hashCode(roles),
            phoneNumber, mail, address, city, postcode, sex
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserEdulink user = (UserEdulink) o;
        return Objects.equals(id, user.id) &&
                Objects.equals(username, user.username) &&
                Objects.equals(password, user.password) &&
                Objects.equals(firstName, user.firstName) &&
                Objects.equals(lastName, user.lastName) &&
                Arrays.equals(roles, user.roles) &&
                Objects.equals(phoneNumber, user.phoneNumber) &&
                Objects.equals(mail, user.mail) &&
                Objects.equals(address, user.address) &&
                Objects.equals(city, user.city) &&
                postcode == user.postcode &&
                sex == user.sex;
    }
}
