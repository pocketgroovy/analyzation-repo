package jp.cloudcasting.bijin.v2.model.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IncreaseRemunerationDto {

    private Long remunerationId;
    private Integer addFee;
    private Boolean increaseFlag;
    private String increaseCondition;
    private Long updateOrderId;
    private Float remuneration;
    private Float serviceFee;
    private Float balance;
    private Byte increaseType;
}
