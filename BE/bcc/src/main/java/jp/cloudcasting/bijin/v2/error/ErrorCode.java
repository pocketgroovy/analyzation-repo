package jp.cloudcasting.bijin.v2.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST),
    BANKCODE_CLIENT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    INVOICE_CLIENT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    BANK_NOT_EXIST(HttpStatus.INTERNAL_SERVER_ERROR),
    BRANCH_NOT_EXIST(HttpStatus.INTERNAL_SERVER_ERROR),
    MODEL_NOT_EXITS(HttpStatus.INTERNAL_SERVER_ERROR),
    JOB_CAN_NOT_CANCEL(HttpStatus.INTERNAL_SERVER_ERROR),
    JOB_CAN_NOT_APPROVE(HttpStatus.INTERNAL_SERVER_ERROR),
    JOB_NOT_FOUND(HttpStatus.INTERNAL_SERVER_ERROR), // MH-0058,0059
    JOB_NOT_PAID(HttpStatus.INTERNAL_SERVER_ERROR),
    PROFILE_CODE_NOT_EXIST(HttpStatus.INTERNAL_SERVER_ERROR),
    PROFILE_CODE_NOT_EXIST_IN_JOB(HttpStatus.INTERNAL_SERVER_ERROR),
    PROFILE_CODE_IS_APPROVE(HttpStatus.INTERNAL_SERVER_ERROR),
    PROFILE_CODE_IS_WAIT(HttpStatus.INTERNAL_SERVER_ERROR),
    AMOUNT_IS_NULL(HttpStatus.INTERNAL_SERVER_ERROR),
    JOB_START_DATE_INVALID(HttpStatus.INTERNAL_SERVER_ERROR),
    NON_CAST_IN_JOB(HttpStatus.INTERNAL_SERVER_ERROR),
    CAN_NOT_SEND_MESSAGE_WHEN_JOB_CANCEL(HttpStatus.INTERNAL_SERVER_ERROR),
    CAN_NOT_INCREASE_REMUNERATION_WHEN_JOB_CANCEL(HttpStatus.INTERNAL_SERVER_ERROR),
    CAN_NOT_REPORT_COMPLETE_WHEN_JOB_CANCEL(HttpStatus.INTERNAL_SERVER_ERROR),
    REQUEST_CANCEL_REJECTED(HttpStatus.INTERNAL_SERVER_ERROR),
    REQUEST_CANCEL_APPROVED(HttpStatus.INTERNAL_SERVER_ERROR),
    REQUEST_CANCEL_CANNOT_UPDATE(HttpStatus.INTERNAL_SERVER_ERROR),
    SONY_PAYMENT_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    CLIENT_NOT_EXIST_IN_JOB(HttpStatus.INTERNAL_SERVER_ERROR),
    CSV_HAS_WRONG_CAPACITY(HttpStatus.BAD_REQUEST),
    CSV_HAS_WRONG_ENCODING(HttpStatus.BAD_REQUEST),
    CSV_HAS_WRONG_FILE_FORMAT(HttpStatus.BAD_REQUEST),
    CSV_HAS_NO_DATA(HttpStatus.BAD_REQUEST),
    CSV_COLUMN_HEADER_HAS_WRONG_NUMBER(HttpStatus.BAD_REQUEST),
    CSV_COLUMN_HEADER_HAS_WRONG_NAME_FORMAT(HttpStatus.BAD_REQUEST),
    NUMBER_OF_DATA_FIELDS_DOES_NOT_MATCH_NUMBER_OF_HEADERS(HttpStatus.BAD_REQUEST);

    private final HttpStatus status;

    public ErrorCodeRuntimeException asException() {
        return new ErrorCodeRuntimeException(this);
    }

    public ErrorCodeRuntimeException asException(String message) {
        return new ErrorCodeRuntimeException(this, message);
    }

    public ErrorCodeRuntimeException asException(String message, Throwable cause) {
        return new ErrorCodeRuntimeException(this, message, cause);
    }

    public ErrorCodeRuntimeException asException(Throwable cause) {
        return new ErrorCodeRuntimeException(this, cause);
    }
}
