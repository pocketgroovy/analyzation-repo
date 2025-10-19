package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.OfferFieldRequire;
import jp.cloudcasting.bijin.common.enums.ExternalSystem;
import jp.cloudcasting.bijin.common.repository.OfferFieldRequireRepository;
import jp.cloudcasting.bijin.common.service.google.RecaptchaRequest;
import jp.cloudcasting.bijin.common.service.google.RecaptchaService;
import jp.cloudcasting.bijin.portal.dto.ModelLimitDto;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.SeoConstants;
import jp.cloudcasting.bijin.portal.dto.RegisMailExternalSystemDto;
import jp.cloudcasting.bijin.portal.dto.model.CastByTagDto;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.util.ChangeImagePathUtil;
import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.repository.CastByTagRepository;
import jp.cloudcasting.bijin.common.repository.ModelLimitDtoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;

/**
 * Public REST API コントローラ
 */
@RestController
@RequestMapping("api")
@Transactional(readOnly = true)
public class RootRestController {

    @Autowired
    DatabaseService databaseService;

    @Autowired
    CastByTagRepository castByTagRepository;

    @Autowired
    ModelLimitDtoRepository modelLimitDtoRepository;

    @Autowired
    ChangeImagePathUtil changeImagePathUtil;

    @Autowired
    OfferFieldRequireRepository offerFieldRequireRepository;

    @Autowired
    MailerService mailerService;

    @Autowired
    RecaptchaService recaptchaService;


    @RequestMapping(value = "/cast/{tagId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<CastByTagDto> getCastByTagId(@PathVariable(name = "tagId", required = true) int tagId){

        return castByTagRepository.findCastByTag(tagId).stream().map(CastByTagDto::new).collect(Collectors.toList());
    }

    @RequestMapping(value = "/cast-registered/{tagId}", method = RequestMethod.GET)
    public List<CastByTagDto> getCastByTagForOfferRegistrationForm(@PathVariable(name = "tagId", required = true) int tagId) {

        return castByTagRepository.findCastByTagForOfferRegistrationForm(tagId).stream().map(CastByTagDto::new).collect(Collectors.toList());
    }

    @RequestMapping(value = "/cast/allCastCount", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public int getAllCastCount(){

        return databaseService.getActiveCastCount();
    }

    @RequestMapping(value = "/cast/castCount", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public int getCastCount(){

        return databaseService.getActivePublicCastNum();
    }

    @RequestMapping(value = "/agent/{code}", method = RequestMethod.GET)
    public Map<String, Object> getAgentByCode(@PathVariable(name = "code", required = true) String code){
        Optional<Agency> agency = databaseService.getAgencyByCode(code);
        List<ModelLimitDto> casts = new ArrayList<>();
        if(agency.isPresent()){
            if (agency.get().getClientRegistrationScreenFlg() == 0) {
                casts = databaseService.getModelByAgencyCode(code);
            }
            if (casts.isEmpty()) {
                Integer tagId;
                if (agency.get().getClientRegistrationScreenFlg() != 2) {
                    tagId = 528;
                } else {
                    tagId = agency.get().getTagId();
                }
                casts = modelLimitDtoRepository.findByTagId(tagId, 12);
            }
            for (ModelLimitDto modelLimitDto : casts) {
                modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
            }
        } else {
            return null;
        }

        String title = "";
        String description = SeoConstants.Pre.Agent.DISCRIPTION_DEFAULT;

        if(agency.get().getAgencyName() != null) {
            title = agency.get().getAgencyName() + "｜" + SeoConstants.Pre.Agent.TITLE;
        }

        if(agency.get().getDescription() != null) {
            description = agency.get().getDescription() + "　" + SeoConstants.Pre.Agent.TITLE +  "　" + SeoConstants.Pre.Agent.DISCRIPTION;
        }


        Map<String, Object> agent = new HashMap<String, Object>();
        agent.put("name", agency.get().getAgencyName());
        agent.put("code", agency.get().getAgencyCode());
        agent.put("logoImg", agency.get().getClientLogoImg());
        agent.put("catchPhrase", agency.get().getCatchPhrase());
        agent.put("aboutImg1", agency.get().getClientAboutImg1());
        agent.put("aboutImg2", agency.get().getClientAboutImg2());
        agent.put("aboutLede", agency.get().getAboutLede());
        agent.put("backgroundImg", agency.get().getClientBackgroundImg());
        agent.put("title", title);
        agent.put("description", description);
        agent.put("cast", casts);
        return agent;
    }

    /**
     * ログインの有無を取得
     * @return ログイン可否
     */
    @RequestMapping(value = "/is-login", method = RequestMethod.GET)
    public boolean getLoginFlg() {
        return isLogin();
    }

    @RequestMapping(value = "/is-alliance-login", method = RequestMethod.GET)
    public boolean getAllianceLoginFlg() {
        String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            return true;
        }else{
            return false;
        }
    }

    //ログイン判定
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

    @RequestMapping(value = "/offer-type-list/field-require/value/{id}", method = RequestMethod.GET)
    public OfferFieldRequire getOfferFieldRequire(@PathVariable long id, HttpServletRequest request){

        String subdomain = request.getHeader("X-ALLIANCE");
        if(subdomain != null){
            Long idAlliance = databaseService.getIdAlliance(subdomain);
            return offerFieldRequireRepository.findByOfferTypeIdFromAlliance(id, idAlliance);
        }else {
            return offerFieldRequireRepository.findByOfferTypeIdFromCC(id);
        }
    }

    @RequestMapping(value = "/offer-type-list/field-require/{id}", method = RequestMethod.GET)
    public OfferFieldRequire getOfferFieldRequire(@PathVariable long id){
        return offerFieldRequireRepository.findByOfferTypeId(id);
    }

    @RequestMapping(value = "/registration/{id}", method = RequestMethod.POST)
    public ResponseEntity<BaseResponseDto> registrationWithLabLink(@RequestBody RegisMailExternalSystemDto regisMailExternalSystemDto, @PathVariable String id) {
        String subject = "クラウドキャスティング連携申請のご連絡ありがとうございます";
        MailMessageService mailMessageService = new MailMessageService();

        String content = mailMessageService.getContentRegistExternalSystemMail(regisMailExternalSystemDto, ExternalSystem.getNamebyId(id));
        try {
            mailerService.sendMail(regisMailExternalSystemDto.getCloudCastingMail(), subject, content);
            mailerService.sendMail(ExternalSystem.getMailbyId(id), subject, content);
        } catch (MessagingException e) {
            return ResponseEntity.ok(new BaseResponseDto(500, "Send registration mail fail!"));
        }
        return ResponseEntity.ok(new BaseResponseDto(200, "Send registration mail success!"));

    }

    @RequestMapping(value = "/verify-recaptcha", method = RequestMethod.POST)
    public ResponseEntity<String> verifyRecaptcha(@RequestBody RecaptchaRequest recaptchaRequest) {
        boolean isValid = recaptchaService.verifyRecaptcha(recaptchaRequest.getToken());

        if (isValid) {
            return new ResponseEntity<>("Recaptcha verification successful", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Recaptcha verification failed", HttpStatus.BAD_REQUEST);
        }
    }


}
