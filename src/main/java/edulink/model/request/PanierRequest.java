package edulink.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class PanierRequest {
    long idProduit;
    long idEvenement;
    int quantite;
    @JsonIgnore
    String username;
}
