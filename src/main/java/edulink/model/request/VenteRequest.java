package edulink.model.request;

import edulink.model.entity.event.Vente;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class VenteRequest {
    private List<Long> produitsId = new ArrayList<>();
    private boolean estVenteSeule;
    private LocalDateTime debutVente;
    private LocalDateTime finVente;
    private LocalDateTime finPaiement;
    public Vente toVente() {
        Vente vente = new Vente();
        vente.setVenteSeule(estVenteSeule);
        vente.setDebutVente(debutVente);
        vente.setFinVente(finVente);
        vente.setFinPaiement(finPaiement);
        return vente;
    }
}
