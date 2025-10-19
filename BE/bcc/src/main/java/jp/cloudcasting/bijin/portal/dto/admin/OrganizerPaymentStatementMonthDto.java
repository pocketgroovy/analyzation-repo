package jp.cloudcasting.bijin.portal.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class OrganizerPaymentStatementMonthDto {

    private Long id;
    private String productionName;
    private String productionCode;
    private Date paymentDateInMillis;
    private Long sumPaymentAmount;
    private Date createAtInMillis;
}
