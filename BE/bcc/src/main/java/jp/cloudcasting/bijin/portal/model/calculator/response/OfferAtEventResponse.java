package jp.cloudcasting.bijin.portal.model.calculator.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OfferAtEventResponse {
    private Integer salaryBelow;
    private Integer salaryAbove;
    private String constraintTimeName;
    private Integer travelExpenseFactor;
    private String mediaAttractionName;
    private String useImageToPromoteEventName;
}
