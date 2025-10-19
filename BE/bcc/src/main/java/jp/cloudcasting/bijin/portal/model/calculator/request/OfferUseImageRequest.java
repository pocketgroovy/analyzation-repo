package jp.cloudcasting.bijin.portal.model.calculator.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OfferUseImageRequest {

    @NotNull
    private long ggId;

    @NotNull
    private long wkId;

    @NotNull
    private int constraintTimeUseImageId;

    @NotNull
    private int monopolisticCompetitionId;

    @NotNull
    private int scopeOfUseId;

    @NotNull
    private int operatingTimeId;
}
