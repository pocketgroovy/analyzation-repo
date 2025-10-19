package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SettlementOrderDto {
    //決済ID
    private Long id;
    //企業名
    private String companyName;
    //決済案件ID
    private JobDto job;
    //決済オファーID
    private OfferDto offer;
    //決済金額
    private Integer invoiceAmount;
    //ギャラ
    private Integer remuneration;
    //消費税
    private Integer consumptionTaxCost;
    //TODO:源泉合計(現在未使用)
//    private Integer taxWithHoldingCost;
    //ソニペ手数料
    private Integer sonyPaymentCost;
    //マッチング手数料
    private Integer matchingCommissionCost;
    //決済人数
    private Integer count;
    //登録日時
    private Date registerDatetime;
    //ステータス
    private byte status;
    //備考
    private String statusText;
    //クレジット会社
    private String creditCompanyName;
    //アカウントタイプ
    private byte accountType;
    //支払いタイプ
    private byte paymentType;
    //取引日時
    private Date transactionDatetime;
    //【運営用】決済情報メモ
    private String remarks;
    /**
     * 計算
     * @param settlementOrder
     */
    //小計
    private Integer subtotal;

    private byte reportFlag;

    private long matchingCommissionFreeCount;

    private Long addFeeTotal;

    private int overMatchingCommissionCost;

    private Integer addFee;
    private String increaseCondition;
    private Integer jobType;
    private Long subscriberId;
    private boolean addSettlementFlag;

    //消費税率
    private String consumptionTax;

    private Byte increaseType;

    public SettlementOrderDto(SettlementOrder settlementOrder){
        this(
                settlementOrder.getOrderId(),
                getUserCompanyName(settlementOrder),
                settlementOrder.getJob() != null ? new JobDto(settlementOrder.getJob()) : null,
                settlementOrder.getOffer() != null ? new OfferDto(settlementOrder.getOffer()) : null,
                settlementOrder.getInvoiceAmount(),
                settlementOrder.getRemuneration(),
                settlementOrder.getConsumptionTaxCost(),
//                settlementOrder.getTaxWithHoldingCost(),
                settlementOrder.getSonyPaymentCost(),
                settlementOrder.getMatchingCommissionCost(),
                settlementOrder.getCount(),
                settlementOrder.getRegisterDatetime(),
                settlementOrder.getStatus(),
                settlementOrder.getStatusText(),
                settlementOrder.getCreditCompanyName(),
                settlementOrder.getAccountType(),
                settlementOrder.getPaymentType(),
                settlementOrder.getTransactionDatetime(),
                settlementOrder.getRemarks(),
                null,
                settlementOrder.getJob().getReportFlag(),
                settlementOrder.getMatchingCommissionFreeCount(),
                settlementOrder.getAddFeeTotal(),
                settlementOrder.getOverMatchingCommissionCost(),
                null,
                null,
                null,
                null,
                settlementOrder.getAddSettlementFlag(),
                null,
                settlementOrder.getIncreaseType()
        );
    }

    private static String getUserCompanyName(SettlementOrder settlementOrder){
        if(settlementOrder.getJob() != null){
            if(settlementOrder.getJob().getClient() != null){
                return settlementOrder.getJob().getClient().getUser().getName();
            }

        }else{
            if(settlementOrder.getOffer().getUserBySubmitterId() != null){
            	return settlementOrder.getOffer().getUserBySubmitterId().getName();
            }
        }
        return "";
    }



}