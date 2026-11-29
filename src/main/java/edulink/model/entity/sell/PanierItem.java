package edulink.model.entity.sell;


import com.fasterxml.jackson.annotation.JsonIgnore;
import edulink.model.entity.child.Child;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.user.UserEdulink;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Data
public class PanierItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Evenement evenement;
    @ManyToOne
    private Produit produit;
    @Min(value = 1, message = "La quantité doit être supérieure à 0")
    private int quantite;
    @ManyToOne
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private UserEdulink user;

    public PanierItem() {
    }
    public PanierItem(Evenement evenement, Produit produit, int quantite) {
        this.evenement = evenement;
        this.produit = produit;
        this.quantite = quantite;
    }
}
