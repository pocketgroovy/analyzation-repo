package jp.cloudcasting.bijin.v2.model.dto;

import java.io.Serializable;
import java.util.Date;
import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SettlementOrderDetailDto implements Serializable {

    private Long id;
    private Integer invoiceAmount;
    private Integer remuneration;
    private Integer consumptionTaxCost;
    private Integer sonyPaymentCost;
    private Integer matchingCommissionCost;
    private Integer count;
    private Date registerDatetime;
    private String creditCompanyName;
    private byte accountType;
    private byte paymentType;
    private Date transactionDatetime;
    private String remarks;
    private long matchingCommissionFreeCount;
    private Long addFeeTotal;
    private int overMatchingCommissionCost;
    private boolean addSettlementFlag;
    private Byte cancelType;
    private Integer cancelRate;
    private Date cancelDate;
    private String cancelReason;
    private String jobToken;
    private String companyName;
    private String jobName;
    private String issueNumber;
    private int invoiceType;
    private Long clientId;
    private Byte increaseType;

    public SettlementOrderDetailDto(SettlementOrder settlementOrder) {
        this.id = settlementOrder.getOrderId();
        this.invoiceAmount = settlementOrder.getInvoiceAmount();
        this.remuneration = settlementOrder.getRemuneration();
        this.consumptionTaxCost = settlementOrder.getConsumptionTaxCost();
        this.sonyPaymentCost = settlementOrder.getSonyPaymentCost();
        this.matchingCommissionCost = settlementOrder.getMatchingCommissionCost();
        this.count = settlementOrder.getCount();
        this.registerDatetime = settlementOrder.getRegisterDatetime();
        this.creditCompanyName = settlementOrder.getCreditCompanyName();
        this.accountType = settlementOrder.getAccountType();
        this.paymentType = settlementOrder.getPaymentType();
        this.transactionDatetime = settlementOrder.getTransactionDatetime();
        this.remarks = settlementOrder.getRemarks();
        this.matchingCommissionFreeCount = settlementOrder.getMatchingCommissionFreeCount();
        this.addFeeTotal = settlementOrder.getAddFeeTotal();
        this.overMatchingCommissionCost = settlementOrder.getOverMatchingCommissionCost();
        this.addSettlementFlag = settlementOrder.getAddSettlementFlag();
        this.invoiceType = 0;
        this.increaseType = settlementOrder.getIncreaseType();
    }
}
