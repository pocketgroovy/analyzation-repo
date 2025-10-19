package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.response.Permission;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.RegistrationSnsPostInsightForm;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.service.sns.post.insight.SnsPostInsightService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import jp.cloudcasting.bijin.portal.Constants.User.Role;

@RestController
@RequestMapping("sns-post-insight/api")
@RequiredArgsConstructor
public class BijinSnsPostInsightRestController {

    private final SnsPostInsightService snsPostInsightService;

    private static final String PERMISSION_ERROR = "Permission error";

    @Autowired
    Ok ok;

    @Autowired
    Permission permission;

    @Autowired
    RoleService roleService;

    @PostMapping("register-insight")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> registerInsight(
            @ModelAttribute @Valid RegistrationSnsPostInsightForm registrationForm,
            HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostReportAtFirstResponse> responses = snsPostInsightService.saveInsight(registrationForm);

            return ok.response(responses);
        }

        throw new BCCException("PERMISSION_ERROR");
    }

}
