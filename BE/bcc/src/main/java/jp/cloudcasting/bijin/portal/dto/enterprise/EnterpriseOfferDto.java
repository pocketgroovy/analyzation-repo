package jp.cloudcasting.bijin.portal.dto.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * 案件 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class EnterpriseOfferDto {

    private long jobId;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private int offerType;
    private String clientName;
    private String mainImg;
    private String workPrefectureId;
    private Timestamp workStartDatetime;
    private Timestamp recruitmentEndDatetime;
    private long offerId;
    private byte status;
    private String castName;
    private long userId;

    public EnterpriseOfferDto(long jobId, String jobName, byte jobType, int offerType, String clientName,
            String mainImg, String workPrefectureId, Timestamp workStartDatetime, Timestamp recruitmentEndDatetime,
            long offerId, byte status, String castName, long userId) {
                this.jobId = jobId;
                this.jobToken = BigIntObfuscator.obfuscateForJobId(jobId, jobType);
                this.jobName = jobName;
                this.jobType = jobType;
                this.offerType = offerType;
                this.clientName = clientName;
                this.mainImg = mainImg;
                this.workPrefectureId = workPrefectureId;
                this.workStartDatetime = workStartDatetime;
                this.recruitmentEndDatetime = recruitmentEndDatetime;
                this.offerId = offerId;
                this.status = status;
                this.castName = castName;
                this.userId = userId;
    }
    
}
