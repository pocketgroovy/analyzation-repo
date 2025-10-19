package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.web.multipart.MultipartFile;

/**
 * お問い合わせフォーム
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContactForm extends ContactFormBase {

	public ContactForm() {}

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

	// イベント名
	private String eventName;

	// 来場予定人数
	private int customerCount;

	// 肖像利用期間
	private String portraitDate;

	// 競合排他の有無
	private String rivalryExclusion;

	// ご予算（消費税・交通費除く）
	private int budget;

	// その他
	private String etc;

	private Integer castBudget;

	private String shootingAndRelatedOption;

	private String relatedBusinessQuestion;

	private String staffQuestion;

	private String usageOfObject;

	private Integer productionBudget;

	private String shootingRelatedEtc;

	private String castType;

	private String sns;

	private Integer numberOfPosts;

	private String explain;

	private String contactTypeDetail;

	private Integer contactTypeDetailOption;

	private String desiredDate;

	private String offerStatus;

	private String offerId;

	private String contentOfInquiry;

	private String paymentStatus;

	private String targetCastName;

	private String profileCode;

	private String cancellationReason;

	private String membershipType;

	private String emailAddress;

	private String timeOfBugOccurrence;

	private String devicedUsed;

	private String operatingSystem;

	private String browser;

	private String url;

	private String steps;

	private MultipartFile img;

}
