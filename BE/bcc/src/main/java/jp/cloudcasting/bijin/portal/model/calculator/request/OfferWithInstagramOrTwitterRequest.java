package jp.cloudcasting.bijin.portal.model.calculator.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OfferWithInstagramOrTwitterRequest {

    @NotNull
    private long ggId;

    @NotNull
    private long wkId;

    private String profileCode;

    @NotNull
    private boolean existsTwitter;

    @NotNull
    private boolean existsInstagram;

    @NotNull
    private boolean existsTiktok;

    @NotNull
    private int snsOperationId;

    @NotNull
    private int secondaryUseSnsId;

    @NotNull
    private int numberOfPostsOnSnsId;
}
