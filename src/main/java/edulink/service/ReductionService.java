package edulink.service;

import java.util.List;

import edulink.model.entity.sell.PanierItem;
import edulink.model.entity.user.UserEdulink;
import edulink.model.response.PanierPriceResponse;

public interface ReductionService {
    Boolean spinRouletteReduction(Long idUser);
    Boolean getHasReductionOnNextCommandByUserId(Long idUser);
    double[] checkAndApplyReduction(UserEdulink user, double princeWithoutReduction);
    void resetSpinRouletteReduction(Long idUser);
    PanierPriceResponse getPanierPrice(List<PanierItem> items, String username);
}
