package jp.cloudcasting.bijin.portal.model.calculator.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OfferAtEventRequest {

    @NotNull
    private long ggId;

    @NotNull
    private long wkId;

    @NotNull
    private int constraintTimeId;

    @NotNull
    private int placeOfEventId;

    private int amountOfTravelId;

    @NotNull
    private int mediaAttractionId;

    @NotNull
    private int optionUseImageId;
}
