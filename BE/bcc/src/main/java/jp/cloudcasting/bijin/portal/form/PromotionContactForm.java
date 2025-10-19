package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;

/**
 * プロモーション用お問い合わせフォーム
 */
@Data
@ToString
public class PromotionContactForm {

	public PromotionContactForm() {}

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

	// 主催者名
	private String organizerName;
	
	// 実施日時（年/月/日）
	private String implementation;
	
	// イベント名
	private String eventName;
	
	// 講演（出演）時間
	private String talkTime;
	
	// 会場名
	private String facilitie;
	private String address;
	private String access;
	
	// 聴講対象者
	private String targetAudience;
	
	// 来場者数
	private Integer customerCount;
	
	// 年齢層/男女比（構成比）
	private String ageGroupAndGenderRatio;
	
	// 希望講師 or 出演者
	private String performer;
	
	// ご予算
	private Integer budget;
	
	// その他
	private String etc;

	// prefix
	private String prefix;

	// urlCode
	private String code;

}
