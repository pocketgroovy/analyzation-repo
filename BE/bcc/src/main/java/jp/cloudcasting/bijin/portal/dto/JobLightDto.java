package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobLightDto {

    private long id;
    private String jobName;
    private byte jobType;
    private byte approvalStatus;
    private long clientId;
    private String clientName;
    private String agencyName;
    private Short applicantCount;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;
    private Date workStartDatetime;
    private Short passLevel;
    private Boolean adminJobSettlementStatus;
    private Float serviceCastFee;
    private Boolean isPaidJob;
    private Byte recommendLevel;

    //admin 案件一覧
    public JobLightDto(long id,
                       String jobName,
                       byte jobType,
                       byte approvalStatus,
                       long clientId,
                       String clientName,
                       String agencyName,
                       Short applicantCount,
                       Date recruitmentStartDatetime,
                       Date recruitmentEndDatetime,
                       Date workStartDatetime,
                       Short passLevel,
                       Float serviceCastFee,
                       Boolean isPaidJob,
                       Byte recommendLevel
    ) {
        this.id = id;
        this.jobName = jobName;
        this.jobType = jobType;
        this.approvalStatus = approvalStatus;
        this.clientId = clientId;
        this.clientName = clientName;
        this.agencyName = agencyName;
        this.applicantCount = applicantCount;
        this.recruitmentStartDatetime = recruitmentStartDatetime;
        this.recruitmentEndDatetime = recruitmentEndDatetime;
        this.workStartDatetime = workStartDatetime;
        this.passLevel = passLevel;
        this.serviceCastFee = serviceCastFee;
        this.isPaidJob = isPaidJob;
        this.recommendLevel = recommendLevel;
    }
}
