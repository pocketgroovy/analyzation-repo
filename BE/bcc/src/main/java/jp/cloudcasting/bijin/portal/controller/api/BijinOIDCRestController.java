package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.exception.BCCOverlapException;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.service.enterprise.OpenProviderService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.servlet.http.HttpSession;
import java.util.*;

import static jp.cloudcasting.bijin.portal.Constants.OpenProvider.URL_SESSION_NAME;

@RestController
@RequestMapping("oidc/api")
@Transactional(readOnly = true)
@Slf4j
public class BijinOIDCRestController {

    @Autowired
    DatabaseService databaseService;

    @Autowired
    protected MailMessageService mailMessageService;

    @Autowired
    protected MailerService mailerService;

    @Value("#{${oidc.oauth.agency-code}}")
    private HashMap<Integer, String> agencyCodeMap;

    @Autowired
    HttpSession session;

    @Autowired
    OpenProviderService opService;

    private static final Logger LOGGER = LoggerFactory.getLogger(BijinOIDCRestController.class);

    @Value("${oidc.oauth.withlab}")
    private int withlabId;

    @Value("${oidc.oauth.cocreco}")
    private int cocrecoId;

    @RequestMapping(value = "/save/connect", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> registerSaveOIDCConnect(@RequestPart(value = "data") OIDCModelForm form, @RequestPart("sysId") int sysId) throws MessagingException {
        Map<String, Object> redirectUrl = new HashMap<>();
        try {
            OIDCModelForm sessionForm = (OIDCModelForm) session.getAttribute(Constants.OpenProvider.SESSION_DATA + form.getUidHashed());
            String uidHashed;
            // get data from session
            if (sessionForm != null && sessionForm.getUidHashed() != null) {
                uidHashed = sessionForm.getUidHashed();
            } else {
                return null;
            }
            // create model form
            CreateModelForm createModelForm = new CreateModelForm();
            createModelForm.setEmail(sessionForm.getEmail());
            createModelForm.setLastName(sessionForm.getLastName());
            createModelForm.setFirstName(sessionForm.getFirstName());
            createModelForm.setLastNameKana(sessionForm.getLastNameKana());
            createModelForm.setFirstNameKana(sessionForm.getFirstNameKana());
            createModelForm.setZip(sessionForm.getZip());
            createModelForm.setCurrentPrefectureId(sessionForm.getPreference());
            createModelForm.setAddress1(sessionForm.getUserAddress());
            createModelForm.setTel(sessionForm.getTel());
            // merge param date
            if (sysId == withlabId) {
                if(Objects.nonNull(sessionForm.getBirthYear()) && Objects.nonNull(sessionForm.getBirthMonth()) && Objects.nonNull(sessionForm.getBirthDay())){
                    String dateStr = sessionForm.getBirthYear().toString() + "-" + sessionForm.getBirthMonth() + "-" + sessionForm.getBirthDay();
                    java.sql.Date date = java.sql.Date.valueOf(dateStr);
                    createModelForm.setBirthdate(date);
                }
            } else if (sysId == cocrecoId) {
                createModelForm.setBirthdate(null);
            }

            // set agency
            if (agencyCodeMap.get(sysId) != null && !agencyCodeMap.get(sysId).trim().isEmpty()) {
                createModelForm.setAgencyCode(agencyCodeMap.get(sysId));
            }
            User user = databaseService.addModel(createModelForm);
            // setting param send mail to user
            final String mailBody = Long.toString(user.getId()) + "/" + user.getToken() + "/" + sysId;
            List<String> bccs = Arrays.asList(databaseService.getUser(1L).getEmail(), "cast-support@bijin-co.jp");

            mailerService.sendMailAddBccs(form.getEmail(), bccs, "【CLOUDCASTING】仮登録が完了しました", mailMessageService.modelRegisterMessageOIDC(mailBody));
            databaseService.saveConnectSystem(user.getId(), uidHashed, sysId);

            redirectUrl.put("success", true);
            session.setAttribute(URL_SESSION_NAME + uidHashed, "/cast/public/activation/" + mailBody);
        } catch (BCCOverlapException e) {
            redirectUrl.put("success", false);
        }
        return redirectUrl;
    }

    /**
     * unlink connect OIDC
     *
     * @param auth
     * @param userId
     * @param systemId
     */
    @RequestMapping(value = "/unlink", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> unlinkOP(
            @ModelAttribute("auth") AuthModelDto auth,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "systemId", required = false) Integer systemId) {
        Map<String, Object> map = new HashMap<>();
        try {
            databaseService.unlinkOP(userId, systemId);
        }catch (Exception e){
            map.put("exception", e);
        }
        return map;
    }

    /**
     * available cast connect OIDC
     *
     * @param userId
     * @param uidHashed
     * @param systemId
     * @throws MessagingException
     * @return
     */
    @RequestMapping(value = "/link/available-cast", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> linkOPWithAvailableCast(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "uidHashed", required = false) String uidHashed,
            @RequestParam(value = "systemId", required = false) Integer systemId) throws MessagingException {

        Map<String, Object> map = new HashMap<>();
        try {
            // save connect to db
            databaseService.saveConnectSystem(userId, uidHashed, systemId);
            // set auth system
            AuthModelDto authModelDto = databaseService.getAuthModelDto(userId);
            opService.setAuthenticationWhenLinkOPBySession(authModelDto, uidHashed);
        }catch (Exception e){
            map.put("exception", e);
        }
        return map;
    }

    /**
     * do not agree to data connection
     *
     * @param userId
     */
    @RequestMapping(value = "/terms/disagree", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void disagreeTermsLinkOP(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "uidHashed", required = false) String uidHashed) {

        AuthModelDto authModelDto = databaseService.getAuthModelDto(userId);

        opService.setAuthenticationWhenLinkOPBySession(authModelDto, uidHashed);
    }

}