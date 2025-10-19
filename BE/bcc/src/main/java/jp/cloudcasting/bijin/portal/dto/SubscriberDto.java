package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.OfferReject;
import jp.cloudcasting.bijin.portal.dto.OfferRejectForDisplayDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.dto.CastMessageCancelDto;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 応募者 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubscriberDto {
	private Long id;
	private long version;
	private String profileCode;
	private byte subscriberStatus;
	private String subscriberStatusText;
	private String lastName;
	private String firstName;
	private String nickname;
	private String email;
	private String tel;
    private String zip;
	private String age;
	private int height;
	private String address;  // get address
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
	private String jobId;
	private String jobName;
	private String clientName;
	private long clientId;
	private boolean clientHasUnreadMessages;
	private boolean modelHasUnreadMessages;
	private int cntMessages;
	private Date latestUpdate;
	private String bijinProfileUrl;
	List<GenretagDto> genretags;
	private byte settlementStatus;
	private Date settlementOrderDate;
	private Byte clientAccountType;
	private String clientAgencyCode;
	private String clientAgencyName;
    private Integer facebookFriendCount;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private byte currentPrefecturesId;
    private byte evaluation;
    private byte typeId;
    private String roots;
    private long modelId;
    private Long subscriberId;
    private Long offerId;

    private int appointments;
    private Integer averageResponseTime;
    private String youtubeUrl;
    private boolean reportFlag;
    private String myAppeal;
    private String increaseCondition;
    private Boolean increaseFlag;
    private Integer addFee;
    private Date workEndDatetime;
    private String remarks;
    private Integer castServiceCommission;
    private Long remunerationId;
	private Byte adminApprovalFlag;
    private String movie;
	private OfferRejectForDisplayDto offerReject;
	private Date recruitmentEndDatetime;
	private CancelType cancelType;
	private CastMessageCancelDto castMessageCancel;
	private String videoUrl;

	public SubscriberDto(Subscriber subscriber) {
		this(
			subscriber.getId(),
			subscriber.getVersion(),
			subscriber.getProfileCode(),
			subscriber.getSubscriberStatus(),
			subscriber.getSubscriberStatusText(),
			subscriber.getLastName(),
			subscriber.getFirstName(),
			subscriber.getNickname(),
			subscriber.getModel().getUser().getEmail(),
			subscriber.getTel(),
			subscriber.getZip(),
			subscriber.getAge(),
			subscriber.getHeight(),
			subscriber.getAddress(),   // get address
			subscriber.getFreeAnswer1(),
			subscriber.getFreeAnswer2(),
			subscriber.getFreeAnswer3(),
			subscriber.getFreeAnswer4(),
			subscriber.getFreeAnswer5(),
			subscriber.getPicture1(),
			subscriber.getPicture2(),
			subscriber.getRegisterDatetime(),
			subscriber.getModel() != null ? subscriber.getModel().getBmsImageHash1() : subscriber.getImagePath(),
			subscriber.getJob() != null ? new JobDto(subscriber.getJob()) : null,
			//TODO 重複取得が発生している
			BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType()),
			subscriber.getJob().getJobName(),
			subscriber.getJob().getClient().getUser().getName(),
			subscriber.getJob().getClient().getUserId(),
			MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL),
			MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_CLIENT),
			subscriber.getMessages().size(),
			MessageListDto.getLatestSenderDatetime(subscriber.getMessages()),
			"https://cloudcasting.jp/profile/" + subscriber.getProfileCode(),
			subscriber.getModel() == null ? Collections.emptyList() : getGenretags(subscriber.getModel()),
			subscriber.getSettlementStatus(),
			!ListUtils.isEmpty(subscriber.getJob().getSettlementOrders()) ? subscriber.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
			subscriber.getJob().getClient().getSettlement() != null ? subscriber.getJob().getClient().getSettlement().getAccountType() : null,
			subscriber.getJob().getClient().getAgency() != null ? subscriber.getJob().getClient().getAgency().getAgencyCode() : null,
			subscriber.getJob().getClient().getAgency() != null ? subscriber.getJob().getClient().getAgency().getAgencyName() : null,
			subscriber.getModel() != null ? (subscriber.getModel().getFacebookFriendCount() != null ? subscriber.getModel().getFacebookFriendCount() : 0) : 0,
			subscriber.getModel() != null ? (subscriber.getModel().getTwitterFollowerCount() != null ? subscriber.getModel().getTwitterFollowerCount() : 0) : 0,
			subscriber.getModel() != null ? (subscriber.getModel().getInstagramFollowerCount() != null ? subscriber.getModel().getInstagramFollowerCount() : 0) : 0,
			subscriber.getModel() != null ? (subscriber.getModel().getUser().getTypeId() == 2 ? subscriber.getModel().getCurrentPrefecturesId() : 0) : 0,
			subscriber.getModel() != null ? subscriber.getModel().getAverageEvaluation() : 0,
			subscriber.getModel() != null ? subscriber.getModel().getUser().getTypeId() : 0,
			subscriber.getModel() != null ? (subscriber.getModel().getUser().getTypeId() == 2 ? null : subscriber.getModel().getRoots()) :null,
			subscriber.getModelId(),
            subscriber.getId(),
            null,
            subscriber.getModel() != null ? subscriber.getModel().getAppointments() : 0,
            subscriber.getModel() != null ? subscriber.getModel().getAverageResponseTime() : null,
            subscriber.getModel() != null ? subscriber.getModel().getYoutubeUrl() : null,
            getReportFlag(subscriber.getReport()),
            subscriber.getMyAppeal(),
            subscriber.getIncreaseCondition(),
            subscriber.isIncreaseFlag(),
            subscriber.getAddFee(),
            subscriber.getWorkEndDatetime(),
            subscriber.getRemarks(),
            subscriber.getCastServiceCommission() != null ? subscriber.getCastServiceCommission() : 0,
            (subscriber.getIncreaseRemunerations() != null && subscriber.getIncreaseRemunerations().size() != 0) ? subscriber.getIncreaseRemunerations().get(subscriber.getIncreaseRemunerations().size()-1).getId() : null,
			(subscriber.getIncreaseRemunerations() != null && subscriber.getIncreaseRemunerations().size() != 0) ? subscriber.getIncreaseRemunerations().get(subscriber.getIncreaseRemunerations().size()-1).getAdminApprovalFlag() : null,
			subscriber.getMovie(),
			null,
			null,
			null,
			null,
			subscriber.getVideoUrl()
		);
	}

	public SubscriberDto(Offer offer) {
		this(
			offer.getId(),
			offer.getTalent().getUser().getVersion(),
			offer.getTalent().getProfileCode(),
			offer.getStatus() == null ? -1 : offer.getStatus(),
			offer.getStatusText(),
			offer.getTalent().getLastName(),
			offer.getTalent().getFirstName(),
			offer.getTalent().getUser().getName(),
			offer.getTalent().getUser().getEmail(),
			offer.getTalent().getTel(),
			offer.getTalent().getZip(),
			offer.getTalent().getBirthdate() != null ? String.valueOf(calcAge(offer.getTalent().getBirthdate(),new Date())) : null,
			offer.getTalent().getHeight(),
			offer.getTalent().getAddress1() + offer.getTalent().getAddress2(),   // get address
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			offer.getTalent().getBmsImageHash1(),
			offer.getJob() != null ? new JobDto(offer.getJob()) : null,
			//TODO 重複取得が発生している
			BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType()),
			offer.getJob().getJobName(),
			offer.getJob().getClient().getUser().getName(),
			offer.getJob().getClient().getUserId(),
			MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL),
			MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT),
			offer.getMessages().size(),
			MessageListDto.getLatestSenderDatetime(offer.getMessages()),
			"https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode(),
			offer.getTalent() == null ? Collections.emptyList() : getGenretags(offer.getTalent()),
			offer.getStatus() != null ? (offer.getStatus() == 10 ? (byte)1 : (byte)0) : (byte)0,
			!ListUtils.isEmpty(offer.getJob().getSettlementOrders()) ? offer.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
			offer.getJob().getClient().getSettlement() != null ? offer.getJob().getClient().getSettlement().getAccountType() : null,
			offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyCode() : null,
			offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyName() : null,
			offer.getTalent().getFacebookFriendCount() != null ? offer.getTalent().getFacebookFriendCount() : 0,
			offer.getTalent().getTwitterFollowerCount() != null ? offer.getTalent().getTwitterFollowerCount() : 0,
			offer.getTalent().getInstagramFollowerCount() != null ? offer.getTalent().getInstagramFollowerCount() : 0,
			offer.getTalent().getUser().getTypeId() == 2 ? offer.getTalent().getCurrentPrefecturesId() : 0,
			offer.getTalent().getAverageEvaluation(),
			offer.getTalent().getUser().getTypeId(),
			offer.getTalent().getUser().getTypeId() == 2 ? null : offer.getTalent().getRoots(),
			offer.getTalent().getUserId(),
            null,
            offer.getId(),
            offer.getTalent() != null ? offer.getTalent().getAppointments() : 0,
            offer.getTalent() != null ? offer.getTalent().getAverageResponseTime() : null,
            offer.getTalent() != null ? offer.getTalent().getYoutubeUrl() : null,
            getReportFlag(offer.getReport()),
            null,
            offer.getIncreaseCondition(),
            offer.isIncreaseFlag(),
            offer.getAddFee(),
            offer.getWorkEndDatetime(),
            offer.getRemarks(),
            0,
            (offer.getIncreaseRemunerations() != null && offer.getIncreaseRemunerations().size() != 0) ? offer.getIncreaseRemunerations().get(offer.getIncreaseRemunerations().size()-1).getId() : null,
			(offer.getIncreaseRemunerations() != null && offer.getIncreaseRemunerations().size() != 0) ? offer.getIncreaseRemunerations().get(offer.getIncreaseRemunerations().size()-1).getAdminApprovalFlag() : null,
			null,
			null,
			offer.getJob().getRecruitmentEndDatetime(),
			null,
			null,
			null
		);
	}

	public SubscriberDto(Offer offer, OfferReject offerReject) {
		this(
			offer.getId(),
			offer.getTalent().getUser().getVersion(),
			offer.getTalent().getProfileCode(),
			offer.getStatus() == null ? -1 : offer.getStatus(),
			offer.getStatusText(),
			offer.getTalent().getLastName(),
			offer.getTalent().getFirstName(),
			offer.getTalent().getUser().getName(),
			offer.getTalent().getUser().getEmail(),
			offer.getTalent().getTel(),
			offer.getTalent().getZip(),
			offer.getTalent().getBirthdate() != null ? String.valueOf(calcAge(offer.getTalent().getBirthdate(),new Date())) : null,
			offer.getTalent().getHeight(),
			offer.getTalent().getAddress1() + offer.getTalent().getAddress2(),   // get address
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			offer.getTalent().getBmsImageHash1(),
			offer.getJob() != null ? new JobDto(offer.getJob()) : null,
			//TODO 重複取得が発生している
			BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType()),
			offer.getJob().getJobName(),
			offer.getJob().getClient().getUser().getName(),
			offer.getJob().getClient().getUserId(),
			MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL),
			MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT),
			offer.getMessages().size(),
			MessageListDto.getLatestSenderDatetime(offer.getMessages()),
			"https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode(),
			offer.getTalent() == null ? Collections.emptyList() : getGenretags(offer.getTalent()),
			offer.getStatus() != null ? (offer.getStatus() == 10 ? (byte)1 : (byte)0) : (byte)0,
			!ListUtils.isEmpty(offer.getJob().getSettlementOrders()) ? offer.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
			offer.getJob().getClient().getSettlement() != null ? offer.getJob().getClient().getSettlement().getAccountType() : null,
			offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyCode() : null,
			offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyName() : null,
			offer.getTalent().getFacebookFriendCount() != null ? offer.getTalent().getFacebookFriendCount() : 0,
			offer.getTalent().getTwitterFollowerCount() != null ? offer.getTalent().getTwitterFollowerCount() : 0,
			offer.getTalent().getInstagramFollowerCount() != null ? offer.getTalent().getInstagramFollowerCount() : 0,
			offer.getTalent().getUser().getTypeId() == 2 ? offer.getTalent().getCurrentPrefecturesId() : 0,
			offer.getTalent().getAverageEvaluation(),
			offer.getTalent().getUser().getTypeId(),
			offer.getTalent().getUser().getTypeId() == 2 ? null : offer.getTalent().getRoots(),
			offer.getTalent().getUserId(),
            null,
            offer.getId(),
            offer.getTalent() != null ? offer.getTalent().getAppointments() : 0,
            offer.getTalent() != null ? offer.getTalent().getAverageResponseTime() : null,
            offer.getTalent() != null ? offer.getTalent().getYoutubeUrl() : null,
            getReportFlag(offer.getReport()),
            null,
            offer.getIncreaseCondition(),
            offer.isIncreaseFlag(),
            offer.getAddFee(),
            offer.getWorkEndDatetime(),
            offer.getRemarks(),
            0,
            (offer.getIncreaseRemunerations() != null && offer.getIncreaseRemunerations().size() != 0) ? offer.getIncreaseRemunerations().get(offer.getIncreaseRemunerations().size()-1).getId() : null,
			(offer.getIncreaseRemunerations() != null && offer.getIncreaseRemunerations().size() != 0) ? offer.getIncreaseRemunerations().get(offer.getIncreaseRemunerations().size()-1).getAdminApprovalFlag() : null,
			null,
			offerReject != null ? new OfferRejectForDisplayDto(offerReject) : null,
			offer.getJob().getRecruitmentEndDatetime(),
			null,
			null,
			null
		);
	}

	private static List<GenretagDto> getGenretags(Model model){
		if (model.getUser().getUsergenretags() == null){
			return Collections.emptyList();
		}else {
			return model.getUser().getUsergenretags().stream().filter(
				usergenretag -> {
					return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte)1 && usergenretag.getGenretag().getStatus()==(byte)1;
				}).map(
				usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList());
		}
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

	public static int calcAge(Date birthday, Date now) {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
	}

}

