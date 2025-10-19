package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MessageClientDetailDto {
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
    private Long senderId;
    private Byte senderType;
    private Date senderDatetime;
    private Long receiverId;
    private Byte receiverType;
    private String message;
	private String img;
    private boolean readFlg;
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
	private Byte displayFlag;
	private Long increaseRemunerationId;
	private String fileName;
}