package jp.cloudcasting.bijin.portal.form;

import java.sql.Date;
import java.util.List;
import javax.validation.constraints.Pattern;

import org.hibernate.validator.constraints.Length;
import lombok.Data;
import lombok.ToString;

import jp.cloudcasting.bijin.portal.Constants;

/**
 * お問い合わせフォームベース
 */
@Data
@ToString
public class ContactFormBase {

	public ContactFormBase() {}

	// お名前
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String name;

	// お名前（ふりがな）
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String kana;

	// メールアドレス
	@Pattern(regexp = Constants.Input.REGEXP_EMAIL)
	@Length(max = Constants.User.EMAIL_MAX_LENGTH)
	private String email;

	// 電話番号
	private String tel;

	// 会社名・屋号名
	private String businessName;

	// お問い合わせ種別
	private byte contactType;

	// サブドメイン
	private String subdomain;

	// お問い合わせ宛先名
	private String contactDestinationName;

	// お問い合わせ宛先メールアドレス
	private String contactDestinationEmail;
	
}
