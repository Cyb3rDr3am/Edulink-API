package edulink.model.entity.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

@Data
@Entity
@NoArgsConstructor
public class CreneauReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;
    @Column(nullable = false)
    LocalDateTime beginDate;
    @Column(nullable = false)
    LocalDateTime endDate;
    @Column(nullable = false)
    String lieu;
    @ManyToOne
    @JoinColumn(name = "evenement_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    Evenement evenement;
    public CreneauReservation(LocalDateTime beginDate, LocalDateTime endDate, String lieu) {
        this.beginDate = beginDate;
        this.endDate = endDate;
        this.lieu = lieu;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CreneauReservation creneauReservation = (CreneauReservation) o;
        return id == creneauReservation.id &&
                Objects.equals(beginDate, creneauReservation.beginDate) &&
                Objects.equals(endDate, creneauReservation.endDate) &&
                Objects.equals(lieu, creneauReservation.lieu) &&
                evenement.getId() == creneauReservation.evenement.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, beginDate, endDate, lieu);
    }
}
