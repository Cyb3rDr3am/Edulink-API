package edulink.model.request;

import java.time.LocalDateTime;
import java.util.List;

import edulink.model.entity.event.CreneauReservation;
import lombok.Data;
import lombok.ToString;

/***
 * Objet utilisé dans la création d'un événement à partir d'un preset
 * pour personnaliser les champs (nom, description, dates, créneaux et classes)
 */

@Data
@ToString
public class CreateEvenementFromPresetFieldsRequest {
    private String nom;
    private String description;
    private LocalDateTime beginDate;
    private LocalDateTime endDate;
    private LocalDateTime debutVente;
    private LocalDateTime finVente;
    private LocalDateTime finPaiement;
    private List<CreneauReservation> creneaux;
    private List<Long> schoolClassesIds;
}
