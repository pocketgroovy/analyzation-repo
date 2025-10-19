package jp.cloudcasting.bijin.portal.model.calculator.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OfferUseImageResponse {
    private Integer salaryBelow;
    private Integer salaryAbove;
    private String constraintTimeUseImageName;
    private int operatingTimeId;
    private String operatingTimeName;
    private String scopeOfUseName;
    private String monopolisticCompetitionName;
}
