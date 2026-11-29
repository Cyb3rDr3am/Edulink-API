package edulink.utility;

import jakarta.validation.ConstraintViolation;
import lombok.Data;

import java.util.Set;
import java.util.stream.Collectors;

@Data
public class Result {

    public Result(String message) {
        this.success = true;
        this.message = message;
    }

    public Result(Set<? extends ConstraintViolation<?>> violations) {
        this.success = false;
        this.message = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
    }

    private final String message;
    private final boolean success;

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

}