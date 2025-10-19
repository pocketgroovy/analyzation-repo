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
public class ClientReportDto {
    private Long id;
    private long version;
    private SubscriberDto subscriber;
    private Byte status;
    private String review;
    private Date operatedDatetime;
    private Byte evaluation;
    private Long absenceCount;
    private byte reporterType;

    public ClientReportDto(Report report){
        this(
                report.getId(),
                report.getVersion(),
                report.getSubscriber() != null ? new SubscriberDto(report.getSubscriber()) : new SubscriberDto(report.getOffer()),
                report.getStatus(),
                report.getReview(),
                report.getOperatedDatetime(),
                report.getEvaluation(),
                (long)0,
                report.getReporterType()
        );
    }
}
