package edulink.utility;

import io.vertx.ext.web.handler.HttpException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;

import java.net.HttpURLConnection;
import java.util.Set;

public class Validator {
    public static <T> Result validate(T object) {
        try {
            jakarta.validation.Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
            Set<ConstraintViolation<T>> violations = validator.validate(object);
            if (!violations.isEmpty()) {
                return new Result(violations);
            }
            return null;
        } catch (Exception e) {
            throw new HttpException(HttpURLConnection.HTTP_INTERNAL_ERROR, e.getMessage());
        }
    }
}
