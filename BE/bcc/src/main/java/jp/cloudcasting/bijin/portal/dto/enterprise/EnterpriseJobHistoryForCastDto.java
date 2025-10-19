package jp.cloudcasting.bijin.portal.dto.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

/**
 * DTO
 */
@Data
@AllArgsConstructor
@ToString
public class EnterpriseJobHistoryForCastDto {
    private long id;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private int offerType;
    private String mainImg;
    private String workPrefectureId;
    private Date recruitmentEndDatetime;
    private Date workStartDatetime;

    public EnterpriseJobHistoryForCastDto(long id, String jobName, byte jobType, int offerType, String mainImg, String workPrefectureId, Date recruitmentEndDatetime, Date workStartDatetime) {
        this.id = id;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
        this.jobName = jobName;
        this.jobType = jobType;
        this.offerType = offerType;
        this.mainImg = mainImg;
        this.workPrefectureId = workPrefectureId;
        this.recruitmentEndDatetime = recruitmentEndDatetime;
        this.workStartDatetime = workStartDatetime;
    }
    
}
