package jp.cloudcasting.bijin.v2.model.dto;

import java.time.LocalDateTime;
import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class JobCancelResponseDto {

    private Long id;
    private Long jobId;
    private Long modelId;
    private String profileCode;
    private Long orderId;
    private Byte type;
    private Integer rate;
    private Long amount;
    private String reason;
    private String remarks;
    private Byte status;
    private Byte orderType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String modelName;

    public JobCancelResponseDto(JobCancelEntity jc, String profileCode) {
        this.id = jc.getId();
        this.jobId = jc.getJobId();
        this.modelId = jc.getModelId();
        this.orderId = jc.getOrderId();
        this.type = jc.getType();
        this.rate = jc.getRate();
        this.amount = jc.getAmount();
        this.reason = jc.getReason();
        this.remarks = jc.getRemarks();
        this.status = jc.getStatus();
        this.orderType = jc.getOrderType();
        this.createdAt = jc.getCreatedAt();
        this.updatedAt = jc.getUpdatedAt();
        this.profileCode = profileCode;
    }

    public JobCancelResponseDto(JobCancelEntity jc, String profileCode, String modelName) {
        this.id = jc.getId();
        this.jobId = jc.getJobId();
        this.modelId = jc.getModelId();
        this.orderId = jc.getOrderId();
        this.type = jc.getType();
        this.rate = jc.getRate();
        this.amount = jc.getAmount();
        this.reason = jc.getReason();
        this.remarks = jc.getRemarks();
        this.status = jc.getStatus();
        this.orderType = jc.getOrderType();
        this.createdAt = jc.getCreatedAt();
        this.updatedAt = jc.getUpdatedAt();
        this.profileCode = profileCode;
        this.modelName = modelName;
    }
}
