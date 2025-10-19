package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 完了報告 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ReportDto {
    private Long id;
    private long version;
    private OfferDto offer;
    private SubscriberDto subscriber;
    private Byte status;
    private String review;
    private Date operatedDatetime;
    private Byte evaluation;
    private Long absenceCount;
    private byte reporterType;

    public ReportDto(Report report){
        this(
                report.getId(),
                report.getVersion(),
                report.getOffer() != null ? new OfferDto(report.getOffer()) : null,
                report.getSubscriber() != null ? new SubscriberDto(report.getSubscriber()) : null,
                report.getStatus(),
                report.getReview(),
                report.getOperatedDatetime(),
                report.getEvaluation(),
                (long)0,
                report.getReporterType()
        );
    }
}
