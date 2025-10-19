package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * オファーDTO
 */

@Data
@AllArgsConstructor
@ToString
public class OfferDto {
	private Long id;
	private JobDto job;
	private String offerToken;
    private String jobToken;
	private String name;
	private long submitterId;
	private long receiverId;
	private String submitterName;
	private String receiverName;
	private Byte status;
	private String statusText;
	private Byte genre;
	private String url;
	private String workPlace;
	private Boolean placeType;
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
    private String profileCode;
	private Date imageUsageStart;
	private Date imageUsageEnd;
	private String snsUrl;
	private String snsHashtag;
	private Integer transportationFee;
	private Integer appearanceFee;
	private String modelImage;
	private byte receiverTypeId;
	private long version;
	private Boolean submitterHasUnread;
	private Boolean modelHasUnread;
	private Boolean talentHasUnread;
	private Byte clientPaymentType;
	private Byte clientAccountType;
	private String clientAgencyCode;
	private String clientAgencyName;
    private Byte settlementOrderAccountType;
    private Byte settlementOrderPaymentType;
	private Byte settlementOrderStatus;
	private Date settlementOrderDate;
    private boolean reportFlag;
    private String increaseCondition;
    private Boolean increaseFlag;
    private Integer addFee;
    private Date workEndDatetime;
    private String remarks;
	private Long settlementOrderId;
	private String agencyName;
	private String organizerAgencyName;
	private Date recruitmentEndDatetime;
	private Float serviceCastFee;

	public OfferDto(Offer offer) {
		this(
			offer.getId(),
			offer.getJob() != null ? new JobDto(offer.getJob()) : null,
			BigIntObfuscator.obfuscate(offer.getId()),
            offer.getJob() != null ? BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType()) : null,
			offer.getName(),
			offer.getUserBySubmitterId().getId(),
			offer.getUserByReceiverId().getId(),
			offer.getUserBySubmitterId().getName(),
			offer.getUserByReceiverId().getName(),
			offer.getStatus(),
			offer.getStatusText(),
			offer.getGenre(),
			offer.getUrl(),
			offer.getWorkPlace(),
			offer.isPlaceType() != null ? offer.isPlaceType() : false,
			offer.getNearestStation(),
			offer.getWorkDay1(),
			offer.getWorkTime1(),
			offer.getWorkDay2(),
			offer.getWorkTime2(),
			offer.getWorkDay3(),
			offer.getWorkTime3(),
			offer.getAcceptsSuggestions(),
			offer.getOtherConditions(),
			offer.getNotes(),
			offer.getRequestDate(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getEventTitle(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSponsor(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTarget(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCapacity(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getBudget(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getService(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getServiceUrl(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCreateOption(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsUrl(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsHashtag(),
			offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTalentAppearanceFee(),
			offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1(),
			offer.getUserByReceiverId().getModels().iterator().next().getProfileCode(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageStart(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageEnd(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsUrl(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsHashtag(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getTransportationFee(),
			offer.getOfferModel() == null ? null : offer.getOfferModel().getAppearanceFee(),
			offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1(),
			offer.getUserByReceiverId().getTypeId(),
			offer.getVersion(),
			offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT) : null,
			offer.getMessages() != null ? MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL) : null,
			offer.getMessages() != null ? MessageListDto.talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT) : null,
			offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null,
			offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType() : null,
			offer.getUserBySubmitterId().getClients().iterator().next().getAgency() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyCode() : null,
			offer.getUserBySubmitterId().getClients().iterator().next().getAgency() != null ? offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyName() : null,
			offer.getSettlementOrder() != null ? offer.getSettlementOrder().getAccountType() :  null,
			offer.getSettlementOrder() != null ? offer.getSettlementOrder().getPaymentType() :  null,
			offer.getSettlementOrder() != null ? offer.getSettlementOrder().getStatus() : null,
			offer.getSettlementOrder() != null ? offer.getSettlementOrder().getTransactionDatetime() :  null,
			getReportFlag(offer.getReport()),
			offer.getIncreaseCondition(),
			offer.isIncreaseFlag(),
			offer.getAddFee(),
			offer.getWorkEndDatetime(),
			offer.getRemarks(),
			offer.getSettlementOrderId(),
			offer.getTalent() != null ? offer.getTalent().getAgency() != null ? offer.getTalent().getAgency().getAgencyName() : null : null,
			offer.getTalent() != null ? offer.getTalent().getUserByOrganizerId() != null ? offer.getTalent().getUserByOrganizerId().getName() : null : null,
			offer.getJob().getRecruitmentEndDatetime(),
			offer.getServiceCastFee()
		);

	}

	public OfferDto(Offer offer, Job job) {
		this.id = offer.getId();
		this.job = offer.getJob() == null ? null : new JobDto(offer.getJob());
		this.offerToken = BigIntObfuscator.obfuscate(offer.getId());
		this.jobToken = offer.getJob() == null ? null : BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType());
		this.name = offer.getName();
		this.submitterId = offer.getUserBySubmitterId().getId();
		this.receiverId = offer.getUserByReceiverId().getId();
		this.submitterName = offer.getUserBySubmitterId().getName();
		this.receiverName = offer.getUserByReceiverId().getName();
		this.status = offer.getStatus();
		this.statusText = offer.getStatusText();
		this.genre = offer.getGenre();
		this.url = offer.getUrl();
		this.workPlace = offer.getWorkPlace();
		this.placeType = offer.isPlaceType() != null && offer.isPlaceType();
		this.nearestStation = offer.getNearestStation();
		this.workDay1 = offer.getWorkDay1();
		this.workTime1 = offer.getWorkTime1();
		this.workDay2 = offer.getWorkDay2();
		this.workTime2 = offer.getWorkTime2();
		this.workDay3 = offer.getWorkDay3();
		this.workTime3 = offer.getWorkTime3();
		this.acceptsSuggestions = offer.getAcceptsSuggestions();
		this.otherConditions = offer.getOtherConditions();
		this.notes = offer.getNotes();
		this.requestDate = offer.getRequestDate();
		this.eventTitle = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getEventTitle();
		this.sponsor = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSponsor();
		this.target = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTarget();
		this.capacity = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCapacity();
		this.budget = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getBudget();
		this.service = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getService();
		this.serviceUrl = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getServiceUrl();
		this.createOption = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getCreateOption();
		this.talentSnsUrl = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsUrl();
		this.talentSnsHashtag = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getSnsHashtag();
		this.talentAppearanceFee = offer.getOfferTalent() == null ? null : offer.getOfferTalent().getTalentAppearanceFee();
		this.talentImage = offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1();
		this.profileCode = offer.getUserByReceiverId().getModels().iterator().next().getProfileCode();
		this.imageUsageStart = offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageStart();
		this.imageUsageEnd = offer.getOfferModel() == null ? null : offer.getOfferModel().getImageUsageEnd();
		this.snsUrl = offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsUrl();
		this.snsHashtag = offer.getOfferModel() == null ? null : offer.getOfferModel().getSnsHashtag();
		this.transportationFee = offer.getOfferModel() == null ? null : offer.getOfferModel().getTransportationFee();
		this.appearanceFee = offer.getOfferModel() == null ? null : offer.getOfferModel().getAppearanceFee();
		this.modelImage = offer.getUserByReceiverId().getModels().iterator().next().getBmsImageHash1();
		this.receiverTypeId = offer.getUserByReceiverId().getTypeId();
		this.version = offer.getVersion();
		this.submitterHasUnread = offer.getMessages() == null ? null : MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT);
		this.modelHasUnread = offer.getMessages() == null ? null : MessageListDto.hasUnreadOfferMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL);
		this.talentHasUnread = offer.getMessages() == null ? null : MessageListDto.talentHasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_TALENT);
		this.clientPaymentType = offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() == null ? null : offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType();
		this.clientAccountType = offer.getUserBySubmitterId().getClients().iterator().next().getSettlement() == null ? null : offer.getUserBySubmitterId().getClients().iterator().next().getSettlement().getAccountType();
		this.clientAgencyCode = offer.getUserBySubmitterId().getClients().iterator().next().getAgency() == null ? null : offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyCode();
		this.clientAgencyName = offer.getUserBySubmitterId().getClients().iterator().next().getAgency() == null ? null : offer.getUserBySubmitterId().getClients().iterator().next().getAgency().getAgencyName();
		this.settlementOrderAccountType = offer.getSettlementOrder() == null ? null : offer.getSettlementOrder().getAccountType();
		this.settlementOrderPaymentType = offer.getSettlementOrder() == null ? null : offer.getSettlementOrder().getPaymentType();
		this.settlementOrderStatus = offer.getSettlementOrder() == null ? null : offer.getSettlementOrder().getStatus();
		this.settlementOrderDate = offer.getSettlementOrder() == null ? null : offer.getSettlementOrder().getTransactionDatetime();
		this.reportFlag = getReportFlag(offer.getReport());
		this.increaseCondition = offer.getIncreaseCondition();
		this.increaseFlag = offer.isIncreaseFlag();
		this.addFee = offer.getAddFee();
		this.workEndDatetime = offer.getWorkEndDatetime();
		this.remarks = offer.getRemarks();
		this.settlementOrderId = offer.getSettlementOrderId();
		this.agencyName = (offer.getTalent() == null || offer.getTalent().getAgency() == null) ? null : offer.getTalent().getAgency().getAgencyName();
		this.organizerAgencyName = (offer.getTalent() == null || offer.getTalent().getUserByOrganizerId() == null) ? null : offer.getTalent().getUserByOrganizerId().getName();
		this.recruitmentEndDatetime = job.getRecruitmentEndDatetime();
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
}
