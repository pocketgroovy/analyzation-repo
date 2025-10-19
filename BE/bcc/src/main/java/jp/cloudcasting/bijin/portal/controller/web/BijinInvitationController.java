package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.FeatureCastDto;
import jp.cloudcasting.bijin.portal.dto.PublicModelProfileDto;
import jp.cloudcasting.bijin.portal.form.CreateClientForm;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.FeatureFaUtil;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 特集画面 コントローラ
 */
@Controller
@RequestMapping("invitation")
@Transactional(readOnly = true)
public class BijinInvitationController extends UserTypeController {

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    public BijinInvitationController() {
        super("invitation");
    }

    /**
     * 新規クライアント登録（キャンペーン対応）
     */
    @RequestMapping(value = "{profileCode}", method = RequestMethod.GET)
    public String invitationClient(@ModelAttribute("requestParams") CreateClientForm form, @RequestParam(required = false) String sent, @PathVariable String profileCode, Model model) {
        PublicModelProfileDto cast = databaseService.getModelByProfileCode(profileCode);
        if (cast != null){
            model.addAttribute("profileCode", jsonObjectHelper.generate(cast.getProfileCode()));
            model.addAttribute("name", jsonObjectHelper.generate(cast.getName()));
            model.addAttribute("cast", jsonObjectHelper.generate(cast));

            model.addAttribute("titleValue", cast.getName() + "さん｜新規登録（無料）｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING");
            model.addAttribute("discriptionCommonValue", cast.getName() + "さんへCLOUDCASTINGから出演オファーいただけます。会員登録は無料。タレント、芸能人から、フリーモデル、インフルエンサー、専門家まで、さまざまな分野の才能を持つキャストが登録しています。");
            model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
            // clientログイン判定
            model.addAttribute("isLogin", isLogin());

            return "client/client/client_input";
        } else {
            return "redirect:/404";
        }
    }

    /**
     * Clientログイン判定
     *
     * @return
     */
    private boolean isLogin() {
        String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
            return true;
        } else {
            return false;
        }
    }
}