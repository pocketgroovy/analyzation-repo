package jp.cloudcasting.bijin.portal.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * クライアント DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastPaymentStatementMonthDto {

    private String obfuscatedPaymentId;
    private String profileCode;
    private String name;
    private Date paymentDate;
    private Long sumPaymentAmount;
    private Date registerDatetime;
    private Byte version;
}
