package jp.cloudcasting.bijin.portal.service;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.common.enums.SnsStatus;
import jp.cloudcasting.bijin.common.enums.recommend.ReasonSendingProposal;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ClientRegisterAlertDto;
import jp.cloudcasting.bijin.portal.dto.JobForMailDto;
import jp.cloudcasting.bijin.portal.dto.RegisMailExternalSystemDto;
import jp.cloudcasting.bijin.portal.dto.SettlementOrderDto;
import jp.cloudcasting.bijin.portal.form.CreateOrganizerForm;
import jp.cloudcasting.bijin.portal.form.CreateSubscriberForm;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import jp.cloudcasting.bijin.portal.util.TaxUtil;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Array;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

@Service
public class MailMessageService {

	@Autowired
	DatabaseService databaseService;

	private static final String FOODER =
			"※このメールは自動送信メールです。\n"
			+ "返信できませんのでご注意ください。\n"
			+ "----------------------------------------\n"
			+ "CLOUDCASTING 事務局\n"
			+ "URL：https://www.bijin-co.jp/\n"
			+ "Email：cc-info@cloudcasting.jp\n"
			+ "----------------------------------------";

	private static final String MODEL_FOODER =
			"※このメールは自動送信メールです。\n"
			+ "返信できませんのでご注意ください。\n"
			+ "----------------------------------------\n"
			+ "CLOUDCASTING 事務局\n"
			+ "URL：https://www.bijin-co.jp/\n"
			+ "▼お問い合わせ\n"
			+ "http://push-lp.bijinand.co.jp/?page_id=8914\n"
			+ "----------------------------------------";

    private static final String MODEL_FOOTER_EXECUTIVE_OFFICE =
            "┌─┌─┌─┌─┌─┌─┌─┌─\n\n"
            + "　CLOUDCASTING キャスト事務局\n\n"
            + "　平日10：00～19：00（土日祝日休み）\n\n"
            + "　▼CLOUDCASTING ログイン\n"
            + "　https://cloudcasting.jp/cast/login-form\n\n"
            + "　BIJIN&Co.株式会社\n"
            + Constants.CompanyDetail.ADDRESS_WITH_TAB + "\n"
            + "　▼BIJIN&Co.株式会社\n"
            + "　https://www.bijin-co.jp/\n\n"
            + "─┘─┘─┘─┘─┘─┘─┘─┘";

	private static final String ADMIN_LOGIN =
			"CLOUDCASTING事務局よりログインして内容をご確認ください。\n"
			+"下記のURLからログインすることができます。\n\n"
			+"[CLOUDCASTING 事務局]\n"
			+"https://cloudcasting.jp/admin/login-form\n\n";

	/* private static final String CLIENT_LOGIN =
			"CLOUDCASTING クライアントよりログインして内容をご確認ください。\n\n"
			+"[CLOUDCASTING クライアント]\n"
			+"https://cloudcasting.jp/client/login-form\n\n"; */

	private static final String MODEL_LOGIN =
			"CLOUDCASTING キャストよりログインして内容をご確認ください。\n"
			+"下記のURLからログインすることができます。\n\n"
			+"[CLOUDCASTING キャスト]\n"
			+"https://cloudcasting.jp/cast/login-form\n\n";

	private static final String CLIENT_LOGIN_FROM_HERE =
			"CLOUDCASTINGにログインの上ご確認ください。\n"
		    + "◆◆◆───────────────\n"
		    + "◆◆　CLOUDCASTINGログインはこちらから\n"
		    + "◆─────────────────\n"
		    + "https://cloudcasting.jp/client/login-form\n";

	private static final String CLIENT_LOGIN_FROM_HERE_ALLIANCE_PART1 =
			"CLOUDCASTINGにログインの上ご確認ください。\n"
		    + "◆◆◆───────────────\n"
		    + "◆◆　CLOUDCASTINGログインはこちらから\n"
		    + "◆─────────────────\n"
			+ "https://";
			
	private static final String CLIENT_LOGIN_FROM_HERE_ALLIANCE_PART2 =
			"/client/login-form\n";			
			
	private static final String CLIENT_FOOTER2 =
		    "※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
		    + "※ご質問等は、下記「お問い合わせはこちらから」からお願いいたします。\n"
		    + "\n"
		    + "\n"
		    + "─────────────────────\n"
		    + "▼よくあるご質問\n"
		    + "http://manual.cloudcasting.jp/qa/\n"
		    + "─────────────────────\n"
		    + "\n"
		    + "┌─┌─┌─┌─┌─┌─┌─┌─┌─┌─\n"
		    + "\n"
		    + "CLOUDCASTING運営事務局\n"
		    + "平日10:00～19:00（土日祝日休み）\n"
		    + "\n"
		    + "▼CLOUDCASTING for Client\n"
		    + "https://cloudcasting.jp\n"
		    + "\n"
		    + "運営会社　BIJIN&Co.株式会社\n"
		    + "URL：http://www.bijin-co.jp\n"
		    + "\n"
		    + "─┘─┘─┘─┘─┘─┘─┘─┘─┘─┘\n";

    private static final String MODEL_LOGIN_FROM_HERE =
            "案件内容はCLOUDCASTINGよりログインしてご確認ください。\n\n"
            + "◆◆◆───────────────\n"
            + "◆◆　CLOUDCASTINGはこちらから\n"
            + "◆─────────────────\n"
            + "https://cloudcasting.jp/cast/login-form\n\n"
            + "※このメールは自動送信メールです。返信できませんのでご注意ください。\n\n"
            + "★───────────────★\n\n"
            + "よくある質問・お問い合わせはこちら\n"
            + "https://cloudcasting.jp/cast/support/\n"
            + "★───────────────★\n\n";

	private static final String ORGANIZER_LOGIN =
			"CLOUDCASTINGより管理画面にログインして内容をご確認ください。\n"
			+"下記のURLからログインすることができます。\n\n"
			+"[CLOUDCASTING 管理画面ログイン]\n"
			+"https://cloudcasting.jp/organizer/login-form\n\n";

	private static final String AGENT_LOGIN =
			"▼▲▼▲▼▲▼▲▼▲▼▲▼▲\n\n"
			+"CLOUDCASTING for AGENT\n"
			+"https://cloudcasting.jp/organizer/login-form\n\n"
			+"▼▲▼▲▼▲▼▲▼▲▼▲▼▲\n\n";

	private static final String CLIENT_LOGIN =
			"△▽△▽△▽△▽△▽△▽△▽\n"
			+ "\n"
			+ "CLOUDCASTING　ログイン\n"
			+ "https://cloudcasting.jp/client/top\n"
			+ "\n"
			+"△▽△▽△▽△▽△▽△▽△▽";

	private static final String CLIENT_LOGIN_ALLIANCE_PART1 =
			"△▽△▽△▽△▽△▽△▽△▽\n"
			+ "\n"
			+ "CLOUDCASTING　ログイン\n"
			+ "https://";
	private static final String CLIENT_LOGIN_ALLIANCE_PART2 =
			"/client/top\n"
			+ "\n"
			+"△▽△▽△▽△▽△▽△▽△▽";				

	private static final String CLIENT_FOOTER =
			/*"\n"
			+ "\n"
			+ */
			"━━━━━━━━━━━━━━━\n"
			+"クラウドキャスティング\n"
			+"https://cloudcasting.jp/\n"
			+"\n"
			+"■ご利用ガイド：\n"
			+"https://guide.cloudcasting.jp\n"
			+"■お問い合わせ：\n"
			+"https://cloudcasting.jp/contact/\n"
			+"■お電話：\n"
			+Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
			+"（平日10:00〜18:00）\n"
			+"\n"
			+"【運営会社】\n"
			+"BIJIN&Co.株式会社\n"
			+ Constants.CompanyDetail.ADDRESS
			+"https://www.bijin-co.jp/\n"
			+"━━━━━━━━━━━━━━━\n"
			+"このメールは自動送信メールです。\n"
			+"返信いただけませんのでご注意ください。\n"
			+"━━━━━━━━━━━━━━━";

	private static final String JOB_CANCEL_CLIENT_FOOTER =
			"━━━━━━━━━━━━━━━\n" +
			"クラウドキャスティング\n" +
			"https://cloudcasting.jp/\n" +
			"\n" +
			"■ご利用ガイド：\n" +
			"https://guide.cloudcasting.jp\n" +
			"■お問い合わせ：\n" +
			"https://cloudcasting.jp/contact/\n" +
			"■お電話：\n" +
			Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n" +
			"（平日10:00〜18:00）\n" +
			"\n" +
			"【運営会社】\n" +
			"BIJIN&Co.株式会社\n" +
			Constants.CompanyDetail.ADDRESS +
			"https://www.bijin-co.jp/";

	/* キャスト フッター */
	private static final String MODEL_FOOTER =
			"━━━━━━━━━━━━━━━\n" +
			"クラウドキャスティングforキャスト\n" +
			"https://cloudcasting.jp/cast/\n" +
			"\n" +
			"■ご利用ガイド：\n" +
			"https://cast-guide.cloudcasting.jp/\n" +
			"■お問い合わせ：\n" +
			"https://cloudcasting.jp/cast/support/\n" +
			"■Email：\n" +
			"cast-support@cloudcasting.jp\n" +
			"\n" +
			"【運営会社】\n" +
			"BIJIN&Co.株式会社\n" +
			Constants.CompanyDetail.ADDRESS +
			"https://www.bijin-co.jp/\n" +
			"━━━━━━━━━━━━━━━\n" +
			"このメールは自動送信メールです。\n" +
			"返信いただけませんのでご注意ください。\n" +
			"━━━━━━━━━━━━━━━";

	/* キャスト フッター　アライアンス */
	private static final String MODEL_FOOTER_ALLIANCE_PART1 =
			"※このメールは自動送信メールです。返信できませんのでご注意ください。"
			+"\n\n"
			+"★───────────────★\n"
			+"\n"
			+"よくある質問・お問い合わせはこちら\n"
			+"https://cloudcasting.jp/cast/support\n"
			+"\n"
			+"★───────────────★\n"
			+"\n"
			+"┌─┌─┌─┌─┌─┌─┌─┌─\n"
			+"\n"
			+"CLOUDCASTING キャスト事務局\n"
			+"\n"
			+"平日10：00～19：00（土日祝日休み）\n"
			+"\n"
			+"▼CLOUDCASTING ログイン\n"
			+"https://";
			
	private static final String MODEL_FOOTER_ALLIANCE_PART2 =
			"/cast/login-form\n"
			+"\n"
			+"BIJIN&Co.株式会社\n"
			+ Constants.CompanyDetail.ADDRESS
			+"\n"
			+"▼BIJIN&Co.株式会社\n"
			+"https://www.bijin-co.jp/\n"
			+"\n"
			+"─┘─┘─┘─┘─┘─┘─┘─┘";

    private static final String MODEL_FOOTER_NOMINATED_OFFER =
            "――――――――――――――――――――\n"
            +"◆注意事項\n"
            +"――――――――――――――――――――\n"
            +"※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n"
            +"※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
            +"※ご質問等は、下記お問い合わせ先までお願いいたします。\n"
            +"\n"
            +"★───────────────★\n"
            +"\n"
            +"よくある質問・お問い合わせはこちら\n"
            +"https://cloudcasting.jp/cast/support/\n"
            +"\n"
            +"★───────────────★\n"
            +"\n"
            +"┌─┌─┌─┌─┌─┌─┌─┌─\n"
            +"\n"
            +"CLOUDCASTING キャスト事務局\n"
            +"\n"
            +"平日10：00～19：00（土日祝日休み）\n"
            +"\n"
            +"▼CLOUDCASTING ログイン\n"
            +"https://cloudcasting.jp/cast/login-form\n"
            +"\n"
            +"BIJIN&Co.株式会社\n"
            + Constants.CompanyDetail.ADDRESS
            +"\n"
            +"▼BIJIN&Co.株式会社\n"
            +"https://www.bijin-co.jp/\n"
            +"\n"
            +"─┘─┘─┘─┘─┘─┘─┘─┘";


	private static final String AGENT_FOOTER =
			"━━━━━━━━━━━━━━━\n"
			+"クラウドキャスティングエンタープライズ\n"
			+"https://cloudcasting.jp/enterprise/\n"
			+"\n"
			+"■ご利用ガイド：\n"
			+"https://guide.cloudcasting.jp/ep-guide/\n"
			+"■お問い合わせ：\n"
			+"https://cloudcasting.jp/contact/\n"
			+"■Email：\n"
			+"ag-support@cloudcasting.jp\n"
			+"■お電話：\n"
			+Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
			+"（平日10:00〜18:00）\n"
			+"\n"
			+"【運営会社】\n"
			+"BIJIN&Co.株式会社\n"
			+ Constants.CompanyDetail.ADDRESS
			+"https://www.bijin-co.jp/\n"
			+"━━━━━━━━━━━━━━━\n"
			+"このメールは自動送信メールです。\n"
			+"返信いただけませんのでご注意ください。\n"
			+"━━━━━━━━━━━━━━━";

	private static final String PRODUCTION_FOOTER =
			"━━━━━━━━━━━━━━━\n"
			+"クラウドキャスティングエンタープライズ\n"
			+"https://cloudcasting.jp/enterprise/\n"
			+"\n"
			+"■ご利用ガイド：\n"
			+"https://guide.cloudcasting.jp/ep-guide/\n"
			+"■お問い合わせ：\n"
			+"https://cloudcasting.jp/contact/\n"
			+"■Email：\n"
			+"prod-support@cloudcasting.jp\n"
			+"■お電話：\n"
			+Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
			+"（平日10:00〜18:00）\n"
			+"\n"
			+"【運営会社】\n"
			+"BIJIN&Co.株式会社\n"
			+ Constants.CompanyDetail.ADDRESS
			+"https://www.bijin-co.jp/\n"
			+"━━━━━━━━━━━━━━━\n"
			+"このメールは自動送信メールです。\n"
			+"返信いただけませんのでご注意ください。\n"
			+"━━━━━━━━━━━━━━━";

	private static final String ADMIN_FOOTER =
			"※このメールは自動送信メールです。\n"
			+ "返信できませんのでご注意ください。\n"
			+ "\n"
			+ "┌─┌─┌─┌─┌─┌─┌─┌─┌─┌─┌─\n"
			+ "\n"
			+ "\n"
			+ "  CLOUDCASTING運営事務局\n"
			+ "    TEL  ：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
			+ "    Email：prod-support@cloudcasting.jp\n"
			+ "    受付 ：平日10：00～19：00（土日祝日休み）\n"
			+ "\n"
			+ "  BIJIN&Co.株式会社\n"
			+ "    〒153-0064\n"
			+ "    東京都目黒区下目黒1-2-18\n"
			+ "    横河ビルヂング2F\n"
			+ "\n"
			+ "  ▼BIJIN&Co. Inc.\n"
			+ "    https://www.bijin-co.jp/\n"
			+ "\n"
			+ "\n"
			+ "─┘─┘─┘─┘─┘─┘─┘─┘─┘─┘─┘\n";

	private static final String SETTLEMENT_THANKS_MAIL_FOOTER =
			"《 本メール及びお請求内容に関するお問い合わせ 》\n"
			+"クラウドキャスティング運営事務局\n"
			+"　お問い合わせ　　：https://cloudcasting.jp/contact/\n"
			+"　Email　　　：client-support@cloudcasting.jp\n"
			+"　TEL　　　　：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "（平日10-19時）\n"
			+"\n"
			+"運営会社\n"
			+"　BIJIN&Co.株式会社（ビジンアンドカンパニー）\n"
			+"　https://www.bijin-co.jp\n"
			+ Constants.CompanyDetail.ADDRESS_WITH_TAB
			+"\n"
			+"━━━━━━━━━━━━━━━━━━━━━━";

	private static final String ALLIANCE_CLIENT_FOOTER =
        	"----------------------------------------\n"
        	+ "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング・出演・仕事依頼ならクラウドキャスティング\n"
        	+ "cloudcasting.jp\n"
        	+ "mailto:client-support@cloudcasting.jp\n"
        	+ "TEL：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
        	+ "（受付時間　平日10:00～19:00）\n"
        	+ "［運営］BIJIN&Co.株式会社\n"
			+ "----------------------------------------";

	private static final String ENTERPRISE_LOGIN_HOME =
			"----------------------------------------\n"
			+"［ログイン画面］\n"
			+"https://cloudcasting.jp/enterprise/home \n"
			+"※ 確認にはログインが必要です\n"
			+"----------------------------------------\n";

	private static final String CLIENT_LOGIN_MESSAGE =
			"----------------------------------------\n"
			+"［ログイン画面］\n"
			+"https://cloudcasting.jp/client/top \n"
			+"［メッセージ管理］\n"
			+"https://cloudcasting.jp/client/message\n"
			+"※ 確認にはログインが必要です\n"
			+"----------------------------------------\n";

	private static final String ENTERPRISE_LOGIN_MESSAGE = 
			"----------------------------------------\n"
			+"［ログイン画面］\n"
			+"https://cloudcasting.jp/enterprise/home \n"
			+"［メッセージ管理］\n"
			+"https://cloudcasting.jp/enterprise/message-cast\n"
			+"※ 確認にはログインが必要です\n"
			+"----------------------------------------\n";

	private static final String ENTERPRISE_LOGIN_MESSAGE_2 =
			"----------------------------------------\n"
					+"［ログイン画面］\n"
					+"https://cloudcasting.jp/enterprise/home \n"
					+"［メッセージ管理］\n"
					+"https://cloudcasting.jp/enterprise/message-cast\n"
					+"※ 確認にはログインが必要です\n";

	private static final String ABOUT_SELECTION_CLIENT_MESSAGE = 
			"\n"
			+"\n"
			+"＜選考について＞\n"
			+"■検討する方には「検討中」をご選択いただき、メッセージをお送りください。\n"
			+"■不合格の方には「不合格」をご選択ください。\n"
			+"■合格の方には「合格」をご選択いただき決済まで済ませてください。\n"
			+"●決済前（「検討中」「合格（決済前）」）のキャストは定型文のみの返信しかできません。\n"
			+"\n"
			+"＜参考情報｜「注意タグ」について＞\n"
			+"弊社では過去にドタキャン・投稿無視など不履行があったキャストにはタグを付け、\n"
			+"クライアントさまにご案内しております。選考の際にお役立ていただければ幸いでございます。\n"
			+"\n"
			+"（確認手順）\n"
			+"●オファー管理→該当案件名の左にある「候補者」クリック\n"
			+"※過去に不履行があるキャストはプロフィール内「注意＊ドタキャン実績あり」がついています。\n"
			+"\n"
			+"\n"
			+"\n"
			+"選考の際には事務局より選考のアドバイスも行っております。\n"
			+"ご不明点などございましたら運営事務局にてサポートも行ってまいりますので\n"
			+"お気軽にお問い合わせくださいませ。（平日：10時～19時）\n";

	private static final String ABOUT_SELECTION_ENTERPRISE_MESSAGE = 
			"\n"
			+"\n"
			+"＜選考について＞\n"
			+"■検討する方には「検討中」をご選択いただき、メッセージをお送りください。\n"
			+"■不合格の方には「不合格」をご選択ください。\n"
			+"■合格の方には「合格」をご選択いただき決済まで済ませてください。\n"
			+"●決済前（「検討中」「合格（決済前）」）のキャストは定型文のみの返信しかできません。\n"
			+"\n"
			+"\n"
			+"\n"
			+"選考の際には事務局より選考のアドバイスも行っております。\n"
			+"ご不明点などございましたら運営事務局にてサポートも行ってまいりますので\n"
			+"お気軽にお問い合わせくださいませ。（平日：10時～19時）\n";

	final String REGISTER_FINAL_MAIL_FOOTER =
			"クラウドキャスティング｜CLOUDCASTING\n" +
					" https://cloudcasting.jp/cast/\n" +
					"\n" +
					"クラウドキャスティング事務局\n" +
					" 平日 10:00 〜 19:00 （土日祝日休み）\n" +
					"\n" +
					"運営会社\n" +
					"　BIJIN&Co.株式会社(ビジンアンドカンパニー)\n" +
					"　https://www.bijin-co.jp\n" +
					Constants.CompanyDetail.ADDRESS_WITH_TAB;

	final String SUBSCRIBER_MAIL_FOOTER =
			"━━━━━━━━━━━━━━━\n" +
			"クラウドキャスティングforキャスト\n" +
			"https://cloudcasting.jp/cast/\n" +
			"\n" +
			"■ご利用ガイド：\n" +
			"https://cast-guide.cloudcasting.jp/\n" +
			"■お問い合わせ：\n" +
			"https://cloudcasting.jp/cast/support/\n" +
			"■Email：\n" +
			"cast-support@cloudcasting.jp\n" +
			"\n" +
			"【運営会社】\n" +
			"BIJIN&Co.株式会社\n" +
			Constants.CompanyDetail.ADDRESS +
			"https://www.bijin-co.jp/\n" +
			"━━━━━━━━━━━━━━━\n" +
			"このメールは自動送信メールです。\n" +
			"返信いただけませんのでご注意ください。\n" +
			"━━━━━━━━━━━━━━━";

	final String CAST_SETTLEMENT_COMPLETE_FOOTER =
			"※別途メッセージ等を通じて確認した条件があればその条件も個別契約となります\n" +
			"\n" +
			"\n" +
			"＜クラウドキャスティング利用規約＞\n" +
			"https://guide.cloudcasting.jp/terms/\n" +
			"\n" +
			"\n" +
			"★───────────────★\n" +
			"\n" +
			"よくある質問・お問い合わせはこちら\n" +
			"  https://cloudcasting.jp/cast/support\n" +
			"\n" +
			"★───────────────★\n" +
			"\n" +
			"━━━━━━━━━━━━━━━━━━━━━\n" +
			"\n" +
			"クラウドキャスティング｜CLOUDCASTING\n" +
			"\n" +
			"━━━━━ https://cloudcasting.jp/cast/ ━━\n" +
			"\n" +
			"クラウドキャスティング事務局\n" +
			"  お問合せ：https://cloudcasting.jp/cast/support\n" +
			"\n" +
			"運営会社\n" +
			"　BIJIN&Co.株式会社(ビジンアンドカンパニー)\n" +
			"　https://www.bijin-co.jp\n" +
			Constants.CompanyDetail.ADDRESS_WITH_TAB +
			"\n" +
			"━━━━━━━━━━━━━━━━━━━━━\n" +
			"　　　このメールは自動送信メールです。\n" +
			"　返信いただけませんのでご注意ください。\n" +
			"━━━━━━━━━━━━━━━━━━━━━\n";

	/**
	 * Allianceメール用のフッター作成
	 * @param serviceTitle サービス名
	 * @param subdomain 指定サブドメイン
	 * @param helpEmail お問い合わせ宛先Email
	 * @param allianceCompanyName アライアンス企業
	 * @return フッター文
	 */
	private String createAllianceFooter(String subdomain, String helpEmail, String allianceCompanyName)
	{
		String footer = "━━━━━━━━━━━━━━━\n"
				+ allianceCompanyName + "\n"
				+"supported by CLOUDCASTING\n"
				+"https://"+subdomain+".cloudcasting.jp/\n"
				+"\n"
				+"■お問い合わせ：\n"
				+"https://"+subdomain+".cloudcasting.jp/contact/\n"
				+"■Email：" + "\n"
				+ helpEmail + "\n"
				+"\n"
				+"【運営会社】\n"
				+allianceCompanyName+"\n"
				+"BIJIN&Co.株式会社\n"
				+ Constants.CompanyDetail.ADDRESS
				+"https://www.bijin-co.jp/\n"
				+"━━━━━━━━━━━━━━━\n"
				+"このメールは自動送信メールです。\n"
				+"返信いただけませんのでご注意ください。\n"
				+"━━━━━━━━━━━━━━━\n";

		return footer;
	}

	/**
	 * クライアントのジョブ詳細へのリンクテンプレート取得
	 * @param offerTitle オファータイトル
	 * @param jobId ジョブID
	 * @param jobType ジョブタイプ
	 * @return
	 */
	private String createClientJobLoginTemplate(String offerTitle, long jobId, byte jobType) {
		String template = "----------------------------------------\n"
				+ "\n"
				+ "▼登録したオファー\n"
				+ offerTitle + "\n"
				+ "https://cloudcasting.jp/client/job/" + BigIntObfuscator.obfuscateForJobId(jobId, jobType) + "\n"
				+ "\n"
				+ "※ 確認にはログインが必要です\n"
				+ "\n"
				+ "----------------------------------------";
		return template;
	}

	/**
	 * アライアンスのジョブ詳細へのリンクテンプレート取得
	 * @param subdomain サブドメイン
	 * @param offerTitle オファータイトル
	 * @param offerId オファーId
	 * @return
	 */
	private String CreateAllianceJobLoginTemplate(String subdomain, String offerTitle, long jobId, byte jobType) {
		String template = "----------------------------------------\n"
				+ "\n"
				+"▼登録したオファー\n"
				+offerTitle+"\n"
				+"https://"+subdomain+".cloudcasting.jp/client/job/"+BigIntObfuscator.obfuscateForJobId(jobId, jobType)+"\n"
				+"\n"
				+"※ 確認にはログインが必要です\n"
				+"\n"
				+"----------------------------------------"
				;
		return template;
	}

	private String CreateEnterpriseJobLoginTemplate(String offerTitle)
	{
		String template = "----------------------------------------\n"
						+"［ログイン画面］\n"
						+"https://cloudcasting.jp/enterprise/home \n"
						+"［登録したオファー］\n"
						+offerTitle+"\n"
						+"https://cloudcasting.jp/enterprise/create-offer\n"
						+"※ 確認にはログインが必要です\n"
						+"----------------------------------------"
						;
		return template;
	}

	/**
	 * アライアンスのメッセージ管理画面へのリンクテンプレート取得
	 * @param subdomain サブドメイン
	 * @return
	 */
	private String CreateAllianceMessageLoginTemplate(String subdomain)
	{
		String template = "----------------------------------------\n"
						+"［ログイン画面］\n"
						+"https://"+subdomain+".cloudcasting.jp/client/top \n"
						+"［メッセージ管理］\n"
						+"https://"+subdomain+".cloudcasting.jp/client/message/\n"
						+"※ 確認にはログインが必要です\n"
						+"----------------------------------------"
						;
		return template;
	}

	public String jobRegisterMessage(String adminName){
		String mailMessage = adminName + "様\n\n"
				+ "案件が新たに登録されました。\n"
				+ ADMIN_LOGIN
				+ FOODER;

		return mailMessage;
	}

	public String clientRegisterMessage(String registURL){
		String mailMessage = "\nこの度はCLOUDCASTING をご利用いただき、誠にありがとうございます。\n"
				+ "登録を完了する為には、下記のURLより、本登録手続きをお願いいたします。\n"
				+ "\n"
				+ "\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n"
				+ "\n"
				+ "CLOUDCASTING　本登録はコチラ\n"
				+ "https://cloudcasting.jp/client/public/activation/" + registURL +"\n"
				+ "\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n"
				+ "\n"
				+ "このURLの有効期限は24時間となっておりますので、それまでにご登録をお済ませください。\n"
				+ "\n"
				+ "\n"
				+ "※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n"
				+ "※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
				+ "※ご質問等は、下記お問い合わせ先までお願いいたします。\n"
				+ "\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ "お問い合わせ先\n"
				+ "----------------------------------------\n"
				+ "\n"
				+ "CLOUDCASTING 運営事務局\n"
				+ "\n"
				+ "MAIL：client-support@cloudcasting.jp\n"
				+ "平日10:00～19:00（土日祝日休み）\n"
				+ "\n"
				+ "運営会社\n"
				+ "BIJIN&Co.株式会社\n"
				+ "\n"
				+ " TEL：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2
				+ "\n"
				+ "----------------------------------------";

		return mailMessage;
	}

	public String getClientUsageCorporateAbbreviationText(byte usageCorporateAbbreviation) {
		if (usageCorporateAbbreviation == 1) {
			return "先頭に使う";
		} else if (usageCorporateAbbreviation == 2) {
			return "末尾に使う";
		}
		return null;
	}

	public String clientRegisterMessageAlert(ClientRegisterAlertDto clientRegisterAlertDto) {
		StringBuilder mailMessage = new StringBuilder();
		StringBuilder clientId = new StringBuilder();

		clientId.append("【クライアントID】" + "CC").append(new StringBuilder(String.valueOf(1000000 + clientRegisterAlertDto.getId())).delete(0, 1).toString());

		mailMessage.append("\n" + clientId + "\n");
		mailMessage.append("【メールアドレス】" + clientRegisterAlertDto.getEmail() + "\n");

		if (clientRegisterAlertDto.getUsageCorporateAbbreviation() != 0) {
			mailMessage.append("【法人略語】" + getClientUsageCorporateAbbreviationText(clientRegisterAlertDto.getUsageCorporateAbbreviation()) + "　" + clientRegisterAlertDto.getCorporateAbbreviation() + "\n");
			mailMessage.append("【法人・団体名】" + clientRegisterAlertDto.getName() + "\n");
			mailMessage.append("【担当者名】" + clientRegisterAlertDto.getStaffName() + "\n");
		} else {
			mailMessage.append("【担当者名】" + clientRegisterAlertDto.getStaffName());
		}

		return mailMessage.toString();
	}

	public String clientRegisterMessageAlliance(String registURL,String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		String mailMessage = "\nこの度はCLOUDCASTING をご利用いただき、誠にありがとうございます。\n"
				+ "登録を完了する為には、下記のURLより、本登録手続きをお願いいたします。\n"
				+ "\n"
				+ "\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n"
				+ "\n"
				+ "CLOUDCASTING　本登録はコチラ\n"
				+ "https://"+ domain +"/client/public/activation/" + registURL +"\n"
				+ "\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n"
				+ "\n"
				+ "このURLの有効期限は24時間となっておりますので、それまでにご登録をお済ませください。\n"
				+ "\n"
				+ "\n"
				+ "※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n"
				+ "※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
				+ "※ご質問等は、下記お問い合わせ先までお願いいたします。\n"
				+ "\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ "お問い合わせ先\n"
				+ "----------------------------------------\n"
				+ "\n"
				+ "CLOUDCASTING 運営事務局\n"
				+ "\n"
				+ "MAIL：client-support@cloudcasting.jp\n"
				+ "平日10:00～19:00（土日祝日休み）\n"
				+ "\n"
				+ "運営会社\n"
				+ "BIJIN&Co.株式会社\n"
				+ "\n"
				+ " TEL：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2
				+ "\n"
				+ "----------------------------------------";

		return mailMessage;
	}

    /* キャスト 仮登録メール本文 */
    public String modelRegisterMessage(String registURL){
        String mailMessage =
                "この度はCLOUDCASTING をご利用いただき、誠にありがとうございます。\n"
                +"登録を完了する為には、下記のURLより、本登録手続きをお願いいたします。\n"
                +"\n"
                +"――――――――――――――――――――\n"
                +"◆CLOUDCASTING  本登録はこちら！\n"
                +"――――――――――――――――――――\n"
                +"\n"
                +"https://cloudcasting.jp/cast/public/activation/" + registURL +"\n"
                +"\n"
                +"このURLの有効期限は24時間となっておりますので、それまでにご登録をお済ませください。\n"
                +"\n"
                +MODEL_FOOTER;

        return mailMessage;
	}

	public String modelRegisterMessageOIDC(String registURL) {
		String mailMessage =
				"この度はCLOUDCASTING をご利用いただき、誠にありがとうございます。\n" +
						"登録を完了する為には、下記のURLより、本登録手続きをお願いいたします。\n" +
						"\n" +
						"────────────────────\n" +
						"◆CLOUDCASTING　本登録はこちら！\n" +
						"────────────────────\n" +
						"\n" +
						"https://cloudcasting.jp/cast/public/activation/" + registURL +"\n" +
						"\n" +
						"このURLの有効期限は24時間となっておりますので、それまでにご登録をお済ませください。\n" +
						"\n" +
						"────────────────────\n" +
						"◆注意事項\n" +
						"────────────────────\n" +
						"※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n" +
						"※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n" +
						"※ご質問等は、下記お問い合わせ先までお願いいたします。\n" +
						"━━━━━━━━━━━━━━━━━━━━━ \n"
						+ REGISTER_FINAL_MAIL_FOOTER;

		return mailMessage;
	}

	public String modelRegistedMessage(String password){
		String mailMessage = "\nビジンアンドカンパニー運営本部です。\n\n"
				+ "◆◇◆----------------------------------------\n\n"
				+"【CLOUDCASTING】の本登録が完了いたしました\n\n"
				+ "----------------------------------------◆◇◆\n\n"
				+"あなたの【CLOUDCASTING】ログインパスワードを発行いたしました。\n"
				+"以下の内容をご確認ください。\n\n"
				+ "----------------------------------------\n"
				+"▼ログインパスワード\n"
				+ "----------------------------------------\n\n"
				+password + "\n\n"
				+ "----------------------------------------\n"
				+"▼ログインID\n"
				+ "----------------------------------------\n"
				+"ご登録したメールアドレスです\n\n\n"
				+"★★★　本メールは大事に保管されますようにお願いいたします　★★★★\n\n"
				+ "※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n"
				+ "※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
				+ "※ご質問等は、下記お問い合わせ先までお願いいたします。\n\n"
				+ "----------------------------------------\n"
				+"お問い合わせ先\n"
				+ "----------------------------------------\n"
				+ "ビジンアンドカンパニー運営本部\n"
				+ "model-info@bijint.com\n\n"
				+"BIJIN&Co.株式会社\n"
				+"平日10:00~19:00(土日祝日休み)\n"
				+ "http://www.bijint.com/\n\n"
				+ "----------------------------------------";

		return mailMessage;
	}

	public String modelRegistedMessage(String password,String name,String email){
		String mailMessage = "この度は、CLOUDCASTINGにご登録いただき、誠に有り難うございます。\n"
				+ "本登録が完了し、ログインアカウントを発行されましたのでお知らせいたします。\n\n\n"
				+ "★★★本メールは大切に保管ください★★★★\n\n"
				+ "▼▲▼▲▼▲▼▲▼▲▼▲▼▲\n\n"
				+"ID："+ email + "\n"
				+"パスワード："+password + "\n\n"
				+ "▼▲▼▲▼▲▼▲▼▲▼▲▼▲\n\n"
				+ "こちらで、CLOUDCASTINGサービスをご利用いただけます。\n\n\n"
				+"ログインはこちら\n"
				+"https://cloudcasting.jp/cast/login-form\n\n"
				+"パスワード変更はこちら\n"
				+"https://cloudcasting.jp/cast/reset_password\n\n\n"
				+"※本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。\n"
				+"※本メールの送信メールアドレスは配信専用のため、返信いただいても回答することができません。\n"
				+"※ご質問等は、下記お問い合わせ先までお願いいたします。\n\n\n"
				+ "┌─┌─┌─┌─┌─┌─┌─┌─┌─┌─\n\n"
				+"　CLOUDCASTING運営事務局\n"
				+"　MAIL：cast-support@cloudcasting.jp\n"
				+"　平日10:00~19:00(土日祝日休み)\n\n"
				+ "　CLOUDCASTING for CAST\n"
				+ "　URL：https://cloudcasting.jp/cast/login-form \n\n"
				+"　運営会社　BIJIN&Co.株式会社\n"
				+"　URL：http://bijin-co.jp/\n\n"
				+ "  ─┘─┘─┘─┘─┘─┘─┘─┘─┘─┘";

		return mailMessage;
	}
	public String forgetClientPassword(String userName,String resetURL, String userType){
		String mailMessage = userName + "様\n\n"
				+"パスワード変更を受付けました。\n\n"
				+"下記URLより新しいパスワードをご登録ください。\n\n\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n\n"
				+"CLOUDCASTING　パスワード再設定はコチラ\n"
				+"https://cloudcasting.jp/" + userType + "/public/password-reset/" + resetURL +" \n\n"
				+ "△▽△▽△▽△▽△▽△▽△▽\n\n\n"
				+ CLIENT_FOOTER;

		return mailMessage;
	}

	public String allianceForgetClientPassword(String userName,String resetURL, String userType,String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		String mailMessage = userName + "様\n\n"
				+"【クラウドキャスティング】パスワード再設定のご案内\n"
				+"まだパスワード変更手続きは完了しておりません。\n"
				+ "下記URLより、パスワードの再設定を行ってください。\n"
				+ "…………………………………………………\n\n"
				+"https://" + domain + "/" + userType + "/public/password-reset/" + resetURL +" \n\n"
				+ "…………………………………………………\n"
				+"※このメールは自動送信メールです。返信できませんのでご注意ください。\n"
				+"※このメールに心当たりの無い方は大変お手数ではございますが、その旨ご明記のうえ、\n"
				+"本メールの内容とともにご連絡いただけますようお願い申し上げます。\n\n"
				+ ALLIANCE_CLIENT_FOOTER;

		return mailMessage;
	}

	public String allianceForgetClientPasswordFinished(String userName){
		String mailMessage = userName + "様\n\n"
				+"【クラウドキャスティング】パスワード再設定が完了いたしました。\n\n"
				+"※ログインID（メールアドレス）、パスワードは忘れないように大切に保管してください。\n"
				+ "また、定期的なパスワード変更をお願いいたします。\n\n"
				+ "…………………………………………………\n"
				+"※このメールは自動送信メールです。返信できませんのでご注意ください。\n"
				+"※このメールに心当たりの無い方は大変お手数ではございますが、その旨ご明記のうえ、\n"
				+"本メールの内容とともにご連絡いただけますようお願い申し上げます。\n\n"
				+ ALLIANCE_CLIENT_FOOTER;

		return mailMessage;
	}

    /* キャスト パスワード再発行メール本文 */
    public String forgetModelPassword(String userName,String resetURL){
        String mailMessage = userName + "さん\n"
                +"\n"
                +"パスワード再設定申請を受け付けました。\n"
                +"下記URLより、新しいパスワードをご登録ください。\n"
                +"\n"
                +"\n"
                +"――――――――――――――――――――\n"
                +"◆パスワード再設定\n"
                +"――――――――――――――――――――\n"
                +"\n"
                +"https://cloudcasting.jp/cast/public/password-reset/" + resetURL +" \n"
                +"\n"
                + MODEL_FOOTER;

        return mailMessage;
	}

	public String adminJobEditMessageClient(String clientName, String offerTitle, long jobId, byte jobType, int approvalStatus){
		switch(approvalStatus){
			//承認時
			case 2:
			return adminDecisionClientJobMessage(clientName, offerTitle, jobId, jobType);
			//拒否時
			case 3:
			return adminDenialClientJobMessage(clientName, offerTitle, jobId, jobType);
			//取り下げ
			case 4:
			return AdminWithdrawJobClientMessage(clientName, offerTitle, jobId, jobType);
			default:
			return null;
		}
	}

	public String adminJobEditMessageAlliance(String clientName , String subdomain, String offerTitle, long jobId, byte jobType, String helpEmail, String allianceCompanyName, int approvalStatus){
		switch(approvalStatus){
			//承認時
			case 2:
			return adminDecisionAllianceJobMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//否認時
			case 3:
			return adminDenialAllianceJobMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//取り下げ時
			case 4:
			return AdminWithdrawJobAllianceMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			default:
			return null;
		}
	}

	public String adminJobEditMessageAgent(String clientName, String offerTitle, int approvalStatus){
		switch(approvalStatus){
			//承認時
			case 2:
			return adminDecisionAgentJobMessage(clientName, offerTitle);
			//拒否時
			case 3:
			return adminDenialAgentJobMessage(clientName, offerTitle);
			//取り下げ
			case 4:
			return AdminWithdrawJobAgentMessage(clientName, offerTitle);
			default:
			return null;
		}
	}

	public String adminJobEditMessageProduction(String clientName, String offerTitle, int approvalStatus){
		switch(approvalStatus){
			//承認時
			case 2:
			return adminDecisionProductionJobMessage(clientName, offerTitle);
			//拒否時
			case 3:
			return adminDenialProductionJobMessage(clientName, offerTitle);
			//取り下げ
			case 4:
			return adminWithdrawJobProductionMessage(clientName, offerTitle);
			default:
			return null;
		}
	}

	public String adminOfferEditMessageClient(String clientName, String offerTitle, long jobId, byte jobType, Byte status){
		switch(status){
			//承認時
			case (byte)6:
			return adminDecisionClientJobMessage(clientName, offerTitle, jobId, jobType);
			//拒否時
			case (byte)5:
			return adminDenialClientJobMessage(clientName, offerTitle, jobId, jobType);
			//取り下げ
			case (byte)1:
			return AdminWithdrawJobClientMessage(clientName, offerTitle, jobId, jobType);
			default:
			return null;
		}
	}

	public String adminOfferEditMessageAlliance(String clientName , String subdomain, String offerTitle, long jobId, byte jobType, String helpEmail, String allianceCompanyName, Byte status){
		switch(status){
			//承認時
			case (byte)6:
			return adminDecisionAllianceJobMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//否認時
			case (byte)5:
			return adminDenialAllianceJobMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//取り下げ時
			case (byte)1:
			return AdminWithdrawJobAllianceMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			default:
			return null;
		}
	}

	public String adminOfferEditMessageAgent(String clientName, String offerTitle, Byte status){
		switch(status){
			//承認時
			case (byte)6:
			return adminDecisionAgentJobMessage(clientName, offerTitle);
			//拒否時
			case (byte)5:
			return adminDenialAgentJobMessage(clientName, offerTitle);
			//取り下げ
			case (byte)1:
			return AdminWithdrawJobAgentMessage(clientName, offerTitle);
			default:
			return null;
		}
	}

	public String adminOfferEditMessageProduction(String clientName, String offerTitle, Byte status){
		switch(status){
			//承認時
			case (byte)6:
			return adminDecisionProductionJobMessage(clientName, offerTitle);
			//拒否時
			case (byte)5:
			return adminDenialProductionJobMessage(clientName, offerTitle);
			//取り下げ
			case (byte)1:
			return adminWithdrawJobProductionMessage(clientName, offerTitle);
			default:
			return null;
		}
	}

	/**
	 * Adminによるオファー承認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDecisionClientJobMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		String message = null;
		if (jobType == 0) {
			message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+createClientJobLoginTemplate(offerTitle, jobId, jobType)
					+"\n"
					+"ログイン画面に表示されるToDoリストを参考に\n"
					+"選考や決済など次のステップ進めてください。\n"
					+"\n"
					+"\n"
					+"\n"
					+"----------★CHECK★ご利用ガイド----------\n"
					+"\n"
					+"▼キャストのプロフィールを見る\n"
					+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
					+"▼候補者を選考する\n"
					+"https://guide.cloudcasting.jp/howtouse/select/\n"
					+"▼メッセージを送信する\n"
					+"https://guide.cloudcasting.jp/howtouse/message/ \n"
					+"▼決済する\n"
					+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+CLIENT_FOOTER;
		} else if (jobType == 1) {
			message = clientName+"さま\n"
					+"\n"
					+"ご申請いただいた指名オファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"＜重要なお知らせ＞\n"
					+"著名人やタレント様へのオファーはご検討後、ご回答までにお時間がかかる場合がございます。\n"
					+"オファー回答締切日時を延長したい場合は、申請時の回答期日までに事務局までご連絡ください。\n"
					+"\n"
					+"■回答締切日時延長のご連絡：https://cloudcasting.jp/contact/\n"
					+"※「その他 お問い合わせ」をご選択の上、オファー名やオファーIDと共に回答締切日時をご連絡ください\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+"\n"
					+createClientJobLoginTemplate(offerTitle, jobId, jobType)
					+"\n"
					+"\n"
					+"ログイン画面に表示されるToDoリストを参考に、選考や決済など次のステップに進んでください。\n"
					+"\n"
					+"\n"
					+"\n"
					+"----------★CHECK★ご利用ガイド----------\n"
					+"\n"
					+"▼複数に指名オファーをしたあとの選考方法について\n"
					+"https://guide.cloudcasting.jp/faq/shimei_selection/\n"
					+"▼メッセージを送信する\n"
					+"https://guide.cloudcasting.jp/howtouse/message/ \n"
					+"▼決済する\n"
					+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+CLIENT_FOOTER;
		}
			return message;
	}


	/**
	 * Adminによるオファー承認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param jobType
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String adminDecisionAllianceJobMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		String message = null;
		if (jobType == 0) {
			message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
					+"\n"
					+"ログイン画面に表示されるToDoリストを参考に\n"
					+"選考や決済など次のステップ進めてください。\n"
					+"\n"
					+"\n"
					+"\n"
					+"----------★CHECK★ご利用ガイド----------\n"
					+"\n"
					+"▼キャストのプロフィールを見る\n"
					+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
					+"▼候補者を選考する\n"
					+"https://guide.cloudcasting.jp/howtouse/select/\n"
					+"▼メッセージを送信する\n"
					+"https://guide.cloudcasting.jp/howtouse/message/ \n"
					+"▼決済する\n"
					+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
		} else if (jobType == 1) {
			message = clientName+"さま\n"
					+"\n"
					+"ご申請いただいた指名オファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"＜重要なお知らせ＞\n"
					+"著名人やタレント様へのオファーはご検討後、ご回答までにお時間がかかる場合がございます。\n"
					+"オファー回答締切日時を延長したい場合は、申請時の回答期日までに事務局までご連絡ください。\n"
					+"\n"
					+"■回答締切日時延長のご連絡：https://cloudcasting.jp/contact/\n"
					+"※「その他 お問い合わせ」をご選択の上、オファー名やオファーIDと共に回答締切日時をご連絡ください\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+"\n"
					+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
					+"\n"
					+"\n"
					+"ログイン画面に表示されるToDoリストを参考に、選考や決済など次のステップに進んでください。\n"
					+"\n"
					+"\n"
					+"\n"
					+"----------★CHECK★ご利用ガイド----------\n"
					+"\n"
					+"▼複数に指名オファーをしたあとの選考方法について\n"
					+"https://guide.cloudcasting.jp/faq/shimei_selection/\n"
					+"▼メッセージを送信する\n"
					+"https://guide.cloudcasting.jp/howtouse/message/ \n"
					+"▼決済する\n"
					+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
		}
		return message;
	}

	/**
	 * Adminによるオファー承認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String adminDecisionAgentJobMessage(String clientName, String offerTitle)
	{
		String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+AGENT_FOOTER;
		return message;
	}

	/**
	 * Adminによるオファー承認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String adminDecisionProductionJobMessage(String clientName, String offerTitle)
	{
		String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの審査・公開が完了しました。\n"
					+"\n"
					+"なお、本メール以降にオファー公開日時が設定されている場合は\n"
					+"設定頂いた公開日時以降にキャストに公開されます。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+PRODUCTION_FOOTER;
		return message;
	}

	/**
	 * Adminによるオファー否認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDenialClientJobMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		String message = clientName+"さま\n"
						+"\n"
						+"ご登録いただいたオファーが事務局審査の結果、否認されました。\n"
						+"\n"
						+"\n"
						+"否認理由など詳細はログイン画面からご確認ください。\n"
						+createClientJobLoginTemplate(offerTitle, jobId, jobType)
						+"\n"
						+"クラウドキャスティングの利用規約に準じて\n"
						+"内容を修正・再申請をお願いいたします。\n"
						+"\n"
						+"\n"
						+"申請内容に関するサポートも承ることができます。\n"
						+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
						+"----------------------------------------\n"
						+"［お問い合わせフォーム］\n"
						+"https://cloudcasting.jp/contact/\n"
						+"----------------------------------------\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+"----------★CHECK★ご利用ガイド----------\n"
						+"\n"
						+"▼キャストのプロフィールを見る\n"
						+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
						+"▼オファーする\n"
						+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+CLIENT_FOOTER;

		return message;
	}

	/**
	 * Adminによるオファー否認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String adminDenialAllianceJobMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいたオファーが事務局審査の結果、否認されました。\n"
			+"\n"
			+"\n"
			+"否認理由など詳細はログイン画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"クラウドキャスティングの利用規約に準じて\n"
			+"内容を修正・再申請をお願いいたします。\n"
			+"\n"
			+"\n"
			+"申請内容に関するサポートも承ることができます。\n"
			+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://"+subdomain+".cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼キャストのプロフィールを見る\n"
			+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
			+"▼オファーする\n"
			+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * Adminによるオファー否認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String adminDenialAgentJobMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいたオファーが事務局審査の結果、否認されました。\n"
			+"\n"
			+"\n"
			+"否認理由など詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"\n"
			+"クラウドキャスティングの利用規約に準じて\n"
			+"内容を修正・再申請をお願いいたします。\n"
			+"\n"
			+"\n"
			+"申請内容に関するサポートも承ることができます。\n"
			+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * Adminによるオファー否認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String adminDenialProductionJobMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいたオファーが事務局審査の結果、否認されました。\n"
			+"\n"
			+"\n"
			+"否認理由など詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"\n"
			+"クラウドキャスティングの利用規約に準じて\n"
			+"内容を修正・再申請をお願いいたします。\n"
			+"\n"
			+"\n"
			+"申請内容に関するサポートも承ることができます。\n"
			+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * CASTによるオファー否認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDenialClientOfferMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		String message = clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが断り不成立となりました。\n"
			+"\n"
			+"オファー不成立の理由は、\n"
			+"オファー管理＞登録したオファー＞キャスト管理から\n"
			+"ご確認いただけます。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"オファーの不成立理由をご確認いただき、\n"
			+"日程や報酬など条件を更新し改めてオファーをする場合、\n"
			+"「過去オファーをコピーする」などをご利用いただくと便利です。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼テンプレートを使ってオファーを登録する\n"
			+"https://guide.cloudcasting.jp/howtouse/regist-offer/#i-10 \n"
			+"▼過去のオファーを再利用する\n"
			+"https://guide.cloudcasting.jp/howtouse/regist-offer/#i-9\n"
			+"▼キャストを探す\n"
			+"https://guide.cloudcasting.jp/howtouse/search/\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER
			;

		return message;
	}

	/**
	 * CASTによるオファー否認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String castDenialAllianceOfferMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが断り不成立となりました。\n"
			+"\n"
			+"オファー不成立の理由は、\n"
			+"オファー管理＞登録したオファー＞キャスト管理から\n"
			+"ご確認いただけます。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"オファーの不成立理由をご確認いただき、\n"
			+"日程や報酬など条件を更新し改めてオファーをする場合、\n"
			+"「過去オファーをコピーする」などをご利用いただくと便利です。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼テンプレートを使ってオファーを登録する\n"
			+"https://guide.cloudcasting.jp/howtouse/regist-offer/#i-10 \n"
			+"▼過去のオファーを再利用する\n"
			+"https://guide.cloudcasting.jp/howtouse/regist-offer/#i-9\n"
			+"▼キャストを探す\n"
			+"https://guide.cloudcasting.jp/howtouse/search/\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * CASTによるオファー否認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDenialAgentOfferMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが断り不成立となりました。\n"
			+"\n"
			+"オファー不成立の理由は、\n"
			+"オファー管理＞登録したオファー＞キャスト管理から\n"
			+"ご確認いただけます。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"\n"
			+"日程や報酬など条件を更新し改めてオファーをする場合、\n"
			+"「過去オファーをコピーする」などをご利用いただくと便利です。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * CASTによるオファー否認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDenialProductionOfferMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが断り不成立となりました。\n"
			+"\n"
			+"オファー不成立の理由は、\n"
			+"オファー管理＞登録したオファー＞キャスト管理から\n"
			+"ご確認いただけます。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"\n"
			+"日程や報酬など条件を更新し改めてオファーをする場合、\n"
			+"「過去オファーをコピーする」などをご利用いただくと便利です。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * CASTによるオファー承認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDecisionClientOfferMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		String message = clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが承諾し成立となりました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"決済が完了しない場合、契約が不成立になりますので\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"数名に指名オファーを出されていて起用しないキャストが居る場合は\n決済前にキャストの選考をお願いいたします。\n\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER
			;

		return message;
	}

	/**
	 * CASTによるオファー承認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String castDecisionAllianceOfferMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが承諾し成立となりました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"決済が完了しない場合、契約が不成立になりますので\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * CASTによるオファー承認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDecisionAgentOfferMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが承諾し成立となりました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"※ 確認にはログインが必要です\n"
			+"----------------------------------------\n"
			+"\n"
			+"決済が完了しない場合、契約が不成立になりますので\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * CASTによるオファー承認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDecisionProductionOfferMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"ご登録いただいた指名オファーはキャストが承諾し成立となりました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+"\n"
			+"決済が完了しない場合、契約が不成立になりますので\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * Adminによる増額申請の審査結果メッセージを作成
	 * @param clientName
	 * @param subdomain
	 * @param typeId
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @param status
	 * @return
	 */
	public String getAdminIncreaseRemunerationResultMessage(String clientName,
															String subdomain,
															int typeId,
															String offerTitle, 
															long jobId,
															byte jobType, 
															String helpEmail, 
															String allianceCompanyName,
															byte status)
	{
		//Alliance
		if(subdomain != null && !subdomain.isEmpty())
		{
			//承認の場合
			if(status == 1)
			{
				return adminDecisionAllianceIncreaseRemunerationMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			}
			//却下
			else
			{
				return adminDenialAllianceIncreaseRemunerationMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			}
		}
		//Agent
		if(typeId == 8)
		{
			//承認の場合
			if(status == 1)
			{
				return adminDecisionAgentIncreaseRemunerationMessage(clientName, offerTitle, jobId);
			}
			//却下
			else
			{
				return adminDenialAgentIncreaseRemunerationMessage(clientName, offerTitle, jobId);
			}
		}
		//Production
		if(typeId == 3)
		{
			//承認の場合
			if(status == 1)
			{
				return adminDecisionProductionIncreaseRemunerationMessage(clientName, offerTitle, jobId);
			}
			//却下
			else
			{
				return adminDenialProductionIncreaseRemunerationMessage(clientName, offerTitle, jobId);
			}
		}

		//Client
		//承認の場合
		if(status == 1)
		{
			return adminDecisionClientIncreaseRemunerationMessage(clientName, offerTitle, jobId, jobType);
		}
		//却下
		else
		{
			return adminDenialClientIncreaseRemunerationMessage(clientName, offerTitle, jobId, jobType);
		}
	}

	/**
	 * Adminによる増額申請の否認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDenialClientIncreaseRemunerationMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が否認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * Adminによる増額申請の否認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String adminDenialAllianceIncreaseRemunerationMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が否認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * Adminによる増額申請の否認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDenialAgentIncreaseRemunerationMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が否認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * Adminによる増額申請の否認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDenialProductionIncreaseRemunerationMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が否認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * Adminによる増額申請の承認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
	public String adminDecisionClientIncreaseRemunerationMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が承認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+"増額はキャストが承認を行うことで完了、契約が成立します。\n"
			+"万が一、キャストの承認が遅い場合、\n"
			+"報酬と条件を確認の上承認を行うようキャストに促しましょう。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * Adminによる増額申請の承認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String adminDecisionAllianceIncreaseRemunerationMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が承認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+"増額はキャストが承認を行うことで完了、契約が成立します。\n"
			+"万が一、キャストの承認が遅い場合、\n"
			+"報酬と条件を確認の上承認を行うようキャストに促しましょう。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * Adminによる増額申請の承認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDecisionAgentIncreaseRemunerationMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が承認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"増額はキャストが承認を行うことで完了、契約が成立します。\n"
			+"万が一、キャストの承認が遅い場合、\n"
			+"報酬と条件を確認の上承認を行うようキャストに促しましょう。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * Adminによる増額申請の承認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String adminDecisionProductionIncreaseRemunerationMessage(String clientName, String offerTitle, long offerId)
	{
		return clientName+"さま\n"
			+"\n"
			+"キャスト報酬の増額申請が承認されました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"増額はキャストが承認を行うことで完了、契約が成立します。\n"
			+"万が一、キャストの承認が遅い場合、\n"
			+"報酬と条件を確認の上承認を行うようキャストに促しましょう。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * Castによる増額申請の否認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
	public String castDenialClientIncreaseRemunerationMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが拒否しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"メッセージで内容と条件をキャストと確認、\n"
			+"合意の上、再度増額申請を行ってください。\n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * Castによる増額申請の否認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String castDenialAllianceIncreaseRemunerationMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが拒否しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"メッセージで内容と条件をキャストと確認、\n"
			+"合意の上、再度増額申請を行ってください。\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * Castによる増額申請の否認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDenialAgentIncreaseRemunerationMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが拒否しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"メッセージで内容と条件をキャストと確認、\n"
			+"合意の上、再度増額申請を行ってください。\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * Castによる増額申請の否認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDenialProductionIncreaseRemunerationMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが拒否しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"メッセージで内容と条件をキャストと確認、\n"
			+"合意の上、再度増額申請を行ってください。\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * Castによる増額申請の承認時メッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
	public String castDecisionClientIncreaseRemunerationMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが承諾しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"決済が完了していない場合、\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * Castによる増額申請の承認時メッセージ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String castDecisionAllianceIncreaseRemunerationMessage(String clientName,
												String subdomain,
												String offerTitle, 
												long jobId,
												byte jobType, 
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが承諾しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"決済が完了していない場合、\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * Castによる増額申請の承認時メッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDecisionAgentIncreaseRemunerationMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが承諾しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"決済が完了していない場合、\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * Castによる増額申請の承認時メッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
	public String castDecisionProductionIncreaseRemunerationMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"増額申請をキャストが承諾しました。\n"
			+"\n"
			+"詳細はメッセージ画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_HOME
			+"\n"
			+"決済が完了していない場合、\n"
			+"決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * Castによる増額申請の承認時メッセージの承認・否認分岐(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @param status
	 * @return
	 */
	public String chageStatusByClientIncreaseRemunerationMessage(String clientName, String offerTitle, long jobId, byte jobType, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)1:
			return castDecisionClientIncreaseRemunerationMessage(clientName, offerTitle, jobId, jobType);
			//否認
			case (byte)2:
			return castDenialClientIncreaseRemunerationMessage(clientName, offerTitle, jobId, jobType);
			default:
			return "";
		}
	}

	/**
	 * Castによる増額申請の承認時メッセージの承認・否認分岐(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @param status
	 * @return
	 */
	public String chageStatusByAllianceIncreaseRemunerationMessage( String clientName,
																	String subdomain,
																	String offerTitle, 
																	long jobId,
																	byte jobType, 
																	String helpEmail, 
																	String allianceCompanyName,
																	byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)1:
			return castDecisionAllianceIncreaseRemunerationMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//否認
			case (byte)2:
			return castDenialAllianceIncreaseRemunerationMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			default:
			return "";
		}
	}

	/**
	 * Castによる増額申請の承認時メッセージの承認・否認分岐(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @param status
	 * @return
	 */
	public String chageStatusByAgentIncreaseRemunerationMessage(String clientName, String offerTitle, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)1:
			return castDecisionAgentIncreaseRemunerationMessage(clientName, offerTitle);
			//否認
			case (byte)2:
			return castDenialAgentIncreaseRemunerationMessage(clientName, offerTitle);
			default:
			return "";
		}
	}

	/**
	 * Castによる増額申請の承認時メッセージの承認・否認分岐(Production)
	 * @param clientName
	 * @param offerTitle
	 * @param status
	 * @return
	 */
	public String chageStatusByProductionIncreaseRemunerationMessage(String clientName, String offerTitle, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)1:
			return castDecisionProductionIncreaseRemunerationMessage(clientName, offerTitle);
			//否認
			case (byte)2:
			return castDenialProductionIncreaseRemunerationMessage(clientName, offerTitle);
			default:
			return "";
		}
	}

	/**
	 * 【募集オファー】CASTによるメッセージ（Client）
	 * @param clientName
	 * @param castName
	 * @param offerId
	 * @return
	 */
	public String recieveJobMessageFromCastClientMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんよりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CLIENT_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * 【募集オファー】CASTによるメッセージ（Alliance）
	 * @param clientName
	 * @param castName
	 * @param subdomain
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String recieveJobMessageFromCastAllianceMessage(String clientName,
												String castName,
												String subdomain,
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんよりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateAllianceMessageLoginTemplate(subdomain)
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * 【募集オファー】CASTによるメッセージ（Agent）
	 * @param clientName
	 * @param castName
	 * @return
	 */
	public String recieveJobMessageFromCastAgentMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんよりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE_2
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * 【募集オファー】CASTによるメッセージ（Production）
	 * @param clientName
	 * @param castName
	 * @return
	 */
	public String recieveJobMessageFromCastProductionMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんよりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE_2
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * 【指名オファー】CASTによるメッセージ（Client）
	 * @param clientName
	 * @param castName
	 * @param offerId
	 * @return
	 */
	public String recieveOfferMessageFromCastClientMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんよりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CLIENT_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"メッセージでキャストと詳細条件を確認し、\n"
			+"キャストがオファー承諾後、決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * 【指名オファー】CASTによるメッセージ（Alliance）
	 * @param clientName
	 * @param castName
	 * @param subdomain
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String recieveOfferMessageFromCastAllianceMessage(String clientName,
												String castName,
												String subdomain,
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんからメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateAllianceMessageLoginTemplate(subdomain)
			+"\n"
			+"\n"
			+"メッセージでキャストと詳細条件を確認し、\n"
			+"キャストがオファー承諾後、決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * 【指名オファー】CASTによるメッセージ（Agent）
	 * @param clientName
	 * @param castName
	 * @return
	 */
	public String recieveOfferMessageFromCastAgentMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんからメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"メッセージでキャストと詳細条件を確認し、\n"
			+"キャストがオファー承諾後、決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * 【指名オファー】CASTによるメッセージ（Production）
	 * @param clientName
	 * @param castName
	 * @return
	 */
	public String recieveOfferMessageFromCastProductionMessage(String clientName, String castName)
	{
		return clientName+"さま\n"
			+"\n"
			+castName+"さんからメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"メッセージでキャストと詳細条件を確認し、\n"
			+"キャストがオファー承諾後、決済ボタンから決済を完了させてください。\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * 募集オファー・指名オファーにおいてADMINによるメッセージを受け取った場合（Client）
	 * @param clientName
	 * @return
	 */
	public String recieveJobMessageFromAdminClientMessage(String clientName)
	{
		return clientName+"さま\n"
			+"\n"
			+"運営事務局よりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CLIENT_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"\n"
			+"ご不明点などある場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * 募集オファー・指名オファーにおいてADMINによるメッセージを受け取った場合（Alliance）
	 * @param clientName
	 * @param subdomain
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String recieveJobMessageFromAdminAllianceMessage(String clientName,
												String subdomain,
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"運営事務局よりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateAllianceMessageLoginTemplate(subdomain)
			+"\n"
			+"\n"
			+"\n"
			+"ご不明点などある場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://"+subdomain+".cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * 募集オファー・指名オファーにおいてADMINによるメッセージを受け取った場合（Agent）
	 * @param clientName
	 * @return
	 */
	public String recieveJobMessageFromAdminAgentMessage(String clientName)
	{
		return clientName+"さま\n"
			+"\n"
			+"運営事務局よりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"\n"
			+"ご不明点などある場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * 募集オファー・指名オファーにおいてADMINによるメッセージを受け取った場合（Production）
	 * @param clientName
	 * @return
	 */
	public String recieveJobMessageFromAdminProductionMessage(String clientName)
	{
		return clientName+"さま\n"
			+"\n"
			+"運営事務局よりメッセージが届きました。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+ENTERPRISE_LOGIN_MESSAGE
			+"\n"
			+"\n"
			+"\n"
			+"ご不明点などある場合、問い合わせフォームよりお問い合わせください。\n"
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+PRODUCTION_FOOTER;
	}

	/**
	 * バッチによる選考発表日前日のお昼12時に送られるメッセージ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
	public String remindSelectionClientMessage(String clientName, String offerTitle, long jobId, byte jobType)
	{
		return clientName+"さま\n"
			+"\n"
			+"明日は、ご登録いただいたオファーの選考結果発表日です。\n"
			+"\n"
			+"クラウドキャスティングにログインいただき、\n"
			+"必ず【明日中】に応募者詳細をご確認の上、【全キャスト】の選考をお願いいたします。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+createClientJobLoginTemplate(offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+ABOUT_SELECTION_CLIENT_MESSAGE
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼キャストのプロフィールを見る\n"
			+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
			+"▼候補者を選考する\n"
			+"https://guide.cloudcasting.jp/howtouse/select/\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+CLIENT_FOOTER;
	}

	/**
	 * バッチによる選考発表日前日のお昼12時に送られるメッセージ(Alliance)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @param subdomain
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
	public String remindSelectionAllianceMessage(String clientName,
												String offerTitle,
												long jobId,
												byte jobType,
												String subdomain,
												String helpEmail, 
												String allianceCompanyName)
	{
		return clientName+"さま\n"
			+"\n"
			+"明日は、ご登録いただいたオファーの選考結果発表日です。\n"
			+"\n"
			+"クラウドキャスティングにログインいただき、\n"
			+"必ず【明日中】に応募者詳細をご確認の上、【全キャスト】の選考をお願いいたします。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
			+"\n"
			+"\n"
			+ABOUT_SELECTION_CLIENT_MESSAGE
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://"+subdomain+".cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"----------★CHECK★ご利用ガイド----------\n"
			+"\n"
			+"▼キャストのプロフィールを見る\n"
			+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
			+"▼候補者を選考する\n"
			+"https://guide.cloudcasting.jp/howtouse/select/\n"
			+"▼メッセージを送信する\n"
			+"https://guide.cloudcasting.jp/howtouse/message/ \n"
			+"▼決済する\n"
			+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
			+"\n"
			+"\n"
			+"\n"
			+createAllianceFooter(subdomain, helpEmail, allianceCompanyName);
	}

	/**
	 * バッチによる選考発表日前日のお昼12時に送られるメッセージ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String remindSelectionAgentMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"明日は、ご登録いただいたオファーの選考結果発表日です。\n"
			+"\n"
			+"クラウドキャスティングにログインいただき、\n"
			+"必ず【明日中】に応募者詳細をご確認の上、【全キャスト】の選考をお願いいたします。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+ABOUT_SELECTION_ENTERPRISE_MESSAGE
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}

	/**
	 * バッチによる選考発表日前日のお昼12時に送られるメッセージ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
	public String remindSelectionProductionMessage(String clientName, String offerTitle)
	{
		return clientName+"さま\n"
			+"\n"
			+"明日は、ご登録いただいたオファーの選考結果発表日です。\n"
			+"\n"
			+"クラウドキャスティングにログインいただき、\n"
			+"必ず【明日中】に応募者詳細をご確認の上、【全キャスト】の選考をお願いいたします。\n"
			+"\n"
			+"詳細はログイン画面からご確認ください。\n"
			+CreateEnterpriseJobLoginTemplate(offerTitle)
			+ABOUT_SELECTION_ENTERPRISE_MESSAGE
			+"----------------------------------------\n"
			+"［お問い合わせフォーム］\n"
			+"https://cloudcasting.jp/contact/\n"
			+"----------------------------------------\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+"\n"
			+AGENT_FOOTER;
	}


	/**
	 * CLIENTによるオファー申請（CLIENT）
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
    public String requestNewJobClientMessage(String clientName, String offerTitle, long jobId, byte jobType)
    {
						String message = clientName+"さま\n"
						+"\n"
						+"ご登録いただいたオファーの申請が完了しました。\n"
						+"\n"
						+"事務局による審査完了までお待ち下さい。\n"
						+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
						+"\n"
						+"審査の完了はログイン画面、またはメール等でご確認いただけます。\n"
						+createClientJobLoginTemplate(offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"登録いただいたオファーが否認された場合、\n"
						+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
						+"\n"
						+"申請内容に関するサポートも承ることができます。\n"
						+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
						+"----------------------------------------\n"
						+"［お問い合わせフォーム］\n"
						+"https://cloudcasting.jp/contact/\n"
						+"----------------------------------------\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+"----------★CHECK★ご利用ガイド----------\n"
						+"\n"
						+"▼キャストのプロフィールを見る\n"
						+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
						+"▼オファーする\n"
						+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +CLIENT_FOOTER;
            return message;
    }


	/**
	 * CLIENTによるオファー申請（Alliance）
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
    public String requestNewJobAllianceMessage(String clientName,
                                                String subdomain,
                                                String offerTitle, 
												long jobId,
												byte jobType, 
                                                String helpEmail, 
                                                String allianceCompanyName)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"ご登録いただいたオファーの申請が完了しました。\n"
						+"\n"
						+"事務局による審査完了までお待ち下さい。\n"
						+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
						+"\n"
						+"審査の完了はログイン画面、またはメール等でご確認いただけます。\n"
						+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"登録いただいたオファーが否認された場合、\n"
						+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
						+"\n"
						+"申請内容に関するサポートも承ることができます。\n"
						+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
						+"----------------------------------------\n"
						+"［お問い合わせフォーム］\n"
						+"https://"+subdomain+".cloudcasting.jp/contact/\n"
						+"----------------------------------------\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+"----------★CHECK★ご利用ガイド----------\n"
						+"\n"
						+"▼キャストのプロフィールを見る\n"
						+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
						+"▼オファーする\n"
						+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +createAllianceFooter(subdomain, helpEmail, allianceCompanyName);

        return message;
    }

	/**
	 * CLIENTによるオファー申請（Agent）
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String requestNewJobAgentMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの申請が完了しました。\n"
					+"\n"
					+"事務局による審査完了までお待ち下さい。\n"
					+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
					+"\n"
					+"審査の完了はログイン画面、またはメール等でご確認いただけます。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"登録いただいたオファーが否認された場合、\n"
					+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
					+"\n"
					+"申請内容に関するサポートも承ることができます。\n"
					+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
					+"----------------------------------------\n"
					+"［お問い合わせフォーム］\n"
					+"https://cloudcasting.jp/contact/\n"
					+"----------------------------------------\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +AGENT_FOOTER;
        return message;
    }

	/**
	 * CLIENTによるオファー申請（Production）
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String requestNewJobProductionMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーの申請が完了しました。\n"
					+"\n"
					+"事務局による審査完了までお待ち下さい。\n"
					+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
					+"\n"
					+"審査の完了はログイン画面、またはメール等でご確認いただけます。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"登録いただいたオファーが否認された場合、\n"
					+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
					+"\n"
					+"申請内容に関するサポートも承ることができます。\n"
					+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
					+"----------------------------------------\n"
					+"［お問い合わせフォーム］\n"
					+"https://cloudcasting.jp/contact/\n"
					+"----------------------------------------\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +PRODUCTION_FOOTER;
        return message;
	}
	

	/**
	 * Adminによるオファー取り下げ(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
    public String AdminWithdrawJobClientMessage(String clientName, String offerTitle, long jobId, byte jobType)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"ご登録いただいたオファーが取下げられました。\n"
						+"\n"
						+"\n"
						+"詳細はログイン画面からご確認ください。\n"
						+createClientJobLoginTemplate(offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"申請内容に関するサポートも承ることができます。\n"
						+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
						+"----------------------------------------\n"
						+"［お問い合わせフォーム］\n"
						+"https://cloudcasting.jp/contact/\n"
						+"----------------------------------------\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+"----------★CHECK★ご利用ガイド----------\n"
						+"\n"
						+"▼キャストのプロフィールを見る\n"
						+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
						+"▼オファーする\n"
						+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +CLIENT_FOOTER;
            return message;
    }

	/**
	 * Adminによるオファー取り下げ(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param offerId
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
    public String AdminWithdrawJobAllianceMessage(String clientName,
                                                String subdomain,
                                                String offerTitle, 
												long jobId,
												byte jobType, 
                                                String helpEmail, 
                                                String allianceCompanyName)
    {
		String message = clientName+"さま\n"
						+"\n"
						+"ご登録いただいたオファーが取下げられました。\n"
						+"\n"
						+"\n"
						+"詳細はログイン画面からご確認ください。\n"
						+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"申請内容に関するサポートも承ることができます。\n"
						+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
						+"----------------------------------------\n"
						+"［お問い合わせフォーム］\n"
						+"https://"+subdomain+".cloudcasting.jp/contact/\n"
						+"----------------------------------------\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
						+"----------★CHECK★ご利用ガイド----------\n"
						+"\n"
						+"▼キャストのプロフィールを見る\n"
						+"https://guide.cloudcasting.jp/howtouse/profile/cast-profile/ \n"
						+"▼オファーする\n"
						+"https://guide.cloudcasting.jp/howtouse/regist-offer/\n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +createAllianceFooter(subdomain, helpEmail, allianceCompanyName);

        return message;
    }

	/**
	 * Adminによるオファー取り下げ(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String AdminWithdrawJobAgentMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーが取下げられました。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"申請内容に関するサポートも承ることができます。\n"
					+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
					+"----------------------------------------\n"
					+"［お問い合わせフォーム］\n"
					+"https://cloudcasting.jp/contact/\n"
					+"----------------------------------------\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +AGENT_FOOTER;
        return message;
    }

	/**
	 * Adminによるオファー取り下げ(Production)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String adminWithdrawJobProductionMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"ご登録いただいたオファーが取下げられました。\n"
					+"\n"
					+"\n"
					+"詳細はログイン画面からご確認ください。\n"
					+CreateEnterpriseJobLoginTemplate(offerTitle)
					+"\n"
					+"\n"
					+"申請内容に関するサポートも承ることができます。\n"
					+"申請内容にお困りの場合、問い合わせフォームよりお問い合わせください。\n"
					+"----------------------------------------\n"
					+"［お問い合わせフォーム］\n"
					+"https://cloudcasting.jp/contact/\n"
					+"----------------------------------------\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +PRODUCTION_FOOTER;
        return message;
	}
	

	/**
	 * CLIENTによる増額申請(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @return
	 */
    public String requestNewIncreaseRemunerationClientMessage(String clientName, String offerTitle, long jobId, byte jobType)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"キャスト報酬の増額申請が完了しました。\n"
						+"\n"
						+"事務局による審査完了までお待ち下さい。\n"
						+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
						+"\n"
						+"審査の完了はメッセージ画面、またはメール等でご確認いただけます。\n"
						+createClientJobLoginTemplate(offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"登録いただいた増額が否認された場合、\n"
						+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
						+"\n"
						+"\n"
						+"\n"
						+"━━━━━━━━━━━━━━━━━━━━━━\n"
						+"\n"
						+"★CHECK★ご利用ガイド\n"
						+"\n"
						+"▼メッセージを送信する\n"
						+"https://guide.cloudcasting.jp/howtouse/message/ \n"
						+"▼決済する\n"
						+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +CLIENT_FOOTER;
            return message;
    }


	/**
	 * CLIENTによる増額申請(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param offerTitle
	 * @param jobId
	 * @param jobType
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
    public String requestNewIncreaseRemunerationAllianceMessage(String clientName,
                                                String subdomain,
                                                String offerTitle, 
												long jobId,
												byte jobType, 
                                                String helpEmail, 
                                                String allianceCompanyName)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"キャスト報酬の増額申請が完了しました。\n"
						+"\n"
						+"事務局による審査完了までお待ち下さい。\n"
						+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
						+"\n"
						+"審査の完了はメッセージ画面、またはメール等でご確認いただけます。\n"
						+CreateAllianceJobLoginTemplate(subdomain, offerTitle, jobId, jobType)
						+"\n"
						+"\n"
						+"登録いただいた増額が否認された場合、\n"
						+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
						+"\n"
						+"\n"
						+"\n"
						+"━━━━━━━━━━━━━━━━━━━━━━\n"
						+"\n"
						+"★CHECK★ご利用ガイド\n"
						+"\n"
						+"▼メッセージを送信する\n"
						+"https://guide.cloudcasting.jp/howtouse/message/ \n"
						+"▼決済する\n"
						+"https://guide.cloudcasting.jp/howtouse/settlement/ \n"
						+"\n"
						+"\n"
						+"\n"
						+"\n"
                        +createAllianceFooter(subdomain, helpEmail, allianceCompanyName);

        return message;
    }

	/**
	 * CLIENTによる増額申請(Agent)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String requestNewIncreaseRemunerationAgentMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"キャスト報酬の増額申請が完了しました。\n"
					+"\n"
					+"事務局による審査完了までお待ち下さい。\n"
					+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
					+"\n"
					+"審査の完了はメッセージ画面、またはメール等でご確認いただけます。\n"
					+ENTERPRISE_LOGIN_HOME
					+"\n"
					+"\n"
					+"登録いただいた増額が否認された場合、\n"
					+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +AGENT_FOOTER;
        return message;
    }

	/**
	 * CLIENTによる増額申請(Production)
	 * @param clientName
	 * @param offerTitle
	 * @return
	 */
    public String requestNewIncreaseRemunerationProductionMessage(String clientName, String offerTitle)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"キャスト報酬の増額申請が完了しました。\n"
					+"\n"
					+"事務局による審査完了までお待ち下さい。\n"
					+"なお、審査には1〜2営業日いただくことがございます、予めご了承ください。\n"
					+"\n"
					+"審査の完了はメッセージ画面、またはメール等でご確認いただけます。\n"
					+ENTERPRISE_LOGIN_HOME
					+"\n"
					+"\n"
					+"登録いただいた増額が否認された場合、\n"
					+"クラウドキャスティングの利用規約に準じて内容を修正・再申請をお願いいたします。\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
					+"\n"
                    +PRODUCTION_FOOTER;
        return message;
    }

	/**
	 * CLIENTによる増額申請の決済(Client)
	 * @param clientName
	 * @param offerTitle
	 * @param offerId
	 * @return
	 */
    public String madePaymentIncreaseRemunerationClientMessage(String clientName)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"増額申請の決済が完了しました。\n"
						+"\n"
						+"詳細は決済管理からご確認ください。\n"
						+"----------------------------------------\n"
						+"［ログイン画面］\n"
						+"https://cloudcasting.jp/client/top \n"
						+"［決済履歴］\n"
						+"https://cloudcasting.jp/client/settlement\n"
						+"※ 確認にはログインが必要です\n"
						+"----------------------------------------\n"
						+"\n"
						+"増額申請は正常に完了し、契約内容が更新されました。\n"
						+"\n"
						+"\n"
                        +CLIENT_FOOTER;
            return message;
    }

	/**
	 * CLIENTによる増額申請の決済(Alliance)
	 * @param clientName
	 * @param subdomain
	 * @param helpEmail
	 * @param allianceCompanyName
	 * @return
	 */
    public String madePaymentIncreaseRemunerationAllianceMessage(String clientName,
                                                String subdomain,
                                                String helpEmail, 
                                                String allianceCompanyName)
    {
        String message = clientName+"さま\n"
						+"\n"
						+"増額申請の決済が完了しました。\n"
						+"\n"
						+"詳細は決済管理からご確認ください。\n"
						+"----------------------------------------\n"
						+"［ログイン画面］\n"
						+"https://"+subdomain+".cloudcasting.jp/client/top \n"
						+"［決済履歴］\n"
						+"https://"+subdomain+".cloudcasting.jp/client/settlement\n"
						+"※ 確認にはログインが必要です\n"
						+"----------------------------------------\n"
						+"\n"
						+"増額申請は正常に完了し、契約内容が更新されました。\n"
						+"\n"
						+"\n"
                        +createAllianceFooter(subdomain, helpEmail, allianceCompanyName);

        return message;
    }

	/**
	 * CLIENTによる増額申請の決済(Agent)
	 * @param clientName
	 * @return
	 */
    public String madePaymentIncreaseRemunerationAgentMessage(String clientName)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"増額申請の決済が完了しました。\n"
					+"\n"
					+"詳細は決済管理からご確認ください。\n"
					+"----------------------------------------\n"
					+"［ログイン画面］\n"
					+"https://cloudcasting.jp/enterprise/home \n"
					+"※ 確認にはログインが必要です\n"
					+"----------------------------------------\n"
					+"\n"
					+"増額申請は正常に完了し、契約内容が更新されました。\n"
					+"\n"
					+"\n"
                    +AGENT_FOOTER;
        return message;
    }

	/**
	 * CLIENTによる増額申請の決済(Production)
	 * @param clientName
	 * @return
	 */
    public String madePaymentIncreaseRemunerationProductionMessage(String clientName)
    {
        String message = clientName+"さま\n"
					+"\n"
					+"増額申請の決済が完了しました。\n"
					+"\n"
					+"詳細は決済管理からご確認ください。\n"
					+"----------------------------------------\n"
					+"［ログイン画面］\n"
					+"https://cloudcasting.jp/enterprise/home \n"
					+"※ 確認にはログインが必要です\n"
					+"----------------------------------------\n"
					+"\n"
					+"増額申請は正常に完了し、契約内容が更新されました。\n"
					+"\n"
					+"\n"
                    +PRODUCTION_FOOTER;
        return message;
    }

	public String changeOfferStatusByModelClientMessage(String clientName, String offerTitle, long jobId, byte jobType, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)8:
			return castDecisionClientOfferMessage(clientName, offerTitle, jobId, jobType);
			//否認
			case (byte)2:
			case (byte)3:
			return castDenialClientOfferMessage(clientName, offerTitle, jobId, jobType);
			default:
			return "";
		}
	}

	public String changeOfferStatusByModelAllianceMessage(String clientName, String subdomain, String offerTitle, long jobId, byte jobType, String helpEmail, String allianceCompanyName, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)8:
			return castDecisionAllianceOfferMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			//否認
			case (byte)2:
			case (byte)3:
			return castDenialAllianceOfferMessage(clientName, subdomain, offerTitle, jobId, jobType, helpEmail, allianceCompanyName);
			default:
			return "";
		}
	}

	public String changeOfferStatusByModelAgentMessage(String clientName, String offerTitle, Long offerId, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)8:
			return castDecisionAgentOfferMessage(clientName, offerTitle, offerId);
			//否認
			case (byte)2:
			case (byte)3:
			return castDenialAgentOfferMessage(clientName, offerTitle, offerId);
			default:
			return "";
		}
	}

	public String changeOfferStatusByModelProductionMessage(String clientName, String offerTitle, Long offerId, byte status)
	{
		switch(status)
		{
			//承諾
			case (byte)8:
			return castDecisionProductionOfferMessage(clientName, offerTitle, offerId);
			//否認
			case (byte)2:
			case (byte)3:
			return castDenialProductionOfferMessage(clientName, offerTitle, offerId);
			default:
			return "";
		}
	}

	public String getModelMessage(String clientName,String modelName){
		String mailMessage = clientName + "さま\n\n"
				+ modelName + "さんよりメッセージが届きました。\n\n"
				+ "CLOUDCASTINGよりログインして内容をご確認ください。\n\n"
				+ "応募されたキャストのステータスが「検討中または、合格のみ（決済前）」の場合は、キャストからは定型文での返信しかできません。\n"
				+ "決済完了後、キャストとフリーメッセージの送受信を行うことができます。\n\n"
				+ CLIENT_LOGIN
				+"\n\n\n"
				+ CLIENT_FOOTER;
		return mailMessage;
	}

	public String getModelMessageAlliance(String clientName,String modelName,String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		String mailMessage = clientName + "さま\n\n"
				+ modelName + "さんよりメッセージが届きました。\n\n"
				+ "CLOUDCASTINGよりログインして内容をご確認ください。\n\n"
				+ "応募されたキャストのステータスが「検討中または、合格のみ（決済前）」の場合は、キャストからは定型文での返信しかできません。\n"
				+ "決済完了後、キャストとフリーメッセージの送受信を行うことができます。\n\n"
				+ CLIENT_LOGIN_ALLIANCE_PART1
				+ domain
				+ CLIENT_LOGIN_ALLIANCE_PART2
				+"\n\n\n"
				+ CLIENT_FOOTER;
		return mailMessage;
	}

	public String subscriberRegisterMessage(String clientName, String modelName){
		String mailMessage = clientName + "さま\n\n"
				+ modelName + "さんが募集オファーに応募されました。\n\n"
				+ "CLOUDCASTINGよりログインして内容をご確認ください。\n\n"
				+ "応募されたキャストのステータスを「検討中または、合格のみ（決済前）」に設定すると、\n"
				+ "メッセージを送信し詳細意思確認を行うことができます。\n"
				+ "（キャストからは定型文での返信しかできません）\n"
				+ "決済完了後、キャストとフリーメッセージの送受信を行うことができます。\n\n\n"
				+ CLIENT_LOGIN
				+ "\n\n\n"
				+ CLIENT_FOOTER;
		return mailMessage;
	}
	public String subscriberRegisterMessageAlliance(String clientName, String modelName, String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		String mailMessage = clientName + "さま\n\n"
				+ modelName + "さんが募集オファーに応募されました。\n\n"
				+ "CLOUDCASTINGよりログインして内容をご確認ください。\n\n"
				+ "応募されたキャストのステータスを「検討中または、合格のみ（決済前）」に設定すると、\n"
				+ "メッセージを送信し詳細意思確認を行うことができます。\n"
				+ "（キャストからは定型文での返信しかできません）\n"
				+ "決済完了後、キャストとフリーメッセージの送受信を行うことができます。\n\n\n"
				+ CLIENT_LOGIN_ALLIANCE_PART1
				+ domain
				+ CLIENT_LOGIN_ALLIANCE_PART2
				+ "\n\n\n"
				+ CLIENT_FOOTER;
		return mailMessage;
	}

    /* キャスト 募集オファー 応募完了メール本文 */
    public String subscriberRegisterJobMessage(CreateSubscriberForm subscriber, int castFeeRatio, boolean inProduction){

        final Job job = subscriber.getJob();
        String jobMessage = job.getMailText();
        String prefectures = "";

        if(jobMessage == null){
            jobMessage = "";
        }

        //表示金額計算
        String fee = "";
        if(job.getAppearanceFee() != null && job.getAppearanceFee() > 0){
        	double ratio = (double)castFeeRatio / 100;
			int addTaxFee = TaxUtil.addTax(job.getAppearanceFee(), ratio, inProduction);
        	fee = NumberFormat.getCurrencyInstance(Locale.JAPAN).format(addTaxFee);
        } else {
            fee = "無し";
        }

        String mailMessage = subscriber.getNickname() + "さん\n"
                +"\n"
                +"━━━━━━━━━━━━━━━\n"
                +"【クラウドキャスティング】\n"
                +"ご応募ありがとうございました。\n"
                +"━━━━━━━━━━━━━━━\n"
                +"「" + job.getJobName() + "」へのご応募が完了しました。\n"
                +"\n"
                +"\n"
                +"----------------------------------------\n"
                +"■ 応募内容\n"
                +"----------------------------------------\n"
                +"【オファー詳細】\n"
                +"・オファー名：" + job.getJobName() + "\n"
                +"・オファーID：" + BigIntObfuscator.obfuscateForJobId(subscriber.getJobId(), job.getJobType()) + "\n";

        if(job.getWorkPrefectureId() != null){
            if(job.getWorkPrefectureId().indexOf("0") < 0){
                prefectures += "全国";
            }else{
                for (String st : PrefectureHandler.getPrefecturesNameList(job.getWorkPrefectureId())){
                    prefectures += st + " ";
                }
            }
            mailMessage += "・稼働都道府県：" + prefectures + "\n";
        }
        if(job.getWorkPlace() != null) mailMessage += "・稼働場所：" + job.getWorkPlace() + "\n";
        if(job.getWorkStartDatetime() != null){
            mailMessage += "・稼働開始日：" + new SimpleDateFormat("yyyy/MM/dd HH:mm").format(job.getWorkStartDatetime()) + "\n";
        }
        if(job.getWorkEndDatetime() != null){
            mailMessage += "・稼働終了日：" + new SimpleDateFormat("yyyy/MM/dd HH:mm").format(job.getWorkEndDatetime()) + "\n";
        }

        mailMessage +="・キャスト報酬：" + fee + "\n"
                    + "・選考結果発表日：" + new SimpleDateFormat("yyyy/MM/dd").format(job.getSelectionAnnouncement()) + "\n"
                    + "\n"
                    + "【エントリー詳細】\n"
                    + "・キャスト名：" + subscriber.getNickname() + "\n"
                    + "・年齢：" + subscriber.getAge() + "\n"
                    + "\n"
                    + "\n"
                    + getSubscriberQuestion(subscriber, job)
                    + "----------------------------------------\n"
                    + "■ 応募詳細について\n"
                    + "----------------------------------------\n"
                    + "オファー内容の詳細はクラウドキャスティングにログインの上ご確認ください。\n"
                    + "オファーステータスはお仕事履歴より確認いただけます。\n"
                    + "https://cloudcasting.jp/cast/history/\n"
                    + "\n"
                    + "\n"
                    + "----------------------------------------\n"
                    + "■よくある質問・お問い合わせ\n"
                    + "----------------------------------------\n"
                    + "https://cloudcasting.jp/cast/support\n"
                    + "\n"
                    + "※このメールは自動送信メールです。返信できませんのでご注意ください。\n"
                    + "\n"
                    + "\n"
                    + SUBSCRIBER_MAIL_FOOTER;

        return mailMessage;
    }

    /**
     * Get subscriber question and cast self PR
     * @param subscriber
     * @param job
     * @return
     */
    private String getSubscriberQuestion(CreateSubscriberForm subscriber, Job job) {
        StringBuilder question = new StringBuilder();
        if (job.getFreeQuestion1() != null && !job.getFreeQuestion1().trim().isEmpty()) {
            question.append("・質問１：\n");
            question.append(job.getFreeQuestion1()).append("\n");
        }
        if (subscriber.getFreeAnswer1() != null && !subscriber.getFreeAnswer1().trim().isEmpty()) {
            question.append("・答え１：\n");
            question.append(subscriber.getFreeAnswer1()).append("\n\n");
        }
        if (job.getFreeQuestion2() != null && !job.getFreeQuestion2().trim().isEmpty()) {
            question.append("・質問２：\n");
            question.append(job.getFreeQuestion2()).append("\n");
        }
        if (subscriber.getFreeAnswer2() != null && !subscriber.getFreeAnswer2().trim().isEmpty()) {
            question.append("・答え２：\n");
            question.append(subscriber.getFreeAnswer2()).append("\n\n");
        }
        if (job.getFreeQuestion3() != null && !job.getFreeQuestion3().trim().isEmpty()) {
            question.append("・質問３：：\n");
            question.append(job.getFreeQuestion3()).append("\n");
        }
        if (subscriber.getFreeAnswer3() != null && !subscriber.getFreeAnswer3().trim().isEmpty()) {
            question.append("・答え３：\n");
            question.append(subscriber.getFreeAnswer3()).append("\n\n");
        }
        if (job.getFreeQuestion4() != null && !job.getFreeQuestion4().trim().isEmpty()) {
            question.append("・質問４：\n");
            question.append(job.getFreeQuestion4()).append("\n");
        }
        if (subscriber.getFreeAnswer4() != null && !subscriber.getFreeAnswer4().trim().isEmpty()) {
            question.append("・答え４：\n");
            question.append(subscriber.getFreeAnswer4()).append("\n\n");
        }
        if (job.getFreeQuestion5() != null && !job.getFreeQuestion5().trim().isEmpty()) {
            question.append("・質問５：\n");
            question.append(job.getFreeQuestion5()).append("\n");
        }
        if (subscriber.getFreeAnswer5() != null && !subscriber.getFreeAnswer5().trim().isEmpty()) {
            question.append("・答え５：\n");
            question.append(subscriber.getFreeAnswer5()).append("\n\n");
        }
        if (subscriber.getMyAppeal() != null && !subscriber.getMyAppeal().trim().isEmpty()) {
            question.append("・自己PR：\n");
            question.append(subscriber.getMyAppeal()).append("\n\n\n");
        }
        return question.toString();
    }

    /* キャスト オファー合格通知メッセージ本文 */
    public String subscriberPassMessage(String modelName, String clientName, String jobName, Date workStartDatetime){
        String mailMessage = modelName + "さん\n"
                + "\n"
                + clientName + "様より選考結果が発表されました。\n"
                + "CLOUDCASTINGマイページにログインして内容をご確認ください。\n"
                + "\n"
                + "●判定：合格\n"
                + "●案件名：" + jobName + "\n"
                + "●稼働開始日：" + new SimpleDateFormat("yyyy/MM/dd HH:mm").format(workStartDatetime) + "\n"
                + "\n"
                + "フリーメッセージでやり取りができるようになりました。\n"
                + "稼働日までは" + clientName + "様とCLOUDCASTINGメッセージにてやり取りをしてください。\n"
                + "\n"
                + "※必ず稼働日まではスケジュールキープをお願いいたします。\n"
                + "※体調管理を徹底してください。\n"
                + "\n"
                + "\n"
                + "───────────────\n"
                + "▼選考結果確認手順\n"
                + "───────────────\n"
                + "■メニュー → あなたのお仕事履歴\n"
                + "■マイページ → 募集案件一覧 → あなたのお仕事履歴\n"
                + "\n"
                + "１）左「未選択」→「募集」または「指名」へ変更\n"
                + "２）右「合格」 → 「検討中」へ変更\n"
                + "※ここを「未選択」に選択すると応募中、合格、検討中、不合格全ての案件の選考ステータスが確認できます。\n"
                + "\n"
                + "\n"
                + "◆◆◆───────────────\n"
                + "◆◆　CLOUDCASTING「お仕事履歴」はこちらから\n"
                + "◆─────────────────\n"
                + "https://cloudcasting.jp/cast/history/\n"
                + "\n"
                + "\n"
                + MODEL_FOOTER;

        return mailMessage;
    }

    /* キャスト オファー検討中通知メッセージ本文 */
    public String subscriberSubstituteMessage(String modelName, String clientName, String jobName, Date workStartDatetime){
        String mailMessage = modelName + "さん\n"
                + "\n"
                + clientName + "様より選考結果が発表されました。\n"
                + "CLOUDCASTINGマイページにログインして内容をご確認ください。\n"
                + "\n"
                + "●判定：検討中\n"
                + "●案件名：" + jobName + "\n"
                + "●稼働開始日：" + new SimpleDateFormat("yyyy/MM/dd HH:mm").format(workStartDatetime) + "\n"
                + "\n"
                + "※稼働日まではスケジュールキープをお願いいたします。\n"
                + "\n"
                + "───────────────\n"
                + "▼選考結果確認手順\n"
                + "───────────────\n"
                + "■メニュー → あなたのお仕事履歴\n"
                + "■マイページ → 募集案件一覧 → あなたのお仕事履歴\n"
                + "\n"
                + "１）左「未選択」→「募集」または「指名」へ変更\n"
                + "２）右「合格」 → 「検討中」へ変更\n"
                + "※ここを「未選択」に選択すると応募中、合格、検討中、不合格全ての案件の選考ステータスが確認できます。\n"
                + "\n"
                + "\n"
                + "◆◆◆───────────────\n"
                + "◆◆　CLOUDCASTING「お仕事履歴」はこちらから\n"
                + "◆─────────────────\n"
                + "https://cloudcasting.jp/cast/history/\n"
                + "\n"
                + "\n"
                + MODEL_FOOTER;

        return mailMessage;
    }

    /* キャスト オファー不合格通知メッセージ本文 */
    public String subscriberFailMessage(String modelName, String clientName, String jobName){
        String mailMessage = modelName + "さん\n"
                + "\n"
                + clientName + "様より選考結果が発表されました。\n"
                + "\n"
                + "●判定：不合格\n"
                + "●案件名：" + jobName + "\n"
                + "\n"
                + "───────────────\n"
                + "▼選考結果確認手順\n"
                + "───────────────\n"
                + "■メニュー → あなたのお仕事履歴\n"
                + "■マイページ → 募集案件一覧 → あなたのお仕事履歴\n"
                + "\n"
                + "１）左「未選択」→「募集」または「指名」へ変更\n"
                + "２）右「合格」 → 「検討中」へ変更\n"
                + "※ここを「未選択」に選択すると応募中、合格、検討中、不合格全ての案件の選考ステータスが確認できます。\n"
                + "\n"
                + "\n"
                + "◆◆◆───────────────\n"
                + "◆◆　CLOUDCASTING「お仕事履歴」はこちらから\n"
                + "◆─────────────────\n"
                + "https://cloudcasting.jp/cast/history/\n"
                + "\n"
                + "\n"
                + MODEL_FOOTER;

        return mailMessage;
    }

	/**
	 *
	 * Create offer fail message to cast
	 * @param modelName
	 * @param clientName
	 * @param jobName
	 * @return
	 */
	public String makeOfferFailMessage(String modelName, String clientName, String jobName){
		String mailMessage = modelName + "さん\n"
				+ "\n"
				+ "以下オファーにつきまして選考結果が発表されました。\n"
				+ "\n"
				+ "●判定：不成立\n"
				+ "●オファー名：" + jobName + "\n"
				+ "\n"
				+ "───────────────\n"
				+ "▼選考結果は「お仕事履歴」からご確認ください\n"
				+ "https://cloudcasting.jp/cast/history/\n"
				+ "───────────────\n"
				+ "\n"
				+ "★───────────────★\n"
				+ "\n"
				+ "よくある質問・お問い合わせはこちら\n"
				+ "http://www.bijin-co.jp/cc-cast-support/\n"
				+ "\n"
				+ "★───────────────★\n"
				+ "\n"
				+ "━━━━━━━━━━━━━━━━━━━━━\n"
				+ "\n"
				+ "クラウドキャスティング｜CLOUDCASTING\n"
				+ "\n"
				+ "━━━━━ https://cloudcasting.jp/cast/ ━━\n"
				+ "\n"
				+ "クラウドキャスティング事務局\n"
				+ "お問合せ：https://cloudcasting.jp/contact/\n"
				+ "\n"
				+ "運営会社\n"
				+ "　BIJIN&Co.株式会社(ビジンアンドカンパニー)\n"
				+ "　https://www.bijin-co.jp\n"
				+ Constants.CompanyDetail.ADDRESS_WITH_TAB
				+ "\n"
				+ "━━━━━━━━━━━━━━━━━━━━━\n"
				+ "　　　このメールは自動送信メールです。\n"
				+ "　返信いただけませんのでご注意ください。\n"
				+ "━━━━━━━━━━━━━━━━━━━━━\n";


		return mailMessage;
	}

	public String subscriberPassMessageForAdmin(String adminName){
		String mailMessage = adminName + "より案件の応募結果が更新されました。\n"
				+ "BIJIN PASSよりログインして内容をご確認ください。\n\n"
				+ FOODER;
		return mailMessage;
	}

    /* キャスト メッセージ受信通知メール本文 */
    public String getClientMessage(String modelName, String clientName){
        String mailMessage = modelName + "さん\n"
                + "\n"
                + clientName + "よりメッセージが届きました。\n"
                + "CLOUDCASTINGにログインして内容をご確認ください。\n"
                + "\n"
				+ "◆◆◆───────────────\n"
                + "◆◆　CLOUDCASTINGログインはこちらから\n"
                + "◆─────────────────\n"
                + "https://cloudcasting.jp/cast/login-form\n"
                + "\n"
                + "\n"
                + MODEL_FOOTER;

        return mailMessage;
    }

	public String organizerRegisterMessage(CreateOrganizerForm form, String prefecture) {
		String fax = form.getFax();

		if(fax == null){
			fax = "";
		}

		String mailMessage ="新規のオーガナイザーからアカウント登録申請が届きました。\n"
				+ "申請内容は下記になります。\n\n"
				+ "オーガナイザー名：" + form.getName() + "\n"
				+ "オーガナイザー名(カナ)：" + form.getKana() + "\n"
				+ "パスワード：" + form.getPassword() + "\n"
				+ "メールアドレス：" + form.getEmail() + "\n"
				+ "担当者名：" + form.getStaffName() + "\n"
				+ "担当者名(カナ)：" + form.getStaffNameKana() + "\n"
				+ "電話番号：" + form.getTel() + "\n"
				+ "fax：" + fax + "\n"
				+ "郵便番号：" + form.getZip() + "\n\n"
				+ "都道府県：" + prefecture + "\n\n"
				+ "住所1(丁目まで)：" + form.getAddress1() + "\n\n"
				+ "住所2(番地以降)：" + form.getAddress2() + "\n\n"
				+ "審査の上、CLOUDCASTINGからご登録いただけます。\n"
				+ ADMIN_LOGIN
				+ FOODER;
		return mailMessage;
	}

	public String organizerRegisterMail(CreateOrganizerForm form, String prefecture) {
		String fax = form.getFax();

		if(fax == null){
			fax = "";
		}

		String mailMessage ="クラウドキャスティング事務局でございます。\n"
				+ "下記の内容でアカウント登録が完了しました。\n"
				+"\n"
				+ "━━━━━━━━━━━━━━━\n"
				+ "　ご登録内容\n"
				+ "━━━━━━━━━━━━━━━\n"
				+ "\n"
				+ "アカウント名：" + form.getName() + "\n"
				+ "アカウント名(カナ)：" + form.getKana() + "\n"
				+ "パスワード：" + form.getPassword() + "\n"
				+ "メールアドレス：" + form.getEmail() + "\n"
				+ "担当者名：" + form.getStaffName() + "\n"
				+ "担当者名(カナ)：" + form.getStaffNameKana() + "\n"
				+ "電話番号：" + form.getTel() + "\n"
				+ "fax：" + fax + "\n"
				+ "郵便番号：" + form.getZip() + "\n"
				+ "都道府県：" + prefecture + "\n"
				+ "住所1(丁目まで)：" + form.getAddress1() + "\n"
				+ "住所2(番地以降)：" + form.getAddress2() + "\n"
				+ "\n" +
				"━━━━━━━━━━━━━━━\n"
				+ "　ログイン\n" +
				"━━━━━━━━━━━━━━━\n"
				+ "まずはキャスト（タレント）の登録をしましょう！\n" +
				"\n" +
				"クラウドキャスティングエンタープライズ\n" +
				"▽ログインはこちら\n" +
				"https://cloudcasting.jp/enterprise/\n" +
				"\n" +
				"▽登録方法などご利用ガイドはこちら\n" +
				"https://guide.cloudcasting.jp/ep-guide/\n" +
				"\n" +
				"━━━━━━━━━━━━━━━\n" +
				"　公式LINE\n" +
				"━━━━━━━━━━━━━━━\n" +
				"LINEのクラウドキャスティング（PROD）公式アカウント\n" +
				"▽簡単！お友だち登録はこちら\n" +
				"https://line.me/R/ti/p/%40031ssecn\n" +
				"\n" +
				"優位性の高い募集案件、案件の見逃しのサポートなど行わせて頂きます。\n" +
				"事務局へのお問い合わせも可能になりますので、公式LINEの登録もお願いします。\n" +
				"\n" +
				"━━━━━━━━━━━━━━━\n" +
				"クラウドキャスティングエンタープライズ\n" +
				"https://cloudcasting.jp/enterprise/\n" +
				"\n" +
				"■ご利用ガイド：\n" +
				"https://guide.cloudcasting.jp/ep-guide/\n" +
				"■お問い合わせ：\n" +
				"https://cloudcasting.jp/contact/\n" +
				"■Email：\n" +
				"prod-support@cloudcasting.jp\n" +
				"■お電話：\n" +
				"050-3816-4240\n" +
				"（平日10:00〜18:00）\n" +
				"\n" +
				"【運営会社】\n" +
				"BIJIN&Co.株式会社\n" +
				Constants.CompanyDetail.ADDRESS +
				"https://www.bijin-co.jp/\n" +
				"━━━━━━━━━━━━━━━\n" +
				"このメールは自動送信メールです。\n" +
				"返信いただけませんのでご注意ください。\n" +
				"━━━━━━━━━━━━━━━";

		return mailMessage;
	}

	public String offerStatusChange(String name, String receiverName){
		String mailMessage = receiverName + "さま\n\n"
				+"指名オファーのステータスが" + name + "によって更新されました。\n\n"
				+"CLOUDCASTING クライアントよりログインして内容をご確認ください。\n\n"
				+"本メール以降にオファー公開日時が設定されている場合は\n"
				+"設定頂いた公開日時以降にキャストに公開されます。\n\n"
				+"オファーが否認となっている場合は、事務局からのコメントを確認後、\n"
				+"オファー内容を修正の上、再度オファー申請を行ってください。\n"
				+"不明点は事務局までお問い合わせください。\n\n\n"
				+ CLIENT_LOGIN
				+"\n\n\n"
				+ CLIENT_FOOTER;
		return mailMessage;
	}


    /* キャスト 指名オファー受信通知メッセージ本文 */
    public String canReadOffer(Offer offer){
        String receiverName = offer.getUserByReceiverId().getName();
        Job job = offer.getJob();
        String recruitmentEndDatetime = new SimpleDateFormat(Constants.DateTimeFormat.OFFER_DEADLINE_FOR_REPLY).format(job.getRecruitmentEndDatetime());

        String mailMessage = "。:*:★。:*:★────────────\n"
                + "\n"
                + receiverName + "様に「指名オファー」が届いています\n"
                + "\n"
                + recruitmentEndDatetime +"までに\"必ず\"ご回答ください\n"
                + "\n"
                + "────────────★:*:。★:*:。\n\n\n";

        mailMessage +=receiverName +"様\n\n"
                    + "こんにちは。\n"
                    + "CLOUDCASTINGキャスト事務局でございます。\n"
                    + "\n"
                    + "日頃はキャストとしてご活動いただき誠にありがとうございます。\n\n"
                    + receiverName +"様へご回答頂きたい「指名オファー」が届いております。\n\n"
                    + "お手数ではございますが、【参加可否に関わらず】「指名オファー」の詳細をご確認いただき、\n"
                    + "必ず最下部の以下どれか回答締め切り日時の" + recruitmentEndDatetime + "までにご選択ください。\n"
                    + "\n"
                    + "─────────────\n"
                    + "■受ける\n"
                    + "■断る\n"
                    + "■保留して確認（選択後メッセージでご質問をしてください）\n"
                    + "─────────────\n"
                    + "\n"
                    + "─────────────\n"
                    + "▼案件名\n"
                    + "─────────────\n"
                    + job.getJobName() + "\n"
                    + "\n"
                    + "─────────────\n"
                    + "▼回答締め切り日時\n"
                    + "─────────────\n"
                    + recruitmentEndDatetime + "\n\n\n"
                    + "◆◆◆───────────────\n"
                    + "◆◆　CLOUDCASTINGご回答はこちらから\n"
                    + "◆─────────────────\n"
                    + "https://cloudcasting.jp/cast/login-form\n"
                    + "\n\n"
                    + "誠に勝手ながら回答締め切り日時までにご回答頂けない場合は\n"
                    + "オファーを取り下げ致します\n"
                    + "\n"
                    + "承諾いただいた方の中からクライアント様による選考がある場合がございます。\n"
                    + "予めご了承下さい。\n"
                    + "\n"
                    + "どうぞよろしくお願い致します。"
                    + "\n\n\n"
                    + "案件内容の詳細はCLOUDCASTINGにログインの上ご確認ください。\n"
                    + "オファーステータスはマイページより確認いただけます。\n"
                    + "\n"
                    + "◆◆◆───────────────\n"
                    + "◆◆　CLOUDCASTINGログインはこちらから\n"
                    + "◆─────────────────\n"
                    + "https://cloudcasting.jp/cast/mypage\n"
                    + "\n"
                    + "\n"
                    + MODEL_FOOTER_NOMINATED_OFFER;

        return mailMessage;
	}
	
    public String canReadOfferForBatch(UserLight receiver, JobForMultipleMessage job){

        String receiverName = receiver.getName();
        String recruitmentEndDatetime = new SimpleDateFormat(Constants.DateTimeFormat.OFFER_DEADLINE_FOR_REPLY).format(job.getRecruitmentEndDatetime());

        String mailMessage = "。:*:★。:*:★────────────\n"
                + "\n"
                + receiverName + "様に「指名オファー」が届いています\n"
                + "\n"
                + recruitmentEndDatetime +"までに\"必ず\"ご回答ください\n"
                + "\n"
                + "────────────★:*:。★:*:。\n\n\n";

        mailMessage +=receiverName +"様\n\n"
                    + "こんにちは。\n"
                    + "CLOUDCASTINGキャスト事務局でございます。\n"
                    + "\n"
                    + "日頃はキャストとしてご活動いただき誠にありがとうございます。\n\n"
                    + receiverName +"様へご回答頂きたい「指名オファー」が届いております。\n\n"
                    + "お手数ではございますが、【参加可否に関わらず】「指名オファー」の詳細をご確認いただき、\n"
                    + "必ず最下部の以下どれか回答締め切り日時の" + recruitmentEndDatetime + "までにご選択ください。\n"
                    + "\n"
                    + "─────────────\n"
                    + "■受ける\n"
                    + "■断る\n"
                    + "■保留して確認（選択後メッセージでご質問をしてください）\n"
                    + "─────────────\n"
                    + "\n"
                    + "─────────────\n"
                    + "▼案件名\n"
                    + "─────────────\n"
                    + job.getJobName() + "\n"
                    + "\n"
                    + "─────────────\n"
                    + "▼回答締め切り日時\n"
                    + "─────────────\n"
                    + recruitmentEndDatetime + "\n\n\n"
                    + "◆◆◆───────────────\n"
                    + "◆◆　CLOUDCASTINGご回答はこちらから\n"
                    + "◆─────────────────\n"
                    + "https://cloudcasting.jp/cast/login-form\n"
                    + "\n\n"
                    + "誠に勝手ながら回答締め切り日時までにご回答頂けない場合は\n"
                    + "オファーを取り下げ致します\n"
                    + "\n"
                    + "承諾いただいた方の中からクライアント様による選考がある場合がございます。\n"
                    + "予めご了承下さい。\n"
                    + "\n"
                    + "どうぞよろしくお願い致します。"
                    + "\n\n\n"
                    + "案件内容の詳細はCLOUDCASTINGにログインの上ご確認ください。\n"
                    + "オファーステータスはマイページより確認いただけます。\n"
                    + "\n"
                    + "◆◆◆───────────────\n"
                    + "◆◆　CLOUDCASTINGログインはこちらから\n"
                    + "◆─────────────────\n"
                    + "https://cloudcasting.jp/cast/mypage\n"
                    + "\n"
                    + "\n"
                    + MODEL_FOOTER_NOMINATED_OFFER;

        return mailMessage;
    }

	public String sendOfferForTalent(String receiverName,String talentName){
		String mailMessage = receiverName + "様\n\n"
				+ talentName + "指名の出演オファーが届きました。\n"
				+ ORGANIZER_LOGIN
				+ FOODER;
		return mailMessage;
	}

	public String offerStatusChangeToModel(String name, String receiverName){
		String mailMessage = receiverName + "様\n\n"
				+"オファーステータスが" + name + "によって更新されました。\n"
				+ MODEL_LOGIN
				+ MODEL_FOOTER;
		return mailMessage;
	}

	public String offerStatusChangeToTalent(String name, String receiverName){
		String mailMessage = receiverName + "様\n\n"
				+"オファーステータスが" + name + "によって更新されました。\n"
				+ ORGANIZER_LOGIN
				+ FOODER;
		return mailMessage;
	}

	public String getOrganizerMessage(String organizerName,String clientName){
		String mailMessage = clientName + "様\n\n"
				+ organizerName + "よりメッセージが届きました。\n"
				+ CLIENT_LOGIN
				+ FOODER;
		return mailMessage;

	}

	public String getClientMessageToOrganizer(String organizerName, String clientName){
		 String mailMessage = organizerName + "様\n\n"
		    	+ clientName + "よりメッセージが届きました。\n"
		    	+ ORGANIZER_LOGIN
				+ FOODER;

		return mailMessage;
	}

	public String offerRegisterMessage(String adminName){
		String mailMessage = adminName + "様\n\n"
				+ "指名オファーが新たに登録されました。\n"
				+ ADMIN_LOGIN
				+ FOODER;

		return mailMessage;
	}
	public String jobRemaindMessage(String clientName, String jobName, String jobToken){
		String mailMessage = clientName + "様\n"
				+ "\n"
				+ "いつもCLOUDCASTINGをご利用いただきまして誠にありがとうございます。\n"
				+ "\n"
				+ "明日は選考結果発表日です。\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ jobName + "\n"
				+ "https://cloudcasting.jp/client/job/" + jobToken + "\n"
				+ "----------------------------------------\n"
				+ "\n"
				+ "CLOUDCASTINGにログインいただき、必ず【明日中】に応募者詳細をご確認の上、\n"
				+ "【全キャスト】の選考をお願いいたします。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "▼選考\n"
				+ "──────────────────\n"
				+ "■検討する方には「検討中」をご選択いただき、メッセージをお送りください。\n"
				+ "■不合格の方には「不合格」をご選択ください。\n"
				+ "■合格の方には「合格」をご選択いただき決済まで済ませてください。\n"
				+ "\n"
				+ "●キャストができること\n"
				+ "「検討中」「合格（決済前）」のキャストは定型文のみ返信できます。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "▼選考について（参考）\n"
				+ "──────────────────\n"
				+ "弊社では過去にドタキャン・投稿無視など不履行があったキャストにはラベルを付け、\n"
				+ "クライアント様にご案内しております。\n"
				+ "選考の際にお役立ていただければ幸いでございます。\n"
				+ "\n"
				+ "＜＜確認手順＞＞\n"
				+ "●オファー管理→該当案件名の左にある「候補者」クリック\n"
				+ "※過去に不履行があるキャストはプロフィール内「注意＊ドタキャン実績あり」がついています。\n"
				+ "\n"
				+ "また、選考の際には事務局より選考のアドバイスも行っております。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "\n"
				+ "ご不明点などございましたら運営事務局にてサポートも行ってまいりますので\n"
				+ "お気軽にお問い合わせくださいませ。（平日：10時～19時）\n"
				+ "\n"
				+ "\n"
				+ CLIENT_LOGIN_FROM_HERE
				+ "\n"
				+ "\n"
				+ "\n"
				+ CLIENT_FOOTER2;

		return mailMessage;
	}

	public String jobRemaindMessageAlliance(String clientName, String jobName, String jobToken, String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		String mailMessage = clientName + "様\n"
				+ "\n"
				+ "いつもCLOUDCASTINGをご利用いただきまして誠にありがとうございます。\n"
				+ "\n"
				+ "明日は選考結果発表日です。\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ jobName + "\n"
				+ "https://" + domain + "/client/job/" + jobToken + "\n"
				+ "----------------------------------------\n"
				+ "\n"
				+ "CLOUDCASTINGにログインいただき、必ず【明日中】に応募者詳細をご確認の上、\n"
				+ "【全キャスト】の選考をお願いいたします。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "▼選考\n"
				+ "──────────────────\n"
				+ "■検討する方には「検討中」をご選択いただき、メッセージをお送りください。\n"
				+ "■不合格の方には「不合格」をご選択ください。\n"
				+ "■合格の方には「合格」をご選択いただき決済まで済ませてください。\n"
				+ "\n"
				+ "●キャストができること\n"
				+ "「検討中」「合格（決済前）」のキャストは定型文のみ返信できます。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "▼選考について（参考）\n"
				+ "──────────────────\n"
				+ "弊社では過去にドタキャン・投稿無視など不履行があったキャストにはラベルを付け、\n"
				+ "クライアント様にご案内しております。\n"
				+ "選考の際にお役立ていただければ幸いでございます。\n"
				+ "\n"
				+ "＜＜確認手順＞＞\n"
				+ "●オファー管理→該当案件名の左にある「候補者」クリック\n"
				+ "※過去に不履行があるキャストはプロフィール内「注意＊ドタキャン実績あり」がついています。\n"
				+ "\n"
				+ "また、選考の際には事務局より選考のアドバイスも行っております。\n"
				+ "\n"
				+ "──────────────────\n"
				+ "\n"
				+ "ご不明点などございましたら運営事務局にてサポートも行ってまいりますので\n"
				+ "お気軽にお問い合わせくださいませ。（平日：10時～19時）\n"
				+ "\n"
				+ "\n"
				+ CLIENT_LOGIN_FROM_HERE_ALLIANCE_PART1
				+ domain
				+ CLIENT_LOGIN_FROM_HERE_ALLIANCE_PART2
				+ "\n"
				+ "\n"
				+ "\n"
				+ CLIENT_FOOTER2;

		return mailMessage;
	}

	public String jobExtensionMessage(String modelName,String jobName,String date1,String date2){
		String mailMessage = modelName + "様\n\n"
				+ "いつもCLOUDCASTINGをご利用いただきまして誠にありがとうございます。\n\n"
				+ "「"+ jobName +"」のご応募ありがとうございます。\n\n"
				+ date1 +"は選考結果発表日ですが、選考に遅れが生じているため選考日が"+ date2 +"に変更となりました。\n\n"
				+ "ご迷惑をおかけいたしますが、ご了承いただけますと幸いです。\n\n"
				+ "どうぞよろしくお願い致します。\n\n"
				+ MODEL_LOGIN_FROM_HERE
				+ MODEL_FOOTER_EXECUTIVE_OFFICE;

		return mailMessage;
	}

	public String castActivateAlertForAgent(String agencyName){
		String mailMessage = agencyName + "さま\n\n"
				+ "CLOUDCASTING運営事務局です。\n\n"
				+ "新しいキャストが登録されました。\n"
				+ "以下よりログインの上、ご確認ください。\n\n\n"
				+ AGENT_LOGIN
				+ AGENT_FOOTER;

		return mailMessage;
	}

	public String clientActivateAlertForAgent(String agencyName){
		String mailMessage = agencyName + "さま\n\n"
				+ "CLOUDCASTING運営事務局です。\n\n"
				+ "新しいクライアントが登録されました。\n"
				+ "以下よりログインの上、ご確認ください。\n\n\n"
				+ AGENT_LOGIN
				+ AGENT_FOOTER;

		return mailMessage;
	}

	public String castRegisterHtmlMail() {
		String mailMessage = "<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 4.01 Transitional//EN\" \"http://www.w3.org/TR/html4/loose.dtd\">"
							+ "<html xmlns:th=\"http://www.thymeleaf.org\" lang=\"ja\">"
							+ "<head>"
							+ "  <meta http-equiv=\"content-type\" content=\"text/html; charset=iso-2022-jp\">"
							+ "  <meta name=\"format-detection\" content=\"telephone=no\">"
							+ "  <meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
							+ "</head>"
							+ "<title>CLOUDCASTING新規登録ありがとうございます</title>"
							+ "<style type=\"text/css\">"
							+ "  html, body, h1, h2, h3, h4, h5, h6, p, div, ul, ol, li, dl, dt, dd, table, td, th {"
							+ "    list-style:none;"
							+ "    margin: 0;"
							+ "    padding: 0;"
							+ "    color: #333340;"
							+ "    font-family: 'ヒラギノ角ゴ ProN W3', 'Hiragino Kaku Gothic ProN', 'ヒラギノ角ゴ Pro W3', 'Hiragino Kaku Gothic Pro', 'Meiryo UI', 'MS UI Gothic', 'メイリオ', Meiryo, 'ＭＳ Ｐゴシック', sans-serif;"
							+ "  }"
							+ "  body {"
							+ "    font-size:12px;"
							+ "    color: #434343;"
							+ "  }"
							+ "  h1, h2, h3, h4, h5, h6 {"
							+ "    font-size: 100%;"
							+ "  }"
							+ "  table{"
							+ "    margin: 0 auto;"
							+ "  }"
							+ "  td{"
							+ "    border-top: none !important;"
							+ "  }"
							+ "  img {"
							+ "    border: 0;"
							+ "    vertical-align: bottom;"
							+ "	}	"
							+ ""
							+ "</style>"
							+ "<body>"
							+ "<table width=\"640\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\" width:100%;max-width:640px;margin:0 auto;table-layout:fixed;padding: 16px;\">"
							+ "  <td align=\"center\">"
							+ "    <table width=\"100%\" border=\"0\" align=\"center\" cellpadding=\"0\" cellspacing=\"0\" style=\"\">"
							+ "       <tr>"
							+ "        <td style=\"mso-line-height-rule: exactly; line-height: 16px; padding: 32px 0 32px 0; font-size: 12px; color: #000000;\">"
							+ "          HTMLメールがうまく表示されない方は"
							+ "          <a href=\"https://www.bijin-co.jp/mail_magazine/modelnews/newcast_mail/index.html\" target=\"_blank\" style=\" color: #fc8a31;\">"
							+ "            こちら</a></td>"
							+ "      </tr>"
							+ "      <tr>"
							+ "        <td style=\"font-size: 12px;padding-bottom: 38px;\">"
							+ "          CLOUDCASTING<br/>"
							+ "          本登録完了のお知らせ"
							+ "        </td>"
							+ "      </tr>"
							+ "    </table>"
							+ "    <table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"\">"
							+ "      <tr style=\"display: flex;flex-wrap: wrap;align-items: center;justify-content: center;height: 100%;\">"
							+ "        <td style=\"text-align: center;\">"
							+ "          <img class=\"bnr-img\" src=\"https://www.bijin-co.jp/mail_magazine/modelnews/newcast_mail/img/mailttl.jpg\" style=\"width: 100%;\" />"
							+ "        </td>"
							+ "      </tr>"
							+ "    </table>"
							+ "    <table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"\">"
							+ "      <tr>"
							+ "        <td style=\"font-size: 24px;text-align: center;font-weight: 600;padding: 38px 0;\">新規登録ありがとうございます！</td>"
							+ "      </tr>"
							+ "      <tr>"
							+ "        <td style=\"padding-bottom: 32px;\">この度は、CLOUDCASTINGにご登録いただき、誠に有り難うございます。<br/>"
							+ "          本登録が完了し、ログインアカウントが発行されましたのでお知らせいたします。</td>"
							+ "      </tr>"
							+ "      <tr>"
							+ "        <td style=\"padding-bottom: 48px;\">&#x25A0;本メールに心当たりがない方は、お手数ですが本メールの破棄をお願いいたします。<br/>"
							+ "          &#x25A0;本メールの送信メールアドレスは配信専用のため、ご返信いただきましてもご質問にはお答えできません。</td>"
							+ "      </tr>"
							+ "    </table>"
							+ "    <div style=\"border-top: 1px solid #ddd;padding: 16px 0 0;\">"
							+ "      <table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"width:100%;max-width:750px;margin:0 auto;table-layout:fixed;padding: 16px 0;\" >"
							+ "        <tr>"
							+ "          <td align=\"center\" valign=\"top\">"
                            + "            <img src=\"http://www.bijin-co.jp/mail_magazine/common/client_img/logo.png\" width=\"244\" height=\"24\">"
                            + "          </td>"
							+ "        </tr>"
							+ "        <tr>"
							+ "          <td align=\"center\" valign=\"top\" height=\"30\" font-weight: bold; style=\"font-size: 14px; line-height: 1;\">CLOUDCASTING ログインはこちら</td>"
							+ "        </tr>"
							+ "        <tr>"
                            + "          <td align=\"center\">"
                            + "            <table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\">"
                            + "              <tbody>"
                            + "                <tr>"
                            + "                  <td bgcolor=\"#FDB650\" style=\" border-radius: 2px; -moz-border-radius: 2px; -webkit-border-radius: 2px; background-color: #FDB650;\">"
                            + "                    <a href=\"https://cloudcasting.jp/cast/login-form\" target=\"_blank\" style=\" text-decoration: none; display: block; font-size: 18px; color: #FFFFFF; padding: 24px 20px; text-align: center; border-color: transparent;\">ログイン</a></td>"
                            + "                </tr>"
                            + "              </tbody>"
                            + "            </table>"
                            + "          </td>"
							+ "        </tr>"
                            + "        <tr>"
                            + "          <td align=\"center\" valign=\"top\" height=\"40\"><img src=\"https://www.bijin-co.jp/mail_magazine/common/space.gif\" alt=\"\" width=\"1\" height=\"40\" border=\"0\"></td>"
                            + "        </tr>"
                            + "        <tr>"
                            + "          <td align=\"left\" valign=\"top\" style=\"padding: 10px 0;\"><div style=\"font-size: 12px; color: #858B94; padding-top: 10px; text-align: left; matgin: 0 0 25px;\">"
                            + "            <ul>"
                            + "              <li>本メールの無断転載、無断転用はお断りいたします。</li>"
                            + "            </ul>"
                            + "            <div style=\"font-size: 12px; color: #858B94; padding: 10px; text-align: left; matgin: 0 0 25px; border-top: solid 1px #CACAD5\"> 【CLOUDCASTINGに関するお問い合せ】<br>"
                            + "              <ul>"
                            + "                <li>よくある質問は<a href=\"http://push-lp.bijinand.co.jp/new-cloudcasting-qa/\" target=\"_blank\">こちら</a></li>"
                            + "                <li>お問い合わせは<a href=\"https://cloudcasting.jp/cast/support/\" target=\"_blank\">こちら</a></li>"
                            + "              </ul>"
                            + "            </div>"
                            + "            <div style=\"font-size: 12px; color: #858B94; padding: 10px 10px 20px; text-align: left; matgin: 0 0 25px; border-top: solid 1px #CACAD5\">"
                            + "              <p>【編集・発行】<br>"
                            + "              CLOUDCASTING運営本部<br>"
                            + "              BIJIN&amp;Co.株式会社 （<a href=\"https://bijin-co.jp/\" target=\"_blank\">https://bijin-co.jp/</a>）</p>"
                            + "              <p>（受付時間：月〜金 10:00〜19:00 ※土日祝祭日を除く） </p>"
                            + "              <p>153-0064<br>"
                            + "              東京都目黒区下目黒1-2-18<br>"
                            + "              横河ビルヂング2F</p>"
                            + "              <p>CLOUDCASTING　<a href=\"https://cloudcasting.jp/cast/login-form\" target=\"_blank\">https://cloudcasting.jp/cast/login-form</a></p>"
                            + "            </div>"
                            + "            <div style=\"font-size: 10px; line-height: 1; color: #fff; padding: 8px; text-align: center; background-color: #48485A\">&copy; BIJIN&amp;Co. Inc.</div>"
                            + "          </td>"
                            + "        </tr>"
							+ "      </table>"
                            + "    </div>"
                            + "  </td>"
                            + "</table>"
							+ "</body>"
							+ "</html>";

		return mailMessage;
	}

	public String settlementThanksMailMessage(SettlementOrderDto settlementOrderDto, Client client, String userName){
		// クレジット決済であるかを判定
		boolean isCredit = false;
		if(settlementOrderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
			isCredit = true;
		}
		// クライアント名編集
		String clientName = userName;
		if(client.getUsageCorporateAbbreviation() != null) {
			if (client.getUsageCorporateAbbreviation() == Constants.Client.UsageCorporateAbbreviation.HEAD.get()) {
				clientName = client.getCorporateAbbreviation() + userName; // 法人略語をクライアント名の先頭につける
			} else if (client.getUsageCorporateAbbreviation() == Constants.Client.UsageCorporateAbbreviation.END
					.get()) {
				clientName += client.getCorporateAbbreviation(); // 法人略語をクライアント名の末尾につける
			}
		}		

		byte typeId = client.getUser().getTypeId();

		// メール本文編集
		String mailMessage = clientName; // クライアント名
		if(client.getStaffDivision() != null){
			mailMessage += " " + client.getStaffDivision() + "\n"; // 担当者所属部署
		}else{
			mailMessage += "\n";
		}
		if(client.getStaffPosition() != null){
			mailMessage += client.getStaffPosition() + " "; // 担当者役職
		}
		if(client.getStaffName() != null){
			mailMessage += client.getStaffName() + " 様\n" // 担当者名
					+  "\n"
					+  "このたびはCLOUDCASTINGをご利用いただきありがとうございます。\n";
		} else {
			mailMessage +=  "\n"
			+  "このたびはCLOUDCASTINGをご利用いただきありがとうございます。\n";
		}
		if(isCredit){
			mailMessage += "ご利用代金を、ご指定のクレジットカードで決済させていただきました。\n"
						+  "詳細につきましては、以下の内容をご確認ください。\n";
		}else{
			mailMessage += "決済が完了しましたので、ご請求金額をお知らせいたします。\n";
		}
		mailMessage += "\n"
					+  "******************************\n"
					+  "ご利用料金\n"
					+  "******************************\n"
					+  "\n";
		if(settlementOrderDto.getJob().getJobName() != null){
			mailMessage += "案件名                : " + settlementOrderDto.getJob().getJobName() + "\n"; // 案件名
		}
		mailMessage += "案件ID                : " + settlementOrderDto.getJob().getJobToken() + "\n" // 案件トークン
					+  "お支払い方法          : ";
		if(isCredit){
			mailMessage += "クレジットカード払い\n";
		}else{
			mailMessage += "銀行振込（請求書発行）\n";
		}
		mailMessage += "決済日                : " + new SimpleDateFormat("yyyy/MM/dd").format(settlementOrderDto.getTransactionDatetime()) + "\n" // 取引日時
					+  "ご請求金額            : " + NumberFormat.getNumberInstance().format(settlementOrderDto.getInvoiceAmount()) + "円（税込）\n"; // 総請求金額
		if(isCredit){
			mailMessage += "※実際の振替日は、ご指定のクレジットカード会社の規約に準じます。\n";
		}else{
			mailMessage += "お支払い期限          : 決済日の翌月末日（金融機関休業日の場合は前営業日）\n";
		}
		// 決済.追加報酬合計はNULLを許容するため、初期値を0とし、NULLでない場合のみ代入
		Long addFeeTotal = 0L;
		if(settlementOrderDto.getAddFeeTotal() != null){
			addFeeTotal = settlementOrderDto.getAddFeeTotal();
		}

		// キャスト報酬（総額）= ギャラ * 決済人数 + 追加報酬合計
		Long castRemuneration = settlementOrderDto.getRemuneration() * settlementOrderDto.getCount() + addFeeTotal;
		// システム利用料（総額）= マッチング手数料 * (決済人数 - システム手数料無料の人数) + 報酬増額後の追加システム手数料
		Long totalMatchingCommissionCost = settlementOrderDto.getMatchingCommissionCost() * (settlementOrderDto.getCount() - settlementOrderDto.getMatchingCommissionFreeCount()) + settlementOrderDto.getOverMatchingCommissionCost();
		// 消費税（総額）= （キャスト報酬（総額） + システム利用料（総額）） * 消費税率 ※小数点以下切り捨て
		int totalConsumptionTaxCost = (int)((castRemuneration + totalMatchingCommissionCost) * Double.parseDouble(settlementOrderDto.getConsumptionTax()));

		mailMessage += "\n"
					+  "******************************\n"
					+  "内訳\n"
					+  "******************************\n"
					+  "\n"
					+  "キャスト起用人数      : " + settlementOrderDto.getCount() +"人\n" // 決済人数
					+  "キャスト報酬（総額）  : " + NumberFormat.getNumberInstance().format(castRemuneration) + "円\n"
					+  "システム利用料（総額）: " + NumberFormat.getNumberInstance().format(totalMatchingCommissionCost) + "円\n"
					+  "消費税（総額）        : " + NumberFormat.getNumberInstance().format(totalConsumptionTaxCost) + "円\n" // 消費税
					+  "\n"
					+  "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n"
					+  "合計金額  :  " + NumberFormat.getNumberInstance().format(settlementOrderDto.getInvoiceAmount()) + "円（税込）\n" // 総請求金額
					+  "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n"
					+  "\n";
		if(!isCredit){
			mailMessage += "■ご請求からお支払いまでの流れ\n"
						+  "今回ご決済いただいた代金の請求書は、クラウドキャスティング利用規約（ https://guide.cloudcasting.jp/terms/ ）に基づき、弊社が請求業務を委託するマネーフォワードケッサイ株式会社より発行されます。\n"
						+  "ご決済月の月末から５営業日以内に、マネーフォワードケッサイ株式会社より、クラウドキャスティングにご登録いただいたメールアドレス宛てに請求書のpdfファイルを添付したメールが送信されますので、"
						+  "請求書記載の期限までにお支払いをお願いいたします。\n"
						+  "請求書に記載される振込先口座の名義は、マネーフォワードケッサイ株式会社となります。\n"
						+  "\n";
		}
		mailMessage += "◎その他のご案内\n"
					+  "※案件詳細のご確認は【登録案件一覧】または【決済履歴】からもご確認いただけます。\n";
		if(isCredit){
			mailMessage += "※領収証が必要な場合は、決済履歴の決済金額 ［決済内容詳細］から印刷できます。\n";
		}
		mailMessage += "※ご登録いただいているお名前や住所などに変更がある場合は、クラウドキャスティングにログイン後、クライアント様ご自身にて手続きをお願いいたします。\n"
					+  "\n";

		if(typeId == (byte)1) {
			mailMessage +=  "----------------------------------------\n"
			+  "［ログイン画面］\n"
			+  "https://cloudcasting.jp/client/top\n"
			+  "［決済履歴］\n"
			+  "https://cloudcasting.jp/client/settlement\n"
			+  "----------------------------------------\n";
		} else if (typeId == (byte)8) {
			mailMessage +=  "----------------------------------------\n"
			+  "［ログイン画面］\n"
			+  "https://cloudcasting.jp/enterprise/home\n"
			+  "※ 確認にはログインが必要です\n"
			+  "----------------------------------------\n";
		}
		mailMessage += "\n"
					+  "\n"
					+  "――――――――――――――――――――――――――――――――――――――――――\n"
					+  "《 本メールについての注意事項 》\n"
					+  "※本メールにお心当たりがない場合は、CLOUDCASTING運営事務局までご連絡ください。\n"
					+  "※本メールの送信メールアドレスは配信専用のため、ご返信いただいてもご回答することができません。\n"
					+  "※ご不明な点やご質問がございましたら、下記お問い合わせ先までお願いいたします。\n"
					+  "――――――――――――――――――――――――――――――――――――――――――\n"
					+  "\n"
					+  "■お問い合わせ先\n"
					+  "\n";
		if(!isCredit){
			mailMessage += "《 請求書やお支払い方法などに関するお問い合わせ 》\n"
						+  "マネーフォワード株式会社 サポートデスク\n"
						+  "support@mfkessai.co.jp\n"
						+  "\n"
						+  "\n";
		}
		mailMessage += SETTLEMENT_THANKS_MAIL_FOOTER;

		return mailMessage;
	}

	public String settlementThanksMailMessageAlliance(SettlementOrderDto settlementOrderDto, Client client, String userName, String allianceName){
		String domain = allianceName +".cloudcasting.jp";
		// クレジット決済であるかを判定
		boolean isCredit = false;
		if(settlementOrderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.CARD.get()){
			isCredit = true;
		}
		// クライアント名編集
		String clientName = userName;
		if(client.getUsageCorporateAbbreviation() != null) {
			if (client.getUsageCorporateAbbreviation() == Constants.Client.UsageCorporateAbbreviation.HEAD.get()) {
				clientName = client.getCorporateAbbreviation() + userName; // 法人略語をクライアント名の先頭につける
			} else if (client.getUsageCorporateAbbreviation() == Constants.Client.UsageCorporateAbbreviation.END
					.get()) {
				clientName += client.getCorporateAbbreviation(); // 法人略語をクライアント名の末尾につける
			}
		}		

		// メール本文編集
		String mailMessage = clientName; // クライアント名
		if(client.getStaffDivision() != null){
			mailMessage += " " + client.getStaffDivision() + "\n"; // 担当者所属部署
		}else{
			mailMessage += "\n";
		}
		if(client.getStaffPosition() != null){
			mailMessage += client.getStaffPosition() + " "; // 担当者役職
		}
		if(client.getStaffName() != null){
			mailMessage += client.getStaffName() + " 様\n" // 担当者名
					+  "\n"
					+  "このたびはCLOUDCASTINGをご利用いただきありがとうございます。\n";
		} else {
			mailMessage +=  "\n"
			+  "このたびはCLOUDCASTINGをご利用いただきありがとうございます。\n";
		}
		if(isCredit){
			mailMessage += "ご利用代金を、ご指定のクレジットカードで決済させていただきました。\n"
						+  "詳細につきましては、以下の内容をご確認ください。\n";
		}else{
			mailMessage += "決済が完了しましたので、ご請求金額をお知らせいたします。\n";
		}
		mailMessage += "\n"
					+  "******************************\n"
					+  "ご利用料金\n"
					+  "******************************\n"
					+  "\n";
		if(settlementOrderDto.getJob().getJobName() != null){
			mailMessage += "案件名                : " + settlementOrderDto.getJob().getJobName() + "\n"; // 案件名
		}
		mailMessage += "案件ID                : " + settlementOrderDto.getJob().getJobToken() + "\n" // 案件トークン
					+  "お支払い方法          : ";
		if(isCredit){
			mailMessage += "クレジットカード払い\n";
		}else{
			mailMessage += "銀行振込（請求書発行）\n";
		}
		mailMessage += "決済日                : " + new SimpleDateFormat("yyyy/MM/dd").format(settlementOrderDto.getTransactionDatetime()) + "\n" // 取引日時
					+  "ご請求金額            : " + NumberFormat.getNumberInstance().format(settlementOrderDto.getInvoiceAmount()) + "円（税込）\n"; // 総請求金額
		if(isCredit){
			mailMessage += "※実際の振替日は、ご指定のクレジットカード会社の規約に準じます。\n";
		}else{
			mailMessage += "お支払い期限          : 決済日の翌月末日（金融機関休業日の場合は前営業日）\n";
		}
		// 決済.追加報酬合計はNULLを許容するため、初期値を0とし、NULLでない場合のみ代入
		Long addFeeTotal = 0L;
		if(settlementOrderDto.getAddFeeTotal() != null){
			addFeeTotal = settlementOrderDto.getAddFeeTotal();
		}

		// キャスト報酬（総額）= ギャラ * 決済人数 + 追加報酬合計
		Long castRemuneration = settlementOrderDto.getRemuneration() * settlementOrderDto.getCount() + addFeeTotal;
		// システム利用料（総額）= マッチング手数料 * (決済人数 - システム手数料無料の人数) + 報酬増額後の追加システム手数料
		Long totalMatchingCommissionCost = settlementOrderDto.getMatchingCommissionCost() * (settlementOrderDto.getCount() - settlementOrderDto.getMatchingCommissionFreeCount()) + settlementOrderDto.getOverMatchingCommissionCost();
		// 消費税（総額）= （キャスト報酬（総額） + システム利用料（総額）） * 消費税率 ※小数点以下切り捨て
		int totalConsumptionTaxCost = (int)((castRemuneration + totalMatchingCommissionCost) * Double.parseDouble(settlementOrderDto.getConsumptionTax()));

		mailMessage += "\n"
					+  "******************************\n"
					+  "内訳\n"
					+  "******************************\n"
					+  "\n"
					+  "キャスト起用人数      : " + settlementOrderDto.getCount() +"人\n" // 決済人数
					+  "キャスト報酬（総額）  : " + NumberFormat.getNumberInstance().format(castRemuneration) + "円\n"
					+  "システム利用料（総額）: " + NumberFormat.getNumberInstance().format(totalMatchingCommissionCost) + "円\n"
					+  "消費税（総額）        : " + NumberFormat.getNumberInstance().format(totalConsumptionTaxCost) + "円\n" // 消費税
					+  "\n"
					+  "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n"
					+  "合計金額  :  " + NumberFormat.getNumberInstance().format(settlementOrderDto.getInvoiceAmount()) + "円（税込）\n" // 総請求金額
					+  "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n"
					+  "\n";
		if(!isCredit){
			mailMessage += "■ご請求からお支払いまでの流れ\n"
						+  "今回ご決済いただいた代金の請求書は、クラウドキャスティング利用規約（ https://guide.cloudcasting.jp/terms/ ）に基づき、弊社が請求業務を委託するマネーフォワードケッサイ株式会社より発行されます。\n"
						+  "ご決済月の月末から５営業日以内に、マネーフォワードケッサイ株式会社より、クラウドキャスティングにご登録いただいたメールアドレス宛てに請求書のpdfファイルを添付したメールが送信されますので、"
						+  "請求書記載の期限までにお支払いをお願いいたします。\n"
						+  "請求書に記載される振込先口座の名義は、マネーフォワードケッサイ株式会社となります。\n"
						+  "\n";
		}
		mailMessage += "◎その他のご案内\n"
					+  "※案件詳細のご確認は【登録案件一覧】または【決済履歴】からもご確認いただけます。\n";
		if(isCredit){
			mailMessage += "※領収証が必要な場合は、決済履歴の決済金額 ［決済内容詳細］から印刷できます。\n";
		}
		mailMessage += "※ご登録いただいているお名前や住所などに変更がある場合は、クラウドキャスティングにログイン後、\n"
					+  "　アカウント情報画面より変更のお手続きをお願いいたします。"
					+  "\n"
					+  "----------------------------------------\n"
					+  "［ログイン画面］\n"
					+  "https://" + domain + "/client/top\n"
					+  "［決済履歴］\n"
					+  "https://" + domain + "/client/settlement\n"
					+  "----------------------------------------\n"
					+  "\n"
					+  "――――――――――――――――――――――――――――――――――――――――――\n"
					+  "《 本メールについての注意事項 》\n"
					+  "※本メールにお心当たりがない場合は、クラウドキャスティング運営事務局までご連絡ください。\n"
					+  "※本メールの送信メールアドレスは配信専用のため、ご返信いただいてもご回答することができません。\n"
					+  "※ご不明な点やご質問がございましたら、下記お問い合わせ先までお願いいたします。\n"
					+  "――――――――――――――――――――――――――――――――――――――――――\n"
					+  "\n"
					+  "■お問い合わせ先\n"
					+  "\n";
		if(!isCredit){
			mailMessage += "《 請求書やお支払い方法などに関するお問い合わせ 》\n"
						+  "マネーフォワード株式会社 サポートデスク\n"
						+  "support@mfkessai.co.jp\n"
						+  "\n"
						+  "\n";
		}
		mailMessage += "《 本メール及びお請求内容に関するお問い合わせ 》\n"
					+  "クラウドキャスティング運営事務局\n"
					+  "　お問い合わせ　　：https://" + domain + "/contact/\n"
					+  "　Email　　　：client-support@cloudcasting.jp\n"
					+  "　TEL　　　　：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "（平日10-19時）\n"
					+  "\n"
					+  "運営会社\n"
					+  "　BIJIN&Co.株式会社（ビジンアンドカンパニー）\n"
					+  "　https://www.bijin-co.jp\n"
					+  Constants.CompanyDetail.ADDRESS_WITH_TAB
					+  "\n"					
					+  "━━━━━━━━━━━━━━━━━━━━━━";

		return mailMessage;
	}

	public String getsettlementThanksMailAllianceFooter(boolean isCredit, String allianceName) {
		String text = "\n";
		return text;

	}

    public String getAddFeeRequestSubject(String jobName,long jobId,byte jobType){
        if(jobType == 0){
            return "【CC増額承認依頼】案件名"+jobName+"(案件ID:JB"+String.format("%013d",jobId)+")";
        }else{
            return "【CC増額承認依頼】案件名"+jobName+"(案件ID:OF"+String.format("%013d",jobId)+")";
        }
    }
    
    public String getAddFeeRequestMessage(IncreaseRemuneration increaseRemuneration){
        String mailMessage = "";
        String jobId = "";
        String castName = "";
        String profileCode = "";
        String clientName = "";
        String paymentTiming = "";
        String jobName = "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        if(increaseRemuneration.getSubscriber() != null){
            jobId = "JB"+String.format("%013d",increaseRemuneration.getSubscriber().getJob().getId());
            castName = increaseRemuneration.getSubscriber().getModel().getUser().getName();
            profileCode = increaseRemuneration.getSubscriber().getModel().getProfileCode();
            clientName = increaseRemuneration.getSubscriber().getJob().getClient().getUser().getName();
            jobName = increaseRemuneration.getSubscriber().getJob().getJobName();
        }else{
            jobId = "OF"+String.format("%013d",increaseRemuneration.getOffer().getJob().getId());
            castName = increaseRemuneration.getOffer().getUserByReceiverId().getName();
            profileCode = increaseRemuneration.getOffer().getUserByReceiverId().getModels().iterator().next().getProfileCode();
            clientName = increaseRemuneration.getOffer().getJob().getClient().getUser().getName();
            jobName = increaseRemuneration.getOffer().getJob().getJobName();
        }
        if(increaseRemuneration.getPaymentTiming() == 0){
            paymentTiming = "決済前";
        }else{
            paymentTiming = "決済後";
        }
        mailMessage +=  "《 CLOUDCASTING 増額承認依頼 》\n\n"
                   +  "◆案件ID:"+jobId+"\n"
                   +  "◆案件名\n"
                   +  jobName+"\n\n"
                   +  "――――――――――――――――――――――――――――――――――――――――――\n\n"
                   +  "◆クライアント名:"+clientName+"\n\n"
                   +  "――――――――――――――――――――――――――――――――――――――――――\n\n"
                   +  "◆キャスト名:"+castName+"\n"
                   +  "◆キャストコード:"+profileCode+"\n\n"
                   +  "――――――――――――――――――――――――――――――――――――――――――\n\n"
                   +  "◆申請日:"+sdf.format(new Date())+"\n"
                   +  "◆増額タイミング:"+paymentTiming+"\n"
                   +  "◆増額金額:"+increaseRemuneration.getAddFee()+"円\n\n"
                   +  "――――――――――――――――――――――――――――――――――――――――――\n\n"
                   +  "◆増額条件\n"
                   +  increaseRemuneration.getIncreaseCondition();

       return mailMessage;
    }

	public String alertAssessmentForDeveloper(String timestamp) {
		String mailMessage = "開発関係者 各位\n\n"
				+ "「オファー参考価格 算出処理」が正常終了しておりません。\n"
				+ "対象の算出元ファイル（input）は下記になります。\n"
				+  "――――――――――――――――――――\n"
				+ "input.zip:"+timestamp+"\n"
				+  "――――――――――――――――――――\n"
				+ "元ファイルを確認した上で、outputファイルをご確認ください。\n\n";

		return mailMessage;
	}

    /* 指名オファー 回答開始時間帯に通知するメッセージ本文 */
    public String noticeRecruitmentStartMessage(String nickName, String jobName, String recruitmentStartDatetime, String recruitmentEndDatetime){
        String mailMessage = "。::★。::★────────────\n"
                + "CLOUDCASTINGに指名オファーが届いています\n"
                + "お早めに必ずご回答ください\n"
                + "────────────★::。★::。\n\n\n"
                + nickName + "様\n\n\n"
                + "こんにちは。\n"
                + "CLOUDCASTING運営事務局でございます。\n"
                + "日頃はキャストとしてご活動いただき誠にありがとうございます。\n\n"
                + nickName + "様へご回答頂きたい「指名オファー」が届きました。\n"
                + "（※オファー開始時間にアップされます）\n"
                + "お手数ではございますが、【参加可否に関わらず】「指名オファー」の詳細をご確認いただき、\n"
                + "必ず以下どれかを" + recruitmentEndDatetime + "までにご選択ください。\n\n\n"
                + "─────────────\n"
                + "■受ける\n"
                + "■断る\n"
                + "■保留して確認（選択後メッセージでご質問をしてください）\n"
                + "─────────────\n\n\n";

        mailMessage += "─────────────\n"
                + "▼案件名\n"
                + "─────────────\n"
                + jobName
                + "\n\n\n";

        mailMessage += "─────────────\n"
                + "▼オファー開始日／締め切り日\n"
                + "─────────────\n"
                + "■オファー開始：" + recruitmentStartDatetime + "\n"
                + "■オファー締め切り日：" + recruitmentEndDatetime + "\n\n\n"
                + "◆◆◆───────────────\n"
                + "◆◆　CLOUDCASTINGご回答はこちらから\n"
                + "◆─────────────────\n"
                + "https://cloudcasting.jp/cast/login-form\n\n\n\n"
                + "誠に勝手ながら回答締め切り日時までにご回答頂けない場合は\n"
                + "オファーを取り下げ致しますので予めご了承ください。\n\n"
                + "どうぞよろしくお願い致します。\n\n\n"
                + "★───────────────★\n\n"
                + "よくある質問・お問い合わせはこちら\n"
                + "https://cloudcasting.jp/cast/support\n\n"
                + "★───────────────★\n\n"
                + "┌─┌─┌─┌─┌─┌─┌─┌─\n\n"
                + "　CLOUDCASTING キャスト事務局\n\n"
                + "　B I J I N & C o . 株式会社\n"
                + Constants.CompanyDetail.ADDRESS_WITH_TAB + "\n"
                + "　▼CLOUDCASTING キャストログイン\n"
                + "　https://cloudcasting.jp/cast/login-form\n\n"
                + "　▼B I J I N & C o . 株式会社\n"
                + "　http://www.bijin-co.jp/\n\n"
                + "　平日10：00～19：00（土日祝日休み）\n\n"
                + "─┘─┘─┘─┘─┘─┘─┘─┘\n";

        return mailMessage;
    }

    //HBLAB 20210120 add body mail
	public String subscriberFailMessageFromAdmin(String modelName, String jobName) {
		String mailMessage = modelName + "さん\n"
				+ "以下オファーにつきまして選考結果が発表されました。\n" +
				"\n" +
				"●判定：不合格\n" +
				"●オファー名\n" +
				jobName+
				"\n" +
				"───────────────\n" +
				"▼選考結果確認はこちらから\n" +
				"https://cloudcasting.jp/cast/history/\n" +
				"───────────────\n" +
				"■メニュー → あなたのお仕事履歴\n" +
				"■マイページ → 募集案件一覧 → あなたのお仕事履歴\n" +
				"\n" +
				"★───────────────★\n" +
				"\n" +
				"よくある質問・お問い合わせはこちら\n" +
				"https://cloudcasting.jp/cast/support\n" +
				"\n" +
				"★───────────────★\n" +
				"　\n" +
				"━━━━━━━━━━━━━━━━━━━━━\n" +
				"\n" +
				"クラウドキャスティング｜CLOUDCASTING\n" +
				"\n" +
				"━━━━━ https://cloudcasting.jp/cast/ ━━\n" +
				"\n" +
				"クラウドキャスティング事務局\n" +
				"お問合せ：https://cloudcasting.jp/contact/\n" +
				"\n" +
				"運営会社\n" +
				"　BIJIN&Co.株式会社(ビジンアンドカンパニー)\n" +
				"　https://www.bijin-co.jp\n" +
				Constants.CompanyDetail.ADDRESS_WITH_TAB +
				"\n" +
				"━━━━━━━━━━━━━━━━━━━━━\n" +
				"　　　このメールは自動送信メールです。\n" +
				"　返信いただけませんのでご注意ください。\n" +
				"━━━━━━━━━━━━━━━━━━━━━";

		return mailMessage;
	}

	/**
	 * Get cast complete settlement mail body
	 * @param job
	 * @param castName
	 * @return
	 */
	String getCompletedSettlementJobMailForCast(Job job, String castName) {

		return  "───────────────\n" +
				"クラウドキャスティング個別契約成立のご案内\n" +
				"\n" +
				"▼オファー名\n" +
				job.getJobName() + "\n" +
				"（オファーID：" + BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()) + "）\n" +
				"───────────────\n" +
				castName + "様\n" +
				"\n" +
				String.format("オファー名「%s」\n", job.getJobName()) +
				"が合格となりました。\n" +
				"クラウドキャスティングにログインして内容をご確認ください。\n" +
				String.format("稼働日までは%s様とクラウドキャスティングのメッセージにてやり取りをしてください。\n", job.getClientName()) +
				"\n" +
				"※体調管理を徹底してください。\n" +
				"※稼働確定となりましたのでスケジュール管理をお願いいたします。\n" +
				"\n" +
				"●判定：合格\n" +
				String.format("●オファー名：%s\n", job.getJobName()) +
				String.format("●オファーID：%s\n", BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType())) +
				String.format("●https://cloudcasting.jp/cast/history/job/%s/\n", BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType())) +
				String.format("●稼働開始日：%s\n", new SimpleDateFormat("yyyy/MM/dd HH:mm").format(job.getWorkStartDatetime())) +
				"\n" +
				"─────────────\n" +
				"個別契約内容\n" +
				"─────────────\n" +
				"▼オファー概要\n" +
				"　■オファー名\n" +
				String.format("　　%s\n", job.getJobName()) +
				"　■オファーID\n" +
				String.format("　　%s\n", BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType())) +
				"　■依頼タイプ\n" +
				String.format("　　%s\n", databaseService.getOfferTypeLabelByValue((job.getOfferType()))) + //get offer type of CC or alliance
				"　■対象サービス・商品・番組\n" +
				String.format("　　%s\n", job.getMain()) +
				(job.getUrl() != null ? "　■参考URL\n" +
				String.format("　　%s\n", job.getUrl()) : "") +
				"　■キャスト報酬\n" +
				String.format("　　%s\n", job.getAppearanceFee()) +
				"　・案件内容に特に記載のない場合、報酬以外（交通費等の諸経費）のお支払いはありません。\n" +
				"　・オファーが成立した場合は、CCサービス利用料（報酬金額の10％）のご負担が発生いたします。\n" +
				"　・また、個人の方は、報酬金額から税法に基づき所得税を源泉徴収した金額をお支払いいたします。\n" +
				"\n" +
				(job.getJobDetails() != null ? "▼オファーに関する詳細\n" +
				String.format("　　%s\n", job.getJobDetails()) : "") +
				"\n" +
				"▼稼働日\n" +
				(job.getWorkStartDatetime() != null ? "　■稼働日時\n" +
				String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getWorkStartDatetime())) +
				"　　　　　　　　　　：\n" +
				String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getWorkEndDatetime())) : "") +
				(job.getWorkMeetingDatetime() != null ? String.format("　■集合時間　%s\n", new SimpleDateFormat("HH:mm").format(job.getWorkMeetingDatetime())) : "") +
				((job.getWorkDetails() != null) ? "　■稼働日に関する補足\n" +
						String.format("　　%s\n", job.getWorkDetails()) : "") +
				"　■悪天候の場合\n" +
				String.format("　　%s\n", job.getWeatherCondition() == 1 ? "雨天決行" : "雨天調整") +
				(job.getInBadCondition() != null ? "　■雨天の場合\n" +
						String.format("　　%s\n", job.getInBadCondition()) : "") +
				"\n" +
				"▼場所について\n" +
				(job.getWorkPrefectureId() != null ? "　■都道府県\n" +
						String.format("　　%s\n", (job.getWorkPrefectureId().equals(Constants.Job.PREFACTURE_SELECT_ALL) ? "全国" :  getDetailPrefectureOfString(job.getWorkPrefectureId()))) : "") +
				(job.getWorkPlace() != null ? "　■場所・施設名\n" +
						String.format("　　%s\n", job.getWorkPlace()) : "") +
				(job.getWorkAddress() != null ? "　■住所\n" +
						String.format("　　%s\n", job.getWorkAddress()) : "") +
				"\n" +
				"▼準備物について\n" +
				(job.getClientPreparation() != null ? String.format("　■依頼主で用意%s\n", (job.getClientPreparation().length() == 17 && getLastCharacter(job.getClientPreparation()).equals("1") ? "（その他）" : "")) +
						String.format("　　%s\n", getDetailOfString(job.getClientPreparation(), Constants.Job.CLIENT_PREPARATION_TEXT)) : "") +
				(job.getClientPreparationDetail() != null ? "　■持参するもの\n" +
						String.format("　　%s\n", job.getClientPreparationDetail()) : "") +
				"\n" +
				"▼SNSについて\n" +
				String.format("　■SNS投稿　%s\n", SnsStatus.getTypeText(job.getOfferItem().getSnsUsage())) +
				String.format("※詳細はオファー内容をご確認ください。\n") +
				"\n" +
				"▼契約に関する詳細\n" +
				((job.getOfferItem().getImageUsageStart() != null || job.getOfferItem().getImageUsageEnd() != null) ? ( job.getOfferItem().getImageUsageStart() != null ? "　■著作物の期間\n" +
						String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getOfferItem().getImageUsageStart())) : "") +
						"　　　　　　　　　　：\n" +
						(job.getOfferItem().getImageUsageEnd() != null ? String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getOfferItem().getImageUsageEnd())) : "") : "") +
				(job.getOfferItem().getInformationPlace() != null ? "　■著作物の利用場所\n" +
						String.format("　　%s\n", job.getOfferItem().getInformationPlace()) : "") +
				(job.getOfferItem().getAcceptsSuggestions() != null ? "　■競合排他\n" +
						String.format("　　%s\n", (job.getOfferItem().getAcceptsSuggestions()) ? "あり" : "なし") : "") +
				(job.getOfferItem().getContentionScope() != null ? "　■競合範囲\n" +
						String.format("　　%s\n", job.getOfferItem().getContentionScope()) : "") +
				((job.getOfferItem().getContentionStart() != null || job.getOfferItem().getContentionEnd() != null) ? (job.getOfferItem().getContentionStart() != null ?"　■競合排他期間\n" +
						String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getOfferItem().getContentionStart())) : "") +
						"　　　　　　　　　　：\n" +
						(job.getOfferItem().getContentionEnd() != null ? String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getOfferItem().getContentionEnd())) : "") : "") +
				(job.getOfferItem().getInformationRelease() != null ? "　■情報公開解禁日\n" +
						String.format("　　%s\n", new SimpleDateFormat("yyyy年MM月dd日（EEE） HH:mm").format(job.getOfferItem().getInformationRelease())) : "") +
				(job.getClientName() != null ? "　■依頼主名\n" +
						String.format("　　%s\n", job.getClientName()) : "") +
				(job.getClient().getUrl() != null ? "　■依頼主URL\n" +
						String.format("　　%s\n", job.getClient().getUrl()) : "") +
				"\n" +
				CAST_SETTLEMENT_COMPLETE_FOOTER;
	}

	public String getContentRegistExternalSystemMail(RegisMailExternalSystemDto regisMailExternalSystemDto, String externalSystem) {
		return "ーーーーーーーーーーーーーーーーーーーーーーーーーーーーーーーー\n" +
				"★このメールは送信専用メールアドレスから配信されています。\n" +
				"このままご返信いただいてもお答えできませんので、\n" +
				"文末のお問合わせ先へご連絡くださいますようお願いいたします。\n" +
				"ーーーーーーーーーーーーーーーーーーーーーーーーーーーーーーーー\n" +
				"\n" +
				"申請のご連絡ありがとうございます。\n" +
				"申請いただいた内容を確認の上、\n" +
				"事務局より申請結果をご登録頂いているメールアドレス宛にご連絡をいたします。\n" +
				"確認から返信まで1週間程度を頂くことがございます、予めご容赦ください。\n" +
				"\n" +
				"【申請内容】\n" +
				"◆" + externalSystem + "に登録しているメールアドレス：\n" +
				regisMailExternalSystemDto.getExternalSystemMail() + "\n" +
				"◆クラウドキャスティングに登録しているメールアドレス：\n" +
				regisMailExternalSystemDto.getCloudCastingMail() + "\n" +
				"◆クラウドキャスティングのプロフィールコード：\n" +
				regisMailExternalSystemDto.getProfileCode() + "\n" +
				"◆クラウドキャスティングに登録されているお名前：\n" +
				regisMailExternalSystemDto.getLastName() + "　" + regisMailExternalSystemDto.getFirstName() + "\n" +
				"\n" +
				"━━━━━━━━━━━━━━━\n" +
				"クラウドキャスティングforキャスト\n" +
				"https://cloudcasting.jp/cast/\n" +
				"\n" +
				"■ご利用ガイド：\n" +
				"https://cast-guide.cloudcasting.jp/\n" +
				"■お問い合わせ：\n" +
				"https://cloudcasting.jp/cast/support/\n" +
				"■Email：\n" +
				"cast-support@cloudcasting.jp\n" +
				"\n" +
				"【運営会社】\n" +
				"BIJIN&Co.株式会社\n" +
				Constants.CompanyDetail.ADDRESS +
				"https://www.bijin-co.jp/\n" +
				"━━━━━━━━━━━━━━━\n" +
				"このメールは自動送信メールです。\n" +
				"返信いただけませんのでご注意ください。\n" +
				"━━━━━━━━━━━━━━━";
	}

	public String makeBodyEmailWhenRegisterSnsPost(String clientName) {

		String message = clientName + "さま\n" +
				"\n" +
				"運営事務局よりメッセージが届きました。\n" +
				"\n" +
				"詳細はログイン画面からご確認ください。\n" +
				"----------------------------------------\n" +
				"［ログイン画面］\n" +
				"https://cloudcasting.jp/client/top \n" +
				"［メッセージ管理］\n" +
				"https://cloudcasting.jp/client/message\n" +
				"※ 確認にはログインが必要です\n" +
				"----------------------------------------\n" +
				"\n" +
				"\n" +
				"\n" +
				"ご不明点などある場合、問い合わせフォームよりお問い合わせください。\n" +
				"----------------------------------------\n" +
				"［お問い合わせフォーム］\n" +
				"https://cloudcasting.jp/contact/\n" +
				"----------------------------------------\n" +
				"\n" +
				"\n" +
				"\n" +
				"----------★CHECK★ご利用ガイド----------\n" +
				"\n" +
				"▼メッセージを送信する\n" +
				"https://guide.cloudcasting.jp/howtouse/message/ \n" +
				"▼決済する\n" +
				"https://guide.cloudcasting.jp/howtouse/settlement/ \n" +
				"\n" +
				"\n" +
				"\n" +
				CLIENT_FOOTER;

		return message;
	}

	public String getMailForRecommendStatusChange(JobForMailDto job, String productionName, String castName, String profileCode, Integer reasonSendingProposal, String detailedReason, String corporateAbbreviation, Byte usageCA) {
		String clientName = job.getClientName();
		if (Objects.nonNull(corporateAbbreviation) && Objects.nonNull(usageCA)) {
			clientName = getProductionNameDisplay(clientName, corporateAbbreviation, usageCA);
		}
		return productionName + "さま\n"
				+ "\n"
				+ clientName + "さまからの提案への見送りが届きました。\n"
				+ "\n"
				+ "詳細は、\n"
				+ "「エントリー管理＞提案したオファー＞提案内容を確認」からご確認いただけます。\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ "［ログイン画面］\n"
				+ "https://cloudcasting.jp/enterprise/home\n"
				+ "\n"
				+ "［提案したオファー］\n"
				+ job.getJobName()
				+ "\n"
				+ "https://cloudcasting.jp/enterprise/entry-suggestion/" + job.getId() + "\n"
				+ "\n"
				+ "［提案したキャスト］\n"
				+ castName + " " + "(" + profileCode + ")\n"
				+ "\n"
				+ "※ 確認にはログインが必要です\n"
				+ "----------------------------------------\n"
				+ "\n"
				+ "\n"
				+ "----------------------------------------\n"
				+ "［見送り理由］\n"
				+ ReasonSendingProposal.getReasonText(reasonSendingProposal) + "\n"
				+ "\n"
				+ "［詳細な理由］\n"
				+ detailedReason + "\n"
				+ "----------------------------------------\n"
				+ "━━━━━━━━━━━━━━━\n"
				+ "クラウドキャスティング\n"
				+ "https://cloudcasting.jp/\n"
				+ "\n"
				+ "■ご利用ガイド：\n"
				+ "https://guide.cloudcasting.jp\n"
				+ "■お問い合わせ：\n"
				+ "https://cloudcasting.jp/contact/\n"
				+ "■お電話：\n"
				+ Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
				+ "（平日10:00〜18:00）\n"
				+ "\n"
				+ "【運営会社】\n"
				+ "BIJIN&Co.株式会社\n"
				+ Constants.CompanyDetail.ADDRESS
				+ "https://www.bijin-co.jp/\n"
				+ "━━━━━━━━━━━━━━━\n"
				+ "このメールは自動送信メールです。\n"
				+ "返信いただけませんのでご注意ください。\n"
				+ "━━━━━━━━━━━━━━━";
	}

	public String getProductionNameDisplay(String productionName, String corporateAbbreviation, Byte usage){
		switch (usage) {
			case 0:
				return productionName;
			case 1:
				return corporateAbbreviation + productionName;
			case 2:
				return productionName + corporateAbbreviation;
		}
		return null;
	}

	/**
	 * Get text from DB string like 0,1,0,1
	 * @param detailString
	 * @param finalMap
	 * @return
	 */
	private String getDetailOfString(String detailString, String[] finalMap) {
    	StringBuilder result = new StringBuilder();
    	String[] details = detailString.split(",");
    	int count = 1;
    	for (int i = 0; i < details.length; i++) {
    		if (Array.get(details, i).equals("1")) {
				count ++;
    			result.append(Array.get(finalMap, i)).append( count %8 == 0 ? "、\n　　" : "、");
			}
		}
    	return result.toString().length() > 0 ? result.toString().trim().substring(0, result.toString().length() - 1) : "";
	}

	/**
	 * Get text from DB string like 0,1,0,1
	 * @param detailString
	 * @return
	 */
	private String getDetailPrefectureOfString(String detailString) {
		StringBuilder result = new StringBuilder();
		String[] details = detailString.split(",");
		int count = 1;
		for (int i = 0; i < details.length; i++) {
			if (Array.get(details, i).equals("1")) {
				count++;
				result.append(Prefecture.getText((byte) (i + 1))).append(count % 8 == 0 ? "、\n　　" : "、");
			}
		}
		return result.toString().length() > 0 ? result.toString().trim().substring(0, result.toString().length() - 1) : "";
	}

	/**
	 * Get last character of string
	 * @param content
	 * @return
	 */
	private String getLastCharacter(String content) {
    	return content.substring(content.length() - 1);
	}

}
