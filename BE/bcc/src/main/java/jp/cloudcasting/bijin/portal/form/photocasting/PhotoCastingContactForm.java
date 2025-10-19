package jp.cloudcasting.bijin.portal.form.photocasting;

import javax.validation.constraints.Pattern;

import org.hibernate.validator.constraints.Length;
import lombok.Data;
import lombok.ToString;

import jp.cloudcasting.bijin.portal.Constants;

@Data
@ToString
public class PhotoCastingContactForm {

	public PhotoCastingContactForm() {}

	// 貴社名
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String company;

	// 担当者名
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String name;

	// 電話番号
	private String tel;

	// メールアドレス
	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.User.EMAIL_MAX_LENGTH)
	private String email;

	// 内容詳細
	private String url;

	// 希望用途
	private byte contactType;

	// 内容詳細
	private String etc;
	
}
