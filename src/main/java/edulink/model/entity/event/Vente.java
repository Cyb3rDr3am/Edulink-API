package edulink.model.entity.event;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edulink.model.entity.sell.Produit;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor

public class Vente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    boolean venteSeule;
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<Produit> produits = new HashSet<>();
    @OneToOne
    @JoinColumn(name = "evenement_id", nullable = false)
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Evenement evenement;

    @Column(nullable = false)
    LocalDateTime debutVente;
    @Column(nullable = false)
    LocalDateTime finVente;
    @Column(nullable = false)
    LocalDateTime finPaiement;
    public void addProduit(Produit produit) {
        produits.add(produit);
    }

    public Vente(boolean venteSeule, LocalDateTime debutVente, LocalDateTime finVente, LocalDateTime finPaiement) {
        this.venteSeule = venteSeule;
        this.debutVente = debutVente;
        this.finVente = finVente;
        this.finPaiement = finPaiement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vente vente = (Vente) o;
        return id == vente.id &&
                venteSeule == vente.venteSeule &&
                Objects.equals(produits, vente.produits) &&
                Objects.equals(evenement.getId(), vente.evenement.getId()) &&
                Objects.equals(debutVente, vente.debutVente) &&
                Objects.equals(finVente, vente.finVente) &&
                Objects.equals(finPaiement, vente.finPaiement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, venteSeule, produits, debutVente, finVente, finPaiement);
    }
}
