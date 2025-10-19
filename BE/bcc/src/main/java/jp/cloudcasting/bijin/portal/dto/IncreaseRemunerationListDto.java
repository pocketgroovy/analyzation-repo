package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.Objects;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import lombok.Data;
import lombok.ToString;

/**
 * 増額管理 DTO
 */
@Data
//@AllArgsConstructor
@ToString
public class IncreaseRemunerationListDto {
    private long id;
    private SubscriberDto subscriber;
    private ClientDto client;
    private String increaseType;
    private int addFee;
    private String increaseCondition;
    private boolean increaseFlag;
    private byte castAcknowledgmentFlag;
    private byte adminApprovalFlag;
    private byte completeSettlementFlag;
    private byte paymentTiming;
    private Timestamp created;


    public IncreaseRemunerationListDto(IncreaseRemuneration increaseRemuneration) {
        this(
                increaseRemuneration.getId(),
                increaseRemuneration.getSubscriber(),
                increaseRemuneration.getOffer(),
                increaseRemuneration.getIncreaseType(),
                increaseRemuneration.getAddFee(),
                increaseRemuneration.getIncreaseCondition(),
                increaseRemuneration.isIncreaseFlag(),
                increaseRemuneration.getCastAcknowledgmentFlag(),
                increaseRemuneration.getAdminApprovalFlag(),
                increaseRemuneration.getCompleteSettlementFlag(),
                increaseRemuneration.getPaymentTiming(),
                increaseRemuneration.getCreated()
            );
    }
    
    public IncreaseRemunerationListDto(
            long id,
            Subscriber subscriber,
            Offer offer,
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
        if(subscriber != null){
            this.subscriber = new SubscriberDto(subscriber);
            this.client = new ClientDto(subscriber.getJob().getClient());
        }else{
            this.subscriber = new SubscriberDto(offer);
            this.client = new ClientDto(offer.getJob().getClient());
        }
        this.addFee = addFee;
        this.increaseCondition = increaseCondition;
        this.increaseFlag = increaseFlag;
        this.castAcknowledgmentFlag = castAcknowledgmentFlag;
        this.adminApprovalFlag = adminApprovalFlag;
        this.completeSettlementFlag = completeSettlementFlag;
        this.paymentTiming = paymentTiming;
        this.created = created;
    }

    public IncreaseRemunerationListDto(
            long id,
            Subscriber subscriber,
            Offer offer,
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
        if (Objects.isNull(subscriber)) {
            this.subscriber = new SubscriberDto(offer);
            this.client = new ClientDto(offer.getJob().getClient());
        } else {
            this.subscriber = new SubscriberDto(subscriber);
            this.client = new ClientDto(subscriber.getJob().getClient());
        }
        this.increaseType = IncreaseRemunerationType.getTypeText(increaseType);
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
