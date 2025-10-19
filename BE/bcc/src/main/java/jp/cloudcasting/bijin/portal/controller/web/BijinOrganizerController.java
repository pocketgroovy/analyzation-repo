package jp.cloudcasting.bijin.portal.controller.web;

import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * オーガナイザー画面 コントローラ
 */
@Controller
@RequestMapping("organizer")
@Secured({"ROLE_ORGANIZER","ROLE_AGENT"})
@Transactional(readOnly = true)
public class BijinOrganizerController extends UserTypeController {

	public BijinOrganizerController() {
		super("organizer");
	}

	@RequestMapping("login-form")
	public String getLoginPage() {
		return getLoginPath();
	}

	@RequestMapping("/**")
	public String getLogin() {
		return "redirect:/organizer/login-form";
	}

}
