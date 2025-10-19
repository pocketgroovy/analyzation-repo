package jp.cloudcasting.bijin.portal.controller.api;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.GenreTagCommon;
import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.common.entity.CastRecommend;
import jp.cloudcasting.bijin.common.entity.ClientForCastRecommend;
import jp.cloudcasting.bijin.common.entity.ClientSimple;
import jp.cloudcasting.bijin.common.entity.CommonMessage;
import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.IncreaseRemuneration;
import jp.cloudcasting.bijin.common.entity.Job;
import jp.cloudcasting.bijin.common.entity.JobForCastRecommend;
import jp.cloudcasting.bijin.common.entity.Message;
import jp.cloudcasting.bijin.common.entity.MessageLight;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.ModelRecommend;
import jp.cloudcasting.bijin.common.entity.Offer;
import jp.cloudcasting.bijin.common.entity.OfferForMultipleMessage;
import jp.cloudcasting.bijin.common.entity.OfferItem;
import jp.cloudcasting.bijin.common.entity.OfferType;
import jp.cloudcasting.bijin.common.entity.Report;
import jp.cloudcasting.bijin.common.entity.Subscriber;
import jp.cloudcasting.bijin.common.entity.SubscriberForMultipleMessage;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.enterprise.CastSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.ClientSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAccessToken;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTags;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTemplates;
import jp.cloudcasting.bijin.common.enums.message.OfferStatus;
import jp.cloudcasting.bijin.common.enums.message.SubscriberStatus;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.exception.InvalidDateTimeException;
import jp.cloudcasting.bijin.common.repository.AllianceCustomRepository;
import jp.cloudcasting.bijin.common.repository.AllianceRepository;
import jp.cloudcasting.bijin.common.repository.ExtendWebsiteRepository;
import jp.cloudcasting.bijin.common.repository.SubscriberRepository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseAccessTokensRepository;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.MailToSendService;
import jp.cloudcasting.bijin.common.service.SendMailToAddress;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;
import jp.cloudcasting.bijin.portal.controller.web.BijinEnterpriseController;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.JobDateDTO;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseClientJobListDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCopyrightAgreementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseDoneOfferDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseEntryCastRecommendSelectDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseEntryCastSelectDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseJobHistoryForCastDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseJobSubscriberLimitDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseModelProfileDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseModelTagDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseNotificationSettingDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseOfferDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterprisePossibleOfferDto;
import jp.cloudcasting.bijin.portal.exception.InvalidRequestException;
import jp.cloudcasting.bijin.portal.form.AddFeeForm;
import jp.cloudcasting.bijin.portal.form.AddOfferRejectForm;
import jp.cloudcasting.bijin.portal.form.CastRecommendForm;
import jp.cloudcasting.bijin.portal.form.CheckSubscriberForm;
import jp.cloudcasting.bijin.portal.form.CreateCastForm;
import jp.cloudcasting.bijin.portal.form.CreateEnterpriseMessageForm;
import jp.cloudcasting.bijin.portal.form.CreateEnterpriseMultipleMessageForm;
import jp.cloudcasting.bijin.portal.form.CreateMessageForm;
import jp.cloudcasting.bijin.portal.form.CreateOfferDraftForm;
import jp.cloudcasting.bijin.portal.form.CreateOfferForm;
import jp.cloudcasting.bijin.portal.form.CreateReportForm;
import jp.cloudcasting.bijin.portal.form.CreateSubscriberForm;
import jp.cloudcasting.bijin.portal.form.CreditCardForm;
import jp.cloudcasting.bijin.portal.form.DraftSaveJobForm;
import jp.cloudcasting.bijin.portal.form.EditCastForm;
import jp.cloudcasting.bijin.portal.form.EditJobForm;
import jp.cloudcasting.bijin.portal.form.EditOfferForm;
import jp.cloudcasting.bijin.portal.form.EditSkillForm;
import jp.cloudcasting.bijin.portal.form.EditSubscriberForm;
import jp.cloudcasting.bijin.portal.form.EnterpriseJobsTagsForm;
import jp.cloudcasting.bijin.portal.form.enterprise.EditEnterpriseNotificationSettingForm;
import jp.cloudcasting.bijin.portal.form.enterprise.EditEnterpriseProductionForm;
import jp.cloudcasting.bijin.portal.form.enterprise.RegistPageCastForm;
import jp.cloudcasting.bijin.portal.form.enterprise.RegistPageClientForm;
import jp.cloudcasting.bijin.portal.form.enterprise.RequestEnterpriseProductionForm;
import jp.cloudcasting.bijin.portal.form.enterprise.TagForm;
import jp.cloudcasting.bijin.portal.form.enterprise.TemplateForm;
import jp.cloudcasting.bijin.portal.helper.CastHelper;
import jp.cloudcasting.bijin.portal.helper.DateHelper;
import jp.cloudcasting.bijin.portal.helper.enterprise.SummaryHelper;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseCastRecommendService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.thread.MailThread;
import jp.cloudcasting.bijin.portal.thread.OfferMailThread;
import jp.cloudcasting.bijin.portal.thread.enterprise.EnterpriseCastMessageThread;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.CsvReaderUtil;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.config.web.UserId;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * オーガナイザー REST API コントローラ
 */
@RestController
@RequestMapping("enterprise/api")
@Transactional(readOnly = true)
public class BijinEnterpriseRestController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BijinEnterpriseRestController.class);

    private static String[] IMAGE_NAMES = {"mainImg", "img1", "img2", "img3", "picture1", "picture2"};
    private static String[] IMAGE_NAMES2 = {"img"};
    private static String[] IMAGE_NAMES3 = {"icon", "identification1","identification2","identification3","identification4"};
    private static String[] ENTRY_IMAGE_NAMES = {"picture1", "picture2"};
    private static String[] IMAGE_NAMES4 = {"castPanelImg"};
    private static String[] IMAGE_NAMES5 = {"clientLogoImg", "clientBackgroundImg", "clientAboutImg1", "clientAboutImg2"};
    private static String IMAGE_UPLOAD_DIRECTORY = "job";
    private static String IMAGE_UPLOAD_DIRECTORY2 = "message";
    private static String IMAGE_UPLOAD_DIRECTORY3 = "client";
    private static String IMAGE_UPLOAD_DIRECTORY4 = "castlist";
    private static String IMAGE_UPLOAD_DIRECTORY5 = "cast_recommend";
    private static String SUBSCRIBER_IMAGE_UPLOAD_DIRECTORY = "subscriber";
    private static String MESSAGE_SEND = "新しいメッセージを受信しました。" + "ログインして「メッセージ」をご確認ください。" + "メッセージ内容によっては返信が必要な場合があります。"
            + "その際は＜至急ご返信＞をお願いします。" + "https://cloudcasting.jp/cast/login-form";
    private static String STATUS_UPDATE = "【CLOUDCASTING】応募結果が更新されました。CLOUDCASTINGにログインして「あなたのお仕事履歴」「メッセージ」をご確認ください。";
    private static String STATUS_UPDATE_UNDERREVIEW = "応募結果が【検討中】になりました。" + "「あなたのお仕事履歴」「メッセージ」をご確認ください。"
            + "https://cloudcasting.jp/cast/login-form";
    private static String[] ENTRY_MOVIE_NAME = {"movie"};

    // cast
    private static String[] CAST_IMAGE_NAMES = {"bmsImageHash1", "image2", "image3", "image4"};
    private static String CAST_IMAGE_DIRECTORY = "model";

    // message
    private static String[] COMMON_MESSAGE_IMAGE_NAMES = {"attached"};
    private static String COMMON_MESSAGE_UPLOAD_DIRECTORY = "common-message";


    private static final String HEADER =
    "---------------------------------------------------------------------\n"
            + "本メールはアカウント変更申請への自動返信です。\n"
            + "---------------------------------------------------------------------\n"
            + "\n"
            + "この度はアカウント変更申請ありがとうございました。\n"
            + "１～２営業日以内でご連絡致しますので、暫くお待ち下さい。\n"
            + "ご不明な点、送信内容に誤りなどございましたら、下記連絡先まで直接\n"
            + "お問い合わせください。\n";

    private static final String FOOTER =
    "******************************************\n"
            + "CLOUDCASTING事務局\n"
            + "平日10：00～19：00（土日祝日休み）\n"
            + "client-support@cloudcasting.jp\n"
            + "\n"
            + "BIJIN&Co.株式会社\n"
            + Constants.CompanyDetail.ADDRESS
            + "https://www.bijin-co.jp/\n"
            + "******************************************";

    @Value("${server.name}")
    private String serverName;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    FileService fileService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    SummaryHelper summaryHelper;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    EnterpriseAccessTokensRepository enterpriseAccessTokensRepository;

    @Autowired
    SubscriberRepository subscriberRepository;

    // 60秒以上使用されていないスレッドは廃棄する
    ExecutorService executor = Executors.newCachedThreadPool();

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    EnterpriseCastRecommendService enterpriseCastRecommendService;

    @Autowired
    ExtendWebsiteRepository extendWebsiteRepository;

    @Autowired
    AutoMessageOfferService autoMessageOfferService;

    @Autowired
    UserService userService;

    @Autowired
    MailToSendService mailToSendService;

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    CciProperties cciProperties;

    @Autowired
    CastHelper castHelper;

    @Autowired
    OperationDetailService operationDetailService;

    @Autowired
    SendMailToAddress sendMailToAddress;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    /***********************************************************************
     * オファー管理
     ***********************************************************************/

    /**
     * 案件一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Page<EnterpriseClientJobListDto> getJobsWithSubscribersPageByClient(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> requestNum,
            @RequestParam Optional<Byte> jobType,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<Byte> searchType,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
    	/** 呼び先変更
    	 * 掲載前：approbalStatusが承認済以外
    	 * 掲載中：承認済みで募集終了前のもの(募集前の案件も含む)
    	 * 掲載終了：募集終了
    	 */
        return databaseService.getEnterpriseJobsPage(auth.getUser().getId(), pageNumber, pageSize, requestNum.orElse(null), sortColumn.orElse(null), order.orElse(null), searchValue.orElse(null), searchType.orElse(null), jobType.orElse(null));
    }

    @RequestMapping(value = "/job/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public JobDto getJob(@PathVariable long id, @ModelAttribute("auth") AuthUserDto aut) {
        Job job = databaseService.getJob(id);
        JobDto jobDto = new JobDto(job);
        return jobDto;
    }

    /**
     * 案件下書き保存
     * @param job 案件フォーム
     * @return 下書き保存案件
     */
    @RequestMapping(value = "/job/draft", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto draftSaveJob(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart(value="tag", required = false) EnterpriseJobsTagsForm[] enterpriseJobsTagsForm,
            @RequestPart("job") @Valid DraftSaveJobForm job,
            @RequestParam(required = false) Boolean isSavedDraft,
            BindingResult errResult,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }
        if(job.getCopyId() != null){
            Job entity = databaseService.getJob(job.getCopyId());

            if(entity.getMainImg() != null && fileService.getFileExtension(files.get(0)) == null){
                files.set(0, getCopyFile(job.getCopyId(), entity.getMainImg()));
            }
            if(!"delete".equals(job.getImg1()) && entity.getImg1() != null && fileService.getFileExtension(files.get(1)) == null){
                files.set(1, getCopyFile(job.getCopyId(), entity.getImg1()));
            }
            if(!"delete".equals(job.getImg2()) && entity.getImg2() != null && fileService.getFileExtension(files.get(2)) == null){
                files.set(2, getCopyFile(job.getCopyId(), entity.getImg2()));
            }
            if(!"delete".equals(job.getImg3()) && entity.getImg3() != null && fileService.getFileExtension(files.get(3)) == null){
                files.set(3, getCopyFile(job.getCopyId(), entity.getImg3()));
            }
        }

        Date dateDefault = new Date();
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, job);
        job.setMainImg(fileService.addTimeStampToImageName(job.getMainImg(), dateDefault));
        job.setImg1(fileService.addTimeStampToImageName(job.getImg1(), dateDefault));
        job.setImg2(fileService.addTimeStampToImageName(job.getImg2(), dateDefault));
        job.setImg3(fileService.addTimeStampToImageName(job.getImg3(), dateDefault));
        final JobDto dto = databaseService.jobDraftSave(job, auth.getUser().getId());

        if (dto.getRecruitmentStartDatetime() != null) {
            dto.setRecruitmentStartDatetime(DateUtils.setHours(dto.getRecruitmentStartDatetime(), 0));
            dto.setRecruitmentStartDatetime(DateUtils.setMinutes(dto.getRecruitmentStartDatetime(), 0));
        }
        if (dto.getRecruitmentEndDatetime() != null) {
            dto.setRecruitmentEndDatetime(DateUtils.setHours(dto.getRecruitmentEndDatetime(), 0));
            dto.setRecruitmentEndDatetime(DateUtils.setMinutes(dto.getRecruitmentEndDatetime(), 0));
        }
        if (dto.getWorkStartDatetime() != null) {
            dto.setWorkStartDatetime(DateUtils.setHours(dto.getWorkStartDatetime(), 0));
            dto.setWorkStartDatetime(DateUtils.setMinutes(dto.getWorkStartDatetime(), 0));
        }
        if (dto.getSelectionAnnouncement() != null) {
            dto.setSelectionAnnouncement(DateUtils.setHours(dto.getSelectionAnnouncement(), 0));
            dto.setSelectionAnnouncement(DateUtils.setMinutes(dto.getSelectionAnnouncement(), 0));
        }

        if (isSavedDraft != null && isSavedDraft == false) {
            if (dto.getWorkStartDatetime() != null && dto.getRecruitmentEndDatetime() != null && dto.getRecruitmentStartDatetime() != null) {
                if (dto.getRecruitmentStartDatetime().after(dto.getWorkStartDatetime()) || dto.getRecruitmentStartDatetime().equals(dto.getWorkStartDatetime())) {
                    throw new InvalidDateTimeException("公開日時は稼働開始日より前の日時を設定してください。");
                }
                if (dto.getRecruitmentEndDatetime().after(dto.getWorkStartDatetime()) || dto.getRecruitmentEndDatetime().equals(dto.getWorkStartDatetime())) {
                    throw new InvalidDateTimeException("締切日時は稼働開始日より前の日時を設定してください。");
                }
            }
            if (dto.getSelectionAnnouncement() != null && dto.getRecruitmentEndDatetime() != null && dto.getWorkStartDatetime() != null) {
                if (dto.getSelectionAnnouncement().before(dto.getRecruitmentEndDatetime())) {
                    throw new InvalidDateTimeException("選考結果発表日は締切日時より後の日時を設定してください。");
                }
                if (dto.getSelectionAnnouncement().after(dto.getWorkStartDatetime()) || dto.getSelectionAnnouncement().equals(dto.getWorkStartDatetime())) {
                    throw new InvalidDateTimeException("選考結果発表日は稼働開始日より前の日付を設定してください。");
                }
            }
        }




        if (enterpriseJobsTagsForm != null) {
            // EPタグ
            enterpriseDatabaseService.jobsTagsSave(dto.getId(), enterpriseJobsTagsForm);
        }

        final String jobToken = BigIntObfuscator.obfuscate(dto.getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.deleteOldFileInS3(awsBucketName, directory + key);
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + fileService.addTimeStampToImageName(key, dateDefault));
            executor.execute(() -> {
                String requestUrl = "https://" + serverName + "/uploaded/" + IMAGE_UPLOAD_DIRECTORY + "/" + jobToken + "/" + fileService.addTimeStampToImageName(key, dateDefault) ;
                fileService.resizeImageJobLambda(requestUrl);
            });

        }
        return dto;
    }

    /**
     * 案件編集
     * 
     * @param id  案件ID
     * @param job 案件フォーム
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editJob(@PathVariable long id, @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid EditJobForm job, @ModelAttribute("auth") AuthUserDto auth) throws IOException, MessagingException {
        job.setApprovalStatus((byte) 1);
        job.setId(id);

        boolean isSendEmailToClient = false;
        OfferItem offerItem = databaseService.getOfferItem(id);
        if(offerItem != null) isSendEmailToClient = true;

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES,
                job);
        final JobDto dto = databaseService.editJob(job, auth.getUser().getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        // メール通知
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "申請完了｜クラウドキャスティング｜募集オファー申請が完了しました";
        // 案件新規作成の場合のみメール送信
        if(isSendEmailToClient){
            if(typeId == 8)
            {
                // Agentの場合
                mailerService.sendMail(auth.getUser().getEmail(),
                                    mailTitle, 
                                    mailMessageService.requestNewJobAgentMessage(
                                        auth.getUser().getName(),
                                        dto.getJobName()
                                    ));
            }
            else if(typeId == 3){
                // プロダクションの場合
                mailerService.sendMail(auth.getUser().getEmail(),
                                    mailTitle, 
                                    mailMessageService.requestNewJobProductionMessage(
                                        auth.getUser().getName(),
                                        dto.getJobName()
                                    ));
            }
        }

        return dto;
    }


    /**
     * 指名オファー下書き作成/編集
     * 
     * @param offer タレントオファーフォーム
     * @return 登録済タレントオファー
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/offer/draft", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto createCastOfferDraft(@RequestPart("offer") @Valid CreateOfferDraftForm offer,
            @RequestPart("file") List<MultipartFile> files, BindingResult errResult,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }

        List<Long> castIdList = new ArrayList<Long>();
        for(long i : offer.getCastIds()) {
            castIdList.add(i);
        }

        if(offer.getCopyId() != null){
            Job entity = databaseService.getJob(offer.getCopyId());
            if(entity.getMainImg() != null && fileService.getFileExtension(files.get(0)) == null){
                files.set(0, getCopyFile(offer.getCopyId(), entity.getMainImg()));
            }
            if(!"delete".equals(offer.getImg1()) && entity.getImg1() != null && fileService.getFileExtension(files.get(1)) == null){
                files.set(1, getCopyFile(offer.getCopyId(), entity.getImg1()));
            }
            if(!"delete".equals(offer.getImg2()) && entity.getImg2() != null && fileService.getFileExtension(files.get(2)) == null){
                files.set(2, getCopyFile(offer.getCopyId(), entity.getImg2()));
            }
            if(!"delete".equals(offer.getImg3()) && entity.getImg3() != null && fileService.getFileExtension(files.get(3)) == null){
                files.set(3, getCopyFile(offer.getCopyId(), entity.getImg3()));
            }
        }
        Date dateDefault = new Date();
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, offer);
        offer.setMainImg(fileService.addTimeStampToImageName(offer.getMainImg(), dateDefault));
        offer.setImg1(fileService.addTimeStampToImageName(offer.getImg1(), dateDefault));
        offer.setImg2(fileService.addTimeStampToImageName(offer.getImg2(), dateDefault));
        offer.setImg3(fileService.addTimeStampToImageName(offer.getImg3(), dateDefault));
        JobDto dto = null;
        if(offer.getCopyId() == null){
            dto = databaseService.addCastOffer(offer, auth.getUser().getId(), castIdList);
        }else{
            dto = databaseService.EditCastOffer(offer.getCopyId(), offer, auth.getUser().getId());
        }
        final String jobToken = BigIntObfuscator.obfuscate(dto.getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.deleteOldFileInS3(awsBucketName, directory + key);
            executor.execute(() -> {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + fileService.addTimeStampToImageName(key, dateDefault));
                String requestUrl = "https://" + serverName + "/uploaded/" + IMAGE_UPLOAD_DIRECTORY + "/" + jobToken + "/" + fileService.addTimeStampToImageName(key, dateDefault) ;
                fileService.resizeImageJobLambda(requestUrl);
            });

        }

        return dto;

    }

    /**
     * 指名オファー新規作成/編集
     * 
     * @param offer タレントオファーフォーム
     * @return 登録済タレントオファー
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/offer/cast", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto createCastOffer(
    	    @RequestPart("offer") @Valid CreateOfferForm offer,
    	    @RequestPart("file") List<MultipartFile> files,
            BindingResult errResult,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }

    	List<Long> castIdList = new ArrayList<Long>();
    	for(long i : offer.getCastIds()) {
    		castIdList.add(i);
    	}

        if(offer.getCopyId() != null){
            Job entity = databaseService.getJob(offer.getCopyId());
            if(fileService.getFileExtension(files.get(0)) == null){
                files.set(0, getCopyFile(offer.getCopyId(), entity.getMainImg()));
            }
            if(!"delete".equals(offer.getImg1()) && entity.getImg1() != null && fileService.getFileExtension(files.get(1)) == null){
                files.set(1, getCopyFile(offer.getCopyId(), entity.getImg1()));
            }
            if(!"delete".equals(offer.getImg2()) && entity.getImg2() != null && fileService.getFileExtension(files.get(2)) == null){
                files.set(2, getCopyFile(offer.getCopyId(), entity.getImg2()));
            }
            if(!"delete".equals(offer.getImg3()) && entity.getImg3() != null && fileService.getFileExtension(files.get(3)) == null){
                files.set(3, getCopyFile(offer.getCopyId(), entity.getImg3()));
            }
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, offer);
        JobDto dto = null;
        Date dateDefault = new Date();
        offer.setMainImg(fileService.addTimeStampToImageName(offer.getMainImg(), dateDefault));
        offer.setImg1(fileService.addTimeStampToImageName(offer.getImg1(), dateDefault));
        offer.setImg2(fileService.addTimeStampToImageName(offer.getImg2(), dateDefault));
        offer.setImg3(fileService.addTimeStampToImageName(offer.getImg3(), dateDefault));
        if(offer.getCopyId() == null){
            dto = databaseService.addCastOffer(offer, auth.getUser().getId(), castIdList);
        }else{
            dto = databaseService.updateDraftOffer(offer.getCopyId(), offer, auth.getUser().getId());
        }
        final String jobToken = BigIntObfuscator.obfuscate(dto.getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.deleteOldFileInS3(awsBucketName, directory + key);
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + fileService.addTimeStampToImageName(key, dateDefault));
            executor.execute(() -> {
                String requestUrl = "https://" + serverName + "/uploaded/" + IMAGE_UPLOAD_DIRECTORY + "/" + jobToken + "/" + fileService.addTimeStampToImageName(key, dateDefault) ;
                fileService.resizeImageJobLambda(requestUrl);
            });

        }

        // メール通知
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "申請完了｜クラウドキャスティング｜指名オファー申請が完了しました";
        // 案件新規作成の場合のみメール送信
        // 現時点は「新規作成」として使用されている。今後「編集」として使用する場合は、「新規作成」「編集」の判別ロジックの作成必要
        if(typeId == 8)
        {
            // Agentの場合
            mailerService.sendMail(auth.getUser().getEmail(),
                                mailTitle, 
                                mailMessageService.requestNewJobAgentMessage(
                                    auth.getUser().getName(),
                                    dto.getJobName()
                                ));
        }
        else if(typeId == 3){
            // プロダクションの場合
            mailerService.sendMail(auth.getUser().getEmail(),
                                mailTitle, 
                                mailMessageService.requestNewJobProductionMessage(
                                    auth.getUser().getName(),
                                    dto.getJobName()
                                ));
        }

        return dto;

    }

    /**
     * オファー編集
     * 
     * @param id    オファーID
     * @param offer オファーフォーム
     * @return 登録済オファー
     */
    @RequestMapping(value = "/offer/cast/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editCastOffer(@PathVariable long id, @RequestBody @Valid EditOfferForm offer,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        final JobDto dto = databaseService.EditCastOffer(id, offer, auth.getUser().getId());

        return dto;
    }

    /**
     * 通知設定編集
     * @param form 通知設定フォーム
     * @return 登録済通知設定結果
     */
    @RequestMapping(value = "/notification", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean editEnterpriseNotificationSetting(
        @RequestPart("form") EditEnterpriseNotificationSettingForm form,
        @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        boolean result = enterpriseDatabaseService.editEnterpriseNotificationSetting(form);

        return result;
    }


    /**
     * 過去オファー一覧ページ取得
     * 
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/past/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ClientJobListDto> getJobsPastOfferPage(@PathVariable int pageNumber, @PathVariable int pageSize,
            @RequestParam Optional<Long> clientId, @RequestParam Optional<Byte> searchColumn,
            @RequestParam Optional<String> searchValue, @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getJobsPastOfferPage(pageNumber, pageSize, clientId.orElse(null),
                searchColumn.orElse(null), searchValue.orElse(null));
    }

    /**
     * 過去オファーをコピー
     * 
     * @param id 案件ID
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/past/copy/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto copyJobsPastOffer(@PathVariable long id, @RequestParam("kind") byte kind,
            @RequestParam(value = "modelIds", required = false) String modelIds,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        JobDto dto = databaseService.copyJobsPast(id, kind, modelIds, auth.getUser().getId());
        return dto;
    }

    /**
     * 案件詳細
     */
    @RequestMapping(value = "jobDetail/{jobToken}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public HashMap getJobDetail(Model model, @PathVariable String jobToken, @ModelAttribute("auth") AuthUserDto auth) {
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        Job entity = databaseService.getJob(jobId);
        JobDto job = new JobDto(entity);
        // オファーアイテム取得
        OfferItemDto offer = null;
        if (entity.getOfferItem() != null)
            offer = new OfferItemDto(entity.getOfferItem());

        // APIの不具合のため、JobのSubscribers、Offersは件数が合わないため、取得しなおす
        List<EnterpriseJobSubscriberLimitDto> castList = databaseService.getEnterpriseSubscribersListByJob(jobId);
        // client取得
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        if (job.getClientId() != client.getId()) {
            return null;
        }

        HashMap<String, Object> map = new HashMap<String, Object>();
        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        map.put("hasTaxCode", invoiceService.hasEnterpriseTaxCode(auth.getUser().getId()));
        map.put("client", client);
        map.put("job", job);
        map.put("offerItem", offer);
        map.put("castList", castList);
        map.put("counts", counts);
        map.put("typeId", auth.getUser().getTypeId());
        if (job.getJobType() == (byte) 0) {
            List<EnterpriseTags> tagList = enterpriseDatabaseService.findTagsListByJobId(job.getId());
            map.put("tagList", tagList);
        }

        return map;
    }

    @GetMapping("/has-tax-code")
    public boolean hasTaxCode(@UserId Long userId) {
        return invoiceService.hasEnterpriseTaxCode(userId);
    }

    @GetMapping("/get-start-cc-invoice-time")
    public Date getStartCCInvoiceTime() {
        return DateTimeUtils.toDate(LocalDateTime.parse(cciProperties.getStartTime()));
    }


    /**
     * 応募者の増額申請可否を取得
     * 
     * @param id
     */
    @RequestMapping(value = "/subscriber/isopen/{id}/{jobType}", method = RequestMethod.GET)
    public Map.Entry<String, Object> getIncreaseRemunerationOpenFlag(@PathVariable long id, @PathVariable int jobType) {
        boolean isOpen = databaseService.isOpenIncreaseRemuneration(id, jobType);
        return new AbstractMap.SimpleEntry<>("isopen", isOpen);
    }


    /**
     * 応募者ステータス総数取得
     * 
     * @param jobId
     * @param statuses
     */
    @RequestMapping(value = "/job/subscriber/{jobId}/count", method = RequestMethod.GET, params = { "statuses" })
    public Map<String, Integer> getSubscriberStatusCount(@PathVariable Long jobId, @RequestParam List<Byte> statuses,
            @RequestParam(required = false) List<Byte> settlementStatuses, @RequestParam Byte jobType,
            @ModelAttribute("auth") AuthUserDto auth) {
        if (jobType == 0) {
            return ImmutableMap.of("result",
                    databaseService.getSubscriberStatusCount(jobId, statuses, settlementStatuses));
        } else {
            return ImmutableMap.of("result", databaseService.getOfferStatusCount(jobId, statuses));
        }
    }    


    /**
     * 応募者ステータス変更
     * @param id 応募者ID
     * @param subscriber 応募者フォーム
     * @return 登録済応募者
     * @throws MessagingException
     */
    @RequestMapping(value = "/subscriber/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SubscriberDto changeSubscriberStatus(@PathVariable long id, @RequestBody @Valid EditSubscriberForm subscriber, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {

        Subscriber entity = databaseService.getSubscriber(id);
        String email = databaseService.getEmailSubscriber(id);
        byte beforeStatus = entity.getSubscriberStatus();
        byte afterStatus = subscriber.getSubscriberStatus();
        SubscriberDto resultDto = databaseService.changeStatus(id, subscriber, auth.getUser().getId());

        // 「合格」に更新時は、「検討中 合格候補」となるため、メール送信しない。
    	if (afterStatus == (byte) 3 && afterStatus != beforeStatus) {
    	    //ステータス:検討中
            Model model = entity.getModel();
            if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), STATUS_UPDATE_UNDERREVIEW);
            if(!StringUtils.isEmpty(email)) {
                mailerService.sendMail(email, "【クラウドキャスティング】選考結果＜検討中＞のお知らせ", mailMessageService.subscriberSubstituteMessage(entity.getNickname(), auth.getUser().getName(), entity.getJob().getJobName(), entity.getJob().getWorkStartDatetime()));
            }
    	} else if (afterStatus == (byte) 4 && afterStatus != beforeStatus) {
    	    //ステータス:不合格
            if(!StringUtils.isEmpty(email)) {
                mailerService.sendMail(email, "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessage(entity.getNickname(), auth.getUser().getName(), entity.getJob().getJobName()));
            }
    	}

        /* clientからのステータス変更通知 */
        Message fromClient = new Message(
        	entity,
        	auth.getUser().getId(),
        	Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
        	new Date(),
        	entity.getModel().getUserId(),
        	Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
        	this.getClientMessageByStatus(afterStatus, id),
        	Constants.Message.ReadFlg.NOT_READ,
        	null,
        	(byte)0,
        	null,
        	null
        );
        databaseService.saveMessage(fromClient);
        
        /* システムからのステータス変更通知（クライアント宛） */
        Message fromSystemToClient = new Message(
        	entity,
        	0,
        	(byte)-1,
        	new Date(),
        	0,
        	(byte)-1,
            String.format(this.getSystemMessageToClientByStatus(afterStatus, entity.getProfileCode(), id),
                    databaseService.getAllianceSubdomainClientBySubscriberId(id)),
        	Constants.Message.ReadFlg.NOT_READ,
        	null,
        	(byte)1,
        	null,
        	null
        );
        databaseService.saveMessage(fromSystemToClient);
        
        /* システムからのステータス変更通知（キャスト宛） */
        Message fromSystemToCast = new Message(
        	entity,
        	0,
        	(byte)-1,
        	new Date(),
        	0,
        	(byte)-1,
        	this.getSystemMessageToCastByStatus(afterStatus, id),
        	Constants.Message.ReadFlg.NOT_READ,
        	null,
        	(byte)2,
        	null,
        	null
        );
        databaseService.saveMessage(fromSystemToCast);
        
    	return resultDto;
    }

    /**
     * 
     * @param status
     * @return
     */
    private String getClientMessageByStatus(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status == Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageAdminCast(status, settlementStatus);
    }

    /**
     *
     * @param status
     * @return
     */
    private String getSystemToCastMessageByStatus(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status == Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageSystemCast(status, settlementStatus);
    }

    /**
     *
     * @param status
     * @return
     */
    private String getSystemToClientMessageByStatus(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status == Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageSystemClient(status, settlementStatus);
    }

    /**
     * 指定ステータスによってシステムからのメッセージを取得する。(キャスト宛て)
     * 
     * @param status
     * @return
     */
    private String getSystemMessageToCastByStatus(byte status, Long subscriberId) {

        String message = "";
        switch (status) {
            case (byte) 2:
                message = getSystemToCastMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
                        + System.getProperty("line.separator") + "クライアントの決済をお待ちください。";
                break;

            case (byte) 3:
                message = getSystemToCastMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
                        + System.getProperty("line.separator") + "オファー条件の確認はメッセージ上で行ってください。";
                break;

            case (byte) 4:
                message = getSystemToCastMessageByStatus(status, subscriberId);
                break;
        }

        return message;
    }

    /**
     * 指定ステータスによってシステムからのメッセージを取得する。(クライアント宛て)
     * 
     * @param status
     * @return
     */
    private String getSystemMessageToClientByStatus(byte status, String profileCode, Long subscriberId) {

        String message = "";
        switch (status) {
            case (byte) 2:
                message = getSystemToClientMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
                        + System.getProperty("line.separator") + "『オファー管理』から決済に進みオファーを確定させてください。";
                break;

            case (byte) 3:
                message = getSystemToClientMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
                        + System.getProperty("line.separator") + "オファー条件の確認はメッセージ上で行ってください。";
                break;

            case (byte) 4:
                message = getSystemToClientMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
                        + System.getProperty("line.separator")
                        + "このキャストを起用したい場合は改めて指名オファーを作成、申請してください。" + System.getProperty("line.separator")
                        + System.getProperty("line.separator")
                        + "[link]https://%scloudcasting.jp/client/cast-offer?casts="
                        + profileCode + "[/link]";
                break;
        }

        return message;
    }


    /**
     * 選考結果発表日変更
     * 
     * @param id ジョブID
     * @return 変更されたジョブ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/job/extension/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto extensionSelectAnnouncement(
    		@PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid EditJobForm job,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {
    	Job entity = databaseService.getJob(id);

    	SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日(E)");
        String date1 = sdf.format(entity.getSelectionAnnouncement());

        job.setId(id);
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, job);
        final JobDto dto = databaseService.editJob(job, auth.getUser().getId());

        if (dto.getSelectionAnnouncement() != null && dto.getRecruitmentEndDatetime() != null && dto.getWorkStartDatetime() != null) {
            if (dto.getSelectionAnnouncement().before(dto.getRecruitmentEndDatetime())) {
                throw new InvalidDateTimeException("選考結果発表日は締切日時より後の日時を設定してください。");
            }
            if (dto.getSelectionAnnouncement().after(dto.getWorkStartDatetime()) && dto.getSelectionAnnouncement().equals(dto.getWorkStartDatetime())) {
                throw new InvalidDateTimeException("選考結果発表日は稼働開始日より前の日付を設定してください。");
            }
        }

        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        String date2 = sdf.format(dto.getSelectionAnnouncement());

        List<Subscriber> subscribers = entity.getSubscribers();
        Map<Long, String> mapCastInfo = castHelper.handleMapCastInfo(subscribers);
        if(subscribers != null){
            for(Subscriber subscriber : subscribers){
                // 「辞退(1)」「不合格(4)」の方へはメールは通知メールは送信しない
                if(!(subscriber.getSubscriberStatus() == (byte)1 || subscriber.getSubscriberStatus() == (byte)4)){
                    if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(subscriber.getModelId())) {
                        String email = mapCastInfo.get(subscriber.getModelId());
                        if(!StringUtils.isEmpty(email)) {
                            mailerService.sendMail(email, "【CLOUDCASTING】「"+entity.getJobName()+"」の選考発表日延期のご連絡", mailMessageService.jobExtensionMessage(subscriber.getNickname(), entity.getJobName(),date1,date2));
                        }
                    }
                }
            }
        }

        return dto;
    }

    /**
     * メッセージ詳細
     * @param id 応募者ID
     */
    @RequestMapping(value = "/message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageDto> getMessageDetails(@PathVariable Long id) {
    	return databaseService.getMessageExchange(id, Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
    }

    /**
     * オファーメッセージ詳細
     * 
     * @param id オファーID
     */
    @RequestMapping(value = "/offer-message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageDto> getOfferMessageDetails(@PathVariable Long id) {
        return databaseService.getOfferMessageExchange(id, Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
    }

    /**
     * メッセージ登録(募集)
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageLight registerCommonMessage(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth, @RequestParam("filename") String filename) throws MessagingException, IOException {
        Model model = databaseService.getSubscriber(message.getReceiverId()).getModel();
        if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        String email = databaseService.getEmailSubscriber(message.getSubscriberId());
        if(!StringUtils.isEmpty(email)) {
            mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(databaseService.getSubscriber(message.getReceiverId()).getNickname(), databaseService.getClient(message.getSenderId()).getUser().getName()));
        }

    		// filename
    		final HashMap<String, MultipartFile> uploadList;
        if (filename == null) {
        		uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
        } else {
        		String[] imageNames = new String[1];
        		imageNames[0] = filename;
        		uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, imageNames, message);
        }
        MessageLight dto = databaseService.sendFromEnterpriseClient(message, auth.getUser().getId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * オファーメッセージ登録
     * @param message オファーメッセージフォーム
     * @return 登録済オファーメッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/offer-message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageLight registerOfferMessageForUser(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth, @RequestParam("filename") String filename) throws MessagingException, IOException {

    	Offer offer = databaseService.getOffer(message.getOfferId());

    	if(offer.getUserByReceiverId().getEmail() != null){
    	    Model model = databaseService.getModel( offer.getUserByReceiverId().getId() );
    		mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), auth.getUser().getName()));
            if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        }
            	
    	// filename
        final HashMap<String, MultipartFile> uploadList;
        if (filename == null) {
	    		uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
	    } else {
	    		String[] imageNames = new String[1];
	    		imageNames[0] = filename;
	    		uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, imageNames, message);
	    }
        MessageLight dto = databaseService.sendOfferMessageFromEnterpriseClient(message, auth.getUser().getId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID, offer.getUserByReceiverId().getId(), offer.getUserByReceiverId().getTypeId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * 応募者CSV出力
     * @return ResponseEntity.ok()
     * @throws　BccCSVParserException
     */
    @RequestMapping(value = "/subscriberCsv/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<?> subscriberCSV( @PathVariable Long id, @RequestParam String domainName, @ModelAttribute("auth") AuthUserDto auth) throws UnsupportedEncodingException {
        final String COMMA_DELIMITER = ",";
        final String NEW_LINE_SEPARATOR = "\n";
        final String CONTENT_TYPE_STR = "Content-Type";
        final String CONTENT_TYPE_VAL = "text/csv; charset=MS932";
        final String CHAR_SET = "MS932";
        final String FILENAME = "filename";

        String filename = "SUBSCRIBER_LIST_" + new SimpleDateFormat("YYYYMMdd").format(new Date()) + ".csv";

        HttpHeaders headers = new HttpHeaders();
        headers.add(CONTENT_TYPE_STR, CONTENT_TYPE_VAL);
        headers.setContentDispositionFormData(FILENAME, filename);

        StringBuilder sb = new StringBuilder();
        Job job = databaseService.getJob(id);
        List<Subscriber> subsciberList = new ArrayList<>();
        List<Offer> offerList = new ArrayList<>();
        if(job.getJobType() == 0){
            subsciberList = job.getSubscribers();
        }else{
            offerList = job.getOffers();
        }
        List<SubscriberLimitDto> subscriberDtoList = new ArrayList<SubscriberLimitDto>();

        if (job.getJobType() == 0) {
            for (Subscriber subscriber : subsciberList) {
                subscriberDtoList.add(new SubscriberLimitDto(subscriber, null, null, null, null));
            }
        } else {
            for (Offer offer : offerList) {
                subscriberDtoList.add(new SubscriberLimitDto(offer, null, null, null, null));
            }
        }

        String csvout = "";
        if(job.getJobType() == 0){
            for(SubscriberLimitDto subscriberDto:subscriberDtoList) {
                // 応募の場合、応募者ステータスが「4:不合格」以外のキャストをCSVに出力する。
                if (subscriberDto.getSubscriberStatus() != (byte)4) {
                    sb.append(String.valueOf(subscriberDto.getJobId()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getProfileCode() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getBijinProfileUrl() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatus()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatusText()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getNickname() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getAge() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getHeight()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getFreeAnswer1()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getFreeAnswer2()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getFreeAnswer3()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getFreeAnswer4()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getFreeAnswer5()) + COMMA_DELIMITER);
                    sb.append(databaseService.uploadImageUrl(domainName,"subscriber",String.valueOf(subscriberDto.getId()),subscriberDto.getPicture1()) + COMMA_DELIMITER);
                    sb.append(databaseService.uploadImageUrl(domainName,"subscriber",String.valueOf(subscriberDto.getId()),subscriberDto.getPicture2()) + COMMA_DELIMITER);
                    sb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getRegisterDatetime()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + NEW_LINE_SEPARATOR); //HBLAB 20210416 add data negative tag
                }
            }

            String SUBSCRIBER_HEADER = "案件ID" + COMMA_DELIMITER +
                    "プロフィールコード"  + COMMA_DELIMITER +
                    "美人プロフィールURL" + COMMA_DELIMITER +
                    "0:未判定 2:合格 3:検討中"  + COMMA_DELIMITER +
                    "応募者ステータステキスト"  + COMMA_DELIMITER +
                    "ニックネーム"  + COMMA_DELIMITER +
                    "年齢"  + COMMA_DELIMITER +
                    "身長"  + COMMA_DELIMITER +
                    "自由質問項目1回答"  + COMMA_DELIMITER +
                    "自由質問項目2回答"  + COMMA_DELIMITER +
                    "自由質問項目3回答"  + COMMA_DELIMITER +
                    "自由質問項目4回答"  + COMMA_DELIMITER +
                    "自由質問項目5回答"  + COMMA_DELIMITER +
                    "写真1"  + COMMA_DELIMITER +
                    "写真2"  + COMMA_DELIMITER +
                    "登録日時"  + COMMA_DELIMITER +
                    "注意（ネガ）タグ" + NEW_LINE_SEPARATOR;  //HBLAB 20210416 add header negative tag

            csvout = SUBSCRIBER_HEADER + sb.toString();
        }else{
            for(SubscriberLimitDto subscriberDto:subscriberDtoList) {
                // 指名の場合、オファーステータスが「6:オファー中」以上のキャストをCSVに出力する。
                if (subscriberDto.getSubscriberStatus() >= (byte)6) {
                    sb.append(String.valueOf(subscriberDto.getJobId()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getProfileCode() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getBijinProfileUrl() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatus()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatusText()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getNickname() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getAge() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getHeight()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + NEW_LINE_SEPARATOR); //HBLAB 20210416 add data negative tag
                }
            }

            String SUBSCRIBER_HEADER = "案件ID" + COMMA_DELIMITER +
                    "プロフィールコード"  + COMMA_DELIMITER +
                    "美人プロフィールURL" + COMMA_DELIMITER +
                    "6:オファー中 7:検討中 8:決済待ち 10:決済完了"  + COMMA_DELIMITER +
                    "応募者ステータステキスト"  + COMMA_DELIMITER +
                    "ニックネーム"  + COMMA_DELIMITER +
                    "年齢"  + COMMA_DELIMITER +
                    "身長"  + COMMA_DELIMITER +
                    "注意（ネガ）タグ"  + NEW_LINE_SEPARATOR ; //HBLAB 20210416 add header negative tag

            csvout = SUBSCRIBER_HEADER + sb.toString();
        }

        return new ResponseEntity<>(csvout.getBytes(CHAR_SET), headers, HttpStatus.OK);
	}

    /**
     * 応募者一括メッセージ送信
     * @param jobId 案件ID 
     * @param form メッセージ送信フォーム
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/broadcast/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean messageBroadcast(
            @PathVariable long jobId,
            @RequestBody CreateMessageForm form,
            @ModelAttribute("auth") AuthUserDto auth){
        if(form.getJobType() == 0){
            List<SubscriberForMultipleMessage> subscribers = databaseService.findSubscriberBatchToMessage(jobId, form.getSubscriberIds(), auth.getUser().getId());
            MailThread mailThread = new MailThread(subscribers,auth.getUser().getName(), null, "メッセージ送信", mailerService,mailMessageService, databaseService);
            executor.submit(mailThread);
            for (SubscriberForMultipleMessage subscriber : subscribers) {
                form.setSubscriberId(subscriber.getId());
                databaseService.sendFromEnterpriseClient(form, auth.getUser().getId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
                if(subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null)lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), MESSAGE_SEND);
            }
        }else{
            List<OfferForMultipleMessage> offers = databaseService.findOfferBatchToMessage(jobId, form.getSubscriberIds());
            OfferMailThread mailThread = new OfferMailThread(offers,auth.getUser().getName(), null, "メッセージ送信", mailerService,mailMessageService);
            executor.submit(mailThread);
            for (OfferForMultipleMessage offer : offers) {
                form.setOfferId(offer.getId());
                databaseService.sendOfferMessageFromEnterpriseClient(form, auth.getUser().getId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID, offer.getUserByReceiverId().getId(), offer.getUserByReceiverId().getTypeId());
                if(offer.getSns() != null && offer.getSns().getLineAccessToken() != null)lineNotify.callEvent(offer.getSns().getLineAccessToken(), MESSAGE_SEND);
            }
        }
        return true;
    }

    /**
     * 応募者一括ステータス変更(チェック該当応募者)
     * @param jobId 案件ID
     * @param subscriberForm 応募者フォーム
     * @return 登録済応募者
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/status-selection/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void changeSubscriberStatusBySelection(
    		@PathVariable long jobId,
    		@RequestBody @Valid EditSubscriberForm subscriberForm,
    		@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	List<SubscriberForMultipleMessage> list = databaseService.findSubscriberSelectBatch(jobId, auth.getUser().getId());

        String clientName = auth.getUser().getName();
        String jobName = list.get(0).getJob().getJobName();
        Date workStartDatetime = list.get(0).getJob().getWorkStartDatetime();
        byte afterStatus = subscriberForm.getSubscriberStatus();

    	if (subscriberForm.getSubscriberList() != null){
    		String subscriberAr[] = StringUtils.split(subscriberForm.getSubscriberList(),',');
            Map<Long, String> mapCastInfo = castHelper.handleMapCastInfo(list);
            List<SubscriberForMultipleMessage> canMailList = new ArrayList<>();
    		for (SubscriberForMultipleMessage subscriber : list) {
    		    byte beforeStatus = subscriber.getSubscriberStatus();
        		if (ArrayUtils.contains(subscriberAr, subscriber.getId().toString()) && afterStatus != beforeStatus) {
                    canMailList.add(subscriber);
                    // Change status before sending mail and message
                    databaseService.changeStatusForMultipleMessage(subscriber, afterStatus);

                    /* clientからのステータス変更通知 */
                    MessageLight fromClient = new MessageLight(
                        subscriber.getId(),
                        null,
                        auth.getUser().getId(),
                        Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                        new Date(),
                        subscriber.getId(),
                        Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
                        this.getClientMessageByStatus(afterStatus, subscriber.getId()),
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)0,
                        null,
                        null
                    );
                    databaseService.saveMessageLight(fromClient);

                    /* システムからのステータス変更通知（クライアント宛） */
                    MessageLight fromSystemToClient = new MessageLight(
                        subscriber.getId(),
                        null,
                        0,
                        (byte)-1,
                        new Date(),
                        0,
                        (byte)-1,
                        String.format(this.getSystemMessageToClientByStatus(afterStatus, subscriber.getProfileCode(), subscriber.getId()),
                                databaseService.getAllianceSubdomainClientBySubscriberId(subscriber.getId())),
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)1,
                        null,
                        null
                    );
                    databaseService.saveMessageLight(fromSystemToClient);

                    /* システムからのステータス変更通知（キャスト宛） */
                    MessageLight fromSystemToCast = new MessageLight(
                        subscriber.getId(),
                        null,
                        0,
                        (byte)-1,
                        new Date(),
                        0,
                        (byte)-1,
                        this.getSystemMessageToCastByStatus(afterStatus, subscriber.getId()),
                        Constants.Message.ReadFlg.NOT_READ,
                        null,
                        (byte)2,
                        null,
                        null
                    );
                    databaseService.saveMessageLight(fromSystemToCast);

                    entityManager.clear();
                    entityManager.close();
        		}
    		}
    		// Send notification mail
            for (SubscriberForMultipleMessage subscriber: canMailList) {
                // 「合格」に更新時は、「検討中 合格候補」となるため、メール送信しない。
                Long modelId = subscriber.getSns().getModelId();
                if (afterStatus == (byte) 3) {
                    // ステータス:検討中
                    if(subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null)lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), STATUS_UPDATE_UNDERREVIEW);
                    if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                        String email = mapCastInfo.get(modelId);
                        if(!StringUtils.isEmpty(email)) {
                            mailerService.sendMail(email, "【クラウドキャスティング】選考結果＜検討中＞のお知らせ", mailMessageService.subscriberSubstituteMessage(subscriber.getNickname(), clientName, jobName, workStartDatetime));
                        }
                    }
                } else if (afterStatus == (byte) 4) {
                    // ステータス:不合格
                    if(!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                        String email = mapCastInfo.get(modelId);
                        if(!StringUtils.isEmpty(email)) {
                            mailerService.sendMail(email, "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessage(subscriber.getNickname(), clientName, jobName));
                        }
                    }
                }
            }
    	}
    }

    /**
     * 案件削除
     * @param id 案件ID
     * @return 削除案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/delete/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> enableJobDeleteFlg(
            @PathVariable long id,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
                
                boolean result = databaseService.deleteJob(id);
                                
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("result", result);
    	return responseData;
    }

    /*
     * クライアント完了報告一覧取得
     */
    @RequestMapping(value = "job/report/{jobToken}", method = RequestMethod.GET)
    public HashMap getClientReportListPage(Model model, @PathVariable String jobToken,
            @ModelAttribute("auth") AuthUserDto auth) {
        HashMap<String, Object> map = new HashMap<String, Object>();
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        if (job.getClientId() != auth.getUser().getId()) {
            return map;
        }

        List<SettlementReportDto> reportList = databaseService.getJobReportListByJob(jobId, job.getJobType(), (byte) 0);
        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        map.put("job", job);
        map.put("reportList", reportList);
        map.put("counts", counts);

        return map;
    }

    /**
     * 募集案件の報酬の増額申請
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/subscriber/updatefee/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> editSubscriberUpdateFee(@PathVariable long id,@RequestPart("addFee") AddFeeForm form , @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        // Can not update fee when job cancel
        jobCancelService.checkJobCancel(form.getJobId(), form.getModelId(),(byte) 1, false);

        form.setJobType(0);
        Boolean result = true;
        IncreaseRemuneration entity = databaseService.updateFee(id, form,AccountType.CLIENT_ACCOUNT_ID,auth.getUser().getId());
        List<User> admin = databaseService.getManagementAdmin();
        Subscriber subscriber = databaseService.getSubscriber(id);
        //運営権限のadmin全てに通知メッセージを送信
        for(User user : admin){
            mailerService.sendMail(user.getEmail(), mailMessageService.getAddFeeRequestSubject(subscriber.getJob().getJobName(),subscriber.getJob().getId(),(byte)0), mailMessageService.getAddFeeRequestMessage(entity));
        }

        // 増額申請完了通知 Email
        boolean isSendEmailToClient = true;
        //clientがagency(プロダクションorエージェント)か判別する。
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "増額申請｜クラウドキャスティング｜増額申請が完了しました";
        if(isSendEmailToClient)
        {
            if(typeId == 8){
                mailerService.sendMail(
                    auth.getUser().getEmail(), 
                    mailTitle, 
                    mailMessageService.requestNewIncreaseRemunerationAgentMessage(
                        auth.getUser().getName(),
                        subscriber.getJob().getJobName()
                    )
                );
            }
            else if(typeId == 3){
                mailerService.sendMail(
                    auth.getUser().getEmail(), 
                    mailTitle, 
                    mailMessageService.requestNewIncreaseRemunerationProductionMessage(
                        auth.getUser().getName(),
                        subscriber.getJob().getJobName()
                    )
                );
            }
        }
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 指名案件　拒否情報追加
     * @param form 拒否情報
     * @return true/false
     */
    @RequestMapping(value= "/offer/reject", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> addOfferReject(@RequestPart("form") @Valid AddOfferRejectForm form, @RequestParam("castId") long castId, @ModelAttribute("auth") AuthUserDto auth)throws IOException{

        boolean result = databaseService.addOfferRejectForEnterprise(form, castId, auth.getUser().getId());
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("result", result);

        return responseData;
    }

    /**
     * 指名案件　拒否情報 クライアント通知OFF
     * @param offerId
     * @return 
     */
    @RequestMapping(value="/offer/reject/notification/off", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> disableNotificationForOfferReject(@RequestParam("offerId") long offerId, @ModelAttribute("auth") AuthUserDto auth)throws IOException{
        boolean result = databaseService.disableClientNotificationForOfferReject(offerId, auth.getUser().getId());

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("result", result);
        return responseData;
    }
    
    /**
     * 指名案件の報酬の増額申請
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/offer/updatefee/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> editOfferUpdateFee(@PathVariable long id,@RequestPart("addFee") AddFeeForm form , @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        // Can not update fee when job cancel
        jobCancelService.checkJobCancel(form.getJobId(), form.getModelId(), (byte) 1, false);

        form.setJobType(1);
        Boolean result = true;
        IncreaseRemuneration entity = databaseService.updateFee(id, form,AccountType.CLIENT_ACCOUNT_ID,auth.getUser().getId());
        List<User> admin = databaseService.getManagementAdmin();
        Offer offer = databaseService.getOffer(id);
        //運営権限のadmin全てに通知メッセージを送信
        for(User user : admin){
            mailerService.sendMail(user.getEmail(), mailMessageService.getAddFeeRequestSubject(offer.getJob().getJobName(),offer.getJob().getId(),(byte)1), mailMessageService.getAddFeeRequestMessage(entity));
        }

        // 増額申請完了通知 Email
        boolean isSendEmailToClient = true;
        //clientがagency(プロダクションorエージェント)か判別する。
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "増額申請｜クラウドキャスティング｜増額申請が完了しました";

        if(isSendEmailToClient)
        {
            if(typeId == 8){
                mailerService.sendMail(
                    auth.getUser().getEmail(), 
                    mailTitle, 
                    mailMessageService.requestNewIncreaseRemunerationAgentMessage(
                        auth.getUser().getName(),
                        offer.getJob().getJobName()
                    )
                );
            }
            else if(typeId == 3){
                mailerService.sendMail(
                    auth.getUser().getEmail(), 
                    mailTitle, 
                    mailMessageService.requestNewIncreaseRemunerationProductionMessage(
                        auth.getUser().getName(),
                        offer.getJob().getJobName()
                    )
                );
            }
        }


        return new AbstractMap.SimpleEntry<>("result", result);
        
    }
    
    
    /**
     * 募集案件の決済方法を取得
     * 
     * @return 決済タイプ 1:カード決済、2:請求書決済
     */
    @RequestMapping(value = "/subscriber/payment/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> getSubscriberPaymentType(@PathVariable long id) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getSubscriberPaymentType(id));
    }

    /**
     * 指名案件の決済方法を取得
     * 
     * @return 決済タイプ 1:カード決済、2:請求書決済
     */
    @RequestMapping(value = "/offer/payment/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> getOfferPaymentType(@PathVariable long id) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getOfferPaymentType(id));
    }
    
    /**
     * クレジットカード追加決済処理
     * 
     * @param form
     * @return
     * @throws MessagingException
     */
    @RequestMapping(value = "/updatePayment/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Object> updateOrderSubscriber(@PathVariable long id,
            @RequestPart("credit") @Valid CreditCardForm credit, @ModelAttribute("auth") AuthUserDto auth)
            throws MessagingException {

        Boolean result = null;
        result = databaseService.settlmentUpdateFee(id, credit);
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * クライアント完了報告一覧取得
     * 
     * @param jobId  決済ID
     * @param status reportステータス
     */
    @RequestMapping(value = "/end-job/{jobId}", method = RequestMethod.GET)
    public List<SettlementReportDto> getJobReportList(@PathVariable long jobId,
            @RequestParam("status") Optional<Byte> status) {
        Job job = databaseService.getJob(jobId);
        return databaseService.getJobReportListByJob(jobId, job.getJobType(), status.orElse((byte) 0));
    }

    /**
     * キャストへの評価登録
     * 
     * @param jobId      案件ID
     * @param modelId    モデルID一覧
     * @param evaluation 評価一覧
     * @param status     ステータス一覧
     */
    @RequestMapping(value = "/end-job/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public List<ReportDto> updateSettlementStatus(@PathVariable long jobId, @RequestParam("modelId") long[] modelId,
            @RequestParam("evaluation") Byte[] evaluation, @RequestParam("status") Byte[] status,
            @RequestParam("orderId") long orderId) {
        return databaseService.changeSettlementStatus(jobId, modelId, evaluation, status, orderId);
    }

    /**
     * キャストへの評価
     * 
     * @param jobId   案件ID
     * @param modelId モデルID一覧
     */
    @RequestMapping(value = "/end-job/{jobId}/{modelId}", method = RequestMethod.GET)
    public SettlementReportDto getClientEvaluation(@PathVariable long jobId, @PathVariable long modelId) {
        return databaseService.getSettlementReportDto(jobId, modelId);
    }

    /**
     * キャスト評価編集
     * 
     * @param jobId   案件ID
     * @param modelId モデルID一覧
     * @param comment コメント
     */
    @RequestMapping(value = "/end-job/{jobId}/{modelId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto updateClientEvaluation(@PathVariable long jobId, @PathVariable long modelId,
            @RequestParam("comment") String[] comment) {
        return databaseService.changeClientEvaluation(jobId, modelId, comment);
    }

    /***********************************************************************
     * クライアント管理
     ***********************************************************************/

    /**
     * クライアント一覧取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param companyName 社名
     * @param kanaCompanyName 社名(カナ)
     * @param sortColumn ソート列
     * @param order ソート順
     * @return メッセージ一覧
     */
    @RequestMapping(value = "/client/list/{pageNumber}", method = RequestMethod.GET)
    public Page<ClientDto> getClientListPage(
            @PathVariable int pageNumber,
            @RequestParam Optional<String> freeword,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getAgencyInClientList(
                    auth.getAgency().getId(),     // agentId
                    pageNumber,                   // pageNumber
                    Constants.View.SIZE_PER_PAGE, // pageSize
                    freeword.orElse(null),        // companyName (like検索)
                    null,                         // kanaCompanyName (like検索)
                    sortColumn.orElse(null),      // sortColumn
                    order.orElse(null)            // sortOrder
                    );
    }
    
    /**
     * 登録したクライアントのオファー一覧取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/client/list/offer/{pageNumber}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Page<ClientJobDto> getclientOfferListPage(
            @PathVariable int pageNumber,
            @RequestParam Optional<Byte> requestNum,
            @RequestParam Optional<Byte> jobType,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        Page<ClientJobDto> agentClientJobsPage = databaseService.getAgentClientJobsPage(
            auth.getUser().getId(),
            auth.getAgency(),
            pageNumber,
            Constants.View.SIZE_PER_PAGE,
            requestNum.orElse(null),
            sortColumn.orElse(null),
            order.orElse(null),
            searchValue.orElse(null),
            searchColumn.orElse(null),
            (byte)0,
            false,
            false);
        sortColumn.ifPresent(s -> {
          if (s.equals("establishmentCount")) {
                agentClientJobsPage.getContent().stream().sorted(Comparator.comparing(ClientJobDto::getEstablishmentCount)).collect(Collectors.toList());
          }
        });
        
        return agentClientJobsPage;
    }
    
    /***********************************************************************
     * line連携
     ***********************************************************************/
    
    /*
     * LINE通知API利用する上で認証ページへのリダイレクト
     */
    @RequestMapping(value = "/line", method = RequestMethod.GET)
    public boolean sendLineAuthentication(HttpServletResponse response, @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        return lineNotify.getCodeEnterprise(response, auth.getUser().getId());
    }
    
    /***********************************************
     * エントリー管理
     ***********************************************/
    
    /**
     * 指名されたオファー詳細
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping(value ="offer/nomination/detail/cast/{jobId}/{userId}", method = RequestMethod.GET)
    public OfferDto getEntryCast(
            @PathVariable long jobId,
            @PathVariable long userId,
            @ModelAttribute("auth") AuthUserDto auth) {
        return enterpriseDatabaseService.getSubscribersListByJob(jobId, userId);
    }

    /**
     * 募集オファー詳細
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping(value ="offer/recruitment/detail/cast/{jobId}", method = RequestMethod.GET)
    @Transactional
    public Map getEntryRecruitmentCast(
            @PathVariable long jobId,
            @ModelAttribute("auth") AuthUserDto auth) {

        String agencyCode = getAgencyCode(auth);
        Map map = new HashMap<String, Object>();
        map.put("appliedCast", enterpriseDatabaseService.getAppliedAffiliationCastList(jobId, agencyCode));
        map.put("confirmedCast", enterpriseDatabaseService.getConfirmedAffiliationCastList(jobId, agencyCode));
        map.put("recruitmentOffer", enterpriseDatabaseService.getRecruitmentOffer(jobId));

        return map;
    }

    /**
     * エントリーキャスト選択 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping("entry/cast/select/{jobId}")
    public Page<EnterpriseEntryCastSelectDto> getEntryCastSelectListPage(
            @PathVariable long jobId,
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> word,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterpriseEntryCastSelectDto> page = enterpriseDatabaseService.getEntryCastSelectListPage(
                  getAuthOrganizerId(auth),
                  getAgencyCode(auth),
                  jobId,
                  (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),
                  Constants.View.SIZE_PER_PAGE,
                  sortColumn.orElse(null),
                  word.orElse(null)
                  );
        return page;
    }

    @RequestMapping("entry/cast-recommend/select/{jobId}")
    public Page<EnterpriseEntryCastRecommendSelectDto> getEntryCastRecommendSelectListPage(
            @PathVariable long jobId,
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> word,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterpriseEntryCastRecommendSelectDto> page = enterpriseDatabaseService.getEntryCastRecommendSelectListPage(
                getAuthOrganizerId(auth),
                getAgencyCode(auth),
                jobId,
                (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),
                Constants.View.SIZE_PER_PAGE,
                sortColumn.orElse(null),
                word.orElse(null)
        );
        return page;
    }

    /**
     * 応募可能なオファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping("offer/recruitment/possible")
    public Page<EnterprisePossibleOfferDto> getEntryPossibleOfferListPage(
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> area,
            @RequestParam(required = false) List<Integer> offerTypeList,
            @RequestParam(required = false) Optional<String> filter,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterprisePossibleOfferDto> agentJobsPage = enterpriseDatabaseService.getEntryPossibleOfferListPage(
                  getAgencyCode(auth),
                  (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),  // pageNumber (初期表示は0)
                  Constants.View.SIZE_PER_PAGE,                                                 // pageSize
                  sortColumn.orElse(null),                                                      // sortColumn
                  area.orElse(null),                                                            // erea
                  offerTypeList,                                                                // offerTypeList
                  filter.orElse(null)
                );
        return agentJobsPage;
    }

    @RequestMapping("offer/recruitment/suggestion")
    public Page<EnterprisePossibleOfferDto> getEntrySuggestionOfferListPage(
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam(required = false) List<Integer> offerTypeList,
            @RequestParam(required = false) Optional<String> filter,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterprisePossibleOfferDto> page = enterpriseDatabaseService.getEntrySuggestionOfferListPage(
                getAgencyCode(auth),
                (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),  // pageNumber (初期表示は0)
                Constants.View.SIZE_PER_PAGE,                                                 // pageSize
                sortColumn.orElse(null),                                                         //sort
                offerTypeList,                                                                // offerTypeList
                filter.orElse(null)
        );
        return page;
    }

    /**
     * Get EP offer history page
     *
     * @param pageNumber   page number
     * @param jobType      page size
     * @param statusNumber status number
     * @param auth         AuthUserDto
     * @return page of EP offer history
     */
    @RequestMapping("offer/history")
    public Page<EPJobHistoryDto> getOfferHistoryListPage(
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> jobType,
            @RequestParam Optional<String> statusNumber,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EPJobHistoryDto> epJobHistoryPage = enterpriseDatabaseService.getJobsAppliedPagesEP(
                auth.getUser().getId(),                                                        //EP userId
                (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),  // pageNumber
                Constants.View.SIZE_PER_PAGE,                                                 // pageSize
                jobType.orElse(null),                                                   // jobType
                statusNumber.orElse(null)                                                // statusNumber
        );
        return epJobHistoryPage;
    }

    /**
     * 応募済みオファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping("offer/recruitment/done")
    @Transactional
    public Page<EnterpriseDoneOfferDto> getEntryDoneOfferListPage(
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> filterColumn,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterpriseDoneOfferDto> page = enterpriseDatabaseService.getEntryDoneOfferListPage(
                  getAgencyCode(auth),
                  (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),  // pageNumber (初期表示は0)
                  Constants.View.SIZE_PER_PAGE,                                                 // pageSize
                  sortColumn.orElse(null),                                                      // sortColumn
                  filterColumn.orElse(null)                                                     // filterColumn
                  );
        return page;
    }

    /**
     * 指名されたオファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping("offer/nomination")
    public Page<EnterpriseOfferDto> getEntrySubscribeListPage(
            @RequestParam Optional<Integer> pageNumber,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> offerStatus,
            @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterpriseOfferDto> agentJobsPage = enterpriseDatabaseService.getOfferNominationJobPage(
                  getAgencyCode(auth),
                  (pageNumber.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) - 1),  // pageNumber (初期表示は0)
                  Constants.View.SIZE_PER_PAGE,                                                 // pageSize
                  sortColumn.orElse(null),                                                      // sortColumn
                  offerStatus.orElse(null)                                                      // status
                  );
        return agentJobsPage;
    }
    
    /**
     * オファーステータス変更
     * @param id タレントオファーID (NotNull)
     * @param status 更新ステータス (NotNull)
     * @param auth AuthUserDto  (NotNull)
     * @return OfferDto (NotNull)
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer/nomination/status/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public OfferDto changeTalentOfferStatusByOrganizer(@PathVariable long id,
        @RequestParam("status") byte status, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        Offer offer = databaseService.getOffer(id);
        // status will change after changeOfferStatus function
        byte statusToChange = status;
        OfferDto offerDto = enterpriseDatabaseService.changeOfferStatus(id, statusToChange, null);
        mailerService.sendMail(offer.getUserBySubmitterId().getEmail(), "【CLOUDCASTING】オファーのステータスが更新されました",
        mailMessageService.offerStatusChange(auth.getUser().getName(), offer.getUserBySubmitterId().getName()));

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = offer.getUserBySubmitterId().getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = false;
        // 「承認」「否認」の時のみメールを送信する。
        if(status == 8 || status == 2 || status == 3) isSendEmailToClient = true;

        //clientがagency(プロダクションorエージェント)か判別に使用。
        String agencyCode = offer.getJob().getClient().getAgencyCode();
        byte typeId = offer.getJob().getClient().getUser().getTypeId();

        //キャストによりオファーが承諾/否認されたときのみLINE通知を行う。
        if(status == 8 || status == 2 || status == 3)
        {
            String lineTitle = status == 8 ? "【成立】指名オファーをキャストが承諾しました ｜ " : "【不成立】指名オファーをキャストが断りました ｜ ";

            //agencyならLINE通知
            if(typeId == 3 || typeId == 8)
            {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(offer.getJob().getClient().getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(offer.getJob().getClient().getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                        accessToken.getLine(),
                        lineTitle + offer.getJob().getJobName() +" ｜ https://cloudcasting.jp/enterprise/create-offer"
                        );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }
        }

        String mailTitle = "";
        switch(status)
        {
            case (byte)8:
            mailTitle = "成立｜クラウドキャスティング｜指名オファーをキャストが承諾しました";
            break;
            case (byte)2:
            case (byte)3:
            mailTitle = "不成立｜クラウドキャスティング｜指名オファーをキャストが断りました";
            break;
        }
        
        //設定時のみクライアントにメールを送信する。
        if(isSendEmailToClient)
        {
            if(StringUtils.isNotEmpty(subdomain)){
                // Allianceの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(), 
                                    mailTitle, 
                                    mailMessageService.changeOfferStatusByModelAllianceMessage(offer.getJob().getClient().getUser().getName(),
                                                                                subdomain,
                                                                                offer.getJob().getJobName(),
                                                                                offer.getJob().getId(),
                                                                                offer.getJob().getJobType(),
                                                                                helpEmail,
                                                                                allianceName,
                                                                                status
                                                                                ));
            }
            else if(typeId == 8)
            {
                // Agentの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(), 
                                    mailTitle, 
                                    mailMessageService.changeOfferStatusByModelAgentMessage(offer.getJob().getClient().getUser().getName(),
                                                                                            offer.getJob().getJobName(),
                                                                                            offer.getJob().getId(),
                                                                                            status
                                                                                ));
            }
            else if(typeId == 3){
                // プロダクションの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(), 
                                    mailTitle, 
                                    mailMessageService.changeOfferStatusByModelProductionMessage(offer.getJob().getClient().getUser().getName(),
                                                                                                offer.getJob().getJobName(),
                                                                                                offer.getJob().getId(),
                                                                                                status
                                                                                            ));
            }
            else{
                // Clientの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(), 
                                    mailTitle, 
                                    mailMessageService.changeOfferStatusByModelClientMessage(offer.getJob().getClient().getUser().getName(),
                                                                                            offer.getJob().getJobName(),
                                                                                            offer.getJob().getId(),
                                                                                            offer.getJob().getJobType(),
                                                                                            status
                                                                                            ));
            }
        }

        /* システムからのステータス変更通知（クライアント宛） */
        Message fromSystemToClient = generateSystemMessage(offer, OfferStatus.getSystemMessageToClientByOfferStatus(status), Constants.System.Message.DISPLAY_FLAG_TO_CLIENT);
        databaseService.saveMessage(fromSystemToClient);

        if (status == OfferStatus.STATUS_REJECT.getStatusNumber() || status == OfferStatus.STATUS_REVIEW.getStatusNumber()) {
            /* システムからのステータス変更通知（キャスト宛） */
            Message fromSystemToCast = generateSystemMessage(offer, OfferStatus.getSystemMessageToCastByOfferStatus(status), Constants.System.Message.DISPLAY_FLAG_TO_CAST);
            databaseService.saveMessage(fromSystemToCast);
        }

        if (status == Constants.AutoMessageOfferStatus.CONSIDER || status == Constants.AutoMessageOfferStatus.ACCEPT || status == Constants.AutoMessageOfferStatus.REFUSE) {
            autoMessageOfferService.sendAutoMessageOffer(null, offer, status);

            mailToSendService.sendMailNotification(offer, status, true, true);
        }
        
        return offerDto;
    }

    /**
     * キャスト詳細取得
     */    
    @RequestMapping(value = "/offer/entry/cast/detail/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public HashMap getEnterpriseCastDetail(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) {
        
        HashMap<String, Object> map = new HashMap<String, Object>();
        EnterpriseModelProfileDto cast = new EnterpriseModelProfileDto(databaseService.getModel(id));
        List<SkillDto> skillList = databaseService.findByProfileCodeActive(cast.getProfileCode());
        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList = databaseService.getCastGenreDtoList();
        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();

        map.put("cast", cast);
        map.put("skill", skillList);
        map.put("castGenre", castGenreList);
        map.put("skillGenre", skillGenreList);
        map.put("extendWebsites", databaseService.getExtendWebsites(id));

        return map;
    }

    /**
     * 案件応募
     */
    @RequestMapping(value = "/offer/entry/job-input/{obfuscatedJobId}/{profileCode}", method = RequestMethod.GET)
    public HashMap getJobInputPage(Model model, @PathVariable String obfuscatedJobId,
            @PathVariable String profileCode, @ModelAttribute("auth") AuthUserDto auth) {

        HashMap<String, Object> map = new HashMap<String, Object>();
        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        JobsForModelDto job = databaseService.getJob(profileCode, jobId);
        Subscriber subscriber = databaseService.getSubscriber(jobId, profileCode);
        if (databaseService.getSubscriberDto(jobId, profileCode) != null) {
            job.setAddFeeList(
                    databaseService.getUpdateFeeDtoListByJobDetail(databaseService.getSubscriberDto(jobId, profileCode).getId(), 0));
        }
        JobDto job2 = new JobDto(databaseService.getJob(jobId));
        ClientDto client = new ClientDto(databaseService.getClient(job2.getClientId()));

        map.put("job", job);
        map.put("subscriber", subscriber);
        map.put("client", client);
        return map;
    }

    /**
     * 応募画面→確認画面の遷移時に入力された値をバリデーションチェック
     * 
     * @param subscriber
     * @param errResult
     * @return Object
     */
    @RequestMapping(value = "/offer/entry/offer-validation", method = RequestMethod.POST)
    public Object checkSubscriber(@RequestBody @Valid CheckSubscriberForm subscriber, BindingResult errResult) {
        boolean check = true;
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            check = false;
            throw new InvalidRequestException(errResult);
        }
        return new AbstractMap.SimpleEntry<>("result", check);
    }

    /**
     * 応募者登録
     * 
     * @param subscriber 応募者フォーム
     * @return 登録済クライアント
     * @throws MessagingException
     **/
    @RequestMapping(value = "/offer/entry/edit", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SubscriberV2Dto addSubscriber(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("subscriber") @Valid CreateSubscriberForm subscriber,
            @RequestPart("moviefile") List<MultipartFile> moviefile,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException, MessagingException {
    	subscriber.setJob(databaseService.getJob(subscriber.getJobId()));
        subscriber.setCastServiceCommission(databaseService.calcCastServiceCommission(subscriber.getJob().getAppearanceFee(), 0, true, subscriber.getJob().getRegisterDatetime()));
        subscriber.setIsNotified(false);
//        if(subscriber.getEmail() == null) {
//            subscriber.setEmail(auth.getUser().getEmail());
//        }

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, ENTRY_IMAGE_NAMES, subscriber);
        // HBLAB 20210209 add video to folder
        final HashMap<String, MultipartFile> uploadMovieList = fileService.compileUploadListAndUpdateForm(moviefile, ENTRY_MOVIE_NAME, subscriber);
        SubscriberV2Dto dto = databaseService.addSubscriber(subscriber);
        final String directory = SUBSCRIBER_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        for (String key : uploadMovieList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadMovieList.get(key), directory + key);
        }

        if (moviefile == null || moviefile.isEmpty() || uploadMovieList == null || uploadMovieList.isEmpty()) {
            String title = "【CLOUDCASTING】応募完了しました「" + subscriber.getJob().getJobName() + "」";
            String email = databaseService.getEmailSubscriber(dto.getId());
            if(!StringUtils.isEmpty(email)) {
                mailerService.sendMail(email, title, mailMessageService.subscriberRegisterJobMessage(subscriber, enterpriseDatabaseService.findCastFeeRatioByUserId(auth.getUser().getId()), auth.getUser().getTypeId() == 3));
            }
        } else {
            SubscriberVideoConverter videoConverter = new SubscriberVideoConverter("VideoConvert for " + subscriber.getMovie(), directory + subscriber.getMovie(), subscriber, dto.getId(), enterpriseDatabaseService.findCastFeeRatioByUserId(auth.getUser().getId()), auth.getUser().getTypeId() == 3, awsBucketName, fileService);
            applicationContext.getAutowireCapableBeanFactory().autowireBean(videoConverter);
            executor.submit(videoConverter);
        }
        return dto;
    }

    /***********************************************************************
     * タグ管理
     ***********************************************************************/


    /**
     * タグ取得
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "/tag", method = RequestMethod.GET)
    public List<EnterpriseTags> getTags(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        List<EnterpriseTags> tags = enterpriseDatabaseService.getTagsByUserId(auth.getUser().getId());
        return tags;
    }

    /**
     * タグ作成
     *
     * @param file
     * @param tagForm
     * @param auth
     * @return
     */
    @RequestMapping(value = "/tag", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public EnterpriseTags createTag (
            @RequestPart("file") MultipartFile file,
            @RequestPart("form") @Valid TagForm tagForm,
            @ModelAttribute("auth") AuthUserDto auth
    ) throws IOException
    {
        LOGGER.info("Create Enterprise Tags");

        // enterprise_tagsに登録
        EnterpriseTags enterpriseTags = new EnterpriseTags();
        enterpriseTags.setCreatedBy(auth.getUser().getId());
        enterpriseTags.setLabel(tagForm.getLabel());
        enterpriseTags.setMemo(tagForm.getMemo());
        EnterpriseTags created = enterpriseDatabaseService.createEnterpriseTag(enterpriseTags);

        // 関連するキャストを登録
        enterpriseDatabaseService.createEnterpriseModelsTags(created.getId(), tagForm.getProfileCodes());

        return created;
    }

    /**
     * タグ更新
     *
     * @param file
     * @param tagForm
     * @param auth
     * @return
     */
    @RequestMapping(value = "/tag/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public EnterpriseTags updateTag(
            @PathVariable int id,
            //@RequestPart("file") List<MultipartFile> file,
            @RequestBody TagForm tagForm,
            @ModelAttribute("auth") AuthUserDto auth
    )
    {
        LOGGER.info("Update Enterprise Tags");
        return enterpriseDatabaseService.updateEnterpriseTag(tagForm,id);
    }

    /**
     * タグ削除
     *
     * @param tagId
     * @param auth
     */
    @RequestMapping(value = "/tag/{tagId}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public void deleteTag(
            @PathVariable int tagId,
            @ModelAttribute("auth") AuthUserDto auth
    )
    {
        LOGGER.info("Delete Enterprise Tags");
        enterpriseDatabaseService.deleteEnterpriseTag(tagId);
    }

    /**
     * CSVによるタグ付けモデル入力
     *
     * @param csv
     * @param auth
     * @return
     */
    @RequestMapping(value = "/tag/csv", method = RequestMethod.POST)
    public List<String> uploadTagCsv(
            @RequestPart("csv") MultipartFile csv,
            @ModelAttribute("auth") AuthUserDto auth
    ) throws IOException
    {
        LOGGER.info("Upload Enterprise Tags");
        List<String> profileCodes = CsvReaderUtil.getCsvDataWithIgnoreLine(csv, "＊");

        return profileCodes;
    }

    /**
     * 任意のタグ取得
     *
     * @param model
     * @param tagId
     * @param auth
     * @return
     */
    @RequestMapping(value = "/tag/{tagId}", method = RequestMethod.GET)
    public EnterpriseTags getTag(Model model, @PathVariable int tagId, @ModelAttribute("auth") AuthUserDto auth) {
        LOGGER.info("Get Enterprise Tag");
        return enterpriseDatabaseService.getTagById(tagId);
    }

    /***********************************************************************
     * キャスト登録
     ***********************************************************************/

    /**
     * キャスト登録
     *
     * @param cast
     * @param files
     * @param auth
     * @return
     * @throws IOException
     */
    @RequestMapping(value = "/cast", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public CastManagementDto registerCast(
            @RequestPart("cast") @Valid CreateCastForm cast,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("icons") List<MultipartFile> icons,
            @ModelAttribute("auth") AuthUserDto auth
    ) throws IOException
    {
        LOGGER.info("=== Create Cast ===");

        cast.setOrganizerId(auth.getUser().getId());
        cast.setAgencyCode(getAgencyCode(auth));

        userService.validateFamilyInformationAddressNotDefine(cast.getAddress1(), cast.getAddress2());

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, CAST_IMAGE_NAMES, cast);
        final HashMap<String, MultipartFile> uploadIconList = fileService.compileUploadListAndUpdateForm(icons, CAST_IMAGE_NAMES, cast);
        CastManagementDto dto = databaseService.addTalent(cast, auth.getUser().getId());
        final String directory = CAST_IMAGE_DIRECTORY + "/" + String.valueOf(dto.getUserId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            fileService.uploadFileToS3(awsBucketName, uploadIconList.get(key), directory + "smallImage/" + key);
        }
        return dto;
    }

    /**
     * キャスト編集
     *
     * @param id
     * @param cast
     * @param files
     * @param auth
     * @param errors
     * @return
     * @throws IOException
     */
    @RequestMapping(value = "/cast/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ModelProfileDto updateCast(
            @PathVariable long id,
            //TODO: @Validつけると500エラーになる
            @RequestPart("cast") EditCastForm cast,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("icons") List<MultipartFile> icons,
            @ModelAttribute("auth") AuthUserDto auth,
            BindingResult errors
    ) throws IOException
    {
        LOGGER.info("Update Cast.");

        if (errors.hasErrors()) {
            for(FieldError error : errors.getFieldErrors()){
                System.out.println(error);
            }
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, CAST_IMAGE_NAMES, cast);
        final HashMap<String, MultipartFile> uploadIconList = fileService.compileUploadListAndUpdateForm(icons, CAST_IMAGE_NAMES, cast);
        final ModelProfileDto dto = databaseService.editCast(cast, id, auth.getUser().getId());
        final String directory = CAST_IMAGE_DIRECTORY + "/" + String.valueOf(dto.getUserId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            fileService.uploadFileToS3(awsBucketName, uploadIconList.get(key), directory + "smallImage/" + key);
        }
        return dto;
    }

    /***********************************************************************
     * メッセージ
     ***********************************************************************/

    /**
     * メッセージ取得
     *
     * @param senderId
     * @param receiverId
     * @return
     */
    @RequestMapping(value = "/common-message/{senderId}/{receiverId}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public List<CommonMessage> getThread(
            @PathVariable int senderId,
            @PathVariable int receiverId
    )
    {
        LOGGER.info("=== get Message ===");
        List<CommonMessage> messages = enterpriseDatabaseService.getCommonMessages(senderId, receiverId);
        if (messages.size() > 0) {
            LOGGER.debug("Found messages");
        } else {
            LOGGER.debug("Not Found messages");
        }
        return messages;
    }

    /**
     * 既読化
     *
     * @param messageIds
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/common-message/read", method = RequestMethod.PATCH)
    @Transactional(readOnly = false)
    public void readMessage(
            @RequestParam("messageIds") int[] messageIds
    ) throws MessagingException, IOException {
        LOGGER.info("=== read Message ===");
        for (int i = 0; i < messageIds.length; i++) {
            enterpriseDatabaseService.readMessage(messageIds[i]);
        }
    }

    /**
     * メッセージ登録(募集)
     *
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/common-message/{senderId}/{receiverId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public List<CommonMessage> registerCommonMessage(
            @PathVariable long senderId,
            @PathVariable long receiverId,
            @RequestPart("message") @Valid CreateEnterpriseMessageForm form,
            @RequestPart("file") List<MultipartFile> files,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam("filename") String filename
    ) throws MessagingException, IOException {

        form.setSenderUserId(senderId);
        form.setReceiverUserId(receiverId);

        LOGGER.info("=== register Message ===");

        CommonMessage message = enterpriseDatabaseService.save(form);

        try {
            Model cast = databaseService.getModelByUserId(receiverId);
            if (cast.getSns() != null && cast.getSns().getLineAccessToken() != null) {
                lineNotify.callEvent(cast.getSns().getLineAccessToken(), MESSAGE_SEND);
            }

            mailerService.sendMail(cast.getUser().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(cast.getUser().getName(), databaseService.getClient(senderId).getUser().getName()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // filename
        final HashMap<String, MultipartFile> uploadList;
        if (filename.equals("null")) {
            uploadList = fileService.compileUploadListAndUpdateForm(files, COMMON_MESSAGE_IMAGE_NAMES, message);
        } else {
            String[] imageNames = new String[1];
            imageNames[0] = filename;
            uploadList = fileService.compileUploadListAndUpdateForm(files, COMMON_MESSAGE_IMAGE_NAMES, imageNames, message);
        }
        //MessageDto dto = databaseService.sendFromEnterpriseClient(message, auth.getUser().getId(), Constants.Common.AccountType.CLIENT_ACCOUNT_ID);
        final String directory = COMMON_MESSAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(message.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        // 更新後
        List<CommonMessage> messages = enterpriseDatabaseService.getCommonMessages(senderId, receiverId);

        return messages;
    }

    /**
     * 一括メッセージ登録
     *
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/multiple-message/{senderId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void registerMultipleMessage(
            @PathVariable long senderId,
            @RequestPart("message") @Valid CreateEnterpriseMultipleMessageForm form,
            @RequestPart("file") List<MultipartFile> files,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam("filename") String filename
    ) throws MessagingException, IOException {

        LOGGER.info("=== register multiple Message ===");

        String agencyCode = getAgencyCode(auth);
        if (Objects.nonNull(agencyCode) && !agencyCode.equals("")) {

            form.setSenderUserId(senderId);

            List<EnterpriseModelTagDto> users = new ArrayList<>();
            if (form.isAll()) {
                users = enterpriseDatabaseService.getUserIdsByAgencyCode(agencyCode);
            } else {

                // get profile-codes from profileCodesString
                List<String> profileCodes = new ArrayList<>();
                if (Objects.nonNull(form.getTagIds()) && form.getTagIds().size() > 0) {
                    profileCodes = enterpriseDatabaseService.getProfileCodesByTagIds(form.getTagIds());
                }

                // get profile-codes from profile-code-string
                if (Objects.nonNull(form.getProfileCodes())) {
                    List<String> profileCodesFromString = Arrays.asList(form.getProfileCodes().split(","));
                    if (profileCodes.size() > 0) {
                        profileCodes.addAll(profileCodesFromString);
                    } else {
                        profileCodes = profileCodesFromString;
                    }
                }

                // get user-id from profile-code-list
                users = enterpriseDatabaseService.getUserIdsByProfileCodes(agencyCode, profileCodes);
            }

            // client name
            ClientSimple client = databaseService.getClientSimple(senderId);
            String clientName = client.getName();

            for (EnterpriseModelTagDto user : users) {

                CreateEnterpriseMessageForm commonForm = new CreateEnterpriseMessageForm(form);
                commonForm.setReceiverUserId(user.getId());
                CommonMessage message = enterpriseDatabaseService.save(commonForm);

                try {
                    final HashMap<String, MultipartFile> uploadList;
                    if (filename.equals("null")) {
                        uploadList = fileService.compileUploadListAndUpdateForm(files, COMMON_MESSAGE_IMAGE_NAMES, message);
                    } else {
                        String[] imageNames = new String[1];
                        imageNames[0] = filename;
                        uploadList = fileService.compileUploadListAndUpdateForm(files, COMMON_MESSAGE_IMAGE_NAMES, imageNames, message);
                    }

                    final String directory = COMMON_MESSAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(message.getId()) + "/";
                    for (String key : uploadList.keySet()) {
                        fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    continue;
                }

                // 別スレッドで処理
                EnterpriseCastMessageThread thread = new EnterpriseCastMessageThread(
                        user,
                        clientName,
                        lineNotify,
                        mailerService,
                        mailMessageService
                );
                executor.submit(thread);

            }
        }
    }

    /**
     * オファーメッセージ詳細
     * 
     * @param id オファーID
     */
    @RequestMapping(value = "/client/offer-message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageDto> getOfferMessageClientDetails(@PathVariable Long id) {
        return databaseService.getOfferMessageExchange(id, Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID);
    }

    /**
     * 応募者メッセージ詳細
     * 
     * @param id 応募者ID
     */
    @RequestMapping(value = "/client/message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageDto> getSubscriberMessageClientDetail(@PathVariable Long id) {
        return databaseService.getMessageExchange(id, Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID);
    }

    /**
     * メッセージ登録(募集)
     * 
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/client/message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageLight registerMessage(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {
        message.setSenderId(auth.getUser().getId());
        User submitterUser = databaseService.getSubscriber(message.getSubscriberId()).getJob().getClient().getUser();
        mailerService.sendMail(
            submitterUser.getEmail(),
            "【クラウドキャスティング】新しいメッセージを受信しました",
            mailMessageService.getOrganizerMessage(auth.getUser().getName(), submitterUser.getName())
        );
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);

        MessageLight dto = databaseService.sendFromEnterprise(message, auth.getUser().getId(), Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID, submitterUser.getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }
    
    /**
     * オファーメッセージ登録
     * @param message オファーメッセージフォーム
     * @return 登録済オファーメッセージ
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/client/offer-message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageLight registerOfferMessageForUser(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {

        message.setSenderId(auth.getUser().getId());
        Offer offer = databaseService.getOffer(message.getOfferId());
        mailerService.sendMail(offer.getUserBySubmitterId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getOrganizerMessage(auth.getUser().getName(), offer.getUserBySubmitterId().getName()));
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
        MessageLight dto = databaseService.sendOfferMessageFromEnterprise(message, auth.getUser().getId(), Constants.Common.AccountType.ORGANIZER_ACCOUNT_ID, offer.getUserBySubmitterId().getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";
        
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /*
     * 増額申請のキャストステータス更新
     */
    @RequestMapping(value = "/acknowledgment/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public Boolean updateAcknowledgmentFlag(@PathVariable long id, @RequestParam("status") byte status,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        return databaseService.updateAcknowledgmentFlag(id, status);
    }

    /***********************************************************************
     * アカウント設定
     ***********************************************************************/

    // テンプレート取得
    @RequestMapping(value = "/template/{templateId}", method = RequestMethod.GET)
    public EnterpriseTemplates getTemplate(Model model, @PathVariable int templateId,
            @ModelAttribute("auth") AuthUserDto auth) {
        return enterpriseDatabaseService.getTemplate(auth.getUser().getId(), templateId);
    }

    // テンプレート取得
    @RequestMapping(value = "/template/list", method = RequestMethod.GET)
    public List<EnterpriseTemplates> getTemplateList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        return enterpriseDatabaseService.getTemplates(auth.getUser().getId());
    }

    // テンプレート作成
    @RequestMapping(value = "/template/create", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void createTemplate(Model model, @RequestPart("form") @Valid TemplateForm templateForm,
            BindingResult errResult, @ModelAttribute("auth") AuthUserDto auth) {

        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }

        EnterpriseTemplates enterpriseTemplates = new EnterpriseTemplates();
        enterpriseTemplates.setCreatedBy(auth.getUser().getId());
        enterpriseTemplates.setTitle(templateForm.getTitle());
        enterpriseTemplates.setTemplate(templateForm.getTemplate());
        enterpriseDatabaseService.saveTemplate(enterpriseTemplates);

    }

    // テンプレート編集
    @RequestMapping(value = "/template/edit", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void editTemplate(Model model, @RequestPart("form") @Valid TemplateForm templateForm,
            BindingResult errResult, @ModelAttribute("auth") AuthUserDto auth) {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }

        enterpriseDatabaseService.editTemplate(auth.getUser().getId(), templateForm);
    }
         
    // テンプレート削除
    @RequestMapping(value = "/template/delete/{templateId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void cdeleteTemplate(Model model, @PathVariable int templateId, @ModelAttribute("auth") AuthUserDto auth) {
        enterpriseDatabaseService.deleteTemplate(auth.getUser().getId(), templateId);
    }

    /**
     * アカウント情報変更
     */
    @RequestMapping(value = "/production/edit", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Object productionAccountEdit(
            @RequestPart("form") EditEnterpriseProductionForm form,
            @ModelAttribute("auth") AuthUserDto auth
    ) { 
        return enterpriseDatabaseService.editProduction(auth.getUser().getId(), form);
    }

    /**
     * アカウント情報変更申請
     */
    @RequestMapping(value = "/production/request", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Object productionAccountEditRequest(
            @RequestPart("form") @Valid RequestEnterpriseProductionForm form, BindingResult errResult,
            @ModelAttribute("auth") AuthUserDto auth
    ) throws IOException
    {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }
        sendMailForCustomer(form, auth);
        return null;
    }

    /**
     * メールカスタム
     *
     * @param form
     * @return
     */
    private String sendMailForCustomer(RequestEnterpriseProductionForm form, AuthUserDto auth) {
        List<String> addressList = Arrays.asList(sendMailToAddress.getTalent(), sendMailToAddress.getSupport(), sendMailToAddress.getBijin());
        String subject = "【CLOUDCASTING】アカウント変更申請の確認";
        String email = auth.getUser().getEmail();

        String body = makeMailBodyForCustomer(form, auth);

        try {
            // 本人
            mailerService.sendMail(email, subject, body);

            // 事務局
            for(String address : addressList){
                mailerService.sendMail(address, subject, body);
            }

        } catch (Exception e) {
            System.out.println(e);
        }

        return "";
    }
    
    /**
     * メールボディカスタム
     *
     * @param form
     * @return
     */
    private String makeMailBodyForCustomer(RequestEnterpriseProductionForm form, AuthUserDto auth) {

        String body = auth.getUser().getName() + " 様\n\n";
        body += HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        // contents
        body += makeInputData(form,auth);

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */

        body += "\n";
        body += FOOTER;

        return body;
    }
    /**
     * 入力データ作成
     *
     * @param form
     * @param auth
     * @return
     */
    private String makeInputData(RequestEnterpriseProductionForm form,AuthUserDto auth) {
        String data = "【 所属コード 】 " + (Objects.nonNull(getAgencyCode(auth)) ? getAgencyCode(auth) : "") + "\n";
        data += "【 アカウント名 * 】 " + (Objects.nonNull(form.getName()) ? form.getName() : "") + "\n";
        data += "【 アカウント名（カナ） * 】 " + (Objects.nonNull(form.getKana()) ? form.getKana() : "") + "\n";
        data += "【 パスワード * 】 " + (Objects.nonNull(form.getPassword()) ? form.getPassword() : "") + "\n";
        data += "【 メールアドレス * 】 " + (Objects.nonNull(form.getEmail()) ? form.getEmail() : "") + "\n";
        data += "【 担当者名 * 】 " + (Objects.nonNull(form.getStaffName()) ? form.getStaffName() : "") + "\n";
        data += "【 担当者名（カナ） * 】 " + (Objects.nonNull(form.getStaffNameKana()) ? form.getStaffNameKana() : "") + "\n";
        data += "【 電話番号 * 】 " + (Objects.nonNull(form.getTel()) ? form.getTel() : "") + "\n";
        data += "【 FAX番号 】 " + (Objects.nonNull(form.getFax()) ? form.getFax() : "") + "\n";
        data += "【 郵便番号 * 】 " + (Objects.nonNull(form.getZip()) ? form.getZip() : "") + "\n";
        data += "【 都道府県 * 】 " + (Objects.nonNull(form.getPrefectureName()) ? form.getPrefectureName() : "") + "\n";
        data += "【 住所１ * 】 " + (Objects.nonNull(form.getAddress1()) ? form.getAddress1() : "") + "\n";
        data += "【 住所２ * 】 " + (Objects.nonNull(form.getAddress2()) ? form.getAddress2() : "") + "\n";

        return data;
    }

    /***********************************************************************
     * キャスト管理
     ***********************************************************************/

    // キャストの仕事履歴一覧取得
    @RequestMapping(value = "/cast/job/history/{userId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<EnterpriseJobHistoryForCastDto> getJobHistoryPage(
        Model model, 
        @PathVariable int userId,
        @PathVariable int pageNumber, 
        @PathVariable int pageSize,
        @RequestParam Optional<Integer> sort,
        @ModelAttribute("auth") AuthUserDto auth) {
            
        String agencyCode = getAgencyCode(auth);
        if (!enterpriseDatabaseService.isExistAffiliationCast(userId, agencyCode)) {
            return null;
        }
        return enterpriseDatabaseService.getJobHistoryPage(userId, pageNumber, pageSize, sort.orElse(0));
    }

    // キャストの著作物の契約一覧取得
    @RequestMapping(value = "/cast/copyright-agreement/{userId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<EnterpriseCopyrightAgreementDto> getCopyrightAgreementPage(
        Model model, 
        @PathVariable int userId,
        @PathVariable int pageNumber, 
        @PathVariable int pageSize,
        @RequestParam Optional<Integer> filter,
        @ModelAttribute("auth") AuthUserDto auth) {

        String agencyCode = getAgencyCode(auth);
        if(!enterpriseDatabaseService.isExistAffiliationCast(userId, agencyCode)) {
            return null;
        }
        return enterpriseDatabaseService.getCopyrightAgreementPage(userId, pageNumber, pageSize, filter.orElse(0));
    }

    /***********************************************************************
     * スキル設定
     ***********************************************************************/

    /**
     * スキルリスト
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/skill/{profileCode}", method = RequestMethod.GET)
    public List<SkillDto> getSkill(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @PathVariable String profileCode
    ) {

        // プロフィールコードを取得できなければERROR
        if (Objects.nonNull(profileCode)) {
            List<SkillDto> list = databaseService.findByProfileCodeActive(profileCode);
            return list;

        } else {
            return null;
        }
    }

    /**
     * Get list extend website of model
     * @param model
     * @param auth
     * @param modelId
     * @return
     */
    @RequestMapping(value = "/extend-website/{modelId}", method = RequestMethod.GET)
    public List<ExtendWebsite> getExtendWebsite(
        Model model,
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable long modelId
    ) {
        // プロフィールコードを取得できなければERROR
        if (Objects.nonNull(modelId)) {
            return databaseService.getExtendWebsites(modelId);
        }
        return null;
    }

    /**
     * Skill設定 登録・更新
     * @param id 案件ID
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/skill/update", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SkillDto editSkill(
            @RequestParam ("encId") String encId,
            @RequestBody @Valid EditSkillForm form
    ) throws IOException
    {
        return databaseService.editSkillData(form);
    }

    /**
     * Extend Website設定 登録・更新
     * @return
     */
    @RequestMapping(value = "/extend-website/update/{modelId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Boolean updateExtendWebsite(@RequestBody @Valid List<ExtendWebsite> extendWebsites, @PathVariable Long modelId)
    {
        try {
            databaseService.updateExtendWebsiteChange(extendWebsites, modelId);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Skill設定情報を削除
     * @param id ID
     * @return 削除
     */
    @RequestMapping(value = "/skill/reject/{encId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public SkillDto skillReject(@PathVariable String encId, @ModelAttribute("auth") AuthModelDto auth){ return databaseService.skillReject(encId); }

    @RequestMapping(value = "/skill/reject-new/{encId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public SkillDto skillReject(@PathVariable String encId){
        return databaseService.skillReject(encId);
    }

    /***********************************************************************
     * サマリー
     ***********************************************************************/

    /**
     * キャストのサマリーを取得
     *
     * @param auth
     * @param showDate
     * @return
     * @throws ParseException
     */
    @RequestMapping(value = "/summary/cast", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public CastSummaryCount getCastSummary(
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = true) String showDate
    ) throws ParseException {
        Map<String, String> period = DateHelper.makeBeginAndEndOfMonth(showDate, BijinEnterpriseController.SUMMARY_DATE_FORMAT, null);
        CastSummaryCount test = summaryHelper.getCastSummary(getAgencyCode(auth), period.get(DateHelper.KEY_OF_BEGIN), period.get(DateHelper.KEY_OF_END));
        CastSummaryCount castSummary = summaryHelper.getCastSummaryFromData(auth.getUser().getId(), period.get(DateHelper.KEY_OF_BEGIN), period.get(DateHelper.KEY_OF_END));

        return castSummary;
    }

    /**
     * クライアントのサマリーを取得
     *
     * @param auth
     * @param showDate
     * @return
     * @throws ParseException
     */
    @RequestMapping(value = "/summary/client", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ClientSummaryCount getClientSummary(
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam String showDate
    ) throws ParseException {
        ClientSummaryCount clientSummary;
        Map<String, String> period = DateHelper.makeBeginAndEndOfMonth(showDate, BijinEnterpriseController.SUMMARY_DATE_FORMAT, null);
        if (auth.isAgency()) {
            clientSummary = summaryHelper.getClientSummaryFromData(auth.getUser().getId(), period.get(DateHelper.KEY_OF_BEGIN), period.get(DateHelper.KEY_OF_END));
        } else {
            // should throw Exceptions
            clientSummary = null;
        }
        return clientSummary;
    }

    /***********************************************************************
     * 登録ページ
     ***********************************************************************/

    @RequestMapping(value = "/regist/page/cast", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean registPageCastEdit(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid RegistPageCastForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES4, form);

        if(auth.getUser().getTypeId() == (byte) 3) {
            enterpriseDatabaseService.registPageCastEditProduction(auth.getUser().getId(), form);
        } else if (auth.getUser().getTypeId() == (byte) 8) {
            enterpriseDatabaseService.registPageCastEditAgent(auth.getUser().getId(), form);
        } else {
            return false;
        }
        String agencyCode = getAgencyCode(auth);
        if(agencyCode == null) {
            return false;
        }
        final String directory = IMAGE_UPLOAD_DIRECTORY4 + "/" + agencyCode + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return true;
    }

    @RequestMapping(value = "/regist/page/client", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean registPageClientEdit(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid RegistPageClientForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES5, form);
        enterpriseDatabaseService.registPageClientEditAgent(auth.getUser().getId(), form);
        String agencyCode = getAgencyCode(auth);
        if(agencyCode == null) {
            return false;
        }
        final String directory = IMAGE_UPLOAD_DIRECTORY4 + "/" + agencyCode + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return true;
    }

    /**
     * 与えられた年に対し、サマリーを返却
     *
     * @param auth
     * @param userId
     * @param year
     * @return
     */
    @RequestMapping(value = "/summary/year", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public List<EnterpriseSummaryCount> getCastSummaryYear(
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = true) long userId,
            @RequestParam(required = true) int typeId,
            @RequestParam(required = true) int targetId,
            @RequestParam(required = true) int year
    ) {
        // 指定年の1/1から
        Calendar beginCal = Calendar.getInstance();
        beginCal.set(Calendar.YEAR, year);
        beginCal.set(Calendar.MONTH, 0);
        beginCal.set(Calendar.DATE, 1);
        java.sql.Date begin = new java.sql.Date(beginCal.getTimeInMillis());

        // 指定の翌年の1/1以前まで
        Calendar endCal = Calendar.getInstance();
        endCal.set(Calendar.YEAR, year + 1);
        endCal.set(Calendar.MONTH, 0);
        endCal.set(Calendar.DATE, 1);
        java.sql.Date end = new java.sql.Date(endCal.getTimeInMillis());

        List<EnterpriseSummaryCount> summaries = enterpriseDatabaseService.getEnterpriseSummaryCount(userId, typeId, targetId, begin, end);
        return summaries;
    }

    /**
     * AgencyでもProductionでもagency_codeを取得
     * @param auth
     * @return
     */
    private String getAgencyCode(AuthUserDto auth) {

        // Agencyを持ってるのはagencyだけ。Userはenterpriseリリース後は両方持つ。
        if (Objects.nonNull(auth.getAgency())) {
            return auth.getAgency().getAgencyCode();
        } else if (Objects.nonNull(auth.getUser())) {
            return databaseService.getAgencyCodeById(auth.getUser().getId());
        } else {
            //should throw exception
            return null;
        }
    }

    private static Long getAuthOrganizerId(AuthUserDto auth){
        Long organizerId = null;
        if(auth.getUser() != null)organizerId = auth.getUser().getId();
        return organizerId;
    }

    private static String getAuthAgencyCode(AuthUserDto auth){
        String agencyCode = null;
        if(auth.getAgency() != null)agencyCode = auth.getAgency().getAgencyCode();
        return agencyCode;
    }

    @RequestMapping(value = "/offer-type-list", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<OfferType> getListOfferType(@ModelAttribute("auth") AuthUserDto auth) {
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByStatus();
        return offerTypeList;
    }

    @RequestMapping(value = "cast-recommend/getInputRecommend", method = RequestMethod.GET)
    public Map<String, Object> getCastRecommendDetail(@ModelAttribute("auth") AuthUserDto auth,
                                                      @Valid @NotNull @RequestParam Long modelId,
                                                      @Valid @NotNull @RequestParam Long jobId) {
        if (enterpriseCastRecommendService.validateModel(getAgencyCode(auth), modelId)) {
            ModelRecommend modelRecommend = databaseService.getUserRecommend(modelId);
            JobForCastRecommend jobForCastRecommend = databaseService.getJobForCastRecommend(jobId);
            ClientForCastRecommend clientForCastRecommend = databaseService.getClientForCastRecommend(auth.getUser().getId());
            PublicModelLimitProfileDto limitModelByProfileCode = databaseService.getLimitModelByProfileCode(modelRecommend.getProfileCode());
            if (Objects.isNull(modelRecommend)) {
                throw new BCCEntityNotFoundException("キャストはこのプロダクションに属しない");
            }
            if (Objects.isNull(jobForCastRecommend)) {
                throw new BCCEntityNotFoundException("こちらのジョブは見つかりません");
            }
            jobForCastRecommend.setObfuscatedJobId(BigIntObfuscator.obfuscate(jobId));
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("logo", limitModelByProfileCode.getLogo());
            responseData.put("cast", modelRecommend);
            responseData.put("client", clientForCastRecommend);
            responseData.put("job", jobForCastRecommend);
            return responseData;
        }
        throw new BCCEntityNotFoundException("キャストはこのプロダクションに属しない");
    }

    @RequestMapping(value = "/cast-recommend/sendCastRecommendToClient", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> sendCastRecommendToClient(@ModelAttribute("auth") AuthUserDto auth,
                                                         @ModelAttribute @Valid CastRecommendForm castRecommendForm) throws IOException, MessagingException {


        enterpriseCastRecommendService.validateCastRecommend(castRecommendForm);
        Map<String, Object> responseData = new HashMap<>();
        if (enterpriseCastRecommendService.validateModel(getAgencyCode(auth), castRecommendForm.getModelId())) {
            final String directory = IMAGE_UPLOAD_DIRECTORY5 + "/" + String.valueOf(castRecommendForm.getJobId())+"/"
                    + String.valueOf(castRecommendForm.getModelId()) + "/";

            String urlImage1 = null;
            String urlImage2 = null;
            String urlMovie = null;
            if (Objects.nonNull(castRecommendForm.getImage1())) {
                urlImage1 = directory + "image1." + FileService.getFileExtension(castRecommendForm.getImage1());
                fileService.uploadFileToS3(awsBucketName, castRecommendForm.getImage1(), urlImage1);
            }
            if (Objects.nonNull(castRecommendForm.getImage2())) {
                urlImage2 = directory + "image2." + FileService.getFileExtension(castRecommendForm.getImage2());
                fileService.uploadFileToS3(awsBucketName, castRecommendForm.getImage2(), urlImage2);
            }

            if (Objects.nonNull(castRecommendForm.getVideo())) {
                urlMovie = directory + "movie." + FileService.getFileExtension(castRecommendForm.getVideo());
                fileService.uploadFileToS3(awsBucketName, castRecommendForm.getVideo(), urlMovie);
            }

            enterpriseCastRecommendService.saveCastRecommed(castRecommendForm, urlImage1, urlImage2, urlMovie);

            responseData.put("status", true);

            //HBlab 20210526 Send mail when production recommend cast
            sendMailNotificastionToClient(castRecommendForm);
        } else {
            throw new BCCEntityNotFoundException("キャストはこのプロダクションに属しない");
        }
        return responseData;
    }

    public void sendMailNotificastionToClient(CastRecommendForm castRecommendForm) throws MessagingException {
        String subdomainAlliance = databaseService.findSubdomainAlliance(castRecommendForm.getJobId());
        String subdomain = "";
        if (StringUtils.isNotBlank(subdomainAlliance)) {
            subdomain = subdomainAlliance + ".";
        }
        JobForMailDto job = databaseService.findJobById(castRecommendForm.getJobId());
        String clientMail = databaseService.findClientEmailById(job.getClientId());
        String castName = databaseService.findCastNameById(castRecommendForm.getModelId());
        String title = "提案受付｜クラウドキャスティング｜プロダクションから提案が届きました";
        String mailBody = job.getClientName() + "さま\n\n"
                + castName + "さんからの提案が届きました。\n\n"
                + "詳細は、\n"
                + "「オファー管理＞登録したオファー＞プロダクションからの提案」から\n"
                + "ご確認いただけます。\n"
                + "提案条件を了承し起用する場合は「提案条件からオファー作成」のボタンから\n"
                + "指名オファーを作成していただけます。\n"
                + "----------------------------------------\n"
                + "［ログイン画面］\n"
                + "https://" + subdomain + "cloudcasting.jp/client/top\n"
                + "［登録したオファー］\n"
                + job.getJobName()
                + "\n"
                + "https://" + subdomain + "cloudcasting.jp/client/job/" + BigIntObfuscator.obfuscate(castRecommendForm.getJobId())
                + "\n"
                + "※ 確認にはログインが必要です\n"
                + "----------------------------------------\n\n"
                + "----------★CHECK★ご利用ガイド----------\n\n"
                + "▼プロダクションからの提案機能\n"
                + "https://guide.cloudcasting.jp/howtouse/select/rfp/\n\n"
                + "▼キャストのプロフィールを見る\n"
                + "https://guide.cloudcasting.jp/howtouse/profile/cast-profile/\n\n"
                + "━━━━━━━━━━━━━━━\n"
                + "クラウドキャスティング\n"
                + "https://cloudcasting.jp/\n"
                + "\n"
                + "■ご利用ガイド：\n"
                + "https://guide.cloudcasting.jp\n"
                + "■お問い合わせ：\n"
                + "https://cloudcasting.jp/contact/\n"
                + "■お電話：\n"
                + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE2 + "\n"
                + "（平日10:00〜18:00）\n"
                + "\n"
                + "【運営会社】\n"
                + "BIJIN&Co.株式会社\n"
                + Constants.CompanyDetail.ADDRESS
                + "https://www.bijin-co.jp/\n"
                + "━━━━━━━━━━━━━━━\n"
                + "このメールは自動送信メールです。\n"
                + "返信いただけませんのでご注意ください。\n"
                + "━━━━━━━━━━━━━━━";
        mailerService.sendMail(clientMail, title, mailBody);
    }

    @RequestMapping(value = "/cast-recommend/list", method = RequestMethod.GET)
    public Map<String, Object> CastRecommendList(@RequestParam @Valid @NotNull Long jobId,
                                                 @ModelAttribute("auth") AuthUserDto auth) {
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("cast", databaseService.getCastRecommendListByJobId(jobId, null));
        return responseData;
    }

    @RequestMapping(value = "/offer-message/getOfferStatus/{id}", method = RequestMethod.GET)
    public @ResponseBody Map<String,Byte> getOfferStatus(@PathVariable Long id) {
        Map<String,Byte> statusMap = new HashMap<>();
        statusMap.put("offerId",databaseService.getOfferStatus(id));
        return statusMap;
    }

    @RequestMapping(value = "cast-recommend", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public CastRecommend getCastRecommend(@ModelAttribute("auth") AuthUserDto auth,
                                                      @Valid @NotNull @RequestParam Long modelId,
                                                      @Valid @NotNull @RequestParam Long jobId) {
        return enterpriseCastRecommendService.getCastRecommend(jobId, modelId);
    }

    /**
     * Register report
     *
     * @param form CreateReportForm
     * @return report dto
     */
    @RequestMapping(value = "cast/report", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto registerReport(
            @RequestBody CreateReportForm form) {
        String profileCode = databaseService.getModelProfileCodeByModelId(form.getModelId());
        return databaseService.createReport(form, profileCode);
    }

    /**
     * Get detail of report
     *
     * @param id   id of report
     * @param auth user ep
     * @return map of report dto
     */
    @RequestMapping(value = "cast/report-detail", method = RequestMethod.GET)
    public Map<String, ReportDto> getReportDetail(@RequestParam @Valid @NotNull Long id,
                                                  @ModelAttribute("auth") AuthUserDto auth) {
        Map<String, ReportDto> responseData = new HashMap<>();
        Report report = databaseService.getReport(id);
        responseData.put("result", new ReportDto(report));
        return responseData;
    }

    @RequestMapping(value = "/payment/detail/{obfuscatedPaymentId}", method = RequestMethod.GET)
    @Transactional
    public Map<Object, Object> getPaymentStatementDetail(@PathVariable String obfuscatedPaymentId) {

        final long paymentId = BigIntObfuscator.deobfuscate(obfuscatedPaymentId);
        CastPaymentStatementMonthDetailPageDto paymentMonth = databaseService.getPaymentMonthDetail(paymentId);
        String profileCode = paymentMonth.getProfileCode();
        Date paymentDate = paymentMonth.getPaymentDate();
        Calendar cal = Calendar.getInstance();
        cal.setTime(paymentDate);
        List<CastPaymentStatementDetailPageDto> paymentDetails = databaseService.getPaymentStatementDetail(profileCode, paymentDate, paymentMonth.getVersion());
        Map<Object, Object> responseData = new HashMap<>();
        responseData.put("paymentMonth", paymentMonth);
        responseData.put("paymentDetails", paymentDetails);
        return responseData;
    }

    private MultipartFile getCopyFile(Long id, String fileName){
        byte[] fileContentBytes = fileService.getFileFromS3InByteArray(awsBucketName, "uploaded/job/" + id + "/" + fileName);
        MultipartFile result = new MockMultipartFile("file",fileName, null, fileContentBytes);
        return result;
    }

    @RequestMapping(value = "/operation_detail/{jobId}/{castId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public JobDateDTO getJobDate(@PathVariable long jobId, @PathVariable long castId) {
        return operationDetailService.getJobDate(jobId, castId);
    }

    private Message generateSystemMessage(Offer offer, String message, byte displayFlag) {
        return new Message(
                offer,
                Constants.System.Message.SENDER_ID,
                Constants.System.Message.SENDER_TYPE,
                new Date(),
                Constants.System.Message.RECEIVER_ID,
                Constants.System.Message.RECEIVER_TYPE,
                message,
                Constants.Message.ReadFlg.NOT_READ,
                null,
                displayFlag,
                null,
                null
        );
    }

}
