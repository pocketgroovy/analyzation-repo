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
public class EnterpriseCopyrightAgreementDto {
    private long id;
    private String jobToken;
    private String jobName;
    private byte jobType;
    private String mainImg;
    private Byte imageUsageNoLimit;
    private Date imageUsageStart;
    private Date imageUsageEnd;
    private String informationPlace;

    public EnterpriseCopyrightAgreementDto(long id, String jobName, byte jobType, String mainImg, Byte imageUsageNoLimit, Date imageUsageStart, Date imageUsageEnd, String informationPlace) {
        this.id = id;
        this.jobToken = BigIntObfuscator.obfuscateForJobId(id, jobType);
        this.jobName = jobName;
        this.jobType = jobType;
        this.mainImg = mainImg;
        this.imageUsageNoLimit = imageUsageNoLimit;
        this.imageUsageStart = imageUsageStart;
        this.imageUsageEnd = imageUsageEnd;
        this.informationPlace = informationPlace;
    }
    
}
