package edulink.model.entity.school;

import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import edulink.model.entity.child.Child;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.user.UserEdulink;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreRemove;
import jakarta.persistence.Table;
import lombok.Data;


@Entity(name = "school_class")
@Table(name = "school_class")
@Data
public class SchoolClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="class_name", unique = true)
    private String className;

    @ManyToOne
    @JoinColumn(name = "class_level_id")
    @JsonIgnore
    private ClassLevel classLevel;

    @OneToMany(mappedBy="schoolClass")
    @JsonIgnore
    private Set<Child> students;

    @OneToOne
    @JoinColumn(name = "teacher_id")
    private UserEdulink teacher;

    @ManyToMany(mappedBy = "classesConcerned", fetch = FetchType.EAGER)
    @JsonIgnore
    private Set<Evenement> events;

    @Override
    public int hashCode() {
        return Objects.hash(id, className);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SchoolClass sc = (SchoolClass) o;
        return Objects.equals(id, sc.id) &&
            Objects.equals(className, sc.className);
    }

    @PreRemove
    private void removeSchoolClass() {
        if (this.classLevel != null) {
            this.classLevel.getSchoolClasses().remove(this);
        }
        if (this.students != null) {
            for (Child c : this.students) {
                c.setSchoolClass(null);
            }
        }
    }

    @Override
    public String toString() {
        return "SchoolClass{" +
            "id=" + id +
            ", className='" + className + '\'' +
            (teacher != null ? ", teacher='" + teacher.getFirstName() 
                + " " + teacher.getLastName() + "\'" : "") +
        '}';
    }
}
