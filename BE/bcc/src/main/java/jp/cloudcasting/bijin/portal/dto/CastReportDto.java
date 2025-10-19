package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class CastReportDto {

    private Long id;
    private long version;
    SubscriberDto subscriber;
    //OfferDto offer;
    private Byte status;
    private String review;
    private Date operatedDatetime;
    private Byte evaluation;
    private Timestamp registerDatetime;
    private byte reporterType;
    private String violationType;
    private String violationDetail;
    private long jobId;
    private long clientId;
    private String clientName;
    private String castName;
    private String profileCode;


    public CastReportDto(Report report){
        this(
                report.getId(),
                report.getVersion(),
                report.getSubscriber() != null ? new SubscriberDto(report.getSubscriber()) : new SubscriberDto(report.getOffer()),
                report.getStatus(),
                report.getReview(),
                report.getOperatedDatetime(),
                report.getEvaluation(),
                report.getRegisterDatetime(),
                report.getReporterType(),
                report.getViolationType(),
                report.getViolationDetail(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getId() : report.getOffer().getJob().getId(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getClient().getUserId() : report.getOffer().getJob().getClient().getUserId(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getClient().getUser().getName() : report.getOffer().getJob().getClient().getUser().getName(),
                report.getSubscriber() != null ? report.getSubscriber().getModel().getUser().getName() : report.getOffer().getUserByReceiverId().getName(),
                report.getSubscriber() != null ? report.getSubscriber().getModel().getProfileCode() : report.getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode()
        );
    }
}
