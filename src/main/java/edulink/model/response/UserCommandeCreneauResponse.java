package edulink.model.response;


import edulink.model.entity.event.CreneauReservation;
import edulink.model.entity.user.UserEdulink;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UserCommandeCreneauResponse {
    private Long idCommande;
    private CreneauReservation creneauAssociated; 
    private Long idEvenement;
    private String nomEvenement;
    private UserEdulink userEdulink;

    public UserCommandeCreneauResponse(Long idCommande, CreneauReservation creneauAssociated, Long idEvenement, String nomEvenement, UserEdulink userEdulink) {
        this.idCommande = idCommande;
        this.creneauAssociated = creneauAssociated;
        this.idEvenement = idEvenement;
        this.nomEvenement = nomEvenement;
        this.userEdulink = userEdulink;
    }
}
