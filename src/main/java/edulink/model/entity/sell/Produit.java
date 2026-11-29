package edulink.model.entity.sell;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edulink.model.entity.event.Vente;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.*;

import java.sql.Blob;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@FilterDef(name="softDeleteFilter", parameters=@ParamDef(name="isDeleted", type=Boolean.class))
@Filter(name="softDeleteFilter", condition="is_deleted = :isDeleted")
@SQLDelete(sql = "UPDATE produit SET is_deleted = true WHERE id = ?", check = ResultCheckStyle.COUNT)
@NoArgsConstructor
@EqualsAndHashCode
public class Produit {
    @JsonIgnore
    @Column(name = "is_deleted")
    private boolean isDeleted = false;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;
    @Column(nullable = false,length = 30)
    @Size(min = 1, max = 30, message = "Le nom doit être compris entre 1 et 30 caractères")
    @NotNull(message = "Le nom est obligatoire")
    private String nom;
    @Column(nullable = true,length = 255)
    @Size(max = 255, message = "La description doit être inférieure à 255 caractères")
    private String description;
    @Column(nullable = false)
    @Min(value = 0, message = "Le prix doit être supérieur à 0")
    private Double prix;
    @JsonIgnore
    private String image;

    public Produit(Double prix, String nom, String description) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
    }
}
