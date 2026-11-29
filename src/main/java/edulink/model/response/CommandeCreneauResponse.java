package edulink.model.response;

import java.util.List;

import edulink.model.entity.event.CreneauReservation;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CommandeCreneauResponse {
    private Long idCommande;
    private List<CreneauReservation> creneauAssociated; 
    private Long idEvenement;
    private String nomEvenement;
}
