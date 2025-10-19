package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CastDetailAdminDto {
    private Long modelId;
    private String modelName;
    private String lastName;
    private String firstName;
    private String profileCode;
    private Date operationStartDatetime;
    private Date operationEndDatetime;
    private Date workStartDatetime;
    private Date workEndDatetime;
    private Long orderId;
    private Long jobId;
    private String jobName;
    private byte jobType;
    private String jobToken;
    private byte typeId;
    private int countCancel;
    private Date transactionDatetime;
    private int invoiceAmount;
    private int remuneration;
    private int consumptionTaxCost;
    private int matchingCommissionCost;
    private int count;
    private long matchingCommissionFreeCount;
    private Long addFeeTotal;
    private int overMatchingCommissionCost;
    private Byte addSettlementFlag;
    private Boolean isStartCCInvoice;
    private Boolean isCanceled;
}