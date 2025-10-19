package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.response.Permission;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.portal.model.sns.post.report.request.RegistrationSnsPostReportForm;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.report.response.SnsPostReportDetailResponse;
import jp.cloudcasting.bijin.portal.service.sns.post.report.SnsPostReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import java.util.List;

import jp.cloudcasting.bijin.portal.Constants.User.Role;

import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL;

@RestController
@RequestMapping("sns-post-report/api")
@RequiredArgsConstructor
public class BijinSnsPostReportRestController {

    private final SnsPostReportService snsPostReportService;

    private final Ok ok;

    private final RoleService roleService;

    @PostMapping("/create-at-first")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> createDraft(@RequestParam @NotNull Long jobId,
                                                       @RequestParam @NotNull Long modelId,
                                                       HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostReportAtFirstResponse> responses = snsPostReportService.saveAndGetAllAtFirst(jobId, modelId);

            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @GetMapping("/at-first-list")
    public ResponseEntity<BaseResponseDto> findAllAtFirst(@RequestParam @NotNull Long jobId,
                                                          @RequestParam @NotNull Long modelId,
                                                          @RequestParam(required = false, defaultValue = "false")  boolean isGetAll,
                                                          HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER, Role.ALLIANCE})) {
            List<SnsPostReportAtFirstResponse> responses = snsPostReportService.findAllAtFirst(jobId, modelId, request, isGetAll);

            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @PostMapping("/register-report")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> registerReport(
            @ModelAttribute @Valid RegistrationSnsPostReportForm registrationForm,
            HttpServletRequest request) throws MessagingException {

        if (roleService.handleRole(request, new String[]{Role.MODEL, Role.ORGANIZER})) {
            registrationForm.validateForm();

            List<SnsPostReportAtFirstResponse> responses = snsPostReportService.registerReport(registrationForm);

            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @GetMapping("/detail")
    public ResponseEntity<BaseResponseDto> getSnsPostDraftDetail(@RequestParam @NotNull Long snsPostReportId,
                                                                 @RequestParam @NotNull Long jobId,
                                                                 @RequestParam @NotNull Long modelId,
                                                                 @RequestParam(required = false, defaultValue = "false") boolean isGetAll,
                                                                 HttpServletRequest request) {


        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER, Role.ALLIANCE})) {
            SnsPostReportDetailResponse response = snsPostReportService.getInfoDetail(snsPostReportId, jobId, modelId, request, isGetAll);

            return ok.response(response);
        }
        throw new BCCException("PERMISSION_ERROR");
    }



}
