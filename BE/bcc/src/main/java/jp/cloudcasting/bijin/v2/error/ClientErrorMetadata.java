package jp.cloudcasting.bijin.v2.error;

import lombok.Value;

@Value
public class ClientErrorMetadata {

    int statusCode;
    String statusText;
    String body;
}
