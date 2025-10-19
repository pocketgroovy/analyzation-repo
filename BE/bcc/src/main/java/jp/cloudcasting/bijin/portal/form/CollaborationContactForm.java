package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;

/**
 * お問い合わせフォーム
 */
@Data
@ToString
public class CollaborationContactForm {

	public CollaborationContactForm() {}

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

	// 対象サービス・商品・番組
	private String serviceName;

	// 内容詳細
	private String detail;

	// ご予算(ひとりあたり報酬)
	private int budget;

	// その他
	private String etc;

	// prefix
	private String prefix;
}
