package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.portal.ApiErrors;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * クライアント登録フォーム
 */
@Data
@ToString
public class CreateClientForm implements Serializable {
	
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
	
	@Length(max = Constants.Client.DIVISION_MAX_LENGTH,message = "担当者部署は{max}" + ApiErrors.BIG_LENGTH)
	private String staffDivision;
	
	@Length(max = Constants.Client.POSITION_MAX_LENGTH,message = "担当者役職は{max}" + ApiErrors.BIG_LENGTH)
	private String staffPosition;
	
	@NotEmpty
	//TODO:実装予定
	//@Pattern(regexp = Constants.Input.REGEXP_URL)
	@Length(max = Constants.Client.ADDRESS_MAX_LENGTH,message = "サイトURLは{max}" + ApiErrors.BIG_LENGTH)
	private String url;
     
	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
	@Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH,message = "パスワードは{min}以上、{max}以内にする必要があります")
	private String password;
	
	@NotEmpty
	//TODO:実装予定
	@Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
	@Length(max = Constants.Client.TEL_FAX_MAX_LENGTH,message = "電話番号は{max}" + ApiErrors.BIG_LENGTH)
	private String tel;

	@Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
	@Length(max = Constants.Client.TEL_FAX_MAX_LENGTH,message = "緊急時ご連絡先{max}" + ApiErrors.BIG_LENGTH)
	private String emergencyContact;

	//TODO:実装予定
	@Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
	@Length(max = Constants.Client.TEL_FAX_MAX_LENGTH,message = "FAX番号は{max}" + ApiErrors.BIG_LENGTH)
	private String fax;
	
	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.Client.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
	private String email;

	//TODO:実装予定
	@Pattern(regexp = Constants.Input.REGEXP_TELNUMERIC)
	@Length(max = Constants.Client.ZIP_MAX_LENGTH,message = "郵便番号は{max}" + ApiErrors.BIG_LENGTH)
	private String zip;
	
    private Byte prefectureId;
    
    @Length(max = Constants.Client.ADDRESS_MAX_LENGTH,message = "住所は{max}" + ApiErrors.BIG_LENGTH)
    private String address1;
    
    @Length(max = Constants.Client.ADDRESS_MAX_LENGTH)
    private String address2;
    
    private Long agencyId;
    
    private Agency agency;

	private byte userStatus;
	
	private String token;
	
	private String agencyType;

    private Byte usageCorporateAbbreviation;

    private String corporateAbbreviation;
    
    private String identification1;
    
    private String identification2;
    
    private String icon;
    
    private String settlement;

    private String profileCode;

    private String identification3;
    
	private String identification4;

	private Long allianceId;

	private String allianceIndificationCode;

	private Integer industryGroup;

	private Integer industryType;

	private Integer materialInIndustry;
}
