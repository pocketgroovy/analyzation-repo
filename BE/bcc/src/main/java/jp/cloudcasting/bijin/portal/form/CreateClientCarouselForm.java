package jp.cloudcasting.bijin.portal.form;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
public class CreateClientCarouselForm {
    private String bannerImg;
    @NotEmpty
    private String destinationUrl;
    @NotNull
    private Short target;
    private String alt;
    @NotNull
    private Short status;
}
