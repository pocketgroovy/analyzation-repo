package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.HashMap;

import javax.persistence.criteria.CriteriaBuilder;

@Controller
@RequestMapping("op")
public class BijinOpenProviderController {
    @Value("${oidc.oauth.common}")
    private int commonId;

    @Value("${oidc.oauth.cocreco}")
    private int cocrecoId;

    @Value("#{${oidc.oauth.agency-code}}")
    private HashMap<Integer, String> agencyCodeMap;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    DatabaseService databaseService;

    @RequestMapping(value = "{source}/id-connect/{code}", method = RequestMethod.GET)
    public String showSettingScreen(@ModelAttribute("auth") AuthModelDto auth, @PathVariable String source, @PathVariable Integer code) {
        String agencyCode = modelRepository.findAgencyCodeByUserId(auth.getUserId());
        Integer existConnect = databaseService.existsSystemIdConnect(auth.getUserId(),code);
        if (agencyCode != null && (agencyCode.equals(agencyCodeMap.get(code)) || (code == cocrecoId && existConnect != null) ) && code != commonId) {
            return "redirect:/cast/id-connect/" + code;
        }
        return "redirect:/cast/top";
    }

    @RequestMapping(value = "withlab/login-form", method = RequestMethod.GET)
    public String showWithlabLoginScreen() {

        return "redirect:/cast/withlab/login-form?error";
    }

    @RequestMapping(value = "cocreco/login-form", method = RequestMethod.GET)
    public String showCocrecoLoginScreen() {

        return "redirect:/cast/cocreco/login-form?error";
    }
}
