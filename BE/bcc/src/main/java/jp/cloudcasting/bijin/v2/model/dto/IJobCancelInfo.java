package jp.cloudcasting.bijin.v2.model.dto;

public interface IJobCancelInfo {
    Long getJobId();
    Long getOrderId();
    Long getModelId();
    Byte getStatus();
    Boolean getAddSettlementFlag();
}
