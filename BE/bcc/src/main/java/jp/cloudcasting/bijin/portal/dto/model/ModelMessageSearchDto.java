package jp.cloudcasting.bijin.portal.dto.model;

import java.sql.Date;

import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.portal.dto.MessageListDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class ModelMessageSearchDto {

	private long subscriberId;
	private byte subscriberStatus;
	private boolean modelHasUnreadMessages;
	private Long id;
	private String offerToken;
	private byte status;
	private long jobId;
	private String jobToken;
	private String jobName;
	private String mainImg;
	private byte jobType;
	private Date sortDate;
	private String lastMessage;
	//報酬増額申請の承認待ちフラグ
	private boolean approvalPendingFlag;
	private Byte settlementStatus;
	private Date recruitmentEndDatetime;
	private CastMessageCancelDto castMessageCancel;
	
	 public ModelMessageSearchDto(Date senderDatetime, String message, boolean isRead, Byte receiverType,
			 Long offerId, Byte offerStatus, Long offerJobId, Byte offerJobType, String offerJobName, String offerMainImg,
			 Long subscriberId, Long subscriberJobId, Byte subscriberStatus, Byte subscriberJobType, String subscriberJobName, String subscriberMainImg, Byte settlementStatus,
			 Byte adminApprovalFlag, Byte castAcknowledgmentFlag, Date recruitmentEndDatetime) {
		 
		 if (subscriberId > 0) {
		        this.subscriberId = subscriberId;
		        this.jobId = subscriberJobId;
		        this.jobToken = BigIntObfuscator.obfuscateForJobId(subscriberJobId, subscriberJobType);
		        this.jobName = subscriberJobName;
		        this.mainImg = subscriberMainImg;
		        this.jobType = subscriberJobType;
		        this.subscriberStatus = subscriberStatus;
		        this.sortDate = senderDatetime;
		        this.lastMessage = new CryptoConverter().convertToEntityAttribute(message);
		        this.modelHasUnreadMessages = (hasUnreadOfferMessages(isRead, receiverType, MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(isRead ,receiverType, MessageListDto.USERTYPE_TALENT));
		        this.approvalPendingFlag = getApprovalPendingFlag(adminApprovalFlag, castAcknowledgmentFlag);
		        this.settlementStatus = settlementStatus;
		        this.recruitmentEndDatetime = recruitmentEndDatetime;
		 } else {
			 this.id = offerId;
			 this.offerToken = BigIntObfuscator.obfuscate(offerId);
			 this.status = offerStatus;
			 this.jobId = offerJobId;
			 this.jobToken = BigIntObfuscator.obfuscateForJobId(offerJobId, offerJobType);
			 this.jobName = offerJobName;
			 this.mainImg = offerMainImg;
			 this.jobType = offerJobType;
			 this.modelHasUnreadMessages = (hasUnreadOfferMessages(isRead ,receiverType ,MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(isRead ,receiverType ,MessageListDto.USERTYPE_TALENT));
			 this.sortDate = senderDatetime;
			 this.lastMessage =  new CryptoConverter().convertToEntityAttribute(message);
			 this.approvalPendingFlag = getApprovalPendingFlag(adminApprovalFlag, castAcknowledgmentFlag);
			 this.recruitmentEndDatetime = recruitmentEndDatetime;
		 }
		 
	 }
	 
	 public static boolean hasUnreadOfferMessages(final boolean isRead, final Byte receiverType, final byte receiverUserType) {
		if (isRead == false && receiverType == receiverUserType) {
			return true;
		}
	    return false;
	 }
		
	public static boolean talentHasUnreadMessages(final boolean isRead, final Byte receiverType,final byte receiverUserType) {
		if (isRead == false && receiverType >= receiverUserType) {
			return true;
		}
		return false;
	}
	
	private static boolean getApprovalPendingFlag(Byte adminApprovalFlag, byte castAcknowledgmentFlag) {
		return adminApprovalFlag == (byte)1 && castAcknowledgmentFlag == (byte)0;
	}
	
	
}
