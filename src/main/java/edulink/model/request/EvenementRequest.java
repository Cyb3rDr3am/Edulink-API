package edulink.model.request;

import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.event.Evenement;
import edulink.model.entity.event.Vente;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class EvenementRequest {
    private String nom;
    private LocalDateTime beginDate;
    private LocalDateTime endDate;
    private String description;
    private VenteRequest vente;
    private List<CreneauReservation> creneaux = new ArrayList<>();
    public Evenement toEvenement() {
        Evenement evenement = new Evenement();
        evenement.setNom(nom);
        evenement.setBeginDate(beginDate);
        evenement.setEndDate(endDate);
        evenement.setDescription(description);
        evenement.setVente(vente == null ? new Vente() : vente.toVente());
        evenement.setCreneaux(creneaux);
        return evenement;
    }
}
