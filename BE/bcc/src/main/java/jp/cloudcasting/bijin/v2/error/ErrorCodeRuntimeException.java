package jp.cloudcasting.bijin.v2.error;

import lombok.Getter;

@Getter
public class ErrorCodeRuntimeException extends RuntimeException {

    private final ErrorCode code;

    ErrorCodeRuntimeException(ErrorCode code) {
        this.code = code;
    }

    ErrorCodeRuntimeException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    ErrorCodeRuntimeException(ErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    ErrorCodeRuntimeException(ErrorCode code, Throwable cause) {
        super(cause);
        this.code = code;
    }
}
