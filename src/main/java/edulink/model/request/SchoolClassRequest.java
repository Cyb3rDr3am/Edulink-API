package edulink.model.request;

import java.util.List;

import lombok.Data;

@Data
public class SchoolClassRequest {
    private String schoolClassName;
    private String classLevelName;
    private List<Long> listExistantStudents;
    private List<ChildRequest> listNewStudents;
    private Long idTeacher;
}
