package jp.cloudcasting.bijin.v2.model.dto;

import java.sql.Timestamp;
import lombok.Data;

@Data
public class JobCancelDto {

    private Long jobCancelId;
    private Long castId;
    private String castName;
    private String profileCode;
    private Long orderId;
    private Long clientId;
    private String clientName;
    private Byte clientType;
    private Long jobId;
    private Byte jobType;
    private String jobName;
    private Timestamp createdAt;
    private Byte jobCancelStatus;
}
