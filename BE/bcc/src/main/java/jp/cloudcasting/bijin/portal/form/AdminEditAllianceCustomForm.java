package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.AllianceCustom;
import jp.cloudcasting.bijin.portal.dto.AllianceCustomDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * アライアンス編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminEditAllianceCustomForm extends RecordForm<AllianceCustom, AllianceCustomDto> {
    
    // @NotEmpty
    // @Length(max = Constants.Agency.AGENCY_NAME_MAX_LENGTH)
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
    private String genreTag;
    private Long recommendTag;
    private Byte billingType;
    private String billingName;
    private String billingDisplayText;
    private Byte identificationCodeFlg;
    private String identificationCodeDisplayText;
    private String urlInputDescription;
    private Date created;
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

    public AdminEditAllianceCustomForm() {
        super(AllianceCustom.class, AllianceCustomDto.class);
    }

    public AdminEditAllianceCustomForm(AllianceCustom src) {
        this();

        allianceId = src.getId();
        logoImg = src.getLogoImg();
        loginHeaderBackgroundImg = src.getLoginHeaderBackgroundImg();
        loginHeaderImg = src.getLoginHeaderImg();
        loginHeaderUrl1 = src.getLoginHeaderUrl1();
        loginHeaderUrl2 = src.getLoginHeaderUrl2();
        linkText1 = src.getLinkText1();
        linkUrl1 = src.getLinkUrl1();
        linkText2 = src.getLinkText2();
        linkUrl2 = src.getLinkUrl2();
        linkText3 = src.getLinkText3();
        linkUrl3 = src.getLinkUrl3();
        linkText4 = src.getLinkText4();
        linkUrl4 = src.getLinkUrl4();
        linkText5 = src.getLinkText5();
        linkUrl5 = src.getLinkUrl5();
        link2Text1 = src.getLink2Text1();
        link2Url1 = src.getLink2Url1();
        link2Text2 = src.getLink2Text2();
        link2Url2 = src.getLink2Url2();
        link2Text3 = src.getLink2Text3();
        link2Url3 = src.getLink2Url3();
        link2Text4 = src.getLink2Text4();
        link2Url4 = src.getLink2Url4();
        link2Text5 = src.getLink2Text5();
        link2Url5 = src.getLink2Url5();
        helpUrl = src.getHelpUrl();
        contactUrl = src.getContactUrl();
        recommendTag = src.getRecommendTag();
        billingType = src.getBillingType();
        billingName = src.getBillingName();
        billingDisplayText = src.getBillingDisplayText();
        identificationCodeFlg = src.getIdentificationCodeFlg();
        identificationCodeDisplayText = src.getIdentificationCodeDisplayText();
        urlInputDescription = src.getUrlInputDescription();
        created = src.getCreated();
        agreementLinkUrl = src.getAgreementLinkUrl();
        agreementLinkText = src.getAgreementLinkText();
        contactDestinationName = src.getContactDestinationName();
        contactDestinationEmail = src.getContactDestinationEmail();
        mvLink = src.getMvLink();
        showCastFlg = src.getShowCastFlg();
        title = src.getTitle();
        description = src.getDescription();
        ogTitle = src.getOgTitle();
        ogDescription = src.getOgDescription();
        ogImage = src.getOgImage();
        favicon = src.getFavicon();
    }    
}