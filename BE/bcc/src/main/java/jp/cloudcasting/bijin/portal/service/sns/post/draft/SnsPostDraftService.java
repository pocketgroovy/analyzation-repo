package jp.cloudcasting.bijin.portal.service.sns.post.draft;

import com.amazonaws.util.IOUtils;
import com.opencsv.CSVWriter;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.SnsPostDraft;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.enums.sns.post.draft.SnsPostDraftStatus;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.sns.post.draft.SnsPostDraftRepository;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.RoleService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.User.Role;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.ClientDto;
import jp.cloudcasting.bijin.portal.dto.sns.post.draft.DraftResponseDetailDto;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.mapper.SnsPostDraftMapper;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.AdminDraftResponseForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.BaseResponseDraftForm;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.response.*;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.service.message.SendMessageService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static jp.cloudcasting.bijin.portal.ButtonConstants.CONFIRMATION_BUTTON_CLICKED_MESSAGE;
import static jp.cloudcasting.bijin.portal.MessageConstants.CAST_REGISTER_DRAFT;
import static jp.cloudcasting.bijin.portal.MessageConstants.CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CAST_POST_INFO_URL;
import static jp.cloudcasting.bijin.portal.URLConstants.DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL;

@Service
@RequiredArgsConstructor
public class SnsPostDraftService {

    private final SnsPostDraftMapper snsPostDraftMapper;

    private final MailerService mailerService;

    private final MailMessageService mailMessageService;

    private final SnsPostDraftRepository snsPostDraftRepository;

    private final SendMessageService sendMessageService;

    private final ClientRepository clientRepository;

    private final FileService fileService;

    private final RoleService roleService;

    private final JobRepository jobRepository;

    private final UserRepository userRepository;

    private final SubscriberRepository subscriberRepository;

    private final OfferRepository offerRepository;

    private final ModelRepository modelRepository;

    @Autowired
    LineNotify lineNotify;

    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    public List<SnsPostDraftAtFirstResponse> saveAndGetAllAtFirst(Long jobId, Long modelId, String draftName) {

        SnsPostDraft snsPostDraft = snsPostDraftMapper.createDraftAtFirst(jobId, modelId);

        snsPostDraftRepository.save(snsPostDraft);

        List<SnsPostDraft> draftList = snsPostDraftRepository.findAllByJobIdAndModelId(jobId, modelId);

        return snsPostDraftMapper.createDraftListAtFirstResponse(draftList, draftName);
    }

    public List<SnsPostDraftAtFirstResponse> findAllAtFirst(Long jobId, Long modelId, String draftName, HttpServletRequest request, boolean isGetAll) {

        boolean isView = roleService.handleRole(request, Role.MODEL) || (roleService.handleRole(request, Role.ORGANIZER) && isGetAll);
        List<SnsPostDraft> draftList = isView
                ? snsPostDraftRepository.findAllByJobIdAndModelId(jobId, modelId)
                : snsPostDraftRepository.findAllByJobIdAndModelIdAndStatusNot(jobId, modelId, 0);

        return snsPostDraftMapper.createDraftListAtFirstResponse(draftList, draftName);
    }

    public SnsPostDraft findById(Long snsPostDraftId) {

        return snsPostDraftRepository.findById(snsPostDraftId)
                .orElseThrow(() -> new BCCException("Could not find sns post draft with id: " + snsPostDraftId));
    }

    public SnsPostDraftDetailResponse getInfoDetail(Long draftId, Long jobId, Long modelId, String draftName) {

        List<SnsPostDraft> draftList = snsPostDraftRepository.findAllByJobIdAndModelId(jobId, modelId);
        return snsPostDraftMapper.createDraftDetailResponse(draftId, draftList, draftName);
    }

    public void deleteById(Long snsPostDraftId) {

        SnsPostDraft snsPostDraft = this.findById(snsPostDraftId);

        if (snsPostDraft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            snsPostDraftRepository.deleteById(snsPostDraftId);
        }
    }

    @Transactional
    public List<SnsPostDraftAtFirstResponse> registerDraft(Long snsPostDraftId, String draftName)
            throws MessagingException {

        SnsPostDraft draft = this.findById(snsPostDraftId);

        if (draft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            draft.setStatus(SnsPostDraftStatus.REGISTERED_NO_RESPONSE_YET.getValue());
            draft.setSubmittedAt(LocalDateTime.now());

            snsPostDraftRepository.save(draft);

            List<SnsPostDraft> draftList =
                    snsPostDraftRepository.findAllByJobIdAndModelId(
                            draft.getJobId(),
                            draft.getModelId());

            Job job = jobRepository.getOne(draft.getJobId());
            String jobType = job.getJobType() == (byte) 0 ? "JB" : "OF" ;
            if (Objects.nonNull(job.getSnsCheckOptionBeforePosting()) && job.getSnsCheckOptionBeforePosting() == (byte) 1) {
                sendMessageService.sendMessageToClientFromAdmin(
                        draft.getJobId(),
                        draft.getModelId(),
                        String.format(DETAILED_CLIENT_JOB_INFO_SCREEN_4_URL, jobType + BigIntObfuscator.obfuscate(draft.getJobId()), ""),
                        CAST_REGISTER_DRAFT,
                        CONFIRMATION_BUTTON_CLICKED_MESSAGE);
            }
            ClientDto client = clientRepository.getNameAndEmail(draft.getJobId());

            mailerService.sendMail(Crypto.decrypt(client.getEmail()),
                    "お知らせ｜クラウドキャスティング｜事務局から新しいメッセージを受信しました",
                    mailMessageService.makeBodyEmailWhenRegisterSnsPost(client.getName())
            );



            return snsPostDraftMapper.createDraftListAtFirstResponse(draftList, draftName);
        }

        return null;
    }



    public List<SnsPostDraftAtFirstResponse> copyDraft(Long snsPostDraftId, Long jobId, Long modelId, String draftName) {

        SnsPostDraft oldDraft = this.findById(snsPostDraftId);
        SnsPostDraft copyDraft = snsPostDraftMapper.copyDraft(oldDraft);

        snsPostDraftRepository.save(copyDraft);

        List<SnsPostDraft> draftList = snsPostDraftRepository.findAllByJobIdAndModelId(jobId, modelId);

        return snsPostDraftMapper.createDraftListAtFirstResponse(draftList, draftName);
    }

    public List<SnsPostDraftFeedbackDetail> updateResponseDataDraft(BaseResponseDraftForm responseForm, String draftName,
                                                                    AuthUserDto auth) {

        SnsPostDraft draft = this.findById(responseForm.getDraftId());

        snsPostDraftMapper.updateResponseData(draft, responseForm);

        draft.setView(false);

        snsPostDraftRepository.save(draft);

        Job job = jobRepository.getOne(draft.getJobId());

        Long offerId = offerRepository.getId(draft.getJobId(), draft.getModelId());
        Subscriber subscriber = subscriberRepository.findSubscriberByJobIdAndModelId(draft.getJobId(), draft.getModelId());
        User user = userRepository.findById(draft.getModelId()).orElse(null);
        String jobTypeStr = "offer";
        String redirectId =  Objects.nonNull(offerId) ? offerId.toString() : "";
        if(job.getJobType() == (byte) 0){
            jobTypeStr = "job";
            redirectId =  Objects.nonNull(subscriber) ? subscriber.getId().toString() : "";;
        }

        List<DraftResponseDetailDto> draftResponseDetailList =
                snsPostDraftRepository.getDraftResponseDetailList(draft.getJobId(), draft.getModelId());
        sendMessageService.sendMessageToClientReadFromAdmin(draft.getJobId(), draft.getModelId(), CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE);
        sendMessageService.sendMessageToCastFromAdmin(draft.getJobId(), draft.getModelId(), String.format(DETAILED_CAST_POST_INFO_URL, jobTypeStr, redirectId), CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE, CONFIRMATION_BUTTON_CLICKED_MESSAGE );

        //send Line
        Model model = modelRepository.getOne(draft.getModelId());
        if (model.getSns() != null && model.getSns().getLineAccessToken() != null) {
            lineNotify.callEvent(model.getSns().getLineAccessToken(), Constants.Line.LineNotification);
        }

        // Send mail to cast
        try {
            String clientName = auth.getUser().getName();
            String sendTo = Objects.nonNull(user) ? user.getEmail() : null;
            String nickName = (job.getJobType() == (byte) 0) ? subscriber.getNickname() : Objects.nonNull(user) ? user.getName() : "";

            if(!StringUtils.isEmpty(sendTo)) {
                mailerService.sendMail(sendTo, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(nickName, clientName));
            }
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        return snsPostDraftMapper.createFeedbackDraftList(draftResponseDetailList, draftName);
    }

    public List<SnsPostDraftFeedbackDetail> getResponseDraftList(Long jobId, Long modelId, String draftName) {

        List<DraftResponseDetailDto> draftResponseDetailList =
                snsPostDraftRepository.getDraftResponseDetailList(jobId, modelId);

        return snsPostDraftMapper.createFeedbackDraftList(draftResponseDetailList, draftName);
    }

    public void downloadSnsPostDraftCsv(HttpServletResponse response, String jobId) throws Exception {
        List<SnsPostDraftCsv> list = snsPostDraftRepository.downloadSnsPostDraftCsv(jobId);
        downloadSnsPostDraftCsv(response, list);
    }

    private void downloadSnsPostDraftCsv(HttpServletResponse response, List<SnsPostDraftCsv> list) throws Exception {
        File file = new File("data" + System.currentTimeMillis() + ".csv");
        String[] header = {"オファーID","オファー名","社名","キャスト名"
                ,"プロフィールコード","提出日時","返信日時","ステータス","画像1",
                "画像2","画像3","画像4","画像5","画像6","画像7","画像8","画像9","画像10"
                ,"動画","投稿テキスト","備考","修正依頼内容"};
        // create CSVWriter object filewriter object as parameter
        CSVWriter writer;
        OutputStreamWriter o = new OutputStreamWriter(new FileOutputStream(file), "MS932");
        writer = new CSVWriter(o, CSVWriter.DEFAULT_SEPARATOR, CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END);
        writer.writeNext(header);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

        for (SnsPostDraftCsv row : list) {
            String data[] =
                    {Objects.isNull(row.getOfferId()) ? "" : row.getOfferId(),
                            Objects.isNull(row.getOfferName()) ? "" : row.getOfferName(),
                            Objects.isNull(row.getClientName()) ? "" : row.getClientName(),
                            Objects.isNull(row.getCastName()) ? "" : row.getCastName(),
                            Objects.isNull(row.getProfileCode()) ? "" : row.getProfileCode(),
                            Objects.isNull(row.getSubmittedAt()) ? "" : row.getSubmittedAt().format(formatter),
                            Objects.isNull(row.getRepliedAt()) ? "" : row.getRepliedAt().format(formatter),
                            convertToStatusTextAdmin(row.getStatus()),
                            Objects.isNull(row.getImg1()) ? "" : row.getImg1(),
                            Objects.isNull(row.getImg2()) ? "" : row.getImg2(),
                            Objects.isNull(row.getImg3()) ? "" : row.getImg3(),
                            Objects.isNull(row.getImg4()) ? "" : row.getImg4(),
                            Objects.isNull(row.getImg5()) ? "" : row.getImg5(),
                            Objects.isNull(row.getImg6()) ? "" : row.getImg6(),
                            Objects.isNull(row.getImg7()) ? "" : row.getImg7(),
                            Objects.isNull(row.getImg8()) ? "" : row.getImg8(),
                            Objects.isNull(row.getImg9()) ? "" : row.getImg9(),
                            Objects.isNull(row.getImg10()) ? "" : row.getImg10(),
                            Objects.isNull(row.getVideo()) ? "" : row.getVideo(),
                            Objects.isNull(row.getCaption()) ? "" : row.getCaption(),
                            Objects.isNull(row.getNote()) ? "" : row.getNote(),
                            Objects.isNull(row.getEditRequest()) ? "" : row.getEditRequest()};
            writer.writeNext(data);
        }

        writer.close();
        FileInputStream inputStream =  new FileInputStream(file);
        IOUtils.copy(inputStream, response.getOutputStream());
        response.flushBuffer();
        inputStream.close();
        file.delete();
    }

    public SnsPostDraft updateImagesDraft(List<String> isUpdate, List<MultipartFile> images, Long id) {
        SnsPostDraft draft = this.findById(id);
        if (draft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            int imageSize = 0;
            if (Objects.nonNull(images) || images.size() > 0) {
                imageSize = images.size();
            }
            long timestamp = new Date().getTime();
            int updateSize = isUpdate.size() > 10 ? 10 : isUpdate.size();

            for (int i = 0; i < updateSize; i++) {
                if (Objects.nonNull(isUpdate.get(i)) && StringUtils.isNoneBlank(isUpdate.get(i))) {
                    if (imageSize > i) {
                        String fileExtention = fileService.getFileExtension(images.get(i));
                        fileExtention = StringUtils.isNoneBlank(fileExtention) ? fileExtention : isUpdate.get(i);
                        draft.setImage(i + 1, String.format("img%s.%s", i + "" + timestamp, fileExtention));
                        fileService.uploadFileToS3(awsBucketName, images.get(i), "snsdraft/" + id + "/images/" + String.format("img%s.%s", i + "" + timestamp, fileExtention));
                    } else {
                        draft.setImage(i + 1, null);
                        fileService.deleteFileInS3(awsBucketName, "uploaded/snsdraft/" + id + "/images/" + draft.getImage(i + 1));
                    }
                }
            }
            draft = snsPostDraftRepository.save(draft);
        }
        return draft;
    }

    public SnsPostDraft updateVideoDraft(MultipartFile video, String videoUrl, Long id) {
        SnsPostDraft draft = this.findById(id);

        if (draft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            fileService.deleteFolderInS3(awsBucketName, "uploaded/snsdraft/" + id + "/video/");
            if (Objects.nonNull(video)) {
                draft.setVideoType(true);
                String videoType = fileService.getFileExtension(video);
                String videoName = video.getOriginalFilename();
                if(Objects.nonNull(videoType)){
                    String videoUrlUpload = "snsdraft/" + id + "/video/" + videoName;
                    draft.setVideoUrl("/uploaded/" + videoUrlUpload);
                    fileService.uploadFileToS3(awsBucketName, video,  videoUrlUpload);
                }
            } else {
                draft.setVideoType(false);
                draft.setVideoUrl(videoUrl);
            }
        }
        draft = snsPostDraftRepository.save(draft);
        return draft;
    }

    public void updateCaptionDraft(String caption, Long id) {
        SnsPostDraft draft = this.findById(id);
        if (draft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            draft.setCaption(caption);
            snsPostDraftRepository.save(draft);
        }
    }

    /**
     * Create or edit note in draft
     * @param note
     * @param id Post draft ID
     */
    public void updateNoteDraft(String note, Long id) {
        SnsPostDraft draft = this.findById(id);
        if (draft.getStatus().equals(SnsPostDraftStatus.UNREGISTERED.getValue())) {
            draft.setNote(note);
            snsPostDraftRepository.save(draft);
        }
    }

    public Page<SnsPostDraftSearchResponse> getSnsPostDraftSearch(SnsPostDraftSearchRequest request){
        return snsPostDraftRepository.searchSnsPostDraft(request);
    }

    public int getDraftCountForAdmin(){
        return snsPostDraftRepository.getDraftCountForAdmin();

    }

    public void saveAdminEditRequest(AdminDraftResponseForm form) throws MessagingException {
        SnsPostDraft draft = this.findById((long)form.getDraftId());
        draft.setEditRequest(form.getEditRequest());
        draft.setStatus(form.getStatus());
        draft.setRepliedAt(LocalDateTime.now());
        draft.setRequestStartTime(form.getRequestStartTime().toLocalDateTime());
        draft.setRequestEndTime(form.getRequestEndTime().toLocalDateTime());
        snsPostDraftRepository.saveAndFlush(draft);
        Job job = jobRepository.getOne(draft.getJobId());
        Long offerId = offerRepository.getId(job.getId(), draft.getModelId());
        Long subscriberId = subscriberRepository.getId(job.getId(), draft.getModelId());
        String jobTypeStr = "offer";
        String redirectId = Objects.nonNull(offerId) ? offerId.toString() : "";
        if(job.getJobType() == (byte) 0){
            jobTypeStr = "job";
            redirectId = Objects.nonNull(subscriberId) ? subscriberId.toString() : "";
        }
        User userClient = userRepository.getUserClientByJobId(job.getId());
        User userModel = userRepository.getOne(draft.getModelId());

        sendMessageService.sendMessageToClientReadFromAdmin(draft.getJobId(), draft.getModelId(), CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE);
        sendMessageService.sendMessageToCastFromAdmin(draft.getJobId(), draft.getModelId(), String.format(DETAILED_CAST_POST_INFO_URL, jobTypeStr, redirectId), CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE, CONFIRMATION_BUTTON_CLICKED_MESSAGE);

        //line message for cast
        Model model = modelRepository.getOne(draft.getModelId());
        if (model.getSns() != null && model.getSns().getLineAccessToken() != null) {
            lineNotify.callEvent(model.getSns().getLineAccessToken(), Constants.Line.LineNotification);
        }

        //send mail
        mailerService.sendMail(userModel.getEmail(), Constants.Mail.SUBJECT, mailMessageService.getClientMessage(userModel.getName(), userClient.getName()));

    }

    public void updateView(Long draftId, Boolean isView) {
        snsPostDraftRepository.updateView(draftId, (byte) (isView ? 1 : 0));
    }

    public String convertToStatusTextAdmin(int stt){
        String[] sttArr = new String[]{"未回答","確認完了","修正依頼（再提出）","修正依頼（再提出不要）"};
        if (stt < 5 && stt >= 0){
            return sttArr[stt - 1];
        }
        return "";


    }
}
