package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CastPaymentStatementDetailPageDto {

    private String jobName;
    private Long paymentAmount;
    private Long withholdingTaxAmount;
    private Long ccServiceUsageFee;
    private String jobId;
    private Byte version;

    public CastPaymentStatementDetailPageDto() { }

    public CastPaymentStatementDetailPageDto(
            String jobName,
            Long paymentAmount,
            Long withholdingTaxAmount,
            Long ccServiceUsageFee,
            Long jobId,
            Byte jobType,
            Byte version
    ) {
        this.jobName = jobName;
        this.paymentAmount = paymentAmount;
        this.withholdingTaxAmount = withholdingTaxAmount;
        this.ccServiceUsageFee = ccServiceUsageFee;
        this.jobId = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
        this.version = version;
    }

}
