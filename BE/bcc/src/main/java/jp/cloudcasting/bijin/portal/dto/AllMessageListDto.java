package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.OfferLight;
import jp.cloudcasting.bijin.common.entity.SubscriberLight;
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
public class AllMessageListDto {

	private long subscriberId;
	private String profileCode;
	private byte subscriberStatus;
	private String subscriberStatusText;
	private String subscriberLastName;
	private String subscriberFirstName;
	private String subscriberNickname;
	private String age;
	private int height;
	private String address;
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
	private byte jobType;
	private String clientName;
	private long clientId;
	private short applicantCount;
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
	
	private Long id;
	private String offerToken;
	private String offerJobToken;
	private String name;
	private long submitterId;
	private long receiverId;
	private String submitterName;
	private String receiverName;
	private byte status;
	private String statusText;
	private Byte genre;
	private String url;
	private String workPlace;
	private boolean placeType;
	private String nearestStation;
	private Date workDay1;
	private Date workTime1;
	private Date workDay2;
	private Date workTime2;
	private Date workDay3;
	private Date workTime3;
	private Boolean acceptsSuggestions;
	private String otherConditions;
	private String notes;        
	private Date requestDate;        
	private String eventTitle;
	private String sponsor;
	private String target;
	private Byte capacity;
	private Integer budget;
	private String service;
	private String serviceUrl;
    private Byte createOption;
    private String talentSnsUrl;
    private String talentSnsHashtag;
    private Integer talentAppearanceFee;
    private String talentImage;
	private Date imageUsageStart;
	private Date imageUsageEnd;
	private String snsUrl;
	private String snsHashtag;
	private Integer transportationFee;
	private String modelImage;
	private byte receiverTypeId;
	private Boolean submitterHasUnread;
	private Boolean modelHasUnread;
	private Boolean talentHasUnread;
	private String clientAgencyCode;
	private String clientAgencyName;
    private Byte settlementOrderAccountType;
    private Byte settlementOrderPaymentType;
	private Date settlementOrderDate;
	private Date sortDate;
	private boolean reportFlag;
	private String lastMessage;
	//報酬増額申請の承認待ちフラグ
	private boolean approvalPendingFlag;


	public AllMessageListDto(Subscriber subscriber) {
		subscriberId = subscriber.getId();
		profileCode = subscriber.getProfileCode();
		subscriberStatus = subscriber.getSubscriberStatus();
		subscriberStatusText = subscriber.getSubscriberStatusText();
		subscriberLastName = subscriber.getLastName();
		subscriberFirstName = subscriber.getFirstName();
		subscriberNickname = subscriber.getNickname();
		age = subscriber.getAge();
		height = subscriber.getHeight();
		address = subscriber.getAddress();   // get address
		freeAnswer1 = subscriber.getFreeAnswer1();
		freeAnswer2 = subscriber.getFreeAnswer2();
		freeAnswer3 = subscriber.getFreeAnswer3();
		freeAnswer4 = subscriber.getFreeAnswer4();
		freeAnswer5 = subscriber.getFreeAnswer5();
		picture1 = subscriber.getPicture1();
		picture2 = subscriber.getPicture2();
		registerDatetime = subscriber.getRegisterDatetime();
		imagePath = subscriber.getImagePath();
		job = subscriber.getJob() == null ? null : new JobDto(subscriber.getJob());
		jobId = subscriber.getJob().getId();
		jobToken = BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType());
		jobName = subscriber.getJob().getJobName();
		mainImg = subscriber.getJob().getMainImg();
		clientName = subscriber.getJob().getClientName();
		clientId = subscriber.getJob().getClient().getUserId();
		applicantCount = subscriber.getJob().getApplicantCount();
		appearanceFee = subscriber.getJob().getAppearanceFee();
		workPrefectureId = subscriber.getJob().getWorkPrefectureId();
		version = subscriber.getVersion();
		clientHasUnreadMessages = hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL);
		modelHasUnreadMessages = (hasUnreadOfferMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_TALENT));
		latestUpdate = getLatestSenderDatetime(subscriber.getMessages());
		clientPaymentType = createAccountType(subscriber);
		clientAccountType = createPaymentType(subscriber);
		settlementOrderStatus = createSettlementOrderStatus(subscriber);
		settlementStatus = subscriber.getSettlementStatus();
		sortDate = subscriber.getRegisterDatetime();
		reportFlag = getReportFlag(subscriber.getReport());
		lastMessage = getLastMessage(subscriber.getMessages());
		approvalPendingFlag = getApprovalPendingFlag(subscriber.getIncreaseRemunerations());
	}

	public AllMessageListDto(Offer offer) {
		job = offer.getJob() == null ? null : new JobDto(offer.getJob());
		id = offer.getId();
		offerToken = BigIntObfuscator.obfuscate(offer.getId());
		name = offer.getName();
		submitterId = offer.getUserBySubmitterId().getId();
		receiverId = offer.getUserByReceiverId().getId();
		submitterName = offer.getUserBySubmitterId().getName();
		receiverName = offer.getUserByReceiverId().getName();
		status = offer.getStatus();
		statusText = offer.getStatusText();
		genre = offer.getGenre();
		url = offer.getUrl();
		workPlace = offer.getWorkPlace();
		placeType = offer.isPlaceType() != null ? offer.isPlaceType() : false;
		nearestStation = offer.getNearestStation();
		workDay1 = offer.getWorkDay1();
		workTime1 = offer.getWorkTime1();
		workDay2 = offer.getWorkDay2();
		workTime2 = offer.getWorkTime2();
		workDay3 = offer.getWorkDay3();
		workTime3 = offer.getWorkTime3();
		acceptsSuggestions = offer.getAcceptsSuggestions();
		otherConditions = offer.getOtherConditions();
		notes = offer.getNotes();
		requestDate = offer.getRequestDate();
		eventTitle = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getEventTitle();
		sponsor = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSponsor();
		target = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTarget();
		capacity = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCapacity();
		budget = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getBudget();
		service = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getService();
		serviceUrl = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getServiceUrl();
		createOption = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCreateOption();
		talentSnsUrl = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsUrl();
		talentSnsHashtag = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsHashtag();
		talentAppearanceFee = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTalentAppearanceFee();
		talentImage = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getOffer().getUserByReceiverId().getModels().iterator().next().getBmsImageHash1();
		profileCode = offer.getOfferModel() == null ? null : offer.getOfferModel().getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode();
		imageUsageStart = offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageStart();
		imageUsageEnd = offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageEnd();
		snsUrl = offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsUrl();
		snsHashtag = offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsHashtag();
		transportationFee = offer.getOfferModel() == null ? null : offer.getOfferModel().getTransportationFee();
		appearanceFee = offer.getOfferModel() == null ? null : offer.getOfferModel().getAppearanceFee();
		modelImage = offer.getOfferModel() == null ? null : offer.getOfferModel().getOffer().getUserByReceiverId().getModels().iterator().next().getBmsImageHash1();
		receiverTypeId = offer.getUserByReceiverId().getTypeId();
		version = offer.getVersion();
		clientHasUnreadMessages = hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL);
		modelHasUnreadMessages = (hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT));
		submitterHasUnread = offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT) : null;
		modelHasUnread = offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL) : null;
		talentHasUnread = offer.getMessages() != null ? MessageListDto.talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT) : null;
		clientPaymentType = offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null;
		clientAccountType = offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null;
		clientAgencyCode = offer.getUserBySubmitterId().getClients().iterator().next().getAgency() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyCode() : null;
		clientAgencyName = offer.getUserBySubmitterId().getClients().iterator().next().getAgency() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyName() : null;
		settlementOrderAccountType = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getAccountType() :  null;
		settlementOrderPaymentType = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getPaymentType() :  null;
		settlementOrderStatus = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getStatus() : null;
		settlementOrderDate = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getTransactionDatetime() :  null;
		sortDate = offer.getRequestDate();
        reportFlag = getReportFlag(offer.getReport());
        lastMessage = getLastMessage(offer.getMessages());
        approvalPendingFlag = getApprovalPendingFlag(offer.getIncreaseRemunerations());
	}

	public AllMessageListDto(SubscriberLight subscriber) {
        subscriberId = subscriber.getId();
        jobId = subscriber.getJobId();
        jobToken = BigIntObfuscator.obfuscateForJobId(subscriber.getJobId(), subscriber.getJobType());
        jobName = subscriber.getJobName();
        mainImg = subscriber.getMainImg();
        jobType = subscriber.getJobType();
        profileCode = subscriber.getProfileCode();
        subscriberStatus = subscriber.getSubscriberStatus();
        subscriberStatusText = subscriber.getSubscriberStatusText();
        settlementStatus = subscriber.getSettlementStatus();
        sortDate = subscriber.getSenderDatetime();
        lastMessage = subscriber.getMessage();
        clientHasUnreadMessages = hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL);
        modelHasUnreadMessages = (hasUnreadOfferMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_TALENT));
        latestUpdate = getLatestSenderDatetime(subscriber.getMessages());
	}

    public AllMessageListDto(OfferLight offer) {
        id = offer.getId();
        offerToken = BigIntObfuscator.obfuscate(offer.getId());
        status = offer.getStatus();
        statusText = offer.getStatusText();
        jobId = offer.getJobId();
        jobToken = BigIntObfuscator.obfuscateForJobId(offer.getJobId(), offer.getJobType());
        jobName = offer.getJobName();
        mainImg = offer.getMainImg();
        jobType = offer.getJobType();
        profileCode = offer.getProfileCode();
        clientHasUnreadMessages = hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL);
        modelHasUnreadMessages = (hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL) || talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT));
        submitterHasUnread = offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT) : null;
        modelHasUnread = offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL) : null;
        talentHasUnread = offer.getMessages() != null ? MessageListDto.talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT) : null;
        settlementOrderStatus = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getStatus() : null;
        settlementOrderDate = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getTransactionDatetime() :  null;
        sortDate = offer.getSenderDatetime();
        lastMessage = offer.getMessage();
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
	
	
	private static Byte createPaymentType(Subscriber subscriber){
		Byte result = null;
		if(subscriber.getJob().getClient().getSettlement() != null){
			result = subscriber.getJob().getClient().getSettlement().getPaymentType();
		}
		return result;
	}

	private static Byte createAccountType(Subscriber subscriber){
		Byte result = null;
		if(subscriber.getJob().getClient().getSettlement() != null){
			result = subscriber.getJob().getClient().getSettlement().getAccountType();
		}
		return result;
	}

	private static Byte createSettlementOrderStatus(Subscriber subscriber){
		Byte result = null;
		if(!ListUtils.isEmpty(subscriber.getJob().getSettlementOrders()) ){
			result = subscriber.getJob().getSettlementOrders().stream().findFirst().get().getStatus();
		}
		return result;
	}

	private static boolean getReportFlag(List<Report> reportList){
        boolean reportFlag = false;
        for(Report report : reportList){
            if(report.getReporterType() == 2){
                reportFlag = true;
            }
        }
        return reportFlag;
    }

	private static String getLastMessage(List<Message> messages) {
		String lastMessage = "";
		if (messages != null && messages.size() >= 1) {
			lastMessage = messages.get(messages.size() - 1).getMessage();
		}
		return lastMessage;
	}

	private static boolean getApprovalPendingFlag(List<IncreaseRemuneration> list) {
		boolean result = false;
		if (list != null && list.size() > 0) {
			for (IncreaseRemuneration entity : list) {
				if (entity.getAdminApprovalFlag() == (byte)1 && entity.getCastAcknowledgmentFlag() == (byte)0) {
					result = true;
				}
			}
			
		}
		return result;
	}
}
