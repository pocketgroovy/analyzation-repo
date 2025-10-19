package jp.cloudcasting.bijin.portal.model.calculator.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OfferPromoteSnsResponse {
    private Integer salaryBelow;
    private Integer salaryAbove;
    private String snsOperationName;
    private String numberOfPostsOnSnsName;
    private int secondaryUseSnsId;
    private String secondaryUseSnsName;
}
