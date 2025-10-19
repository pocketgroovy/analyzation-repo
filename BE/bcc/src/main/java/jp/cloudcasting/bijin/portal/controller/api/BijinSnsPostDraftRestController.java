package jp.cloudcasting.bijin.portal.controller.api;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.SnsPostDraft;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseNoResubmitDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseNotFixedForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseResubmitDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftDetailResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftFeedbackDetail;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.sns.post.draft.SnsPostDraftService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static jp.cloudcasting.bijin.portal.Constants.User.Role;

@RestController
@RequestMapping("sns-post-draft/api")
@RequiredArgsConstructor
public class BijinSnsPostDraftRestController {

    private final SnsPostDraftService snsPostDraftService;


    @Autowired
    FileService fileService;

    @Autowired
    Ok ok;

    @Autowired
    RoleService roleService;

    private static final String SUBMISSION_MANUSCRIPT = "投稿原稿";

    private static final String SUBMISSION_DRAFT = "投稿物の下書き";



    @PostMapping("/create-at-first")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> createDraft(@RequestParam @NotNull Long jobId,
                                                       @RequestParam @NotNull Long modelId,
                                                       HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostDraftAtFirstResponse> responses = snsPostDraftService.saveAndGetAllAtFirst(jobId, modelId, SUBMISSION_MANUSCRIPT);

            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @GetMapping("/at-first-list")
    public ResponseEntity<BaseResponseDto> findAllAtFirst(@RequestParam @NotNull Long jobId,
                                                          @RequestParam @NotNull Long modelId,
                                                          @RequestParam(required = false, defaultValue = "false") boolean isGetAll,
                                                          HttpServletRequest request) {

        if (roleService.handleRole(request, new String[] {Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostDraftAtFirstResponse> responses = snsPostDraftService.findAllAtFirst(jobId, modelId, SUBMISSION_MANUSCRIPT, request, isGetAll);
            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @GetMapping("/detail")
    public ResponseEntity<BaseResponseDto> getSnsPostDraftDetail(@RequestParam @NotNull Long snsPostDraftId,
                                                                 @RequestParam @NotNull Long jobId,
                                                                 @RequestParam @NotNull Long modelId,
                                                                 HttpServletRequest request) {

        if (roleService.handleRole(request, new String[] {Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            SnsPostDraftDetailResponse response = snsPostDraftService.getInfoDetail(snsPostDraftId, jobId, modelId, SUBMISSION_MANUSCRIPT);

            return ok.response(response);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @DeleteMapping("/delete-draft")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> deleteDraft(@RequestParam @NotNull Long snsPostDraftId,
                                                       @RequestParam @NotNull Long jobId,
                                                       @RequestParam @NotNull Long modelId,
                                                       @RequestParam(required = false, defaultValue = "faLse") boolean isGetAll,
                                                       HttpServletRequest request) {

        if (roleService.handleRole(request, new String[] {Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            SnsPostDraft snsPostDraft = snsPostDraftService.findById(snsPostDraftId);

            if (Objects.nonNull(snsPostDraft)) {
                snsPostDraftService.deleteById(snsPostDraftId);
            }

            List<SnsPostDraftAtFirstResponse> responses = snsPostDraftService.findAllAtFirst(jobId, modelId, SUBMISSION_MANUSCRIPT, request, isGetAll);

            return ok.response(responses);
        }
        throw new BCCException("PERMISSION_ERROR");
    }

    @PostMapping(value = "/update-draft/images")
    @Transactional(readOnly = false)
    public ResponseEntity updateDraftImages(
            @RequestPart("id") String id
            , @RequestPart("isUpdate") List<String> isUpdate
            , @RequestPart("images") List<MultipartFile> images
    ) {
        if (id.matches("^\\d+$")) {
            SnsPostDraft updateImagesDraft = snsPostDraftService.updateImagesDraft(isUpdate, images, Long.parseLong(id));
            return ok.response(updateImagesDraft);
        }
        return ok.response(null);
    }

    @PostMapping(value = "/update-draft/video")
    @Transactional(readOnly = false)
    public ResponseEntity updateDraftVideo(
            @RequestPart("id") String id
            , @RequestPart(value = "video", required = false) MultipartFile video
            , @RequestPart(value = "videoUrl", required = false) String videoUrl
    ) {
        if (id.matches("^\\d+$") && ((Objects.nonNull(video) && Objects.isNull(videoUrl)) || Objects.isNull(video) && Objects.nonNull(videoUrl))) {
            SnsPostDraft updateImagesDraft = snsPostDraftService.updateVideoDraft(video, videoUrl, Long.parseLong(id));
            return ok.response(updateImagesDraft);
        }
        return ok.response(null);
    }

    @PostMapping(value = "/update-draft/caption")
    @Transactional(readOnly = false)
    public ResponseEntity updateDraftCaption(@RequestBody Map<String, String> caption
    ) {
        snsPostDraftService.updateCaptionDraft(caption.get("caption"), Long.parseLong(caption.get("id")));
        return ok.response(null);
    }

    @PostMapping(value = "/update-draft/note")
    @Transactional(readOnly = false)
    public ResponseEntity updateDraftNote(@RequestBody Map<String, String> map
    ) {
        snsPostDraftService.updateNoteDraft(map.get("note"), Long.parseLong(map.get("id")));
        return ok.response(null);
    }

    @PostMapping(value = "/register-draft")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> registerDraft(
            @RequestParam("snsPostDraftId") @NotNull Long snsPostDraftId,
            HttpServletRequest request) throws MessagingException {

        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostDraftAtFirstResponse> responses = snsPostDraftService.registerDraft(snsPostDraftId, SUBMISSION_MANUSCRIPT);

            return ok.response(responses);
        }

        throw new BCCException("PERMISSION_ERROR");
    }

    @PostMapping("/copy-draft")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> copyDraft(@RequestParam("snsPostDraftId") @NotNull Long snsPostDraftId,
                                                     @RequestParam("jobId") @NotNull Long jobId,
                                                     @RequestParam("modelId") @NotNull Long modelId,
                                                     HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
            List<SnsPostDraftAtFirstResponse> responses = snsPostDraftService.copyDraft(snsPostDraftId, jobId, modelId, SUBMISSION_MANUSCRIPT);

            return ok.response(responses);
        }

        throw new BCCException("PERMISSION_ERROR");
    }

    @GetMapping("/response-draft-list")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> getResponseDraftList(@RequestParam("jobId") @NotNull Long jobId,
                                                                @RequestParam("modelId") @NotNull Long modelId) {

        List<SnsPostDraftFeedbackDetail> responses = snsPostDraftService.getResponseDraftList(jobId, modelId, SUBMISSION_DRAFT);

        return ok.response(responses);
    }

    @PutMapping("/client-response/resubmit")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> responseAndResubmit(
            @RequestBody @Valid ResponseResubmitDraftForm responseForm, @ModelAttribute("auth") AuthUserDto auth,
            HttpServletRequest request) {

        responseForm.validateForm(request);

        List<SnsPostDraftFeedbackDetail> responses = snsPostDraftService.updateResponseDataDraft(responseForm, SUBMISSION_MANUSCRIPT, auth);

        return ok.response(responses);

    }

    @PutMapping("/client-response/no-resubmit")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> responseAndNoResubmit(
            @RequestBody @Valid ResponseNoResubmitDraftForm responseForm, @ModelAttribute("auth") AuthUserDto auth,
            HttpServletRequest request) {


            responseForm.validateForm(request);

            List<SnsPostDraftFeedbackDetail> responses = snsPostDraftService.updateResponseDataDraft(responseForm, SUBMISSION_MANUSCRIPT, auth);

            return ok.response(responses);

    }

    @PutMapping("/client-response/not-fix")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> responseAndNotFix(
            @RequestBody @Valid ResponseNotFixedForm responseForm, @ModelAttribute("auth") AuthUserDto auth,
            HttpServletRequest request) {


        responseForm.validateForm(request);

        List<SnsPostDraftFeedbackDetail> responses = snsPostDraftService.updateResponseDataDraft(responseForm, SUBMISSION_MANUSCRIPT, auth);

        return ok.response(responses);
    }

    @GetMapping("/update-view")
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> updateView(@RequestParam("snsPostDraftId") @NotNull Long snsPostDraftId,
                                                     @RequestParam("isView") @NotNull Boolean isView,
                                                     HttpServletRequest request) {

        if (roleService.handleRole(request, new String[]{Role.CLIENT, Role.MODEL, Role.ORGANIZER})) {
           snsPostDraftService.updateView(snsPostDraftId, isView);
            return ok.response();
        }

        throw new BCCException("PERMISSION_ERROR");
    }
}
