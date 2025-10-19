package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 代理店 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OfferRecommendListDto {

    private long jobId;
    private long modelId;
    private String profileCode;
    private String clientName;
    private String jobName;
    private String modelName;
    private String productionName;
    private Date createDate;
    private int typeId;
    private int recommendLevel;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
    private int clientTypeId;
    private String reasonSendingProposal;
    private String detailedReason;

}