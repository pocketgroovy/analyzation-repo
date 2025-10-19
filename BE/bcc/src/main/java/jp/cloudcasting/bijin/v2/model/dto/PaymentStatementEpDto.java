package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

import java.util.Date;

@Data
public class PaymentStatementEpDto {
    private String productionCode;
    private Date paymentDate;
    private String obfuscatedPaymentId;
}
