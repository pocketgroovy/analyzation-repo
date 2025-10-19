package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;


/**
 * TOPページ公開案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class JobLimitDto {
    private Long id;
    private String jobName;
    private String jobDetails;
    private byte jobType;
    private String jobToken;
    private String clientName;
    private Short applicantCount;
    private String mainImg;
    private Integer appearanceFee;
    private Byte openFlag;
    private Integer offerType;

    public JobLimitDto(Job job){
        this(
                job.getId(),
                job.getJobName(),
                job.getJobDetails(),
                job.getJobType(),
                BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()),
                job.getClientName(),
                job.getApplicantCount(),
                job.getMainImg(),
                job.getAppearanceFee(),
                job.getOpenFlag(),
                job.getOfferType()
                );
    }
}
