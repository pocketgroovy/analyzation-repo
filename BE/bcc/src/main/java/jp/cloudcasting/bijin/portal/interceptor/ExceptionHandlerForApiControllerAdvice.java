package jp.cloudcasting.bijin.portal.interceptor;

import com.google.common.collect.ImmutableMap;

import jp.cloudcasting.bijin.common.exception.*;
import jp.cloudcasting.bijin.portal.exception.BCCHttpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * API 用例外ハンドラ
 */
@ControllerAdvice(annotations = RestController.class)
public class ExceptionHandlerForApiControllerAdvice extends ResponseEntityExceptionHandler {

    /**
     * 例外クラスと HTTP レスポンスステータスのマッピング
     */
    private static final Map<Class, HttpStatus> EXCEPTION_STATUS_MAPPING = ImmutableMap.of(
            BCCEntityConflictException.class, HttpStatus.CONFLICT,
            BCCEntityNotFoundException.class, HttpStatus.NOT_FOUND,
            BCCFormatException.class,         HttpStatus.BAD_REQUEST,
            BCCBadRequestException.class,	HttpStatus.BAD_REQUEST,
            BCCOverlapException.class,      HttpStatus.BAD_REQUEST
    );

    @ExceptionHandler(value = Throwable.class)
    @ResponseBody
    public ResponseEntity<Object> handleAppException(HttpServletRequest request, Throwable ex) {
        return createResponse(getStatus(ex), getMessage(ex), request.getRequestURI());
    }

    private HttpStatus getStatus(Throwable ex) {
        if (ex instanceof BCCHttpException) {
            BCCHttpException httpException = (BCCHttpException) ex;
            return httpException.getStatus();
        }

        if (EXCEPTION_STATUS_MAPPING.containsKey(ex.getClass())) {
            return EXCEPTION_STATUS_MAPPING.get(ex.getClass());
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private String getMessage(Throwable ex) {
        return ex instanceof BCCException
                ? ex.getMessage()
                : "";
    }

    private ResponseEntity<Object> createResponse(HttpStatus status, String message, String path) {
        return new ResponseEntity<>(
                ImmutableMap.of(
                        "timestamp", System.currentTimeMillis(),
                        "status", status.value(),
                        "error", status.getReasonPhrase(),
                        "message", message,
                        "path", path
                ),
                status);
    }
}