package edulink.model.response;

import edulink.model.entity.sell.Commande;
import edulink.model.entity.user.UserEdulink;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UserCommandeNotPaid {
    private String nomEvenement;
    private UserEdulink userEdulink;
    private Commande commande;

    public UserCommandeNotPaid(String nomEvenement, UserEdulink userEdulink, Commande commande) {
        this.nomEvenement = nomEvenement;
        this.userEdulink = userEdulink;
        this.commande = commande;
    }
}
