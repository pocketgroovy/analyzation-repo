package jp.cloudcasting.bijin.v2.model.dto;

import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModelCancelDto {

    private Long modelId;
    private String profileCode;
    private String name;
    private String bmsImageHash1;
    private Long orderId;
    private boolean addSettlementFlag;
    private CancelStatus cancelStatus;
    private boolean active;

    public ModelCancelDto(Long orderId, Long modelId, Byte status, Boolean addSettlementFlag) {
        this.orderId = orderId;
        this.modelId = modelId;
        this.cancelStatus = CancelStatus.getEnum(status);
        this.addSettlementFlag = addSettlementFlag;
    }
}
