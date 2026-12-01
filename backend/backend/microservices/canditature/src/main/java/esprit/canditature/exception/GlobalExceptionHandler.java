package esprit.canditature.exception;
import esprit.canditature.feignClient.RemoteServiceUnavailableException;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(
            ResourceNotFoundException ex,
            HttpServletRequest req) {

        return body(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> remoteNotFound(
            FeignException.NotFound ex,
            HttpServletRequest req) {

        return body(
                HttpStatus.NOT_FOUND,
                "Le candidat ou le job demandé n'existe pas dans son microservice.",
                req
        );
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> conflict(
            ConflictException ex,
            HttpServletRequest req) {

        return body(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integrity(
            DataIntegrityViolationException ex,
            HttpServletRequest req) {

        return body(
                HttpStatus.CONFLICT,
                "Une candidature existe déjà pour ce candidat et ce job.",
                req
        );
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> decode(
            DecodeException ex,
            HttpServletRequest req) {

        return body(
                HttpStatus.BAD_GATEWAY,
                "Réponse JSON illisible reçue depuis un microservice distant.",
                req
        );
    }

    @ExceptionHandler({
            RetryableException.class,
            FeignException.ServiceUnavailable.class
    })
    public ResponseEntity<Map<String, Object>> unavailable(
            RuntimeException ex,
            HttpServletRequest req) {

        return body(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Un microservice distant est indisponible. Vérifiez Eureka et son état.",
                req
        );
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> remoteError(
            FeignException ex,
            HttpServletRequest req) {

        HttpStatus status = ex.status() == 503
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_GATEWAY;

        return body(
                status,
                "Erreur de communication avec un microservice distant (HTTP "
                        + ex.status() + ").",
                req
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(
            MethodArgumentNotValidException ex,
            HttpServletRequest req) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return body(HttpStatus.BAD_REQUEST, message, req);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, Object>> badRequest(
            Exception ex,
            HttpServletRequest req) {

        String message = ex instanceof IllegalArgumentException
                ? ex.getMessage()
                : "Requête invalide ou date au format incorrect (yyyy-MM-dd).";

        return body(HttpStatus.BAD_REQUEST, message, req);
    }

    private ResponseEntity<Map<String, Object>> body(
            HttpStatus status,
            String message,
            HttpServletRequest req) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("timestamp", LocalDateTime.now());
        result.put("status", status.value());
        result.put("error", status.getReasonPhrase());
        result.put("message", message);
        result.put("path", req.getRequestURI());

        return ResponseEntity.status(status).body(result);
    }
    @ExceptionHandler(RemoteServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> remoteUnavailable(
            RemoteServiceUnavailableException ex,
            HttpServletRequest req) {

        return body(
                HttpStatus.SERVICE_UNAVAILABLE,
                ex.getMessage(),
                req
        );
    }
}