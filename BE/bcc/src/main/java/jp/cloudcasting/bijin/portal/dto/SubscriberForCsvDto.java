package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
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
public class SubscriberForCsvDto {
    private Long id;
    private long version;
    private String profileCode;
    private byte subscriberStatus;
    private String subscriberStatusText;
    private String nickname;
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
    private String bijinProfileUrl;
    private JobDto job;
    private String jobId;
    private String jobName;
    private String clientName;
    private long clientId;
    private boolean clientHasUnreadMessages;
    private boolean modelHasUnreadMessages;
    private int cntMessages;
    private Date latestUpdate;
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
    private long modelId;
    private Long subscriberId;
    private Long offerId;

    private int appointments;
    private Integer averageResponseTime;
    private String youtubeUrl;
    private boolean reportFlag;

    private String myAppeal;

    private String twitterAccessToken;
    private String instagramAccessToken;
    private Integer addFee;
    private Boolean increaseFlag;
    private String increaseCondition;

    private Byte candidateFlag;

    private boolean negotiationFlag;

    private String movie;
    private List<CandidateMemo> candidateMemos = new ArrayList<>();
    private String externalCheckFlg;
    private Long candidateId;
    private Long organizerId;
    private String gender;
    private String occupation;
    private Integer tiktokFollowerCount;
    private String blogUrl;
    private Integer youtubeChannelRegisteredCount;
    private String instagramUrl;
    private String videoUrl;

    public SubscriberForCsvDto(Subscriber subscriber, String twitterAccessToken, String instagramAccessToken, List<CandidateMemo> candidateMemos, CandidateDetail candidateDetail, Byte externalCheckFlag) {

        boolean isModelNull = subscriber.getModel() == null;
        boolean isSnsNull = isModelNull || subscriber.getModel().getSns() == null;

        this.id = subscriber.getId();
        this.version = subscriber.getVersion();
        this.profileCode = subscriber.getProfileCode();
        this.subscriberStatus = subscriber.getSubscriberStatus();
        this.subscriberStatusText = subscriber.getSubscriberStatusText();
        this.nickname = subscriber.getNickname();
        this.age = subscriber.getAge();
        this.height = subscriber.getHeight();
        this.freeAnswer1 = subscriber.getFreeAnswer1();
        this.freeAnswer2 = subscriber.getFreeAnswer2();
        this.freeAnswer3 = subscriber.getFreeAnswer3();
        this.freeAnswer4 = subscriber.getFreeAnswer4();
        this.freeAnswer5 = subscriber.getFreeAnswer5();
        this.picture1 = subscriber.getPicture1();
        this.picture2 = subscriber.getPicture2();
        this.registerDatetime = subscriber.getRegisterDatetime();
        this.imagePath = subscriber.getImagePath();
        this.bijinProfileUrl = "https://cloudcasting.jp/profile/" + subscriber.getProfileCode();
        this.job = subscriber.getJob() != null ? new JobDto(subscriber.getJob()) : null;
        //TODO 重複取得が発生している
        this.jobId = BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType());
        this.jobName = subscriber.getJob().getJobName();
        this.clientName = subscriber.getJob().getClient().getUser().getName();
        this.clientId = subscriber.getJob().getClient().getUserId();
        this.clientHasUnreadMessages = MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL);
        this.modelHasUnreadMessages = MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_CLIENT);
        this.cntMessages = subscriber.getMessages().size();
        this.latestUpdate = MessageListDto.getLatestSenderDatetime(subscriber.getMessages());
        this.genretags = isModelNull ? Collections.emptyList() : getGenretags(subscriber.getModel());
        this.settlementStatus = subscriber.getSettlementStatus();
        this.settlementOrderDate = ListUtils.isEmpty(subscriber.getJob().getSettlementOrders()) ? null : subscriber.getJob().getSettlementOrders().iterator().next().getTransactionDatetime();
        this.clientAccountType = subscriber.getJob().getClient().getSettlement() == null ? null : subscriber.getJob().getClient().getSettlement().getAccountType();
        this.clientAgencyCode = subscriber.getJob().getClient().getAgency() == null ? null : subscriber.getJob().getClient().getAgency().getAgencyCode();
        this.clientAgencyName = subscriber.getJob().getClient().getAgency() == null ? null : subscriber.getJob().getClient().getAgency().getAgencyName();
        this.facebookFriendCount = isModelNull ? 0 : (subscriber.getModel().getFacebookFriendCount() != null ? subscriber.getModel().getFacebookFriendCount() : 0);
        this.twitterFollowerCount = isModelNull ? 0 : (subscriber.getModel().getTwitterFollowerCount() != null ? subscriber.getModel().getTwitterFollowerCount() : 0);
        this.instagramFollowerCount = isModelNull ? 0 : (subscriber.getModel().getInstagramFollowerCount() != null ? subscriber.getModel().getInstagramFollowerCount() : 0);
        this.currentPrefecturesId = isModelNull ? 0 : (subscriber.getModel().getUser().getTypeId() == 2 ? subscriber.getModel().getCurrentPrefecturesId() : 0);
        this.evaluation = isModelNull ? 0 : subscriber.getModel().getAverageEvaluation();
        this.typeId = isModelNull ? 0 : subscriber.getModel().getUser().getTypeId();
        this.modelId = subscriber.getModelId();
        this.subscriberId = subscriber.getId();
        this.offerId = null;

        this.appointments = isModelNull ? 0 : subscriber.getModel().getAppointments();
        this.averageResponseTime = isModelNull ? null : subscriber.getModel().getAverageResponseTime();
        this.youtubeUrl = isModelNull ? null : subscriber.getModel().getYoutubeUrl();
        this.reportFlag = getReportFlag(subscriber.getReport());

        this.myAppeal = subscriber.getMyAppeal();

        this.twitterAccessToken = twitterAccessToken;
        this.instagramAccessToken = instagramAccessToken;
        this.addFee = subscriber.getAddFee();
        this.increaseFlag = subscriber.isIncreaseFlag();
        this.increaseCondition = subscriber.getIncreaseCondition();

        this.candidateFlag = subscriber.getCandidateFlag();

        this.negotiationFlag = isNegotiationFlag(subscriber.getIncreaseRemunerations());

        this.movie = subscriber.getMovie();
        this.candidateMemos = candidateMemos;
        this.externalCheckFlg = externalCheckFlag == null ? null : Constants.CandidateFlags.CANDIDATE_FLAGS[externalCheckFlag];
        this.candidateId = candidateDetail == null ? null : candidateDetail.getId();
        this.organizerId = isModelNull ? null : subscriber.getModel().getOrganizerId();
        this.gender = isModelNull ? null : subscriber.getModel().getGender();
        this.occupation = isModelNull ? null : subscriber.getModel().getOccupation();
        this.tiktokFollowerCount = isSnsNull ? null : subscriber.getModel().getSns().getTiktokFollowerCount();
        this.blogUrl = isModelNull ? null : subscriber.getModel().getBlogUrl();
        this.youtubeChannelRegisteredCount = isSnsNull ? null : subscriber.getModel().getSns().getYoutubeChannelRegisteredCount();
        this.instagramUrl = isModelNull ? null : subscriber.getModel().getInstagramUrl();
        this.videoUrl = subscriber.getVideoUrl();
    }

    public SubscriberForCsvDto(Offer offer, String twitterAccessToken, String instagramAccessToken, List<CandidateMemo> candidateMemos, CandidateDetail candidateDetail, Byte externalCheckFlag) {

        boolean isOfferStatusNull = offer.getStatus() == null;
        boolean isAgencyNull = offer.getJob().getClient().getAgency() == null;
        boolean isTalentNull = offer.getTalent() == null;
        boolean isSnsNull = offer.getTalent() == null || offer.getTalent().getSns() == null;

        this.id = offer.getId();
        this.version = offer.getTalent().getUser().getVersion();
        this.profileCode = offer.getTalent().getProfileCode();
        this.subscriberStatus = isOfferStatusNull ? -1 : offer.getStatus();
        this.subscriberStatusText = offer.getStatusText();
        this.nickname = offer.getTalent().getUser().getName();
        this.age = offer.getTalent().getBirthdate() == null ? null : String.valueOf(calcAge(offer.getTalent().getBirthdate(), new Date()));
        this.height = offer.getTalent().getHeight();
        this.freeAnswer1 = null;
        this.freeAnswer2 = null;
        this.freeAnswer3 = null;
        this.freeAnswer4 = null;
        this.freeAnswer5 = null;
        this.picture1 = null;
        this.picture2 = null;
        this.registerDatetime = null;
        this.imagePath = offer.getTalent().getBmsImageHash1();
        this.bijinProfileUrl = "https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode();
        this.job = offer.getJob() == null ? null : new JobDto(offer.getJob());
        //TODO 重複取得が発生している
        this.jobId = BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType());
        this.jobName = offer.getJob().getJobName();
        this.clientName = offer.getJob().getClient().getUser().getName();
        this.clientId = offer.getJob().getClient().getUserId();
        this.clientHasUnreadMessages = MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL);
        this.modelHasUnreadMessages = MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT);
        this.cntMessages = offer.getMessages().size();
        this.latestUpdate = MessageListDto.getLatestSenderDatetime(offer.getMessages());
        this.genretags = offer.getTalent() == null ? Collections.emptyList() : getGenretags(offer.getTalent());
        this.settlementStatus = isOfferStatusNull ? (byte) 0 : (offer.getStatus() == 10 ? (byte) 1 : (byte) 0);
        this.settlementOrderDate = ListUtils.isEmpty(offer.getJob().getSettlementOrders()) ? null : offer.getJob().getSettlementOrders().iterator().next().getTransactionDatetime();
        this.clientAccountType = offer.getJob().getClient().getSettlement() == null ? null : offer.getJob().getClient().getSettlement().getAccountType();
        this.clientAgencyCode = isAgencyNull ? null : offer.getJob().getClient().getAgency().getAgencyCode();
        this.clientAgencyName = isAgencyNull ? null : offer.getJob().getClient().getAgency().getAgencyName();
        this.facebookFriendCount = offer.getTalent().getFacebookFriendCount() == null ? 0 : offer.getTalent().getFacebookFriendCount();
        this.twitterFollowerCount = offer.getTalent().getTwitterFollowerCount() == null ? 0 : offer.getTalent().getTwitterFollowerCount();
        this.instagramFollowerCount = offer.getTalent().getInstagramFollowerCount() == null ? 0 : offer.getTalent().getInstagramFollowerCount();
        this.currentPrefecturesId = offer.getTalent().getUser().getTypeId() == 2 ? offer.getTalent().getCurrentPrefecturesId() : 0;
        this.evaluation = offer.getTalent().getAverageEvaluation();
        this.typeId = offer.getTalent().getUser().getTypeId();
        this.modelId = offer.getTalent().getUserId();
        this.subscriberId = null;
        this.offerId = offer.getId();

        this.appointments = isTalentNull ? 0 : offer.getTalent().getAppointments();
        this.averageResponseTime = isTalentNull ? null : offer.getTalent().getAverageResponseTime();
        this.youtubeUrl = isTalentNull ? null : offer.getTalent().getYoutubeUrl();
        this.reportFlag = getReportFlag(offer.getReport());

        this.myAppeal = null;

        this.twitterAccessToken = twitterAccessToken;
        this.instagramAccessToken = instagramAccessToken;
        this.addFee = offer.getAddFee();
        this.increaseFlag = offer.isIncreaseFlag();
        this.increaseCondition = offer.getIncreaseCondition();

        this.candidateFlag = offer.getCandidateFlag();

        this.negotiationFlag = isNegotiationFlag(offer.getIncreaseRemunerations());

        this.movie = null;
        this.candidateMemos = candidateMemos;
        this.externalCheckFlg = externalCheckFlag == null ? null : Constants.CandidateFlags.CANDIDATE_FLAGS[externalCheckFlag];
        this.candidateId = candidateDetail != null ? candidateDetail.getId() : null;
        this.organizerId = isTalentNull ? null : offer.getTalent().getOrganizerId();
        this.gender = isTalentNull ? null : offer.getTalent().getGender();
        this.occupation = isTalentNull ? null : offer.getTalent().getOccupation();
        this.tiktokFollowerCount = isSnsNull ? null : offer.getTalent().getSns().getTiktokFollowerCount();
        this.blogUrl = isTalentNull ? null : offer.getTalent().getBlogUrl();
        this.youtubeChannelRegisteredCount = isSnsNull ? null : offer.getTalent().getSns().getYoutubeChannelRegisteredCount();
        this.instagramUrl = isTalentNull ? null : offer.getTalent().getInstagramUrl();
        this.videoUrl = null;
    }

    private static List<GenretagDto> getGenretags(Model model) {
        if (model.getUser().getUsergenretags() == null) {
            return Collections.emptyList();
        } else {
            return model.getUser().getUsergenretags().stream().filter(
                    usergenretag -> {
                        return usergenretag.getUserid() == model.getUserId() && usergenretag.getStatus() == (byte) 1 && usergenretag.getGenretag().getStatus() == (byte) 1;
                    }).map(
                    usergenretag -> new GenretagDto(usergenretag.getGenretag())).collect(Collectors.toList());
        }
    }

    private static boolean getReportFlag(List<Report> reportList) {
        boolean reportFlag = false;
        for (Report report : reportList) {
            if (report.getReporterType() == 2) {
                reportFlag = true;
            }
        }
        return reportFlag;
    }

    public static int calcAge(Date birthday, Date now) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
    }

    private static boolean isNegotiationFlag(List<IncreaseRemuneration> irList) {
        if (irList != null && irList.size() > 0) {
            for (IncreaseRemuneration ir : irList) {
                // adminが「0:未承認」の場合、またはadminが「1:了承済」でcastが「0:未承認」の増額申請がある場合は、増額交渉中と判定
                if (ir.getAdminApprovalFlag() == (byte) 0 || (ir.getAdminApprovalFlag() == (byte) 1 && ir.getCastAcknowledgmentFlag() == (byte) 0)) {
                    return true;
                }
            }
        }
        return false;
    }
}

