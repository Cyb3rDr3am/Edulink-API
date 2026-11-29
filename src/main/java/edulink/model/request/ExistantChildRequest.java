package edulink.model.request;

import java.util.List;

import lombok.Data;

@Data
public class ExistantChildRequest {
    private Long userId;
    private List<Long> childrenIds;
}
