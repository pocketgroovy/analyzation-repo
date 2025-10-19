package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.FeatureCastDto;
import jp.cloudcasting.bijin.portal.dto.PublicModelProfileDto;
import jp.cloudcasting.bijin.portal.dto.ModelLightDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FeatureSettings;
import jp.cloudcasting.bijin.portal.util.FeatureFaUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

/**
 * 特集画面 コントローラ
 */
@Controller
@RequestMapping("feature")
@Transactional(readOnly = true)
public class BijinFeatureController extends UserTypeController {
	
	@Autowired
    JsonObjectHelper jsonObjectHelper;
	
	@Autowired
	DatabaseService databaseService;
	
	@Autowired
	FeatureFaUtil featureFaUtil;

    @Autowired
    FeatureSettings featureSettings;


    public BijinFeatureController() {
		super("feature");
	}

	public static final String DISCRIPTION_COMMON_VALUE = "モデル/インフルエンサー/専門家など、全国の才能あるキャストへWeb上で簡単に出演オファーを行うことができるキャスティングサービスです";

	public static final String DISCRIPTION_VALUE_LEFT = "モデル、タレント、芸能人、講演会講師のキャスティングならCLOUDCASTING　";
	public static final String DISCRIPTION_VALUE_RIGHT = "のキャスト紹介です。14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";


    // Vivigirl,インフルエンサーキャンペーン以外はcastlistへリダイレクト
    @RequestMapping("{id}")
    public String getIndexPage(Model model, @PathVariable String id) {

        Map<String, String> map = featureSettings.getIdm();
        String value = map.get(id);
        if (value==null) value="";
        return "redirect:/castlist/" + value;
    }

    // vivi
    @RequestMapping("vivigirl")
    public String getViviCastsPage(Model model) {
        List<FeatureCastDto> agency = databaseService.getVivilist();
        PublicModelProfileDto project = databaseService.getModelByProfileCode("MjU2MDId235");
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        model.addAttribute("project", jsonObjectHelper.generate(project));
        model.addAttribute("featureType", jsonObjectHelper.generate("vivigirl"));
        model.addAttribute("titleValue", "ViVigirl");
        model.addAttribute("discriptionValue", DISCRIPTION_VALUE_LEFT + "ViVIgirl" + DISCRIPTION_VALUE_RIGHT);
        model.addAttribute("discriptionCommonValue", DISCRIPTION_COMMON_VALUE);
        model.addAttribute("role", loginDecision());
        model.addAttribute("noSearch", true);
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        // clientログイン判定
        model.addAttribute("isLogin", isLogin());

        return "feature/feature_vivi";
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
}