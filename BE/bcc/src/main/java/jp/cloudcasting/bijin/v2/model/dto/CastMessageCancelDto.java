package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CastMessageCancelDto {
    private Long jobId;
    private Long modelId;
    private Integer cancelType;
}
