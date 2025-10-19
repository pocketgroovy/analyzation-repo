package jp.cloudcasting.bijin.v2.model.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Builder;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ProductionPaymentStatementDto {
    private Long id;

    private String productionCode;

    private String profileCode;

    private Date paymentDate;

    private Long paymentId;

    private Long paymentAmount;

    private Long withholdingTaxAmount;

    private Long ccServiceUsageFee;

    private String jobToken;

    private String jobName;

    private String userName;

}
