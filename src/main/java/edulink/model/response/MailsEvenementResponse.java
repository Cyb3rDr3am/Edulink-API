package edulink.model.response;

import java.util.List;

import edulink.model.entity.event.Evenement;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class MailsEvenementResponse {
    private List<String> mails;
    private Evenement evenement;
}
