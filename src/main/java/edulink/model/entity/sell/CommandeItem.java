package edulink.model.entity.sell;

import edulink.model.entity.child.Child;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class CommandeItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Produit produit;
    private int quantite;
    private Double priceAtPurchase;
    public CommandeItem() {
    }
    public CommandeItem(Produit produit, int quantite, Double priceAtPurchase) {
        this.produit = produit;
        this.quantite = quantite;
        this.priceAtPurchase = priceAtPurchase;
    }
}
