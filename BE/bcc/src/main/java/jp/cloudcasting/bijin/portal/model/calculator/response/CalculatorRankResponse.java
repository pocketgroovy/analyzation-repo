package jp.cloudcasting.bijin.portal.model.calculator.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
public class CalculatorRankResponse {

    private Long ggId;

    private Long wkId;

    private String profileCode;

    private boolean existsYoutube;

    private boolean existsTwitter;

    private boolean existsInstagram;

    private boolean existsTiktok;

    private boolean existsYoutubeAvgPlayCount;

    private Double youtubeAvgPlayCount;
}
