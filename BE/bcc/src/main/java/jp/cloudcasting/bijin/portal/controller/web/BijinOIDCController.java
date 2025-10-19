package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.ErrorMessageOpenProvider;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.form.OIDCModelForm;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.service.enterprise.OpenProviderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.UnsupportedEncodingException;
import java.util.*;

@Slf4j
@Controller
@RequestMapping("oidc")
public class BijinOIDCController {
    @Autowired
    OAuth2AuthorizedClientService oAuth2AuthorizedClientService;

    @Autowired
    ClientRegistrationRepository clientRegistrationRepository;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    protected MailerService mailerService;

    @Autowired
    protected MailMessageService mailMessageService;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    HttpSession session;

    @Autowired
    OpenProviderService opService;

    /**
     * login with OIDC
     *
     * @param model
     * @param systemID
     * @param redirectAttributes
     * @return
     */
    @RequestMapping(value = "/oauth/callback/login", method = RequestMethod.GET)
    public String loginWithOIDC(org.springframework.ui.Model model, HttpServletResponse response, @RequestParam("conn_sys_id") Integer systemID, RedirectAttributes redirectAttributes) {

        try {
            String uidHashed = getUidHashed();
            Long userId = databaseService.getUserIdLinked(uidHashed, systemID);
            // check the existence of users in the system
            if (userId != null) {
                Model modelOptional = modelRepository.findOneByUserId(userId);
                if (modelOptional != null) {
                    // set client in AuthModelDto
                    Client client = null;
                    if (modelOptional.getAgencyCode() != null) {
                        client = databaseService.getOrganizerByCode(modelOptional.getAgencyCode()).orElse(null);
                    }
                    // set AuthModelDto to client
                    AuthModelDto authModelDto = new AuthModelDto(modelOptional, client);
                    opService.setAuthenticationWhenLinkOP(authModelDto);
                    response.sendRedirect("/cast/top");
                    return  null;
                }
                String token = userRepository.getTokenByUserId(userId);
                String redirectRegister = "redirect:/cast/public/profile?sent&activated=true&token=%s&id=%d&sysId=%d&agencyType=agent";
                return String.format(redirectRegister, token, userId, systemID);
            } else {
                if (StringUtils.isNotBlank(uidHashed)) {
                    redirectAttributes.addAttribute("conn_sys_id", systemID);
                    return "redirect:/cast/public/oidc/register";
                }
                // set authentication and save data to session
                SecurityContextHolder.getContext().setAuthentication(null);
                redirectAttributes.addAttribute("errorCode", 2);
                return "redirect:/oidc/view/error";
            }
        } catch (Exception e) {
            model.addAttribute("exception", e);
            return "model/terms/terms_error_connect";
        }
    }

    /**
     * render view active connect OpenProvider
     *
     * @param model
     * @param systemID
     * @return
     */
    @RequestMapping(value = "/oauth/callback/connect", method = RequestMethod.GET)
    public String linkOPWithCastAvailable(RedirectAttributes model, @RequestParam("conn_sys_id") Integer systemID) {
        try {
            String uidHashed = getUidHashed();
            Long userId = databaseService.getUserIdLinked(uidHashed, systemID);
            SecurityContextHolder.getContext().setAuthentication((Authentication) session.getAttribute(Constants.OpenProvider.SESSION_AUTH));
            session.setAttribute(Constants.OpenProvider.SESSION_AUTHORITIES_NAME + uidHashed, SecurityContextHolder.getContext().getAuthentication());
            if (userId != null) {
                model.addAttribute("errorCode", 1);
                SecurityContextHolder.getContext().setAuthentication(null);
                return "redirect:/oidc/view/error";
            }
            session.setAttribute("uidHashed", uidHashed);
            return "redirect:/cast/id-connect/" + systemID;
        } catch (Exception e) {
            model.addAttribute("exception", e.getMessage());

            return "model/terms/terms_error_connect";
        }
    }

    /**
     * render view register with OpenProvider
     *
     * @param model
     * @param systemID
     * @return
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/oauth/callback/register", method = RequestMethod.GET)
    public String registerWithOIDC(RedirectAttributes model, @RequestParam("conn_sys_id") Integer systemID) throws UnsupportedEncodingException {

        try {
            String uidHashed = getUidHashed();
            // check the existence of users in the system
            // reset Authentication
            session.setAttribute("SESSION" + uidHashed, SecurityContextHolder.getContext().getAuthentication());
            Long userId = databaseService.getUserIdLinked(uidHashed, systemID);
            OIDCModelForm form = new OIDCModelForm(getOauth2User().getAttributes());
            SecurityContextHolder.getContext().setAuthentication(null);

            CryptoConverter cryptoConverter = new CryptoConverter();

            String email = cryptoConverter.convertToDatabaseColumn(form.getEmail());
            if (userId == null && uidHashed != null && modelRepository.checkEmailExists(email) == null) {
                // set authentication and save data to session
                session.setAttribute(Constants.OpenProvider.SESSION_DATA + uidHashed, form);
                model.addAttribute("isLinkAvailableCast", false);
            } else {
                Model modelOptional = modelRepository.findOneByUserId(userId);
                if (modelOptional == null) {
                    String token = userRepository.getTokenByUserId(userId);
                    String redirectRegister = "redirect:/cast/public/profile?sent&activated=true&token=%s&id=%d&sysId=%d&agencyType=agent";
                    return String.format(redirectRegister, token, userId, systemID);
                }
                model.addAttribute("errorCode", 1);
                return "redirect:/oidc/view/error";
            }

            return "redirect:/oidc/view/register/" + systemID + "/" + uidHashed;
        } catch (Exception e) {
            model.addAttribute("exception", e);
            return "model/terms/terms_error_connect";
        }
    }

    @RequestMapping(value = "/view/error", method = RequestMethod.GET)
    public String viewError(org.springframework.ui.Model model, @RequestParam("errorCode") Integer errCode) {

        model.addAttribute("errorMessage", ErrorMessageOpenProvider.MESSAGE.getOrDefault(errCode, null));
        return "model/terms/terms_error";
    }

    @RequestMapping(value = "/error/connect", method = RequestMethod.GET)
    public String error() {
        return "model/terms/terms_error_connect";
    }

    /**
     * show screen register
     *
     * @param model
     * @param systemId
     * @param uidHashed
     * @param isLinkAvailableCast
     * @return
     */
    @RequestMapping(value = "/view/register/{systemId}/{uidHashed}", method = RequestMethod.GET)
    public String showRegisterScreen(org.springframework.ui.Model model,
                                     @PathVariable("systemId") Integer systemId,
                                     @PathVariable("uidHashed") String uidHashed,
                                     @RequestParam("isLinkAvailableCast") Boolean isLinkAvailableCast) {

        try {
            OIDCModelForm sessionForm = (OIDCModelForm) session.getAttribute(Constants.OpenProvider.SESSION_DATA + uidHashed);
            model.addAttribute("oAuth2User", jsonObjectHelper.generate(sessionForm));
            model.addAttribute("systemId", systemId);
            model.addAttribute("isLinkAvailableCast", isLinkAvailableCast);
            return "model/terms/terms_link_op";
        } catch (Exception e) {
            model.addAttribute("exception", e);
            return "model/terms/terms_error_connect";
        }
    }

    @RequestMapping(value = "/view/register/success/{uidHashed}", method = RequestMethod.GET)
    public String showRegisterSuccessScreen(org.springframework.ui.Model model,
                                            @PathVariable("uidHashed") String uidHashed) {

        String url = (String) session.getAttribute(Constants.OpenProvider.URL_SESSION_NAME + uidHashed);
        model.addAttribute("url", url);
        return "model/terms/terms_success";
    }

    /**
     * activation connect OpenProvider
     *
     * @param id
     * @param token
     * @param sysId
     * @param attributes
     * @return
     */
    @RequestMapping(value = "public/activation/{id}/{token}/{sysId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String provisionalActivateModeltAccount(@PathVariable long id, @PathVariable String token, @PathVariable long sysId, RedirectAttributes attributes) {

        attributes.addAttribute("token", token);
        attributes.addAttribute("id", id);
        attributes.addAttribute("sysId", sysId);
        attributes.addAttribute("agencyType", databaseService.getAgencyTypeByModelId(id));

        return databaseService.provisionalActivateModelAccountOIDC(id, token, null, null, sysId);
    }

    private OAuth2User getOauth2User() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && (authentication.getClass().isAssignableFrom(OAuth2AuthenticationToken.class) || authentication.getClass().isAssignableFrom(AnonymousAuthenticationToken.class))) {
            return (OAuth2User) authentication.getPrincipal();
        }
        return null;
    }

    private String getUidHashed() {
        OAuth2User oAuth2User = getOauth2User();
        return (oAuth2User != null) ? (String) oAuth2User.getAttributes().get("uidHashed") : null;
    }

    private Set<GrantedAuthority> getAuthorities() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getClass().isAssignableFrom(OAuth2AuthenticationToken.class)) {
            Set<GrantedAuthority> authorities = new HashSet<>(authentication.getAuthorities());
            return authorities;
        }
        return null;
    }
}
