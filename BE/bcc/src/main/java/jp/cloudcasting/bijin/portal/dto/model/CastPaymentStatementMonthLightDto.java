package jp.cloudcasting.bijin.portal.dto.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * モデル DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastPaymentStatementMonthLightDto {
    private Long id;
    private String paymentToken;
    private String profileCode;
    private Date paymentDate;
    private Byte version;
}