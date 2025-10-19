package jp.cloudcasting.bijin.v2.error;

import lombok.Value;

@Value
public class ErrorResponse {

    ErrorCode errorCode;
    String message;
    Object metadata;
}
