package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.JobMail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;

import java.util.Date;


@Data
@AllArgsConstructor
@ToString
public class JobMailDto {

    private long id;
    private String name;
    private String email;
    private String jobName;
    private Date recruitmentStartDatetime;
    private Date recruitmentEndDatetime;

    public JobMailDto(JobMail jobmail) {
        this(
            jobmail.getId(),
            jobmail.getName(),
            jobmail.getEmail(),
            jobmail.getJobName(),
            jobmail.getRecruitmentStartDatetime(),
            jobmail.getRecruitmentEndDatetime()
        );
    }

}
