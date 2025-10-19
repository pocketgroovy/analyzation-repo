package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

@Data
public class JobCancelLightDto {
    private Long jobId;
    private String jobToken;
    private Byte jobType;
    private Byte clientType;
}
