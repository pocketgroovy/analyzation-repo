package jp.cloudcasting.bijin.v2.error;

import java.nio.charset.StandardCharsets;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientResponseException;

@ControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExceptionHandlerApiControllerAdvice {

    @ExceptionHandler(value = ErrorCodeRuntimeException.class)
    public ResponseEntity<ErrorResponse> handleAppException(ErrorCodeRuntimeException e) {
        ErrorResponse response = new ErrorResponse(e.getCode(), e.getMessage(), toMetadata(e));
        return ResponseEntity.status(response.getErrorCode().getStatus()).body(response);
    }

    private static Object toMetadata(ErrorCodeRuntimeException e) {
        Throwable cause = e.getCause();
        if (cause instanceof RestClientResponseException) {
            return toMetadata((RestClientResponseException) cause);
        }
        return null;
    }

    private static ClientErrorMetadata toMetadata(RestClientResponseException e) {
        String body;
        try {
            body = new String(e.getResponseBodyAsByteArray(), StandardCharsets.UTF_8);
        } catch (Exception ignore) {
            body = null;
        }
        return new ClientErrorMetadata(e.getRawStatusCode(), e.getStatusText(), body);
    }
}
