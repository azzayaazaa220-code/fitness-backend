package mn.fitness.fitnessbackend.member;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(assignableTypes = MemberController.class)
public class MemberApiExceptionHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(MemberApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() == null
                                ? "Invalid value"
                                : error.getDefaultMessage(),
                        (first, ignored) -> first,
                        LinkedHashMap::new
                ));

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                Map.of("fieldErrors", fieldErrors)
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleUnreadableRequest(
            HttpServletRequest request) {
        LOGGER.warn("Invalid member request body for {} {}",
                request.getMethod(), request.getRequestURI());
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request body is invalid or contains unsupported field values",
                Map.of()
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatusException(
            ResponseStatusException exception) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
        String error = status == null ? "Request failed" : status.getReasonPhrase();
        String message = exception.getReason() == null
                ? error
                : exception.getReason();

        return errorResponse(status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status,
                message, Map.of());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> handlePersistenceFailure(
            DataAccessException exception,
            HttpServletRequest request) {
        LOGGER.error("Member persistence failure for {} {}",
                request.getMethod(), request.getRequestURI(), exception);
        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Member data could not be read or saved",
                Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpectedFailure(
            Exception exception,
            HttpServletRequest request) {
        LOGGER.error("Unexpected member API failure for {} {}",
                request.getMethod(), request.getRequestURI(), exception);
        return errorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected server error occurred",
                Map.of()
        );
    }

    private ResponseEntity<Map<String, Object>> errorResponse(
            HttpStatus status,
            String message,
            Map<String, Object> additionalFields) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        body.putAll(additionalFields);
        return ResponseEntity.status(status).body(body);
    }
}
