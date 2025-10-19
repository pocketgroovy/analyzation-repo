package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.OfferSimple;
import jp.cloudcasting.bijin.common.entity.SubscriberSimple;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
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
 * 履歴 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AllHistoryListDto {

    private long subscriberId;
    private String profileCode;
    private byte subscriberStatus;
    private Date registerDatetime;
    private long jobId;
    private String jobToken;
    private String jobName;
    private String mainImg;
    private String clientName;
    private short applicantCount;
    private Integer appearanceFee;
    private String workPrefectureId;
    private Byte settlementOrderStatus;
    private Byte settlementStatus;

    private Long id;
    private String offerToken;
    private String offerJobToken;
    private String name;
    private long receiverId;
    private byte status;
    private String workPlace;
    private Date sortDate;
    private boolean approvalPendingFlag;
    private byte reporterType;
    private byte jobType;
    private byte approvalStatus;
    private Date recruitmentEndDatetime;
    private Long settlementOrderId;


    public AllHistoryListDto(SubscriberSimple subscriber) {
        subscriberId = subscriber.getId();
        profileCode = subscriber.getProfileCode();
        subscriberStatus = subscriber.getSubscriberStatus();
        registerDatetime = subscriber.getRegisterDatetime();
        jobId = subscriber.getJobId();
        jobType = subscriber.getJobType();
        jobToken = BigIntObfuscator.obfuscateForJobId(subscriber.getJobId(), subscriber.getJobType());
        jobName = subscriber.getJobName();
        mainImg = subscriber.getMainImg();
        clientName = subscriber.getClientName();
        applicantCount = subscriber.getApplicantCount();
        appearanceFee = subscriber.getAppearanceFee();
        workPrefectureId = subscriber.getWorkPrefectureId();
        settlementStatus = subscriber.getSettlementStatus();
        settlementOrderId = subscriber.getSettlementOrderId();
        sortDate = subscriber.getWorkEndDatetime();
        approvalPendingFlag = getApprovalPendingFlag(subscriber.getIncreaseRemunerations());
        reporterType = subscriber.getReporterType();
        recruitmentEndDatetime = subscriber.getRecruitmentEndDatetime();
    }

    public AllHistoryListDto(OfferSimple offer) {
        id = offer.getId();
        offerToken = BigIntObfuscator.obfuscate(offer.getId());
        offerJobToken = BigIntObfuscator.obfuscate(offer.getJobId());
        name = offer.getName();
        receiverId = offer.getUserByReceiverId().getId();
        status = offer.getStatus();
        workPlace = offer.getWorkPlace();
        profileCode = offer.getOfferModel() == null ? null : offer.getOfferModel().getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode();
        settlementOrderStatus = offer.getSettlementOrder() != null ? offer.getSettlementOrder().getStatus() :  null;
        sortDate = offer.getWorkEndDatetime();
        approvalPendingFlag = getApprovalPendingFlag(offer.getIncreaseRemunerations());
        reporterType = offer.getReporterType();
        jobToken = BigIntObfuscator.obfuscateForJobId(offer.getJobId(), offer.getJobType());
        jobType = offer.getJobType();
        jobName = offer.getJobName();
        mainImg = offer.getMainImg();
        approvalStatus = offer.getApprovalStatus();
        recruitmentEndDatetime = offer.getRecruitmentEndDatetime();
        settlementOrderId = offer.getSettlementOrderId();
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
