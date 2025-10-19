package jp.cloudcasting.bijin.portal.model.sns.post.draft.mapper;

import jp.cloudcasting.bijin.common.entity.SnsPostDraft;
import jp.cloudcasting.bijin.common.enums.sns.post.draft.SnsPostDraftStatus;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.service.sns.post.SnsPostService;
import jp.cloudcasting.bijin.portal.dto.sns.post.draft.DraftResponseDetailDto;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.BaseResponseDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseNoResubmitDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseNotFixedForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.ResponseResubmitDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftAtFirstResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftDetailResponse;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.SnsPostDraftFeedbackDetail;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.IntStream;

@Component
public class SnsPostDraftMapper {

    public SnsPostDraft createDraftAtFirst(Long jobId, Long modelId) {
        return SnsPostDraft.builder()
                .jobId(jobId)
                .modelId(modelId)
                .status(SnsPostDraftStatus.UNREGISTERED.getValue())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public void updateResponseData(SnsPostDraft draft, BaseResponseDraftForm responseForm) {

        if (responseForm instanceof ResponseResubmitDraftForm) {
            ResponseResubmitDraftForm form = (ResponseResubmitDraftForm) responseForm;
            draft.setStatus(SnsPostDraftStatus.RESPONDED_NEEDS_FIX_AND_RESUBMIT.getValue());
            draft.setEditRequest(form.getContentEditRequest());
            draft.setRequestStartTime(form.getRequestStartTime());
            draft.setRequestEndTime(form.getRequestEndTime());
        } else if (responseForm instanceof ResponseNoResubmitDraftForm) {
            ResponseNoResubmitDraftForm form = (ResponseNoResubmitDraftForm) responseForm;
            draft.setStatus(SnsPostDraftStatus.RESPONDED_NEEDS_FIX_AND_NO_RESUBMIT.getValue());
            draft.setEditRequest(form.getContentEditRequest());
            draft.setRequestStartTime(form.getRequestStartTime());
            draft.setRequestEndTime(form.getRequestEndTime());
        } else if (responseForm instanceof ResponseNotFixedForm) {
            ResponseNotFixedForm form = (ResponseNotFixedForm) responseForm;
            draft.setStatus(SnsPostDraftStatus.RESPONDED_NO_NEEDS_FIX.getValue());
            draft.setRequestStartTime(form.getRequestStartTime());
            draft.setRequestEndTime(form.getRequestEndTime());
        }
        draft.setRepliedAt(LocalDateTime.now());
    }

    public List<SnsPostDraftAtFirstResponse> createDraftListAtFirstResponse(List<SnsPostDraft> snsPostDraftList, String draftName) {

        List<SnsPostDraftAtFirstResponse> responses = new ArrayList<>();

        for (int i = 0; i < snsPostDraftList.size(); i++) {
            SnsPostDraftAtFirstResponse response = SnsPostDraftAtFirstResponse.builder()
                    .snsPostDraftId(snsPostDraftList.get(i).getId())
                    .jobId(snsPostDraftList.get(i).getJobId())
                    .modelId(snsPostDraftList.get(i).getModelId())
                    .name(this.makeDraftName(i, draftName))
                    .status(snsPostDraftList.get(i).getStatus())
                    .isView(snsPostDraftList.get(i).isView())
                    .build();

            responses.add(response);
        }

        return responses;
    }

    public SnsPostDraftDetailResponse createDraftDetailResponse(Long draftId, List<SnsPostDraft> draftList, String draftName) {

        SnsPostDraft snsPostDraft = draftList.stream()
                .filter(draft -> draft.getId().equals(draftId))
                .findFirst()
                .orElseThrow(() -> new BCCException("Could not find sns post draft with id: " + draftId));

        int draftIndex = IntStream.range(0, draftList.size())
                .filter(i -> draftList.get(i).getId().equals(draftId))
                .findFirst()
                .orElseThrow(() -> new BCCException("Could not find sns post draft with id: " + draftId));

        List<String> imageListResponse = new ArrayList<>();
        List<String> imageList = new ArrayList<>();
        imageList.add(snsPostDraft.getImg1());
        imageList.add(snsPostDraft.getImg2());
        imageList.add(snsPostDraft.getImg3());
        imageList.add(snsPostDraft.getImg4());
        imageList.add(snsPostDraft.getImg5());
        imageList.add(snsPostDraft.getImg6());
        imageList.add(snsPostDraft.getImg7());
        imageList.add(snsPostDraft.getImg8());
        imageList.add(snsPostDraft.getImg9());
        imageList.add(snsPostDraft.getImg10());

        for (String s : imageList) {
            if (StringUtils.isBlank(s)) {
                break;
            }
            imageListResponse.add(s);
        }

        SnsPostDraftDetailResponse.SnsPostDraftDetailResponseBuilder response = SnsPostDraftDetailResponse.builder()
                .snsPostDraftId(snsPostDraft.getId())
                .name(this.makeDraftName(draftIndex, draftName))
                .jobId(snsPostDraft.getJobId())
                .modelId(snsPostDraft.getModelId())
                .status(snsPostDraft.getStatus())
                .caption(snsPostDraft.getCaption())
                .note(snsPostDraft.getNote())
                .imageList(imageListResponse)
                .editRequest(snsPostDraft.getEditRequest())
                .submittedAt(snsPostDraft.getSubmittedAt())
                .requestStartTime(snsPostDraft.getRequestStartTime())
                .requestEndTime(snsPostDraft.getRequestEndTime())
                .repliedAt(snsPostDraft.getRepliedAt())
                .videoUrl(snsPostDraft.getVideoUrl())
                .videoType(snsPostDraft.getVideoType())
                .isView(snsPostDraft.isView())
                ;

        return response.build();
    }

    public SnsPostDraft copyDraft(SnsPostDraft oldDraft) {

        return SnsPostDraft.builder()
                .jobId(oldDraft.getJobId())
                .modelId(oldDraft.getModelId())
                .caption(oldDraft.getCaption())
                .note(oldDraft.getNote())
                .status(SnsPostDraftStatus.UNREGISTERED.getValue())
                .createdAt(LocalDateTime.now())
                .view(oldDraft.isView())
                .build();
    }

    public List<SnsPostDraftFeedbackDetail> createFeedbackDraftList(
            List<DraftResponseDetailDto> draftResponseDetailList, String draftName) {

        List<SnsPostDraftFeedbackDetail> response = new ArrayList<>();

        if (Objects.isNull(draftResponseDetailList)) {
            return Collections.emptyList();
        } else {
            for (int i = 0; i < draftResponseDetailList.size(); i++) {
                DraftResponseDetailDto dto = draftResponseDetailList.get(i);

                List<String> imageListResponse = new ArrayList<>();
                List<String> imageList = new ArrayList<>();
                imageList.add(dto.getImg1());
                imageList.add(dto.getImg2());
                imageList.add(dto.getImg3());
                imageList.add(dto.getImg4());
                imageList.add(dto.getImg5());
                imageList.add(dto.getImg6());
                imageList.add(dto.getImg7());
                imageList.add(dto.getImg8());
                imageList.add(dto.getImg9());
                imageList.add(dto.getImg10());

                for (String s : imageList) {
                    if (StringUtils.isBlank(s)) {
                        break;
                    }
                    imageListResponse.add(s);
                }

                SnsPostDraftFeedbackDetail draft = SnsPostDraftFeedbackDetail.builder()
                        .snsPostDraftId(dto.getSnsPostDraftId())
                        .name(this.makeDraftName(i, draftName))
                        .jobId(dto.getJobId())
                        .modelId(dto.getModelId())
                        .status(dto.getStatus())
                        .caption(dto.getCaption())
                        .note(dto.getNote())
                        .videoUrl(dto.getVideoUrl())
                        .videoType(dto.getVideoType())
                        .imageList(imageListResponse)
                        .contentEditRequest(dto.getEditRequest())
                        .requestStartTime(dto.getRequestStartTime())
                        .requestEndTime(dto.getRequestEndTime())
                        .isView(dto.isView())
                        .build();

                response.add(draft);
            }
        }

        return response;
    }

    private String makeDraftName(int index, String draftName) {
        SnsPostService snsPostService = new SnsPostService();
        return draftName + "（" + snsPostService.getNumberFullWidth(index) + "）";
    }
}
