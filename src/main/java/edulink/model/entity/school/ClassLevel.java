package edulink.model.entity.school;

import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity(name="class_level")
@Table(name="class_level")
@Data
public class ClassLevel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="level_name", unique = true)
    private String levelName;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "class_level_id")
    @JsonIgnore
    // Propriétaire de la relation
    private Set<SchoolClass> schoolClasses;

    @Override
    public int hashCode() {
        return Objects.hash(id, levelName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClassLevel cl = (ClassLevel) o;
        return Objects.equals(id, cl.id) &&
            Objects.equals(levelName, cl.levelName);
    }

    @Override
    public String toString() {
        return "ClassLevel{" +
            "id=" + this.id +
            ", levelName='" + this.levelName + '\'' +
        '}';
    }
}
