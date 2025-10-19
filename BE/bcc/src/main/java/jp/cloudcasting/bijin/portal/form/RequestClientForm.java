package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;

/**
 * クライアント: アカウント申請
 */
@Data
@ToString
public class RequestClientForm  {

    @NotEmpty
    @Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH,message = "会社名は{max}" + ApiErrors.BIG_LENGTH)
    private String name;

    @NotEmpty
    @Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH,message = "会社名カナは{max}" + ApiErrors.BIG_LENGTH)
    private String kana;

    @NotEmpty
    @Length(max = Constants.Client.NAME_MAX_LENGTH,message = "担当者名は{max}" + ApiErrors.BIG_LENGTH)
    private String staffName;

    @NotEmpty
    @Length(max = Constants.Client.NAME_MAX_LENGTH,message = "担当者名カナは{max}" + ApiErrors.BIG_LENGTH)
    private String staffNameKana;

    @NotEmpty
    @Length(max = Constants.Client.ADDRESS_MAX_LENGTH,message = "サイトURLは{max}" + ApiErrors.BIG_LENGTH)
    private String url;

    @NotEmpty
    @Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
    @Length(max = Constants.Client.TEL_FAX_MAX_LENGTH,message = "電話番号は{max}" + ApiErrors.BIG_LENGTH)
    private String tel;

    @Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
    @Length(max = Constants.Client.ZIP_MAX_LENGTH,message = "郵便番号は{max}" + ApiErrors.BIG_LENGTH)
    private String zip;

    private String prefectureValue;

    @Length(max = Constants.Client.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
    private String address1;

    @Length(max = Constants.Client.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
    private String address2;
    
    private Byte usageCorporateAbbreviation;

    private Byte allianceIndificationCodeFlg;
    
    private String corporateAbbreviation;

    @Length(max = Constants.Client.DIVISION_MAX_LENGTH)
    private String staffDivision;

    @Length(max = Constants.Client.POSITION_MAX_LENGTH)
    private String staffPosition;
    
    private String settlementMethod;
    
    private String identification1;

    private String identification2;

    private String identification3;

    private String identification4;

    @Length(max = Constants.Client.EMERGENCY_CONTACT_MAX_LENGTH)
    private String emergencyContact;

    private String industryGroup;

    private String industryType;

    private String materialInIndustry;
}
