package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * メッセージ DTO
 */
@Data
@AllArgsConstructor
@ToString
public class MessageListDto {
	public static final byte USERTYPE_ADMIN = 0;
    public static final byte USERTYPE_CLIENT = 1;
	public static final byte USERTYPE_MODEL = 2;
	public static final byte USERTYPE_TALENT = 4;

	private Long subscriberId;
	private Long offerId;
	private String profileCode;
	private byte subscriberStatus;
	private String subscriberStatusText;
	private String subscriberNickname;
	private String age;
	private int height;
	private String freeAnswer1;
	private String freeAnswer2;
	private String freeAnswer3;
	private String freeAnswer4;
	private String freeAnswer5;
	private String picture1;
	private String picture2;
	private Date registerDatetime;
	private String imagePath;
	private JobDto job;
	private long jobId;
	private String jobToken;
	private String jobName;
	private String mainImg;
	private String clientName;
	private long clientId;
	private Short applicantCount;
	private Integer appearanceFee;
	private String workPrefectureId;
	private long version;
	private boolean clientHasUnreadMessages;
	private boolean modelHasUnreadMessages;
	private Date latestUpdate;
	private Byte clientPaymentType;
	private Byte clientAccountType;
	private Byte settlementOrderStatus;
	private Byte settlementStatus;
	private String lastMessage;

	public MessageListDto(Subscriber subscriber) {
		this(
			subscriber.getId(),
			null,
			subscriber.getProfileCode(),
			subscriber.getSubscriberStatus(),
			subscriber.getSubscriberStatusText(),
			subscriber.getModel().getUser().getName(),
			subscriber.getAge(),
			subscriber.getHeight(),
			subscriber.getFreeAnswer1(),
			subscriber.getFreeAnswer2(),
			subscriber.getFreeAnswer3(),
			subscriber.getFreeAnswer4(),
			subscriber.getFreeAnswer5(),
			subscriber.getPicture1(),
			subscriber.getPicture2(),
			subscriber.getRegisterDatetime(),
			subscriber.getImagePath(),
			subscriber.getJob() == null ? null : new JobDto(subscriber.getJob()),
			subscriber.getJob().getId(),
			BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType()),
			subscriber.getJob().getJobName(),
			subscriber.getJob().getMainImg(),
			subscriber.getJob().getClientName(),
			subscriber.getJob().getClient().getUserId(),
			subscriber.getJob().getApplicantCount(),
			subscriber.getJob().getAppearanceFee(),
			subscriber.getJob().getWorkPrefectureId(),
			subscriber.getVersion(),
			hasUnreadMessages(subscriber.getMessages(), USERTYPE_MODEL),
            hasUnreadMessages(subscriber.getMessages(), USERTYPE_CLIENT),
			getLatestSenderDatetime(subscriber.getMessages()),
			createAccountType(subscriber.getJob()),
			createPaymentType(subscriber.getJob()),
			createSettlementOrderStatus(subscriber.getJob()),
			subscriber.getSettlementOrderId() == null ? (byte)0 : (byte)1,
			getLastMessage(subscriber.getMessages())
		);
	}

	public MessageListDto(Offer offer) {
		this (
			null,
			offer.getId(),
			offer.getUserByReceiverId().getModels().iterator().next().getProfileCode(),
			offer.getStatus(),
			offer.getStatusText(),
			offer.getUserByReceiverId().getName(),
			offer.getUserByReceiverId().getModels().iterator().next().getBirthdate() != null ? String.valueOf(calcAge(offer.getUserByReceiverId().getModels().iterator().next().getBirthdate(),new Date())) : null,
			offer.getUserByReceiverId().getModels().iterator().next().getHeight(),
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			offer.getRequestDate(),
			offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1(),
			offer.getJob() == null ? null : new JobDto(offer.getJob()),
			offer.getJob().getId(),
			BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType()),
			offer.getJob().getJobName(),
			offer.getJob().getMainImg(),
			offer.getJob().getClientName(),
			offer.getJob().getClient().getUserId(),
			offer.getJob().getApplicantCount(),
			offer.getJob().getAppearanceFee(),
			offer.getJob().getWorkPrefectureId(),
			offer.getVersion(),
			hasUnreadMessages(offer.getMessages(), USERTYPE_MODEL),
			hasUnreadMessages(offer.getMessages(), USERTYPE_CLIENT),
			getLatestSenderDatetime(offer.getMessages()),
			createAccountType(offer.getJob()),
			createPaymentType(offer.getJob()),
			createSettlementOrderStatus(offer.getJob()),
			offer.getStatus() == 10 ? (byte)1 : (byte)0,
			getLastMessage(offer.getMessages())
		);
	}

	public static boolean hasUnreadMessages(final List<Message> messages, final byte senderUserType) {
		for (Message message : messages) {
			if (message.isReadFlg() == false && message.getSenderType() == senderUserType) {
				return true;
			}
		}

		return false;
	}

	public static boolean hasUnreadOfferMessages(final List<Message> messages, final byte receiverUserType) {
		for (Message message : messages) {
			if (message.isReadFlg() == false && message.getReceiverType() == receiverUserType) {
				return true;
			}
		}

		return false;
	}

	public static boolean talentHasUnreadMessages(final List<Message> messages, final byte receiverUserType) {
		for (Message message : messages) {
			if (message.isReadFlg() == false && message.getReceiverType() >= receiverUserType) {
				return true;
			}
		}

		return false;
	}

	public static Date getLatestSenderDatetime(final List<Message> messages) {
		String initialDate ="1900-01-01 00:00:00";
		Date refDate = null;
		Date latestMessage = null;
		try {
			refDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(initialDate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (messages.isEmpty()) {
			return null;
		} else {
			latestMessage = refDate;
			for (Message message : messages) {
				if (message.getSenderDatetime().after(latestMessage)){
					latestMessage = message.getSenderDatetime();
				}
			}
			if (latestMessage.equals(refDate)){
				return null;
			} else {
				return latestMessage;
			}
		}
	}

	private static Byte createPaymentType(Job job){
		Byte result = null;
		if(job.getClient().getSettlement() != null){
			result = job.getClient().getSettlement().getPaymentType();
		}
		return result;
	}

	private static Byte createAccountType(Job job){
		Byte result = null;
		if(job.getClient().getSettlement() != null){
			result = job.getClient().getSettlement().getAccountType();
		}
		return result;
	}

	private static Byte createSettlementOrderStatus(Job job){
		Byte result = null;
		if(!ListUtils.isEmpty(job.getSettlementOrders()) ){
			result = job.getSettlementOrders().stream().findFirst().get().getStatus();
		}
		return result;
	}

	private static int calcAge(Date birthday, Date now) {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
	}

	private static String getLastMessage(List<Message> messages) {
	    String lastMessage = "";
	    if (messages != null && messages.size() >= 1) {
	        lastMessage = messages.get(messages.size() - 1).getMessage();
	    }
	    return lastMessage;
	}
}
