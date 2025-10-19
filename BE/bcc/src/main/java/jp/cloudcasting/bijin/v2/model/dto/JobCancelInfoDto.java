package jp.cloudcasting.bijin.v2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobCancelInfoDto {

    private Long jobId;
    private Long modelId;
    private boolean addSettlementFlag;
    private Byte cancelStatus;
    private Byte paymentType;
}
