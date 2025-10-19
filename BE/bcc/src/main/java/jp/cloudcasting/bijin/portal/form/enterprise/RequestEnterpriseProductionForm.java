package jp.cloudcasting.bijin.portal.form.enterprise;

import java.util.Date;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;

import org.apache.commons.lang3.RandomStringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.ApiErrors;
import lombok.Data;
import lombok.ToString;

/**
 * アカウント変更申請フォーム
 */
@Data
@ToString
public class RequestEnterpriseProductionForm {
	public RequestEnterpriseProductionForm() {
	}

	@NotEmpty
	@Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH, message = "会社名は{max}" + ApiErrors.BIG_LENGTH)
	private String name;

	@NotEmpty
	@Length(max = Constants.Client.CLIENT_NAME_MAX_LENGTH, message = "会社名カナは{max}" + ApiErrors.BIG_LENGTH)
	private String kana;

	@NotEmpty
    @Pattern(regexp = Constants.Input.REGEXP_EMAIL)
    @Length(max = Constants.Client.EMAIL_MAX_LENGTH,message = "メールアドレスは{max}" + ApiErrors.BIG_LENGTH)
    private String email;

	@NotEmpty
	@Pattern(regexp = Constants.Input.REGEXP_ALPHANUMERIC)
	@Length(max = Constants.User.PASS_MAX_LENGTH, min = Constants.User.PASS_MIN_LENGTH,message = "パスワードは{min}以上、{max}以内にする必要があります")
	private String password;

	@NotEmpty
	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffName;

	@NotEmpty
	@Length(max = Constants.User.NAME_MAX_LENGTH)
	private String staffNameKana;

	@NotEmpty
	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String tel;

	@Length(max = Constants.User.TEL_FAX_MAX_LENGTH)
	private String fax;

	@NotEmpty
	@Length(max = Constants.User.ZIP_MAX_LENGTH)
	private String zip;

	@NotEmpty
	private String prefectureName;

	@NotEmpty
	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address1;

	@NotEmpty
	@Length(max = Constants.User.ADDRESS_MAX_LENGTH)
	private String address2;

}
