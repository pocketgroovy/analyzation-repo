package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Data;

@Data
public class JobCancelDetailDto {

    private Long jobCancelId;
    private Long clientId;
    private String clientName;
    private Byte clientType;
    private Long jobId;
    private Byte jobType;
    private String jobName;
    private Byte type;
    private Integer rate;
    private Long amount;
    private Long modelId;
    private String modelName;
    private String profileCode;
    private String reason;
    private Long orderId;
    private Byte paymentType;
    private String remarks;
    private Byte status;
}
