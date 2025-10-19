package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.thymeleaf.util.ListUtils;
import org.apache.commons.lang3.StringUtils;
import jp.cloudcasting.bijin.common.entity.AllianceCustom;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

@Data
@AllArgsConstructor
@ToString
public class AllianceCustomDto {

    private long allianceId;
    private String logoImg;
    private String loginHeaderBackgroundImg;
    private String loginHeaderImg;
    private String loginHeaderUrl1;
    private String loginHeaderUrl2;
    private String linkText1;
    private String linkUrl1;
    private String linkText2;
    private String linkUrl2;
    private String linkText3;
    private String linkUrl3;
    private String linkText4;
    private String linkUrl4;
    private String linkText5;
    private String linkUrl5;
    private String link2Text1;
    private String link2Url1;
    private String link2Text2;
    private String link2Url2;
    private String link2Text3;
    private String link2Url3;
    private String link2Text4;
    private String link2Url4;
    private String link2Text5;
    private String link2Url5;
    private String helpUrl;
    private String contactUrl;
    private Long recommendTag;
    private Byte billingType;
    private String billingName;
    private String billingDisplayText;
    private Byte identificationCodeFlg;
    private String identificationCodeDisplayText;
    private String urlInputDescription;
    private Date created;
    private String genreTag;
    private String agreementLinkUrl;
    private String agreementLinkText;
    private String contactDestinationName;
    private String contactDestinationEmail;
    private String mvLink;
    private Integer showCastFlg;
    private String title;
    private String description;
    private String ogTitle;
    private String ogDescription;
    private String ogImage;
    private String favicon;

    public AllianceCustomDto() {};

    public AllianceCustomDto(AllianceCustom allianceCustom, List<Long> genreTagList) {
        this(
                allianceCustom.getId(), 
                allianceCustom.getLogoImg(), 
                allianceCustom.getLoginHeaderBackgroundImg(),
                allianceCustom.getLoginHeaderImg(), 
                allianceCustom.getLoginHeaderUrl1(),
                allianceCustom.getLoginHeaderUrl2(),
                allianceCustom.getLinkText1(),
                allianceCustom.getLinkUrl1(),
                allianceCustom.getLinkText2(),
                allianceCustom.getLinkUrl2(),
                allianceCustom.getLinkText3(),
                allianceCustom.getLinkUrl3(),
                allianceCustom.getLinkText4(),
                allianceCustom.getLinkUrl4(),
                allianceCustom.getLinkText5(),
                allianceCustom.getLinkUrl5(),
                allianceCustom.getLink2Text1(),
                allianceCustom.getLink2Url1(),
                allianceCustom.getLink2Text2(),
                allianceCustom.getLink2Url2(),
                allianceCustom.getLink2Text3(),
                allianceCustom.getLink2Url3(),
                allianceCustom.getLink2Text4(),
                allianceCustom.getLink2Url4(),
                allianceCustom.getLink2Text5(),
                allianceCustom.getLink2Url5(),
                allianceCustom.getHelpUrl(),
                allianceCustom.getContactUrl(),
                allianceCustom.getRecommendTag(),
                allianceCustom.getBillingType(),
                allianceCustom.getBillingName(),
                allianceCustom.getBillingDisplayText(),
                allianceCustom.getIdentificationCodeFlg(),
                allianceCustom.getIdentificationCodeDisplayText(),
                allianceCustom.getUrlInputDescription(),
                allianceCustom.getCreated(),
                StringUtils.join(genreTagList, ","),
                allianceCustom.getAgreementLinkUrl(),
                allianceCustom.getAgreementLinkText(),
                allianceCustom.getContactDestinationName(),
                allianceCustom.getContactDestinationEmail(),
                allianceCustom.getMvLink(),
                allianceCustom.getShowCastFlg(),
                allianceCustom.getTitle(),
                allianceCustom.getDescription(),
                allianceCustom.getOgTitle(),
                allianceCustom.getOgDescription(),
                allianceCustom.getOgImage(),
                allianceCustom.getFavicon()
            );
    }

    public AllianceCustomDto(AllianceCustom allianceCustom) {
        this(
                allianceCustom.getId(), 
                allianceCustom.getLogoImg(), 
                allianceCustom.getLoginHeaderBackgroundImg(),
                allianceCustom.getLoginHeaderImg(), 
                allianceCustom.getLoginHeaderUrl1(),
                allianceCustom.getLoginHeaderUrl2(),
                allianceCustom.getLinkText1(),
                allianceCustom.getLinkUrl1(),
                allianceCustom.getLinkText2(),
                allianceCustom.getLinkUrl2(),
                allianceCustom.getLinkText3(),
                allianceCustom.getLinkUrl3(),
                allianceCustom.getLinkText4(),
                allianceCustom.getLinkUrl4(),
                allianceCustom.getLinkText5(),
                allianceCustom.getLinkUrl5(),
                allianceCustom.getLink2Text1(),
                allianceCustom.getLink2Url1(),
                allianceCustom.getLink2Text2(),
                allianceCustom.getLink2Url2(),
                allianceCustom.getLink2Text3(),
                allianceCustom.getLink2Url3(),
                allianceCustom.getLink2Text4(),
                allianceCustom.getLink2Url4(),
                allianceCustom.getLink2Text5(),
                allianceCustom.getLink2Url5(),
                StringUtils.isEmpty(allianceCustom.getHelpUrl()) ? "https://guide.cloudcasting.jp/" : allianceCustom.getHelpUrl(),
                StringUtils.isEmpty(allianceCustom.getContactUrl()) ? "https://cloudcasting.jp/contact/" : allianceCustom.getContactUrl(), 
                allianceCustom.getRecommendTag(),
                allianceCustom.getBillingType(),
                allianceCustom.getBillingName(),
                allianceCustom.getBillingDisplayText(),
                allianceCustom.getIdentificationCodeFlg(),
                allianceCustom.getIdentificationCodeDisplayText(),
                allianceCustom.getUrlInputDescription(),
                allianceCustom.getCreated(),
                null,
                allianceCustom.getAgreementLinkUrl(),
                allianceCustom.getAgreementLinkText(),
                StringUtils.isEmpty(allianceCustom.getContactDestinationName()) ? "クラウドキャスティング運営事務局" : allianceCustom.getContactDestinationName(),
                StringUtils.isEmpty(allianceCustom.getContactDestinationEmail()) ? "client-contact@cloudcasting.jp" : allianceCustom.getContactDestinationEmail(),
                allianceCustom.getMvLink(),
                allianceCustom.getShowCastFlg(),
                allianceCustom.getTitle(),
                allianceCustom.getDescription(),
                allianceCustom.getOgTitle(),
                allianceCustom.getOgDescription(),
                allianceCustom.getOgImage(),
                allianceCustom.getFavicon()
            );
    }

    public long getId() {
        return this.allianceId;
    }
}
