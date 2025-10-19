package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import jp.cloudcasting.bijin.common.entity.SettlementOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SettlementClientOrderDto {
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
    //ソニペ手数料
    private Integer sonyPaymentCost;
    //マッチング手数料
    private Integer matchingCommissionCost;
    //決済人数
    private Integer count;
    //システム手数料無料人数
    private Integer matchingCommissionFreeCount;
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
    //小計
    private Integer subtotal;
    //稼働日
    private Date workDay; 
    //稼働終了日
    private Date workEndDay; 
    //未承認/承認
    private int settlementStatus;
    //完了済み
    private boolean isComplete;
    //評価済みのキャスト数
    private long evaluationCount;

    private Long addFeeTotal;
    
    private int overMatchingCommissionCost;

    private Integer addSettlementFeeTotal;

    private Integer addSettlementInvoiceTotal;

    private boolean addSettlementFlag;
}
