package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;

/**
 * TikTok用お問い合わせフォーム
 */
@Data
@ToString
public class TiktokContactForm {

	public TiktokContactForm() {
	}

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

	// キャスティングの目的
	private String purpose;

	// 顧客ターゲット
	private String target;

	// 内容詳細
	private String detail;

	// 起用予定キャスト
	private String cast;

	// 起用予定人数
	private int castCount;

	// 起用予定日
	private String castDate;

	// 場所
	private String place;

	// ご予算（消費税・交通費除く）
	private int budget;

	// その他
	private String etc;

}
