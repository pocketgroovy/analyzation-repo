package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;

/**
 * プロダクション用お問い合わせフォーム
 */
@Data
@ToString
public class ProductionContactForm {

	public ProductionContactForm() {}

	// お名前
	@Length(max = Constants.User.ACCOUNT_NAME_MAX_LENGTH)
	private String name;

	// ふりがな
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

	// ホームページ
	private String homePage;

	// 所属タレント例
	private String talentExample;
		
	// 内容詳細
	private String detail;

	// prefix
	private String prefix;

}
