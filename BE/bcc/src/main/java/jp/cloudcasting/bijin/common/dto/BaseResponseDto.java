package jp.cloudcasting.bijin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class BaseResponseDto {
    private String message;
    private Object data;

    private int status;

    public BaseResponseDto(Object data) {
        this.data = data;
    }

    public BaseResponseDto(int status, String message) {
        this.message = message;
        this.status = status;
        this.data = null;
    }

    public BaseResponseDto(int status, String message, Object data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public BaseResponseDto(String message, Object data) {
        this.status = 200;
        this.message = message;
        this.data = data;
    }
}

