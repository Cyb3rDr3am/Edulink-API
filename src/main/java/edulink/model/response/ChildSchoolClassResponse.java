package edulink.model.response;

import edulink.model.entity.school.SchoolClass;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class ChildSchoolClassResponse {
    private Long idChild;
    private SchoolClass schoolClass;
    public ChildSchoolClassResponse(Long id, SchoolClass schoolClass) {
        this.idChild = id;
        this.schoolClass = schoolClass;
    }
}
