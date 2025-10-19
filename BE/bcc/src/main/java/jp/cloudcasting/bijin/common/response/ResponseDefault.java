package jp.cloudcasting.bijin.common.response;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class ResponseDefault {

    HttpStatus status = HttpStatus.OK;
    String message = "Success!";

    public ResponseEntity<BaseResponseDto> response() {
        return new ResponseEntity(new BaseResponseDto( message, null), status);
    }

    public ResponseEntity<BaseResponseDto> response(Object obj) {
        return new ResponseEntity(new BaseResponseDto(message, obj),status);
    }

    public ResponseEntity<BaseResponseDto> response(String message, Object obj) {
        return new ResponseEntity(new BaseResponseDto(message, obj), status);
    }

    public ResponseEntity<BaseResponseDto> response(HttpStatus status, String message, Object obj) {
        return new ResponseEntity(new BaseResponseDto(message, obj), status);
    }
}
