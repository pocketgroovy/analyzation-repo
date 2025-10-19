package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Objects;

/**
 * EPJobHistory DTO
 */
@Data
@AllArgsConstructor
@ToString
public class EPJobHistoryDto {

    private long jobId;
    private String jobToken;
    private Long offerId;
    private String jobName;
    private byte jobType;
    private int offerType;
    private String mainImg;
    private String clientName;
    private String workPrefectureId;
    private Timestamp workStartDatetime;
    private Timestamp recruitmentEndDatetime;
    private String status;
    private String modelName;
    private Long modelId;
    private byte reporterFlag;
    private Long reportId;
    private byte settlementOrderStatus;
    private Boolean isStartCCInvoice;
    private Boolean addSettlementFlag;
    private Byte typeCancel;
    private Integer statusCancel;
    private Long clientId;

    public EPJobHistoryDto(long jobId, long offerId, String jobName, byte jobType, int offerType, String mainImg, String clientName,
                           String workPrefectureId, Timestamp workStartDatetime, Timestamp recruitmentEndDatetime, byte subscriberStatus,
                           byte status, String modelName, long modelId, byte reporterFlag, long settlementOrderId, long reportId,
                           byte settlementOrderStatus, boolean isStartCCInvoice, Boolean addSettlementFlag, Byte typeCancel, Integer statusCancel, Long clientId) {
        this.jobId = jobId;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
        this.offerId = offerId;
        this.jobName = jobName;
        this.jobType = jobType;
        this.offerType = offerType;
        this.clientName = clientName;
        this.mainImg = mainImg;
        this.workPrefectureId = workPrefectureId;
        this.workStartDatetime = workStartDatetime;
        this.recruitmentEndDatetime = recruitmentEndDatetime;
        this.status = getStatusText(subscriberStatus, status, jobType, settlementOrderId, recruitmentEndDatetime,
                typeCancel, statusCancel);
        this.modelName = modelName;
        this.modelId = modelId;
        this.reporterFlag = reporterFlag;
        this.reportId = reportId;
        this.settlementOrderStatus = settlementOrderStatus;
        this.isStartCCInvoice = isStartCCInvoice;
        this.addSettlementFlag = addSettlementFlag;
        this.typeCancel = typeCancel;
        this.statusCancel = statusCancel;
        this.clientId = clientId;
    }

    Timestamp now = new Timestamp(System.currentTimeMillis());

    private String getStatusText(byte subscriberStatusNumber, byte offerStatusNumber, byte jobType,
                                 Long settlementOrderId, Timestamp recruitmentEndDatetime,
                                 Byte typeCancel, Integer statusCancel) {
        String statusText;
        final Long IS_NOT_SET = (long)0;
        if (jobType == Constants.Job.Jobtype.SUBSCRIBE) {
            switch (subscriberStatusNumber) {
                case Constants.Subscriber.SubscriberStatus.NOT_PASS:
                case Constants.Subscriber.SubscriberStatus.REFUSAL:
                    statusText = Constants.EnterpriseSubscriberStatusText.UNSUCCESS;
                    break;
                case Constants.Subscriber.SubscriberStatus.PASS:
                    statusText = (Objects.isNull(settlementOrderId) || settlementOrderId.equals(IS_NOT_SET)) ? Constants.EnterpriseSubscriberStatusText.UNSETTLED : Constants.EnterpriseSubscriberStatusText.SETTLED;
                    break;
                default:
                    statusText = Constants.EnterpriseSubscriberStatusText.CONSIDER;
            }
        } else {
            switch (offerStatusNumber) {
                case Constants.Offer.OfferStatus.NOT_ESTABLISHMENT:
                case Constants.Offer.OfferStatus.FAIL:
                    statusText = Constants.EnterpriseOfferStatusText.UNSUCCESS;
                    break;
                case Constants.Offer.OfferStatus.NOT_PASS:
                    statusText = Constants.EnterpriseOfferStatusText.NOT_PASS;
                    break;
                case Constants.Offer.OfferStatus.OFFERING:
                    int value = recruitmentEndDatetime.compareTo(now);
                    if (value < 0) {
                        statusText = Constants.EnterpriseOfferStatusText.EXPRIED;
                    } else {
                        statusText = Constants.EnterpriseOfferStatusText.NOT_EXPRIED;
                    }
                    break;
                case Constants.Offer.OfferStatus.SUBSTITUTE:
                    statusText = Constants.EnterpriseOfferStatusText.SUBSTITUTE;
                    break;
                case Constants.Offer.OfferStatus.ESTABLISHMENT:
                    statusText = Constants.EnterpriseOfferStatusText.UNSETTLED;
                    break;
                case Constants.Offer.OfferStatus.ESTABLISHED_AND_SETTLED:
                    statusText = Constants.EnterpriseOfferStatusText.SETTLED;
                    break;
                default:
                    statusText = Constants.EnterpriseOfferStatusText.CONSIDER;
            }
        }
        if (statusCancel != null && typeCancel != null) {
            if (statusCancel == CancelStatus.APPROVE.getValue() && typeCancel == CancelType.CLIENT.getValue()) {
                statusText = Constants.EnterpriseOfferStatusText.CANCEL_BY_CLIENT;
            } else if (statusCancel == CancelStatus.APPROVE.getValue() && typeCancel == CancelType.CAST.getValue()) {
                statusText = Constants.EnterpriseOfferStatusText.CANCEL_BY_CAST;
            }
        }
        return statusText;
    }
}
