package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 応募者 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SubscriberLimitDto {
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
    private Byte externalCheckFlg;
    private Long candidateId;
    private Long organizerId;
    private String gender;
    private String occupation;
    private Integer tiktokFollowerCount;
    private String blogUrl;
    private Integer youtubeChannelRegisteredCount;
    private String catchCopy;

    private String twitterName;
    private String instagramAccount;
    private String youtubeChannelUrl;
    private String tiktokUserId;
    private ProductionLogoDto logo;
    private List<ExtendWebsite> extendWebsites;
    private String country;
    private String videoUrl;

    public SubscriberLimitDto(Subscriber subscriber, String twitterAccessToken, String instagramAccessToken,List<CandidateMemo> candidateMemos,CandidateDetail candidateDetail) {
        this(
                subscriber.getId(),
                subscriber.getVersion(),
                subscriber.getProfileCode(),
                subscriber.getSubscriberStatus(),
                subscriber.getSubscriberStatusText(),
                subscriber.getNickname(),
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
                "https://cloudcasting.jp/profile/" + subscriber.getProfileCode(),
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
                subscriber.getModel() == null ? Collections.emptyList() : getGenretags(subscriber.getModel()),
                subscriber.getSettlementStatus(),
                !ListUtils.isEmpty(subscriber.getJob().getSettlementOrders()) ? subscriber.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                subscriber.getJob().getClient().getSettlement() != null ? subscriber.getJob().getClient().getSettlement().getAccountType() : null,
                subscriber.getJob().getClient().getAgency() != null ? subscriber.getJob().getClient().getAgency().getAgencyCode() : null,
                subscriber.getJob().getClient().getAgency() != null ? subscriber.getJob().getClient().getAgency().getAgencyName() : null,
                subscriber.getModel() != null ? (subscriber.getModel().getFacebookFriendCount() != null ? subscriber.getModel().getFacebookFriendCount() : 0) : 0,
                subscriber.getModel() != null ? (subscriber.getModel().getTwitterFollowerCount() != null ? subscriber.getModel().getTwitterFollowerCount() : null) : null,
                subscriber.getModel() != null ? (subscriber.getModel().getInstagramFollowerCount() != null ? subscriber.getModel().getInstagramFollowerCount() : null) : null,
                subscriber.getModel() != null ? (subscriber.getModel().getUser().getTypeId() == 2 ? subscriber.getModel().getCurrentPrefecturesId() : 0) : 0,
                subscriber.getModel() != null ? subscriber.getModel().getAverageEvaluation() : 0,
                subscriber.getModel() != null ? subscriber.getModel().getUser().getTypeId() : 0,
                subscriber.getModelId(),
                subscriber.getId(),
                null,
                subscriber.getModel() != null ? subscriber.getModel().getAppointments() : 0,
                subscriber.getModel() != null ? subscriber.getModel().getAverageResponseTime() : null,
                subscriber.getModel() != null ? subscriber.getModel().getYoutubeUrl() : null,
                getReportFlag(subscriber.getReport()),
                subscriber.getMyAppeal(),
                twitterAccessToken,
                instagramAccessToken,
                subscriber.getAddFee(),
                subscriber.isIncreaseFlag(),
                subscriber.getIncreaseCondition(),
                subscriber.getCandidateFlag(),
                isNegotiationFlag(subscriber.getIncreaseRemunerations()),
                subscriber.getMovie(),
                candidateMemos,
                candidateDetail != null ? candidateDetail.getExternalCheckFlg() : null,
                candidateDetail != null ? candidateDetail.getId() : null,
                subscriber.getModel() != null ? subscriber.getModel().getOrganizerId() : null,
                subscriber.getModel() != null ? subscriber.getModel().getGender() : null,
                subscriber.getModel() != null ? subscriber.getModel().getOccupation() : null,
                subscriber.getModel() != null ? (subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getTiktokFollowerCount() : null) : null,
                subscriber.getModel() != null ? subscriber.getModel().getBlogUrl() : null,
                subscriber.getModel() != null ? (subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getYoutubeChannelRegisteredCount() : null) : null,
                subscriber.getModel() != null ? subscriber.getModel().getCatchCopy() : null,
                subscriber.getModel() != null ? (subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getTwitterAccountName() : null) : null,
                subscriber.getModel() != null ? subscriber.getModel().getInstagramAccount() : null,
                subscriber.getModel() != null ? (subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getYoutubeChannelUrl() : null) : null,
                subscriber.getModel() != null ? (subscriber.getModel().getSns() != null ? subscriber.getModel().getSns().getTiktokUserId() : null) : null,
                null,
                null,
                null,
                subscriber.getVideoUrl()
        );
    }

    public SubscriberLimitDto(Offer offer, String twitterAccessToken, String instagramAccessToken,List<CandidateMemo> candidateMemos,CandidateDetail candidateDetail) {
        this(
                offer.getId(),
                offer.getTalent().getUser().getVersion(),
                offer.getTalent().getProfileCode(),
                offer.getStatus() == null ? -1 : offer.getStatus(),
                offer.getStatusText(),
                offer.getTalent().getUser().getName(),
                offer.getTalent().getBirthdate() != null ? String.valueOf(calcAge(offer.getTalent().getBirthdate(),new Date())) : null,
                offer.getTalent().getHeight(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                offer.getTalent().getBmsImageHash1(),
                "https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode(),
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
                offer.getTalent() == null ? Collections.emptyList() : getGenretags(offer.getTalent()),
                offer.getStatus() != null ? (offer.getStatus() == 10 ? (byte)1 : (byte)0) : (byte)0,
                !ListUtils.isEmpty(offer.getJob().getSettlementOrders()) ? offer.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                offer.getJob().getClient().getSettlement() != null ? offer.getJob().getClient().getSettlement().getAccountType() : null,
                offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyCode() : null,
                offer.getJob().getClient().getAgency() != null ? offer.getJob().getClient().getAgency().getAgencyName() : null,
                offer.getTalent().getFacebookFriendCount() != null ? offer.getTalent().getFacebookFriendCount() : 0,
                offer.getTalent().getTwitterFollowerCount() != null ? offer.getTalent().getTwitterFollowerCount() : null,
                offer.getTalent().getInstagramFollowerCount() != null ? offer.getTalent().getInstagramFollowerCount() : null,
                offer.getTalent().getUser().getTypeId() == 2 ? offer.getTalent().getCurrentPrefecturesId() : 0,
                offer.getTalent().getAverageEvaluation(),
                offer.getTalent().getUser().getTypeId(),
                offer.getTalent().getUserId(),
                null,
                offer.getId(),
                offer.getTalent() != null ? offer.getTalent().getAppointments() : 0,
                offer.getTalent() != null ? offer.getTalent().getAverageResponseTime() : null,
                offer.getTalent() != null ? offer.getTalent().getYoutubeUrl() : null,
                getReportFlag(offer.getReport()),
                null,
                twitterAccessToken,
                instagramAccessToken,
                offer.getAddFee(),
                offer.isIncreaseFlag(),
                offer.getIncreaseCondition(),
                offer.getCandidateFlag(),
                isNegotiationFlag(offer.getIncreaseRemunerations()),
                null,
                candidateMemos,
                candidateDetail != null ? candidateDetail.getExternalCheckFlg() : null,
                candidateDetail != null ? candidateDetail.getId() : null,
                offer.getTalent() != null ? offer.getTalent().getOrganizerId() : null,
                offer.getTalent() != null ? offer.getTalent().getGender() : null,
                offer.getTalent() != null ? offer.getTalent().getOccupation() : null,
                offer.getTalent() != null ? (offer.getTalent().getSns() != null ? offer.getTalent().getSns().getTiktokFollowerCount() : null) : null,
                offer.getTalent() != null ? offer.getTalent().getBlogUrl() : null,
                offer.getTalent() != null ? (offer.getTalent().getSns() != null ? offer.getTalent().getSns().getYoutubeChannelRegisteredCount() : null) : null,
                offer.getTalent() != null ? offer.getTalent().getCatchCopy() : null,
                offer.getTalent() != null ? (offer.getTalent().getSns() != null ? offer.getTalent().getSns().getTwitterAccountName() : null) : null,
                offer.getTalent() != null ? offer.getTalent().getInstagramAccount() : null,
                offer.getTalent() != null ? (offer.getTalent().getSns() != null ? offer.getTalent().getSns().getYoutubeChannelUrl() : null) : null,
                offer.getTalent() != null ? (offer.getTalent().getSns() != null ? offer.getTalent().getSns().getTiktokUserId() : null) : null,
                null,
                null,
                null,
                null
        );
    }

    public SubscriberLimitDto(Subscriber subscriber) {
        this(
                subscriber.getId(),
                subscriber.getVersion(),
                subscriber.getProfileCode(),
                subscriber.getSubscriberStatus(),
                subscriber.getSubscriberStatusText(),
                subscriber.getNickname(),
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
                "https://cloudcasting.jp/profile/" + subscriber.getProfileCode(),
                subscriber.getJob() != null ? new JobDto(subscriber.getJob()) : null,
                //TODO 重複取得が発生している
                BigIntObfuscator.obfuscate(subscriber.getJob().getId()),
                subscriber.getJob().getJobName(),
                subscriber.getJob().getClient().getUser().getName(),
                subscriber.getJob().getClient().getUserId(),
                MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL),
                MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_CLIENT),
                subscriber.getMessages().size(),
                MessageListDto.getLatestSenderDatetime(subscriber.getMessages()),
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
                subscriber.getModelId(),
                subscriber.getId(),
                null,
                subscriber.getModel() != null ? subscriber.getModel().getAppointments() : 0,
                subscriber.getModel() != null ? subscriber.getModel().getAverageResponseTime() : null,
                subscriber.getModel() != null ? subscriber.getModel().getYoutubeUrl() : null,
                getReportFlag(subscriber.getReport()),
                subscriber.getMyAppeal(),
                null,
                null,
                subscriber.getAddFee(),
                subscriber.isIncreaseFlag(),
                subscriber.getIncreaseCondition(),
                subscriber.getCandidateFlag(),
                isNegotiationFlag(subscriber.getIncreaseRemunerations()),
                subscriber.getMovie(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                subscriber.getVideoUrl()
        );
    }

    public SubscriberLimitDto(Offer offer) {
        this(
                offer.getId(),
                offer.getTalent().getUser().getVersion(),
                offer.getTalent().getProfileCode(),
                offer.getStatus() == null ? -1 : offer.getStatus(),
                offer.getStatusText(),
                offer.getTalent().getUser().getName(),
                offer.getTalent().getBirthdate() != null ? String.valueOf(calcAge(offer.getTalent().getBirthdate(),new Date())) : null,
                offer.getTalent().getHeight(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                offer.getTalent().getBmsImageHash1(),
                "https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode(),
                offer.getJob() != null ? new JobDto(offer.getJob()) : null,
                //TODO 重複取得が発生している
                BigIntObfuscator.obfuscate(offer.getJob().getId()),
                offer.getJob().getJobName(),
                offer.getJob().getClient().getUser().getName(),
                offer.getJob().getClient().getUserId(),
                MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL),
                MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT),
                offer.getMessages().size(),
                MessageListDto.getLatestSenderDatetime(offer.getMessages()),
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
                offer.getTalent().getUserId(),
                null,
                offer.getId(),
                offer.getTalent() != null ? offer.getTalent().getAppointments() : 0,
                offer.getTalent() != null ? offer.getTalent().getAverageResponseTime() : null,
                offer.getTalent() != null ? offer.getTalent().getYoutubeUrl() : null,
                getReportFlag(offer.getReport()),
                null,
                null,
                null,
                offer.getAddFee(),
                offer.isIncreaseFlag(),
                offer.getIncreaseCondition(),
                offer.getCandidateFlag(),
                isNegotiationFlag(offer.getIncreaseRemunerations()),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    public SubscriberLimitDto(Subscriber subscriber, String twitterAccessToken, String instagramAccessToken,List<CandidateMemo> candidateMemos,CandidateDetail candidateDetail, List<ExtendWebsite> extendWebsites) {
        this(
                subscriber.getId(),
                subscriber.getVersion(),
                subscriber.getProfileCode(),
                subscriber.getSubscriberStatus(),
                subscriber.getSubscriberStatusText(),
                subscriber.getNickname(),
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
                "https://cloudcasting.jp/profile/" + subscriber.getProfileCode(),
                subscriber.getJob() == null ? null : new JobDto(subscriber.getJob()),
                //TODO 重複取得が発生している
                BigIntObfuscator.obfuscateForJobId(subscriber.getJob().getId(), subscriber.getJob().getJobType()),
                subscriber.getJob().getJobName(),
                subscriber.getJob().getClient().getUser().getName(),
                subscriber.getJob().getClient().getUserId(),
                MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_MODEL),
                MessageListDto.hasUnreadMessages(subscriber.getMessages(), MessageListDto.USERTYPE_CLIENT),
                subscriber.getMessages().size(),
                MessageListDto.getLatestSenderDatetime(subscriber.getMessages()),
                subscriber.getModel() == null ? Collections.emptyList() : getGenretags(subscriber.getModel()),
                subscriber.getSettlementStatus(),
                !ListUtils.isEmpty(subscriber.getJob().getSettlementOrders()) ? subscriber.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                subscriber.getJob().getClient().getSettlement() == null ? null : subscriber.getJob().getClient().getSettlement().getAccountType(),
                subscriber.getJob().getClient().getAgency() == null ? null : subscriber.getJob().getClient().getAgency().getAgencyCode(),
                subscriber.getJob().getClient().getAgency() == null ? null : subscriber.getJob().getClient().getAgency().getAgencyName(),
                subscriber.getModel() == null ? 0 : (subscriber.getModel().getFacebookFriendCount() != null ? subscriber.getModel().getFacebookFriendCount() : 0),
                subscriber.getModel() == null ? null : (subscriber.getModel().getTwitterFollowerCount() == null ? null : subscriber.getModel().getTwitterFollowerCount()),
                subscriber.getModel() == null ? null : (subscriber.getModel().getInstagramFollowerCount() == null ? null : subscriber.getModel().getInstagramFollowerCount()),
                subscriber.getModel() == null ? 0 : (subscriber.getModel().getUser().getTypeId() == 2 ? subscriber.getModel().getCurrentPrefecturesId() : 0),
                subscriber.getModel() == null ? 0 : subscriber.getModel().getAverageEvaluation(),
                subscriber.getModel() == null ? 0 : subscriber.getModel().getUser().getTypeId(),
                subscriber.getModelId(),
                subscriber.getId(),
                null,
                subscriber.getModel() == null ? 0 : subscriber.getModel().getAppointments(),
                subscriber.getModel() == null ? null : subscriber.getModel().getAverageResponseTime(),
                subscriber.getModel() == null ? null : subscriber.getModel().getYoutubeUrl(),
                getReportFlag(subscriber.getReport()),
                subscriber.getMyAppeal(),
                twitterAccessToken,
                instagramAccessToken,
                subscriber.getAddFee(),
                subscriber.isIncreaseFlag(),
                subscriber.getIncreaseCondition(),
                subscriber.getCandidateFlag(),
                isNegotiationFlag(subscriber.getIncreaseRemunerations()),
                subscriber.getMovie(),
                candidateMemos,
                candidateDetail == null ? null : candidateDetail.getExternalCheckFlg(),
                candidateDetail == null ? null : candidateDetail.getId(),
                subscriber.getModel() == null ? null : subscriber.getModel().getOrganizerId(),
                subscriber.getModel() == null ? null : subscriber.getModel().getGender(),
                subscriber.getModel() == null ? null : subscriber.getModel().getOccupation(),
                subscriber.getModel() == null ? null : (subscriber.getModel().getSns() == null ? null : subscriber.getModel().getSns().getTiktokFollowerCount()),
                subscriber.getModel() == null ? null : subscriber.getModel().getBlogUrl(),
                subscriber.getModel() == null ? null : (subscriber.getModel().getSns() == null ? null : subscriber.getModel().getSns().getYoutubeChannelRegisteredCount()),
                subscriber.getModel() == null ? null : subscriber.getModel().getCatchCopy(),
                subscriber.getModel() == null ? null : (subscriber.getModel().getSns() == null ? null : subscriber.getModel().getSns().getTwitterAccountName()),
                subscriber.getModel() == null ? null : subscriber.getModel().getInstagramAccount(),
                subscriber.getModel() == null ? null : (subscriber.getModel().getSns() == null ? null : subscriber.getModel().getSns().getYoutubeChannelUrl()),
                subscriber.getModel() == null ? null : (subscriber.getModel().getSns() == null ? null : subscriber.getModel().getSns().getTiktokUserId()),
                null,
                extendWebsites,
                subscriber.getModel() == null ? null : subscriber.getModel().getCountry(),
                subscriber.getVideoUrl()
        );
    }

    public SubscriberLimitDto(Offer offer, String twitterAccessToken, String instagramAccessToken,List<CandidateMemo> candidateMemos,CandidateDetail candidateDetail, List<ExtendWebsite> extendWebsites) {
        this(
                offer.getId(),
                offer.getTalent().getUser().getVersion(),
                offer.getTalent().getProfileCode(),
                offer.getStatus() == null ? -1 : offer.getStatus(),
                offer.getStatusText(),
                offer.getTalent().getUser().getName(),
                offer.getTalent().getBirthdate() == null ? null : String.valueOf(calcAge(offer.getTalent().getBirthdate(), new Date())),
                offer.getTalent().getHeight(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                offer.getTalent().getBmsImageHash1(),
                "https://cloudcasting.jp/profile/" + offer.getTalent().getProfileCode(),
                offer.getJob() == null ? null : new JobDto(offer.getJob()),
                //TODO 重複取得が発生している
                BigIntObfuscator.obfuscateForJobId(offer.getJob().getId(), offer.getJob().getJobType()),
                offer.getJob().getJobName(),
                offer.getJob().getClient().getUser().getName(),
                offer.getJob().getClient().getUserId(),
                MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_MODEL),
                MessageListDto.hasUnreadMessages(offer.getMessages(), MessageListDto.USERTYPE_CLIENT),
                offer.getMessages().size(),
                MessageListDto.getLatestSenderDatetime(offer.getMessages()),
                offer.getTalent() == null ? Collections.emptyList() : getGenretags(offer.getTalent()),
                offer.getStatus() == null ? (byte)0 : (offer.getStatus() == 10 ? (byte)1 : (byte)0),
                !ListUtils.isEmpty(offer.getJob().getSettlementOrders()) ? offer.getJob().getSettlementOrders().iterator().next().getTransactionDatetime() : null,
                offer.getJob().getClient().getSettlement() == null ? null : offer.getJob().getClient().getSettlement().getAccountType(),
                offer.getJob().getClient().getAgency() == null ? null : offer.getJob().getClient().getAgency().getAgencyCode(),
                offer.getJob().getClient().getAgency() == null ? null : offer.getJob().getClient().getAgency().getAgencyName(),
                offer.getTalent().getFacebookFriendCount() == null ? 0 : offer.getTalent().getFacebookFriendCount(),
                offer.getTalent().getTwitterFollowerCount(),
                offer.getTalent().getInstagramFollowerCount(),
                offer.getTalent().getUser().getTypeId() == 2 ? offer.getTalent().getCurrentPrefecturesId() : 0,
                offer.getTalent().getAverageEvaluation(),
                offer.getTalent().getUser().getTypeId(),
                offer.getTalent().getUserId(),
                null,
                offer.getId(),
                offer.getTalent() == null ? 0 : offer.getTalent().getAppointments(),
                offer.getTalent() == null ? null : offer.getTalent().getAverageResponseTime(),
                offer.getTalent() == null ? null : offer.getTalent().getYoutubeUrl(),
                getReportFlag(offer.getReport()),
                null,
                twitterAccessToken,
                instagramAccessToken,
                offer.getAddFee(),
                offer.isIncreaseFlag(),
                offer.getIncreaseCondition(),
                offer.getCandidateFlag(),
                isNegotiationFlag(offer.getIncreaseRemunerations()),
                null,
                candidateMemos,
                candidateDetail == null ? null : candidateDetail.getExternalCheckFlg(),
                candidateDetail == null ? null : candidateDetail.getId(),
                offer.getTalent() == null ? null : offer.getTalent().getOrganizerId(),
                offer.getTalent() == null ? null : offer.getTalent().getGender(),
                offer.getTalent() == null ? null : offer.getTalent().getOccupation(),
                offer.getTalent() == null ? null : (offer.getTalent().getSns() == null ? null : offer.getTalent().getSns().getTiktokFollowerCount()),
                offer.getTalent() == null ? null : offer.getTalent().getBlogUrl(),
                offer.getTalent() == null ? null : (offer.getTalent().getSns() == null ? null : offer.getTalent().getSns().getYoutubeChannelRegisteredCount()),
                offer.getTalent() == null ? null : offer.getTalent().getCatchCopy(),
                offer.getTalent() == null ? null : (offer.getTalent().getSns() == null ? null : offer.getTalent().getSns().getTwitterAccountName()),
                offer.getTalent() == null ? null : offer.getTalent().getInstagramAccount(),
                offer.getTalent() == null ? null : (offer.getTalent().getSns() == null ? null : offer.getTalent().getSns().getYoutubeChannelUrl()),
                offer.getTalent() == null ? null : (offer.getTalent().getSns() == null ? null : offer.getTalent().getSns().getTiktokUserId()),
                null,
                extendWebsites,
                offer.getTalent() == null ? null : offer.getTalent().getCountry(),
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

    private static boolean isNegotiationFlag(List<IncreaseRemuneration> irList) {
        if (irList != null && irList.size() > 0) {
            for (IncreaseRemuneration ir : irList) {
                // adminが「0:未承認」の場合、またはadminが「1:了承済」でcastが「0:未承認」の増額申請がある場合は、増額交渉中と判定
                if (ir.getAdminApprovalFlag() == (byte)0 || (ir.getAdminApprovalFlag() == (byte)1 && ir.getCastAcknowledgmentFlag() == (byte)0)) {
                    return true;
                }
            }
        }
        return false;
    }
}

