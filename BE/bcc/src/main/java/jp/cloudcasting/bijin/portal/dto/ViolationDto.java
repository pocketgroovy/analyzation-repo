package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Report;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

@Data
@AllArgsConstructor
@ToString
public class ViolationDto {
    private Long id;
    private long version;
    private Timestamp registerDatetime;
    private byte reporterType;
    private String violationType;
    private String violationDetail;
    private long jobId;
    private byte jobType;
    private long clientId;
    private String clientName;
    private String castName;
    private String profileCode;
    private byte clientTypeId;

    public ViolationDto(Report report){
        this(
                report.getId(),
                report.getVersion(),
                report.getRegisterDatetime(),
                report.getReporterType(),
                report.getViolationType(),
                report.getViolationDetail(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getId() : report.getOffer().getJob().getId(),
                report.getSubscriber() != null ? (byte)0 : (byte)1,
                report.getSubscriber() != null ? report.getSubscriber().getJob().getClient().getUserId() : report.getOffer().getJob().getClient().getUserId(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getClient().getUser().getName() : report.getOffer().getJob().getClient().getUser().getName(),
                report.getSubscriber() != null ? report.getSubscriber().getModel().getUser().getName() : report.getOffer().getUserByReceiverId().getName(),
                report.getSubscriber() != null ? report.getSubscriber().getModel().getProfileCode() : report.getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode(),
                report.getSubscriber() != null ? report.getSubscriber().getJob().getClient().getUser().getTypeId() : report.getOffer().getJob().getClient().getUser().getTypeId()
        );
    }
}
