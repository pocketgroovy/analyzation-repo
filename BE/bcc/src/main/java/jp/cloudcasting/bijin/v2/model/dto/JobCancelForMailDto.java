package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

@Data
public class JobCancelForMailDto {

    private Long jobCancelId;
    private String clientName;
    private String clientEmail;
    private String subdomain;
    private Long jobId;
    private String jobName;
    private String jobToken;
    private String castName;
    private String profileCode;
    private Long orderId;
    private Byte usageCorporateAbbreviation;
    private String corporateAbbreviation;
}
