package edulink.model.entity.sell;

import edulink.model.entity.event.Evenement;
import edulink.model.entity.user.UserEdulink;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Evenement evenement;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id")
    private List<CommandeItem> commandeItems = new ArrayList<>();
    private boolean paid = false;
    private boolean delivered = false;
    @ManyToOne
    private UserEdulink user;

    /*** Variables liées au bon de réduction */
    private double reductionValue;
    private double commandPrice; // Inclus le bon de réduction

    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    @PrePersist
    protected void onCreate() {
      createdDate = LocalDateTime.now();
    }
  
    @PreUpdate
    protected void onUpdate() {
      updatedDate = LocalDateTime.now();
    }
}