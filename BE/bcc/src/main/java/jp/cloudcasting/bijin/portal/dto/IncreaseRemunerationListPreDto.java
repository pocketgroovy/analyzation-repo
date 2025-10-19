package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import lombok.Data;
import lombok.ToString;

/**
 * 増額管理 DTO
 */
@Data
//@AllArgsConstructor
@ToString
public class IncreaseRemunerationListPreDto {
    private long id;
    private long subscriberId;
    private long offerId;
    private byte increaseType;
    private int addFee;
    private String increaseCondition;
    private boolean increaseFlag;
    private byte castAcknowledgmentFlag;
    private byte adminApprovalFlag;
    private byte completeSettlementFlag;
    private byte paymentTiming;
    private Timestamp created;


    public IncreaseRemunerationListPreDto(
            long id,
            long subscriberId,
            long offerId,
            byte increaseType,
            int addFee,
            String increaseCondition,
            boolean increaseFlag,
            byte castAcknowledgmentFlag,
            byte adminApprovalFlag,
            byte completeSettlementFlag,
            byte paymentTiming,
            Timestamp created
            ){
        this.id = id;
        this.subscriberId = subscriberId;
        this.offerId = offerId;
        this.increaseType = increaseType;
        this.addFee = addFee;
        this.increaseCondition = increaseCondition;
        this.increaseFlag = increaseFlag;
        this.castAcknowledgmentFlag = castAcknowledgmentFlag;
        this.adminApprovalFlag = adminApprovalFlag;
        this.completeSettlementFlag = completeSettlementFlag;
        this.paymentTiming = paymentTiming;
        this.created = created;
    }
}
