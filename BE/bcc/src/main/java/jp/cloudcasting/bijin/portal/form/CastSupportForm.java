package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CastSupportForm {
    public CastSupportForm(){}
    private String profileCode;
    private String realName;
    private String nickName;
    private String birthDay;
    private String email;
    private Long contactOption;
    private String receivableEmail;
    private String device;
    private String osVersion;
    private String offerId;
    private String offerName;
    private String clientName;
    private String message;
    private String image1;
    private String image2;
    private String image3;
    private String image4;
    private String screenShot;
}
