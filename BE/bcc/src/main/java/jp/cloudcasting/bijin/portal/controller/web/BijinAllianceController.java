package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.PublicModelProfileDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Alliance
 *
 * @author meguro
 */
@Controller
@RequestMapping("alliance")
@Transactional(readOnly = true)
public class BijinAllianceController extends UserTypeController {

	@Autowired
	JsonObjectHelper jsonObjectHelper;

	public BijinAllianceController() {
        super("alliance");
    }

    /**
     * 
     * @param model
     * @param agencyCode
     * @return
     */
  	@RequestMapping("{code}")
  	public String getIndexPage(Model model,@PathVariable String code) {
  		return "alliance/" + code;
  	}

}
