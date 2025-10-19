package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.repository.ModelLimitDtoRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("promotion")
@Transactional(readOnly = true)
public class BijinPromotionController extends UserTypeController {

	@Autowired
	JsonObjectHelper jsonObjectHelper;

	@Autowired
    ModelLimitDtoRepository modelLimitDtoRepository;

	public static final String DISCRIPTION_COMMON_VALUE = "モデル/インフルエンサー/専門家など、全国の才能あるキャストへWeb上で簡単に出演オファーを行うことができるキャスティングサービスです";

	// 注目のキャストのTAG_ID
	private static final long TOP_CAST_LIST_ID = 528;
	// 注目のキャストの表示数
	private static final int TOP_CAST_LIST_SIZE = 9;
	
	public BijinPromotionController() {
        super("promotion");
    }

    /**
     * 
     * @param model
     * @param agencyCode
     * @return
     */
  	@RequestMapping("{code}")
  	public String getIndexPage(Model model,@PathVariable String code) {
		String name = "default";
		String profileCode = null;
		String agencyCode = null;
		String titleValue = null;
		String discriptionValue = null;
		String prefix = null;
		String promotionUrlCode = null;

		model.addAttribute("noSearch", true);

		switch (code) {
			case "q1Fy":
				name = "shimotsuke/index";
				agencyCode = code;
				break;
			case "XO7a":
				name = "rayli/rayli";
				agencyCode = code;
				break;
			case "MjY1NzU1945":
				name = "henjin/index";
				profileCode = code;
				titleValue = "ものまね芸人が夢のコラボ！話題の『変人』を地元に招致しよう！";
				discriptionValue = "チケット即完必須のスペシャルライブを地元に招致しませんか？"
				+ "CLOUDCASTINGから、話題の『変人』へ開催オファーいただけます！"
				+ "テレビではみられない、ものまねコラボの数々。"
				+ "「変人」でしか観ることができない、抱腹絶倒必須のライブステージ！老若男女問わず楽しんでいただける、こんなものまねライブは他にありません！";
				break;
			case "MjQ1MDEc2c1":
				name = "fujimitsu/index";
				profileCode = code;
				titleValue = "世界陸上メダリスト藤光謙司さんに出演オファー！";
				discriptionValue = "メディアでも話題の世界陸上メダリスト藤光謙司さんにイベントゲストや特別講師として出演オファーをしませんか？"
				+ "トップアスリートにも関わらず「ほとんど練習はしない」と言って話題になった藤光選手。"
				+ "その独自の哲学やモチベーションコントロール術までテレビなどメディアでは聞けない価値あるお話を聞くことができます。";
				break;
			case "GHHm":
				name = "withgirl/index";
				titleValue = "withLab×CLOUDCASTING";
				break;

			case "exam":
				name = "exam/index";
				titleValue = "exam × CLOUDCASTING｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				discriptionValue = "examからキャスト登録・お仕事を受けたい方はこちら｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
				// 注目のキャスト
				List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(TOP_CAST_LIST_ID, TOP_CAST_LIST_SIZE);
				model.addAttribute("specialCasts", specialCasts);
				break;

			case "Mjg3OTUbf70":
				name = "kaneko/index";
				profileCode = code;
				break;

			case "lecture":
				name = "lecture/index";
				titleValue = "講演会講師キャスティング";
				discriptionValue = "CLOUDCASTING“業界に精通する講師から最先端を学ぶ講演講師キャスティング”世界で活躍するアスリートや元日本代表監督から防災に精通する気象予報士、地上波番組コメンテーターなど幅広いジャンルで講演講師をキャスティングいただけます！";
				agencyCode = code;
				break;

			case "lecture-sports":
				name = "lecture_sports/index";
				titleValue = "講師特集｜スポーツ・アスリート｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				prefix = "lecture-sports";
				promotionUrlCode = "lecture-sports";
				break;

			case "lecture-business":
				name = "lecture_business/index";
				titleValue = "講師特集｜ビジネス・経営｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				prefix = "lecture-business";
				promotionUrlCode = "lecture-business";
				break;

			case "lecture-wearther":
				name = "lecture_wearther/index";
				titleValue = "講師特集｜気象・防災｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				prefix = "lecture-wearther";
				promotionUrlCode = "lecture-wearther";
				break;

			case "lecture-other":
				name = "lecture_other/index";
				titleValue = "講師特集｜モチベーション・ライフスタイル｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
				prefix = "lecture-other";
				promotionUrlCode = "lecture-other";
				break;

			case "event":
				name = "event/index";
				titleValue = "イベント著名人キャスティング";
				discriptionValue = "CLOUDCASTING“認知度が高い著名人が会場を更に盛上げる”イベント著名人キャスティング地上波で活躍するタレントや芸人、コメンテーター、有名ご当地キャラクターまで、イベントや催事を盛上げるバラエティに富んだ著名人をキャスティング頂けます！";
				agencyCode = code;
				break;

			case "Pa3Y":
				name = "benesse/index";
				break;

			case "report-service":
				name = "report-service/index";
				break;

			case "stayhome":
				name = "stayhome/index";
				break;

			case "VERY":
				name = "VERY/index";
				break;

			case "zoom-party":
				name = "zoom_party/index";
				model.addAttribute("noSearch", false);
				break;

				case "tiktokcreator":
				name = "tiktok_creator/index";
				prefix = "tiktokcreator";
				titleValue = "TikTokクリエイタープロモーション企画！企画・キャスティング・動画制作・実施、マルっとお任せ頂けます。";
				discriptionValue = "TikTokクリエイターを活用したプロモーションのご相談ならクラウドキャスティング。企画〜クリエイターの選定、動画制作、実施まで、経験豊富なメンバーにマルっとお任せ頂けます。特に内容が固まっていない段階のご相談でも問題ございません。ご要望に合わせ、最適なプランをご提案させていただきます。";
				break;

			case "bitfancasting":
				name = "bitfancasting/index";
				prefix = "bitfancasting";
				titleValue = "Bitfan Casting | モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならクラウドキャスティング";
				discriptionValue = "オーナーの皆様とお仕事をつなぐBitfan Casting";
				break;

			default:
				break;
		}

		PublicModelProfileDto dto = null;
		if (profileCode != null) {
			dto = databaseService.getModelByProfileCode(profileCode);
		}
		model.addAttribute("cast", jsonObjectHelper.generate(dto));

		model.addAttribute("agencyCode", jsonObjectHelper.generate(agencyCode));
		model.addAttribute("profileCode", jsonObjectHelper.generate(profileCode));
		model.addAttribute("titleValue", titleValue);
		model.addAttribute("discriptionValue", discriptionValue);
		model.addAttribute("discriptionCommonValue", DISCRIPTION_COMMON_VALUE);
		model.addAttribute("role", loginDecision());
		model.addAttribute("code", code);
		model.addAttribute("prefix", prefix);
		model.addAttribute("promotionUrlCode", promotionUrlCode);
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		// clientログイン判定
		model.addAttribute("isLogin", isLogin());

  		return "promotion/" + name;
  	}

	private boolean loginDecision() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		}else{
			return false;
		}
	}

	private boolean isLogin() {
  		return this.loginDecision();
	}
	
	/**
	 * プロモーション用のサンクスページ
	 * @param model
	 * @return
	 */
	@RequestMapping("thanks/{code}")
	public String thanks(Model model, HttpSession session) {
		model.addAttribute("label", "お問い合わせ完了");
		model.addAttribute("uuid", session.getAttribute("uuid"));
		return "promotion/thanks";
	}
	
}
