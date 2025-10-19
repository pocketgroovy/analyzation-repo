package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import org.thymeleaf.util.ListUtils;

import jp.cloudcasting.bijin.common.entity.Message;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MessageDto {
	private Long id;
	private Long subscriberId;
	private Long offerId;
	private String offerName;
	private String submitterName;
	private Byte offerStatus;
	private Byte subscriberStatus;
	private String subscriberLastName;
	private String subscriberFirstName;
	private String subscriberNickname;
	private Long jobId;
	private String jobName;
	private String clientName;
	private Long clientId;
	private String clientToken;
	private String clientIcon;
    private long senderId;
    private byte senderType;
    private Date senderDatetime;
    private long receiverId;
    private byte receiverType;
    private String message;
    private boolean readFlg;
    private String img;
    private Byte clientPaymentType;
    private Byte clientAccountType;
    private Byte settlementOrderStatus;
    private Integer addFee;
    private String increaseCondition;
    private Byte castAcknowledgmentFlag;
    private Byte adminApprovalFlag;
    private Byte completeSettlementFlag;
    private Byte offerType;
    private Byte paymentTiming;
    private String messageDesignCode;
    private Long increaseRemunerationMessageId;
    private String fileName;
    private Byte increaseType;
	
	public MessageDto(Message message) {
		
		this(
				message.getId(),
				message.getSubscriber() == null ? null : message.getSubscriber().getId(),
				message.getOffer() == null ? null : message.getOffer().getId(),
				message.getOffer() == null ? null : message.getOffer().getName(),
				message.getOffer() == null ? null : message.getOffer().getUserBySubmitterId().getName(),
				message.getOffer() == null ? null : message.getOffer().getStatus(),
				message.getSubscriber() == null ? null : message.getSubscriber().getSubscriberStatus(),
				message.getSubscriber() == null ? null : message.getSubscriber().getLastName(),
				message.getSubscriber() == null ? null : message.getSubscriber().getFirstName(),
				message.getSubscriber() == null ? null : message.getSubscriber().getNickname(),
				message.getSubscriber() == null ? null : message.getSubscriber().getJob().getId(),
				message.getSubscriber() == null ? null : message.getSubscriber().getJob().getJobName(),
				message.getSubscriber() == null ? message.getOffer() == null ? null : message.getOffer().getJob().getClientName() : message.getSubscriber().getJob().getClientName(),
				message.getSubscriber() == null ? message.getOffer() == null ? null : message.getOffer().getJob().getClient().getUserId() : message.getSubscriber().getJob().getClient().getUserId(),
				message.getSubscriber() == null ? message.getOffer() == null ? null : message.getOffer().getJob().getClient().getUser().getToken() : message.getSubscriber().getJob().getClient().getUser().getToken(),
				message.getSubscriber() == null ? message.getOffer() == null ? null : message.getOffer().getJob().getClient().getIcon() : message.getSubscriber().getJob().getClient().getIcon(),
				message.getSenderId(),
				message.getSenderType(),
				message.getSenderDatetime(),
				message.getReceiverId(),
				message.getReceiverType(),
				message.getMessage(),
				message.isReadFlg(),
				message.getImg(),
				message.getOffer() != null && message.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? message.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getPaymentType() : (message.getSubscriber() != null && message.getSubscriber().getJob().getClient().getSettlement() != null) ? message.getSubscriber().getJob().getClient().getSettlement().getPaymentType() : null,
				message.getOffer() != null && message.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? message.getOffer().getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : (message.getSubscriber() != null && message.getSubscriber().getJob().getClient().getSettlement() != null) ? message.getSubscriber().getJob().getClient().getSettlement().getAccountType() : null,
				message.getOffer() != null && message.getOffer().getSettlementOrder() != null ? message.getOffer().getSettlementOrder().getStatus() : null,
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getAddFee(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getIncreaseCondition(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getCastAcknowledgmentFlag(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getAdminApprovalFlag(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getCompleteSettlementFlag(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getOfferType(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getPaymentTiming(),
				message.getMessageDesignCode(),
				message.getIncreaseRemuneration() == null ? null : message.getIncreaseRemuneration().getMessageId(),
				message.getFileName(),
				null
		);
		
	}
	
}