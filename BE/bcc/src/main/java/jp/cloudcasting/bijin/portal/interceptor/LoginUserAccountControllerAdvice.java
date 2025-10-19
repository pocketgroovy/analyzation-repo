package jp.cloudcasting.bijin.portal.interceptor;

import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import javax.servlet.http.HttpServletRequest;

@ControllerAdvice
public class LoginUserAccountControllerAdvice {

    @Autowired
    HttpServletRequest request;

    @ModelAttribute
    public void getLoginUserAccount(Authentication authentication, Model model) {

        if (authentication != null && authentication.getClass().isAssignableFrom(UsernamePasswordAuthenticationToken.class)) {
            model.addAttribute("auth", ((BijinUserDetails) authentication.getPrincipal()).getAuthObject());
            // assign connection conditions
            model.addAttribute("isConnectOP", false);
        } else if (authentication != null && authentication.getClass().isAssignableFrom(OAuth2AuthenticationToken.class)) {
            model.addAttribute("isConnectOP", true);
        }
    }
}
