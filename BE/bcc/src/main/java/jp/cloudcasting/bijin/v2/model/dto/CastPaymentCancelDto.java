package jp.cloudcasting.bijin.v2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CastPaymentCancelDto {
    private String name;
    private String profileCode;
}
