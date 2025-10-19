package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.ProductionForCastListDto;
import jp.cloudcasting.bijin.portal.dto.PublicModelProfileDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;
import javax.xml.bind.annotation.XmlType;

/**
 * Controller for Alliance
 *
 * @author meguro
 */
@Controller
@RequestMapping("collaboration")
@Transactional(readOnly = true)
public class BijinCollaborationController extends UserTypeController {

	private static String DEFAULT_TITLE = "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならクラウドキャスティング";
	private static String DEFAULT_DESCRIPTION = "CLOUDCASTINGとのコラボ情報を掲載しています。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならクラウドキャスティング";
	private static String HYOUROX_TITLE = "ドラマ、映画、バラエティ、ラジオ、WEB関連、イベント、広告の仕事依頼ならクラウドキャスティング";
	private static String UNICODE_TITLE = " お問い合わせフォーム";

	@Autowired
	JsonObjectHelper jsonObjectHelper;

	public BijinCollaborationController() {
        super("collaboration");
    }

	/**
	 * TOPページ
	 * @param model
	 * @return
	 */
	@RequestMapping("")
	public String top(Model model) {

		// titleValue
		model.addAttribute("titleValue", "注目のコラボ｜" + BijinCollaborationController.DEFAULT_TITLE);

		// description
		model.addAttribute("discriptionCommonValue", BijinCollaborationController.DEFAULT_DESCRIPTION);
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

	    return "collaboration/collaboration";
    }


	/**
	 * 各商品ページ
	 * @param model
	 * @param code
	 * @return
	 */
	@RequestMapping("{code}")
	public String getIndexPage(Model model,@PathVariable String code) {

		if (isCollaboration(code)) {

			// prefix
			model.addAttribute("prefix", getPrefix(code));

			// label
			model.addAttribute("label", getLabel(code));

			// titleValue
			if (code.equals("hyourox")) {
				model.addAttribute("titleValue", getPreTitle(code) + "｜" + BijinCollaborationController.HYOUROX_TITLE);
			} else if (code.equals("unicode")) {
				model.addAttribute("titleValue", getPreTitle(code) + "｜" + BijinCollaborationController.UNICODE_TITLE);
			} else {
				model.addAttribute("titleValue", getPreTitle(code) + "｜" + BijinCollaborationController.DEFAULT_TITLE);
			}

			// description
			model.addAttribute("discriptionCommonValue", getDescription(code));

			// code
			model.addAttribute("code", code);
			
			// keyword
			model.addAttribute("Keyword", getKeyword(code));
			model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
			model.addAttribute("isLogin", isLogin());

			return "collaboration/" + code;
		} else {
			return "redirect:/404";
		}
	}

	/**
	 * プロダクション一覧
	 * 
	 * @param model
	 * @return
	 */
	@RequestMapping("productionform/productionlist")
	public String getProductionList(Model model, @RequestParam Optional<String> q) {

		
		List<ProductionForCastListDto> productionList = databaseService.getProductionForCastList(q.orElse(null));
		List<ProductionForCastListDto> productionList1 = new ArrayList<>();
		List<ProductionForCastListDto> productionList2 = new ArrayList<>();
		List<ProductionForCastListDto> productionList3 = new ArrayList<>();
		List<ProductionForCastListDto> productionList4 = new ArrayList<>();
		List<ProductionForCastListDto> productionList5 = new ArrayList<>();
		List<ProductionForCastListDto> productionList6 = new ArrayList<>();
		List<ProductionForCastListDto> productionList7 = new ArrayList<>();
		List<ProductionForCastListDto> productionList8 = new ArrayList<>();
		List<ProductionForCastListDto> productionList9 = new ArrayList<>();
		List<ProductionForCastListDto> productionList10 = new ArrayList<>();

		productionList.stream().forEach(production -> {
			if (production.getLineNum() == 1) {
				productionList1.add(production);
			} else if (production.getLineNum() == 2) {
				productionList2.add(production);
			} else if (production.getLineNum() == 3) {
				productionList3.add(production);
			} else if (production.getLineNum() == 4) {
				productionList4.add(production);
			} else if (production.getLineNum() == 5) {
				productionList5.add(production);
			} else if (production.getLineNum() == 6) {
				productionList6.add(production);
			} else if (production.getLineNum() == 7) {
				productionList7.add(production);
			} else if (production.getLineNum() == 8) {
				productionList8.add(production);
			} else if (production.getLineNum() == 9) {
				productionList9.add(production);
			} else if (production.getLineNum() == 10) {
				productionList10.add(production);
			}
		});
		
		model.addAttribute("productionList1", productionList1);
		model.addAttribute("productionList2", productionList2);
		model.addAttribute("productionList3", productionList3);
		model.addAttribute("productionList4", productionList4);
		model.addAttribute("productionList5", productionList5);
		model.addAttribute("productionList6", productionList6);
		model.addAttribute("productionList7", productionList7);
		model.addAttribute("productionList8", productionList8);
		model.addAttribute("productionList9", productionList9);
		model.addAttribute("productionList10", productionList10);

		model.addAttribute("titleValue", "提携プロダクション一覧" + "｜" + BijinCollaborationController.DEFAULT_TITLE);
		model.addAttribute("discriptionCommonValue", "CLOUDCASTINGと提携するプロダクションの一覧です。お問い合わせ・オファーはこちらから。CLOUDCASTINGは、100社を超えるプロダクション企業と提携を行っています。各プロダクション所属タレントの中から、目的に合うキャストを検索・オファーを行っていただくことができます。");
		model.addAttribute("Keyword", "CLOUDCASTING,プロダクション,モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,CM契約,イベント出演,ネクストブレイク");
		model.addAttribute("isLogin", isLogin());

		return "collaboration/productionlist/productionlist";
	}

	/**
	 * コラボレーション用のサンクスページ
	 * @param model
	 * @return
	 */
	@RequestMapping("thanks/{code}")
	public String collaborationThanks(Model model, HttpSession session) {
		model.addAttribute("label", "お問い合わせ完了");
		model.addAttribute("uuid", session.getAttribute("uuid"));
		return "collaboration/thanks";
    }

  	private String getPrefix(String code) {
  		String prefix = code;
  		if (code.equals("benesse")) {
  			prefix = "39benesse";
		} else if (code.equals("vivigirl")) {
  			prefix = "vivi";
		} else if (code.equals("sarabaseisyunnohikari")) {
			prefix = "saraba";
		}else if (code.equals("anehime")) {
			prefix = "cocreco";
		}
  		return prefix;
	}

	private String getLabel(String code) {
  		String label = code;
		switch (code) {
			case "album":
				label = "ALBUM";
				break;
			case "benesse":
				label = "サンキュ！アンバサダー";
				break;
			case "with":
				label = "with";
				break;
			case "voce":
				label = "VoCE";
				break;
			case "vivigirl":
				label = "ViVigirl";
				break;
			case "elle":
				label = "ellegirl";
				break;
			case "sarabaseisyunnohikari":
				label = "さらば青春の光";
				break;
			case "anehime":
				label = "Aneひめ";
				break;
			case "hyourox":
				label = "ひょうろく";
				break;
			case "unicode":
				label = "UNICODE";
				break;
		}
  		return label;
	}

	private String getPreTitle(String code) {
		String label = code;
		switch (code) {
			case "album":
				label = "ALBUM";
				break;
			case "benesse":
				label = "サンキュ！アンバサダー";
				break;
			case "with":
				label = "withLab";
				break;
			case "voce":
				label = "VoCE";
				break;
			case "vivigirl":
				label = "ViVigirl";
				break;
			case "elle":
				label = "ELLEgirl";
				break;
			case "productionform":
				label = "提携プロダクションに所属する「タレント起用」についてのお問い合わせ";
				break;
			case "sarabaseisyunnohikari":
				label = "さらば青春の光";
				break;
			case "anehime":
				label = "Aneひめ";
				break;
			case "hyourox":
				label = "ひょうろく";
				break;
			case "unicode":
				label = "UNICODE";
				break;
		}
		return label;
	}

	private String getDescription(String code) {
		String description = null;
		switch (code) {
			case "album":
				description = "創業６年で都内の一等地に５店舗展開するF1層から人気の美容サロン。美容WEB予約サイトでの予約時売上全国２年連続全国１位。SNSフォロワー数は国内サロン最大級の48万人！人気スタイリストを多数抱えています。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "benesse":
				description = "30代主婦No1生活情報誌『サンキュ！』カリスマ主婦インフルエンサーのお役立ち投稿を20万件以上掲載♪節約・貯蓄のコツなどお金がたまるアイデアがいっぱい。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "with":
				description = "「恋も仕事もわたしらしく」をコンセプトに婚活、ウエディング、恋愛、ファッション、ビューティ、占い、エンタメなど、楽しく働くオシゴト女子向けに様々な情報をお届けします。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "voce":
				description = "キレイになるって、面白い！ ビューティマガジン「VOCE（ヴォーチェ」。コスメのクチコミデータベースや、美界プロ推薦のベストコスメなど、最旬コスメ情報が満載！モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "vivigirl":
				description = "日本の女のコの流行は、いつもViViから始まる！自分のためのファッション＆ビューティ、イケメン・世界一かわいいViViモデル・占い・恋愛など、おしゃれな女のコのトレンドを発信中！モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "elle":
				description = "世界で刊行されている女性誌「エル（ELLE）」の日本版『エル・ジャポン』。世界各国から届く最新ファッションやコレクション速報、海外セレブ情報のほか、感度の高いスナップ写真などの情報をお届け。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				break;
			case "productionform":
				description = "クラウドキャスティングと提携するプロダクションに所属するタレントの起用についてのお問い合わせ・オファーはこちらから。クラウドキャスティングは、400社を超えるプロダクション企業と提携を行っています。各プロダクション所属タレントの中から、目的に合うキャストを検索・オファーを行っていただくことができます。";
				break;
			case "sarabaseisyunnohikari":
				description = "さらば青春の光YouTubeチャンネルへのタイアップ・取材のご依頼はこちらからお問い合わせください。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならクラウドキャスティング";
				break;
			case "anehime":
				description = "「Aneひめnet」は、かわいいものやキラキラしたものが大好きな読者に向けて、キャラクターなりきりヘアアレンジや、初めてのメイク、かわいいものの最新情報を、楽しくお届けします。";
				break;
			case "hyourox":
				description = "【ひょうろく】への出演依頼はこちらからお気軽にお問い合わせくださいませ。（ドラマ、映画、バラエティ、ラジオ、WEB関連、イベント、広告など全てのお問い合わせをお待ちしております）。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならクラウドキャスティング";
				break;
			case "unicode":
				description = "K-POP史上初、全員日本人で構成されたガールズグループ【UNICODE】への出演依頼は下記フォームよりお問い合わせください。TV、ラジオ、WEB関連、ライブ、イベント、広告関連等々全てのお問い合わせをお待ちしております。";
				break;
		}

		return description;
	}

	private String getKeyword(String code) {
		String keyword = null;
		if (code.equals("productionform")) {
			keyword = "CLOUDCASTING,プロダクション,モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,CM契約,イベント出演,ネクストブレイク";
		} else if (code.equals("hyourox")) {
			keyword = "ひょうろく,ドラマ,映画,バラエティ,ラジオ,WEB関連,イベント,広告";
		}
		return keyword;
	}

	private boolean isCollaboration(String code) {
		String[] domainName = {"benesse","with","vivigirl", "album","productionform","sarabaseisyunnohikari","anehime", "hyourox", "unicode"};
		return Arrays.asList(domainName).contains(code);
	}

	private boolean isLogin() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		}else{
			return false;
		}
	}

}
