package edulink.model.response;

import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class PanierPriceResponse {
    private double priceWithoutReduction;
    private double valueReduction;
    private double priceWithReduction;
}
