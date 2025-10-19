package jp.cloudcasting.bijin.portal.model.calculator.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CalculatorKeywordResponse {
    private Long googleSearchCastId;
    private String searchKey;
    private String wikiLink;
    private String profileCode;
}
