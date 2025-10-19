package jp.cloudcasting.bijin.portal.controller.web;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.MessageDto;
import jp.cloudcasting.bijin.portal.dto.OfferDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("talent")
@Secured({"ROLE_Talent"})
@Transactional(readOnly = true)
public class BijinTalentController extends UserTypeController {
    @Autowired
    JsonObjectHelper jsonObjectHelper;

    public BijinTalentController() {
        super("talent");
    }

    /**
     * タレントログイン
     */
    @RequestMapping("login-form")
    public String getLoginPage() {
        return getLoginPath();
    }

    /**
     * 利用規約
     */
    @RequestMapping(value = "terms", method = RequestMethod.GET)
    public String getTermsPage() {
        return "talent/terms/terms_top";
    }
    
    /**
     * Android用ページ
     */
    @RequestMapping("android")
    public String getAndroidPage() {
        return "talent/offer/android";
    }
    
    /**
     * オファー一覧
     */
    @RequestMapping(value = "offer", method = RequestMethod.GET)
    public String getOfferPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
	    	Page<OfferDto> page = databaseService.getOffersPageForModel(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null);
	        model.addAttribute("page", jsonObjectHelper.generate(page));
    	
        return "talent/offer/offer_list";
    }
    
    /**
     * オファー詳細
     */
    @RequestMapping(value = "offer/{id}", method = RequestMethod.GET)
    public String getOfferPage(Model model, @PathVariable String id) {
    	
    	final long offerId = BigIntObfuscator.deobfuscate(id);
    	OfferDto offer = new OfferDto(databaseService.getOffer(offerId));
    	model.addAttribute("offer", jsonObjectHelper.generate(offer));
        return "model/offer/offer_detail_modal";
    }

    /**
     * オファーメッセージ一覧
     */
    @RequestMapping(value = "message", method = RequestMethod.GET)
    public String getOfferMessagePageModel(Model model,@ModelAttribute("auth") AuthUserDto auth) {
    	Page<OfferDto> page = databaseService.getOffersPageForModel(auth.getUser().getId(),0, Constants.View.SIZE_PER_PAGE,null,null);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        return "model/offer_message/offer_message_list";
    }
    
    /**
     * オファーメッセージ詳細
     * @param id オファーID
     */
    @RequestMapping(value = "/message/offer/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getOfferMessagePage(Model model,@PathVariable Long id) {
	    	OfferDto offer = databaseService.getOfferDto(id);
	        model.addAttribute("offer", jsonObjectHelper.generate(offer));
    	List<MessageDto> messages = databaseService.getOfferMessageExchange(id, Constants.Common.AccountType.TALENT_ACCOUNT_ID);
    	model.addAttribute("messages", jsonObjectHelper.generate(messages));
        return "model/offer_message/offer_message_detail";
    }
    
}
