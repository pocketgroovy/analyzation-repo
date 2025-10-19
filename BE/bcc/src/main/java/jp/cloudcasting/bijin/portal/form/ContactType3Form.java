package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * お問い合わせフォーム
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContactType3Form extends ContactFormBase {

	public ContactType3Form() {}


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
}
