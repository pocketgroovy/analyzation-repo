package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Pattern;

/**
 * ログイン前クライアントLP用お問い合わせフォーム
 */
@Data
@ToString
public class PreLoginClientLpContactForm {

	public PreLoginClientLpContactForm() {}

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

	// 実施日時 希望
	private String implementation;

	// ご予算（消費税・交通費除く）
	private Integer budget;

	// 主催者名
	private String organizerName;
	
	// イベント名
	private String eventName;
	
	// 講演予定出演時間 or 予定出演時間
	private String talkTime;
	
	// 会場名
	private String address1;
	private String address2;
	private String address3;

	// 来場予定人数 or 起用予定人数
	private Integer customerCount;

	// 聴講対象者
	private String targetAudience;
	
	// 年齢層 or 年齢層/男女比（構成）
	private String ageGroupAndGenderRatio;
		
	// その他
	private String etc;

	// 希望出演者
	private String desiredPerformer;

	// 対象サービス・商品
	private String service;

	// 対象のURL
	private String url;

	// キャスティングの目的
	private String purpose;

	// 顧客ターゲット
	private String target;

	// 肖像利用期間
	private String usagePeriod;

	// 競合排他の有無
	private String competitiveExclusion;

	// prefix
	private String prefix;

}
