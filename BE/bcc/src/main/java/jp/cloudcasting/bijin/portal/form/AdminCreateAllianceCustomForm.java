package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.AllianceCustom;
import jp.cloudcasting.bijin.portal.dto.AllianceCustomDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * アライアンスカスタム登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateAllianceCustomForm extends RecordForm<AllianceCustom, AllianceCustomDto> {
	public AdminCreateAllianceCustomForm() {
		super(AllianceCustom.class, AllianceCustomDto.class);
	}
	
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
    private String recommendTagList;
    private Long recommendTag;
    private Byte billingType;
    private String billingName;
    private String billingDisplayText;
    private Byte identificationCodeFlg;
    private String identificationCodeDisplayText;
    private String urlInputDescription;
    private Date created;
	
}
