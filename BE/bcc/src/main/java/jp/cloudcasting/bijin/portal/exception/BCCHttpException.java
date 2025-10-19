package jp.cloudcasting.bijin.portal.exception;

import jp.cloudcasting.bijin.common.exception.BCCException;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

@Getter
public class BCCHttpException extends BCCException {

    private HttpStatus status;

    public BCCHttpException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public BCCHttpException(HttpClientErrorException e) {
        this(e.getStatusCode(), e.getMessage());
    }
}