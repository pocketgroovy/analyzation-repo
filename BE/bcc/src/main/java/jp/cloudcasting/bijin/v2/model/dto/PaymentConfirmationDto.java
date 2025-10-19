package jp.cloudcasting.bijin.v2.model.dto;

import java.util.Date;
import java.util.List;
import lombok.Data;

@Data
public class PaymentConfirmationDto {

    private Long orderId;
    private String jobToken;
    private Date transactionDatetime;
    private String jobName;
    private Short applicantCount;
    private byte jobType;
    private int count; // settlement_order.count
    private Date workStartDatetime;
    private Date workEndDatetime;
    private byte paymentType;
    private String creditCompanyName;
    private Long totalRemunerationForCast;
    private Long totalSystemUsageFee;
    private Long paymentAmountNotIncludeTax;
    private Long paymentAmountIncludeTax;
    private Integer invoiceAmount;
    private byte accountType; // settlement_order.account_type
    private List<SubscriberPaymentDetailDto> subscribers;
    private Long clientId;
    private Long systemUsageFeeDiscounted;
    private Boolean isStartCCInvoice;
    private Boolean addSettlementFlag;
    private int overMatchingCommissionCost;
    private List<SettlementOrderDetailDto> settlementOrderCancels;
    private List<JobCancelResponseDto> jobCancels;
    private Date lastDateCanCel;
    private int countCancelByCast;
    private int countCancelByClient;
    private Long matchingCommissionFreeCount;
    private Byte increaseType;
    private List<CastPaymentCancelDto> cancelByCastDetails;
    private List<CastPaymentCancelDto> cancelByClientDetails;
    private String clientName;
    private String subdomain;
}
