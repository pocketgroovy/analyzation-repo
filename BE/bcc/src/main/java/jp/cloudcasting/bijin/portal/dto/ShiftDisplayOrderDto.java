package jp.cloudcasting.bijin.portal.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class ShiftDisplayOrderDto {

    @NotNull
    @Min(value = 1)
    @Max(value = 20)
    private Integer newDisplayOrder;
}
