package jp.cloudcasting.bijin.portal.controller.api;

import com.google.common.collect.ImmutableMap;
import com.opencsv.CSVWriter;
import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.dto.MailToSendDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAccessToken;
import jp.cloudcasting.bijin.common.enums.IncreaseType.IncreaseRemunerationType;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.common.enums.admin.agency.AuthorityLevel;
import jp.cloudcasting.bijin.common.enums.message.OfferStatus;
import jp.cloudcasting.bijin.common.enums.message.SubscriberStatus;
import jp.cloudcasting.bijin.common.exception.AllianceException;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseAccessTokensRepository;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.MailToSendService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;
import jp.cloudcasting.bijin.portal.dto.admin.CastPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.dto.csv.BankAccountCsvDto;
import jp.cloudcasting.bijin.portal.dto.csv.OrganizerCsvDto;
import jp.cloudcasting.bijin.portal.dto.csv.SettlementOrderCsvDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseNotificationSettingDto;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastDetailSearchForm;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastModelListSearchForm;
import jp.cloudcasting.bijin.portal.form.admin.AdminEditProfileLimitedForm;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.response.form.AdminDraftResponseForm;
import jp.cloudcasting.bijin.portal.service.AutoMessageOfferService;
import jp.cloudcasting.bijin.portal.service.ClientService;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.IndustryTypeAndMaterialService;
import jp.cloudcasting.bijin.portal.service.JobNotPublicByTagService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.service.sns.post.draft.SnsPostDraftService;
import jp.cloudcasting.bijin.portal.service.sns.post.insight.SnsPostInsightService;
import jp.cloudcasting.bijin.portal.service.sns.post.report.SnsPostReportService;
import jp.cloudcasting.bijin.portal.thread.*;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.CsvBuilder;
import jp.cloudcasting.bijin.portal.util.CsvReaderUtil;
import jp.cloudcasting.bijin.portal.util.CsvResponseEntityCreator;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import jp.cloudcasting.bijin.portal.util.ZenkakuKatakanaToHankakuKatakanaUtil;
import jp.cloudcasting.bijin.portal.util.ZipIO;
import jp.cloudcasting.bijin.portal.util.ZipResponseEntityCreator;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.entity.JobCancelEntity;
import jp.cloudcasting.bijin.v2.model.dto.SettlementForCsv;
import jp.cloudcasting.bijin.v2.model.enums.CancelStatus;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import jp.cloudcasting.bijin.v2.model.enums.JobType;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.OfferService;
import jp.cloudcasting.bijin.v2.service.PaymentService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import jp.cloudcasting.bijin.v2.util.NumericUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import javax.mail.MessagingException;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import java.io.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.PathMatcher;
import java.util.stream.Collectors;

import jp.cloudcasting.bijin.portal.Constants.User.Role;

/**
 * アカウント REST API コントローラ
 */
@RestController
@RequestMapping("admin/api")
@Secured({Role.ADMIN,Role.SUPER_ADMIN,Role.MANAGE_ADMIN})
@Transactional(readOnly = true)
public class BijinSystemAdminRestController {

    private static String IMAGE_UPLOAD_DIRECTORY = "model";
    private static String[] JOB_TEMPLATE_IMAGE_NAMES = {"mainImg"};
    private static String JOB_TEMPLATE_IMAGE_UPLOAD_DIRECTORY = "job_template";
    private static String[] IMAGE_NAMES = {"bmsImageHash1","image2","image3","image4"};
    private static String JOB_IMAGE_UPLOAD_DIRECTORY = "job";
    private static String[] JOB_IMAGE_NAMES = {"mainImg", "img1", "img2", "img3", "recommendImg"};
    private static String IMAGE_UPLOAD_DIRECTORY2 = "message";
    private static String[] IMAGE_NAMES2 = {"img"};
    private static String NOTICE_IMAGE_UPLOAD_DIRECTORY = "notice";
    private static String[] NOTICE_IMAGE_NAMES = {"mainImg"};
    private static String[] IMAGE_NAMES3 = {"identification1","identification2","identification3","identification4"};
    private static String IMAGE_UPLOAD_DIRECTORY3 = "client";
    private static String[] IMAGE_NAMES4 = {"castListImg", "castPanelImg", "clientLogoImg", "clientBackgroundImg", "clientAboutImg1", "clientAboutImg2"};
    private static String IMAGE_UPLOAD_DIRECTORY4 = "castlist";
    private static String[] IMAGE_NAMES5 = {"mainImg"};
    private static String TAG_IMAGE_UPLOAD_DIRECTORY = "genre";
    private static String CASTLIST_IMAGE_UPLOAD_DIRECTORY = "castlist";
    private static String[] CASTLIST_IMAGE_NAMES = {"castgenreImage", "headerImage", "ogImage"};
    private static List<String> NOTIFY_ADDRESS = Arrays.asList("prod-info@bijin-co.jp");
    private static String[] IMAGE_NAMES6= { "ogImage", "favicon", "logoImg", "loginHeaderBackgroundImg", "loginHeaderImg"};
    private static String IMAGE_UPLOAD_DIRECTORY6 = "alliance";
    private static String[] PAYMENT_MONTH_CSV_COLUMNS = {"プロフィールコード","振込日","合計_支払金額","合計_源泉徴収税額","合計_CCサービス利用料","振込手数料","振込先銀行","振込先支店","預金種目","口座番号","口座名義（カナ）"};
    private static String[] PAYMENT_STATEMENT_CSV_COLUMNS = {"プロフィールコード", "振込日", "決済ID", "支払金額", "源泉徴収税額", "CCサービス利用料"};
    private static String UPDATE_PAYMENT_CLIENT_MESSAGE = "[事務局からのお知らせ]\n\n増額報酬の承認を致しました。\nキャストからの返事をお待ち下さい。\n\n[ステータス]\n事務局承認";
    private static String IMAGE_UPLOAD_CLIENT_CAROUSEL = "clientCarousel";
    private static String[] IMAGE_NAMES_CLIENT_CAROUSEL = {"bannerImg"};

    private static String FILE_TAG_CAST_CSV_PATTERN = "TAG_CAST_%d.csv";
    private static String CSV_NEW_LINE_SEPARATOR = "\n";
    private static String CSV_CONTENT_TYPE_VAL = "text/csv; charset=MS932";
    private static String CSV_CHAR_SET = "MS932";

    @Autowired
    DatabaseService databaseService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

	@Autowired
	LineNotify lineNotify;

    @Autowired
    FileService fileService;

    @Autowired
    BankAccountCsvDtoRepository bankAccountCsvDtoRepository;

    @Autowired
    IncreaseRemunerationRepository increaseRemunerationRepository;

    @Autowired
    SubscriberCsvDtoRepository subscriberCsvDtoRepository;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    JobForCsvRepository jobForCsvRepository;

    @Autowired
    AgencyForCsvRepository agencyForCsvRepository;

    @Autowired
    GenreRepository genreRepository;
    
    @Autowired
    AgencyRepository agencyRepository;

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    PaymentCsvDtoRepository paymentCsvDtoRepository;

    @Autowired
    MyNumberRepository myNumberRepository;

    @Autowired
    MyNumberPagingRepository myNumberPagingRepository;

    @Autowired
    ReportForAdminPagingRepository reportForAdminPagingRepository;

    @Autowired
    ReportForAdminRepository reportForAdminRepository;

    @Autowired
    UserLightRepository UserLightRepository;

    @Autowired
    JobForBatchRepository jobForBatchRepository;
    
    @Autowired
    UserRepository userRepository;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    EnterpriseAccessTokensRepository enterpriseAccessTokensRepository;
    
    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    AllianceHasOfferTypeRepository allianceHasOfferTypeRepository;

    //HBLAB 20210311 Add repositories
    @Autowired
    CCJobTemplateRepository ccJobTemplateRepository;

    @Autowired
    AllianceJobTemplateRepository allianceJobTemplateRepository;

    @Autowired
    OfferFieldRequireRepository offerFieldRequireRepository;

    @Autowired
    HttpSession session;

    @Autowired
    MailToSendService mailToSendService;

    @Autowired
    IndustryTypeAndMaterialService industryTypeAndMaterialService;

    @Autowired
    SnsPostInsightService snsPostInsightService;

    @Autowired
    Ok ok;

    @Autowired
    SnsPostDraftService snsPostDraftService;

    @Autowired
    SnsPostReportService snsPostReportService;

    @Autowired
    OperationDetailService operationDetailService;

    @Autowired
    AutoMessageOfferRepository autoMessageOfferRepository;

    @Autowired
    MessageRepository messageRepository;

    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    SnsRepository snsRepository;

    @Autowired
    UserForEmailRepository userForEmailRepository;

    @Autowired
    ClientCarouselService clientCarouselService;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Value("${server.name}")
    private String serverName;

    @Autowired
    JobNotPublicByTagService jobNotPublicByTagService;

    @Autowired
    AutoMessageOfferService autoMessageOfferService;

    @Autowired
    ClientService clientService;

    @Autowired
    OfferService offerService;

    @Autowired
    PopupNotificationService popupNotificationService;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    PaymentService paymentService;

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    AdminService adminService;

    @Autowired
    CciProperties cciProperties;

    private static String REGISTRATION_MAIL_SUBJECT = "登録メール";
    private static String MESSAGE_SEND = "新しいメッセージを受信しました。"
                                            +"ログインして「メッセージ」をご確認ください。"
                                            +"メッセージ内容によっては返信が必要な場合があります。"
                                            +"その際は＜至急ご返信＞をお願いします。"
                                            +"https://cloudcasting.jp/cast/login-form";
	private static String STATUS_UPDATE = "【CLOUDCASTING】応募結果が更新されました。CLOUDCASTINGにログインして「あなたのお仕事履歴」「メッセージ」をご確認ください。";
    private static String STATUS_UPDATE_UNDERREVIEW = "応募結果が【検討中】になりました。"
                                                        +"「あなたのお仕事履歴」「メッセージ」をご確認ください。"
                                                        +"https://cloudcasting.jp/cast/login-form";
	private static String OFFER_GET = "あなたに特別な【指名オファー】が届きました！"
	                                    +"ログインして「あなたのお仕事履歴」をご確認してください。"
	                                    +"締切日までに賛否に関わらず必ず回答してください。"
	                                    +"https://cloudcasting.jp/cast/login-form";

    //60秒以上使用されていないスレッドは廃棄する
    ExecutorService executor = Executors.newCachedThreadPool();
    /**
     * 案件一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<JobClientLightDto> getJobsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> requestNum,
            @RequestParam Optional<String> clientName,
            @RequestParam Optional<String> kanaClientName,
			@RequestParam Optional<String> agentCode,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> jobId,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
    	/** TODO 呼び先変更
    	 * 掲載前：approbalStatusが承認済以外
    	 * 掲載中：承認済みで募集終了前のもの(募集前の案件も含む)
    	 * 掲載終了：募集終了
    	 */
        return adminService.getJobsPage(
                pageNumber, pageSize, requestNum.orElse(null),
                clientName.orElse(null),
                kanaClientName.orElse(null),
                agentCode.orElse(null),
                jobName.orElse(null),
                jobId.orElse(null),
                sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * 案件単体を取得
     */
    @RequestMapping(value = "/job/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public JobDto getJob(@PathVariable long id, @ModelAttribute("auth") AuthUserDto aut) {
        Job job = databaseService.getJob(id);
        JobDto jobDto = new JobDto(job);
        return jobDto;
    }

    @GetMapping("/findAllTagsByJobId/{jobId}")
    public ResponseEntity<Iterable<Integer>> findTagsByJobId(@PathVariable long jobId) {
        return new ResponseEntity<>(jobNotPublicByTagService.findTagsByJobId(jobId), HttpStatus.OK);
    }

    /**
     * 案件ステータス編集
     * @param id 案件ID
     * @param job 案件フォーム
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editJob(
    		@PathVariable long id,
    		@RequestBody @Valid AdminEditJobForm form,
    		@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	if(form.getApprovalStatus() == 4 && !databaseService.getSubscribersByJob(id).isEmpty()){
    		databaseService.failAllApplicants(id);
    	}

    	// set approved time for job and save
        if (form.getApprovalStatus() == 2) {
            databaseService.saveApprovedDateForJob(id);
        }
        
        // 
        JobDto result = databaseService.adminEditJob(id, form, auth.getUser().getId());

        // save all job not public by tag
        jobNotPublicByTagService.saveAllJobNotPublicByTag(form.getId(), form.getTagNotPublicList());

        if(result == null) return null;

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Client client = databaseService.getJob(id).getClient();
        User user =client.getUser();
        Long allianceId = user.getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = true;
        byte typeId = user.getTypeId();

        //承認か否認時のみLINE通知を行う。
        if(form.getApprovalStatus() == 2 || form.getApprovalStatus() == 3)
        {
            String lineTitle = form.getApprovalStatus() == 2 ? "【承認公開】オファーが承認されました ｜ " : "【否認】オファーが否認されました ｜ ";
            //clientがagency(プロダクションorエージェント)か判別する。
            String agencyCode = client.getAgencyCode();
            //agencyならLINE通知
            if(typeId == 3 || typeId == 8)
            {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(client.getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(client.getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                        accessToken.getLine(),
                        lineTitle + result.getJobName() +" ｜ https://cloudcasting.jp/enterprise/create-offer"
                        );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }
        }

        String mailTitle = "";
        switch(form.getApprovalStatus())
        {
            case 2:
            mailTitle = "承認公開｜クラウドキャスティング｜募集オファーの承認・公開されました";
            break;
            case 3:
            mailTitle = "否認｜クラウドキャスティング｜募集オファーが否認されました";
            break;
            case 4:
            mailTitle = "取下げ｜クラウドキャスティング｜募集オファーが取下げられました";
            break;
            default:
            break;
        }

        if(isSendEmailToClient)
        {
            if(StringUtils.isNotEmpty(subdomain)){
                mailerService.sendMail(user.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminJobEditMessageAlliance(user.getName(),
                                                                                subdomain,
                                                                                result.getJobName(),
                                                                                result.getId(),
                                                                                result.getJobType(),
                                                                                helpEmail,
                                                                                allianceName,
                                                                                form.getApprovalStatus()
                                                                                ));
            }
            else if(typeId == 8)
            {
                mailerService.sendMail(user.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminJobEditMessageAgent(user.getName(),
                                                                                result.getJobName(),
                                                                                result.getApprovalStatus()
                                                                                ));
            }
            else if(typeId == 3){
                mailerService.sendMail(user.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminJobEditMessageProduction(user.getName(),
                                                                                result.getJobName(),
                                                                                result.getApprovalStatus()
                                                                                ));
            }
            else{
                mailerService.sendMail(user.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminJobEditMessageClient(user.getName(),
                                                                                result.getJobName(),
                                                                                result.getId(),
                                                                                result.getJobType(),
                                                                                form.getApprovalStatus()
                                                                                ));
            }
        }

        
    	//if(job.approvalStatus == 2 && job.getPasslevel() != null && approvaladmin権限がない)){
    	//	return null;
    	//}else{
    	return result;
    	//}
    }

    /**
     * 案件編集
     * @param id 案件ID
     * @param job 案件フォーム
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editDetailJob(
    		@PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid AdminEditJobForm job,
    		@ModelAttribute("auth") AuthUserDto auth) throws IOException {
    	job.setId(id);
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, JOB_IMAGE_NAMES, job);

        Date dateDefault = new Date();
        job.setMainImg(fileService.addTimeStampToImageName(job.getMainImg(), dateDefault));
        job.setImg1(fileService.addTimeStampToImageName(job.getImg1(), dateDefault));
        job.setImg2(fileService.addTimeStampToImageName(job.getImg2(), dateDefault));
        job.setImg3(fileService.addTimeStampToImageName(job.getImg3(), dateDefault));
        job.setRecommendImg(fileService.addTimeStampToImageName(job.getRecommendImg(), dateDefault));

        JobDto dto = databaseService.adminEditJob(id, job, auth.getUser().getId());
        jobRepository.updateClientIdById(job.getClientId(), dto.getId());

        // delete all old jobs by jobId
        jobNotPublicByTagService.deleteJobNotPublicByJobId(job.getId());

        // save all job not public by tag
        jobNotPublicByTagService.saveAllJobNotPublicByTag(job.getId(), job.getTagNotPublicList());
        final String jobToken = BigIntObfuscator.obfuscate(dto.getId());
        final String directory = JOB_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            fileService.deleteOldFileInS3(awsBucketName, directory + key);
            executor.execute(() -> {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + fileService.addTimeStampToImageName(key, dateDefault));
                String requestUrl = "https://" + serverName + "/uploaded/" + JOB_IMAGE_UPLOAD_DIRECTORY + "/" + jobToken + "/" + fileService.addTimeStampToImageName(key, dateDefault) ;
                fileService.resizeImageJobLambda(requestUrl);
            });

        }
    	return dto;
    }

    /**
     * クライアント識別子が存在することを確認してください
     * @param clientId クライアントの識別
     * @return クライアントが存在する場合は true または false
     */
    @RequestMapping(value = "/job/find/{clientId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public BaseResponseDto checkClientId (@PathVariable long clientId) {
        return clientService.checkClientId(clientId);
    }

    @RequestMapping(value = "/job/clientName/{clientId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ClientDto getClientName(@PathVariable long clientId) {
        return new ClientDto(databaseService.getClient(clientId));
    }


    /**
     * 案件詳細からの応募者一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件に応募した応募者一覧
     */
    @RequestMapping(value = "/job/subscriber/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SubscriberDto> getSubscribersByJob(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<String> subscriberName,
            @PathVariable long jobId) {
        return databaseService.getSubscribersModalByJob(jobId, pageNumber, pageSize, sortColumn.orElse(null),subscriberStatus.orElse(null),subscriberName.orElse(null), order.orElse(null),null);
    }

    /**
     * 対象案件の応募者リスト取得(一括メッセージ用)
     * @return 応募者一覧
     */
    @RequestMapping(value = "/job/subscriber/list/{jobId}/{jobType}", method = RequestMethod.GET)
    public List<SubscriberForMultipleMessageDto> getSubscribersListByJobId(@PathVariable long jobId, @PathVariable byte jobType) {
        return databaseService.getModelListForMultipleMessage(jobId, jobType);
    }

    /**
     * 応募者一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 応募者一覧
     */
    @RequestMapping(value = "/subscriber/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SubscriberDto> getSubscribersByAdmin(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<Byte> messageFlg,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> castName,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getSubscribersPageByAdmin(
                pageNumber >= 0 ? pageNumber : 0, //TODO: pageNumberが0未満にならないように修正
                pageSize,
                subscriberStatus.orElse(null),
                messageFlg.orElse(null),
                jobName.orElse(null),
                castName.orElse(null),
                sortColumn.orElse(null),
                order.orElse(null));
    }

    /**
     * 応募者一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 応募者一覧
     */
    @RequestMapping(value = "/subscriber_light/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SubscriberForListDto> getLightSubscribersByAdmin(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<Byte> messageFlg,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> castName,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getSubscribersByAdmin(
                pageNumber >= 0 ? pageNumber : 0, //TODO: pageNumberが0未満にならないように修正
                pageSize,
                subscriberStatus.orElse(null),
                messageFlg.orElse(null),
                jobName.orElse(null),
                castName.orElse(null),
                sortColumn.orElse(null),
                order.orElse(null));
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
    public void changeSubscriberStatus(@PathVariable long id, @RequestBody @Valid EditSubscriberForm subscriber, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	//mailerService.sendMail(databaseService.getSubscriber(id).getEmail(), "【CLOUDCASTING】応募結果が更新されました", mailMessageService.subscriberPassMessage(databaseService.getSubscriber(id).getNickname(), auth.getUser().getName()));
    	//TODO: TITLEの内容を変更する
        //HBLAB 20200122 get subcriber by id
        SubscriberForAdminMessage entity = databaseService.getSubscriberForAdminMessage(id);
        Subscriber subscriberEntity = databaseService.getSubscriber(id);

        byte afterStatus = subscriber.getSubscriberStatus();
        byte beforeStatus = subscriberEntity.getSubscriberStatus();

        databaseService.changeStatus(id, subscriber, auth.getUser().getId());
		if( afterStatus == ( byte ) 3 && beforeStatus != afterStatus) {
            String lineAccessToken = snsRepository.getLineAccessTokenByModelId(subscriberEntity.getModelId());
            if(StringUtils.isNotBlank(lineAccessToken)) {
                lineNotify.callEvent(lineAccessToken, STATUS_UPDATE_UNDERREVIEW);
            }
			autoMessageOfferService.sendAutoMessageOffer(subscriberEntity, null, Constants.AutoMessageOfferStatus.CONSIDER);

            //send mail
            AutoMessageOffer autoMessage = autoMessageOfferRepository.findByOfferIdAndOfferStatus(subscriberEntity.getJob().getId(), Constants.AutoMessageOfferStatus.CONSIDER);
            String subdomain = "";
            String allianceName = "";
            String helpEmail = "";
            //client information
            UserForEmail client = userForEmailRepository.findClientBySubscriberId(id);
            //cast information
            UserForEmail cast = userForEmailRepository.findCastBySubscriberId(id);
            //setting to client
            if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.CLIENT_ACCOUNT_ID) {
                Long allianceId = client.getAllianceId();
                if (allianceId != null) {
                    Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                    if (clientAlliance.isPresent()) {
                        subdomain = clientAlliance.get().getSubdomain();
                        allianceName = clientAlliance.get().getName();
                        helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                    }
                }
                mailToSendService.sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, client, true, client.getTypeId());
            }
            //setting to cast
            if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.SUBSCRIBER_ACCOUNT_ID) {
                //send mail
                mailerService.sendMail(
                        cast.getEmail(),
                        "【クラウドキャスティング】新しいメッセージを受信しました",
                        mailMessageService.getClientMessage(cast.getName(), client.getName()));
            }
		} else if (afterStatus == (byte) 4 && beforeStatus != afterStatus) {
            //ステータス:不合格
            //HBLAB 20210120 send mail type fail to cast
            if(entity.getEmail() != null) {
                mailerService.sendMail(entity.getEmail(), "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessageFromAdmin(entity.getNickname(), entity.getJobName()));
            }
        }

        sendChangeStatusMessage(entity.getId(), null, entity.getModelId(), auth, subscriber.getSubscriberStatus(),
                subscriberEntity.getProfileCode());
    }

    /**
     * Get client message by status
     * @param status subscriber status
     * @return client message
     */
    private String getAdminMessageByStatusClient(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status != Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageAdminClient(status, settlementStatus);
    }

    /**
     * Get cast message by status
     * @param status subscriber status
     * @return cast message
     */
    private String getAdminMessageByStatusCast(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status == Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageAdminCast(status, settlementStatus);
    }

    /**
     * 応募者ステータス一括変更
     * @param jobId クライアントID
     * @param jobType 案件種別
     * @param beofre 変更前ステータス
     * @param after 変更後ステータス
     * @return 一括変更の結果
     */
    @RequestMapping(value = "/job/subscriber", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public boolean changeSubscriberStatusByBatch(@RequestParam("jobId") long jobId, @RequestParam("jobType") byte jobType, @RequestParam("before") byte before, @RequestParam("after") byte after, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {

        boolean isSentToClient = false;
        // Check job type to send message to list subscriber or offer
        if (jobType == Constants.Job.Jobtype.SUBSCRIBE) {
            List<SubscriberForAdminMessageBatch> subscribers = databaseService.getSubscribersByJobAndStatus(jobId, before);
            // Change status before sending mail
            databaseService.changeStatusByBatch(jobId, jobType, before, after);
            for (SubscriberForAdminMessageBatch subscriber : subscribers) {
                sendChangeStatusMessage(subscriber.getId(), null, subscriber.getModelId(), auth, after, subscriber.getProfileCode());
                if (after == 3 && after != before) {
                    Subscriber subscriberEntity = databaseService.getSubscriber(subscriber.getId());
                    autoMessageOfferService.sendAutoMessageOffer(subscriberEntity, null, Constants.AutoMessageOfferStatus.CONSIDER);

                    //send mail
                    AutoMessageOffer autoMessage = autoMessageOfferRepository.findByOfferIdAndOfferStatus(subscriberEntity.getJob().getId(), Constants.AutoMessageOfferStatus.CONSIDER);
                    String subdomain = "";
                    String allianceName = "";
                    String helpEmail = "";
                    //client information
                    UserForEmail client = userForEmailRepository.findClientBySubscriberId(subscriber.getId());
                    //cast information
                    UserForEmail cast = userForEmailRepository.findCastBySubscriberId(subscriber.getId());
                    //setting to client
                    if (isSentToClient == false && Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.CLIENT_ACCOUNT_ID) {
                        Long allianceId = client.getAllianceId();
                        byte typeId = client.getTypeId();
                        if (allianceId != null) {
                            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                            if (clientAlliance.isPresent()) {
                                subdomain = clientAlliance.get().getSubdomain();
                                allianceName = clientAlliance.get().getName();
                                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                            }
                        }
                        mailToSendService.sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, client, true, typeId);
                        isSentToClient = true;
                    }
                    //setting to cast
                    if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.SUBSCRIBER_ACCOUNT_ID) {
                        //send Line to cast
                        Model model = modelRepository.getOne(cast.getId());
                        if (model.getSns() != null && model.getSns().getLineAccessToken() != null)
                            lineNotify.callEvent(
                                    model.getSns().getLineAccessToken(),
                                    Constants.Line.LineNotification);
                        //send mail
                        mailerService.sendMail(
                                cast.getEmail(),
                                "【クラウドキャスティング】新しいメッセージを受信しました",
                                mailMessageService.getClientMessage(cast.getName(), client.getName()));
                    }
                }
            }
        } else if (jobType == Constants.Job.Jobtype.OFFER) {
            List<OfferForAdminMessageBatch> offers = databaseService.getOffersByJobIdAndStatus(jobId, before);
            // Change status before sending mail
            databaseService.changeStatusByBatch(jobId, jobType, before, after);
            for (OfferForAdminMessageBatch offer : offers) {
                sendChangeStatusMessage(null, offer.getId(), offer.getModelId(), auth, after,
                        offer.getProfileCode());
                if (after == Constants.AutoMessageOfferStatus.ACCEPT && before != after) {
                    Offer offerEntity = databaseService.getOffer(offer.getId());
                    autoMessageOfferService.sendAutoMessageOffer(null, offerEntity, Constants.AutoMessageOfferStatus.ACCEPT);

					//send mail to cast or client setting
                    mailToSendService.sendMailNotification(offerEntity, Constants.AutoMessageOfferStatus.ACCEPT, true, !isSentToClient);
                    isSentToClient = true;
                } else if (after == Constants.AutoMessageOfferStatus.CONSIDER && before != after) {
                    Offer offerEntity = databaseService.getOffer(offer.getId());
                    autoMessageOfferService.sendAutoMessageOffer(null, offerEntity, Constants.AutoMessageOfferStatus.CONSIDER);

					//send mail to cast or client setting
                    mailToSendService.sendMailNotification(offerEntity, Constants.AutoMessageOfferStatus.CONSIDER, true, !isSentToClient);
                    isSentToClient = true;
                }
            }
        }
        //Check type fail
        if (((jobType == 0 && after == (byte) 4) || (jobType == 1 && after == (byte) 2)) && before != after) {
            databaseService.changeStatusByBatch(jobId, jobType, before, after);
            //Get list cast fail
            List<MailInfoDto> mailInfo = databaseService.findMailInfoByJobIdsAndUserStatus(jobId, before, jobType);

            for (int i = 0; i < mailInfo.size(); i++) {
                //ステータス:不合格
                //HBLAB 20210120 send mail type fail to cast
                if(mailInfo.get(i).getEmail() != null) {
                    mailerService.sendMail(mailInfo.get(i).getEmail(), "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessageFromAdmin(mailInfo.get(i).getName(), mailInfo.get(i).getJobName()));
                }
            }
        }

        return true;
    }

    /**
     * 応募者を取得
     *
     * @param id
     * @param auth
     * @return
     */
    @RequestMapping(value = "/subscriber/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public SubscriberDto getSubscriber(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) {
        SubscriberDto subscriberDto = new SubscriberDto(databaseService.getSubscriber(id));
        return subscriberDto;
    }

    /**
     * Get subscriber country
     *
     * @param id subscriber id
     * @param jobType job type
     * @param auth user auth
     * @return subscriber country
     */
    @RequestMapping(value = "/subscriber_country/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, String> getSubscriberCountry(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth, @RequestParam int jobType) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getSubscriberCountry(id, jobType));
    }

    /**
     * クライアントページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param companyName 検索項目-社名
     * @param kanaCompanyName 検索項目-社名（カナ）
     * @param companyAddress 検索項目-住所
     * @param agentCode 検索項目-所属
     * @param searchValue 検索キーワード
     * @param sortColumn ソート列
     * @param order ソート順
     * @return クライアント一覧
     */
    @RequestMapping(value = "/client/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ClientDto> getClientsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam boolean clientId,
            @RequestParam boolean mailAddress,
            @RequestParam boolean companyName,
            @RequestParam boolean kanaCompanyName,
            @RequestParam boolean companyAddress,
            @RequestParam boolean agentCode,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
    return databaseService.getClientsPage(pageNumber, pageSize, clientId, mailAddress, companyName, kanaCompanyName,
    		companyAddress, agentCode, searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * クライアント編集
     * @param id クライアントID
     * @param form クライアントフォーム
     * @return 登録済クライアント
     * @throws IOException
     */
    @RequestMapping(value = "/client/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ClientDto adminEditClient(
            @PathVariable Long id,
            @RequestPart("client") @Valid AdminEditClientForm form,
            @RequestPart("file") List<MultipartFile> files,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        form.setId(id);

        boolean deleteFlag1 = false;
        boolean deleteFlag2 = false;
        boolean deleteFlag3 = false;
        boolean deleteFlag4 = false;
        if("delete".equals(form.getIdentification1())){
            form.setIdentification1(null);
            deleteFlag1 = true;
        }
        if("delete".equals(form.getIdentification2())){
            form.setIdentification2(null);
            deleteFlag2 = true;
        }
        if("delete".equals(form.getIdentification3())){
            form.setIdentification3(null);
            deleteFlag3 = true;
        }
        if("delete".equals(form.getIdentification4())){
            form.setIdentification4(null);
            deleteFlag4 = true;
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES3, form);

        if (form.getPassword() == null) {
            Client client = databaseService.getClient(form.getId());
            form.setPassword(client.getUser().getPassword());
        }

        Optional<User> user = userRepository.findById(id);
        Optional<User> userCheckIsAlliance = userRepository.checkByUserIdAndAllianceId(id, user.get().getAllianceId());

        if (!userCheckIsAlliance.isPresent()) {
            if (StringUtils.isNotEmpty(form.getAllianceIndificationCode())) {
                throw new AllianceException("Can not edit alliance indification code because this client is not alliance!");
            }
        } else {
            if (StringUtils.isNotEmpty(user.get().getAllianceIndificationCode())
                    && StringUtils.isEmpty(form.getAllianceIndificationCode())) {
                throw new AllianceException("Alliance indification code can not be null!");
            }

            User userCheckAllianceIndificationCodeExist = userRepository.checkAllianceIndificationCodeExist(id, form.getAllianceIndificationCode());
            if (Objects.nonNull(userCheckAllianceIndificationCodeExist)) {
                throw new AllianceException("This alliance indification code existed!");
            }
        }

        ClientDto dto = databaseService.adminEditClient(form, auth.getUser().getId(),deleteFlag1,deleteFlag2,deleteFlag3,deleteFlag4);

        final String directory = IMAGE_UPLOAD_DIRECTORY3 + "/" + String.valueOf(dto.getId()) + "/" + dto.getToken() + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * クライアント削除
     * @param id クライアントID
     * @return クライアント削除
     */
    @RequestMapping(value = "/client/delete/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ClientDto clientDelete(@PathVariable long id) {
    	return databaseService.clientDelete(id);
    }


    /**
     * 代理店一覧(エージェントコード,エージェント名)取得
     * @return 代理店一覧
     */
    @RequestMapping(value = "/agency/list", method = RequestMethod.GET)
    public Map.Entry<String, List<Agency>> getAgencyList() {
        return new AbstractMap.SimpleEntry<>("agencys", databaseService.getAgencyForCast());
    }

    /**
     * プロダクション一覧(エージェントコード,プロダクション名)取得
     * @return プロダクション一覧
     */
    @RequestMapping(value = "/organizer/list", method = RequestMethod.GET)
    public Map.Entry<String, List<Client>> getOrganizerList() {
        return new AbstractMap.SimpleEntry<>("organizers", databaseService.getAllProduction());
    }

    /**
     * 所属組織一覧(エージェントコード,プロダクションorエージェント名)取得
     * @return 所属組織一覧
     */
    @RequestMapping(value = "/affiliation/list", method = RequestMethod.GET)
    public Map.Entry<String, List<AffiliationDto>> getAffiliationList() {
        return new AbstractMap.SimpleEntry<>("affiliations", databaseService.getAllAffiliation());
    }

    /**
     * 代理店ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param searchColumn 検索対象カラム
     * @param searchValue 検索キーワード
     * @param sortColumn ソート列
     * @param order ソート順
     * @return 代理店一覧
     */
    @RequestMapping(value = "/agency/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<AgencyDto> getAgencyPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
    return databaseService.getAgencyPage(pageNumber, pageSize, searchColumn.orElse(null), searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * 代理店ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param searchColumn 検索対象カラム
     * @param searchValue 検索キーワード
     * @param sortColumn ソート列
     * @param order ソート順
     * @return 代理店一覧
     */
    @RequestMapping(value = "/agency-light/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<AgencyLightDto> getPageWithAgencyLight(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
        return databaseService.getPageWithAgencyLight(pageNumber, pageSize, searchColumn.orElse(null), searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * 代理店を取得
     *
     * @param id
     * @param auth
     * @return
     */
    @RequestMapping(value = "/agency/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public AdminAgencyDto getAgency(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) {
        AdminAgencyDto agencyDto = new AdminAgencyDto(databaseService.getAgency(id));
        agencyDto.setCurrentTagIds(databaseService.getAllTagId());
        agencyDto.setTestFlg(databaseService.getTestFlgById(agencyDto.getUserId()));
        return agencyDto;
    }


    /**
     * 代理店編集
     * @param id 代理店ID
     * @param form 代理店トフォーム
     * @return 登録済代理店ト
     * @throws IOException
     */
    @RequestMapping(value = "/agency/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public AgencyDto adminEditAgency(
            @PathVariable Long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("agency") @Valid AdminEditAgencyForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
    	if(form.isDeleteFlag() == true){
    		databaseService.agencyDelete(id);
    	}
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES4, form);
    	AgencyDto dto = databaseService.adminEditAgency(id, form, auth.getUser().getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY4 + "/" + dto.getAgencyCode() + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return dto;
    }

    /**
     * 代理店登録
     * @param agency 代理店フォーム
     * @return 登録済代理店
     * @throws MessagingException
     */
    @RequestMapping(value = "/agency", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public AgencyDto registerAgency(@RequestBody @Valid AdminCreateAgencyForm agency, @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.adminAddAgency(agency);
    }

    /**
     * ログインIDチェック
     */
    @RequestMapping(value = "/check-login-id", method = RequestMethod.GET)
    public Map.Entry<String, Boolean> checkLoginId(@RequestParam String email, @RequestParam Optional<Long> id) {
        boolean result = databaseService.checkLoginId(email, id.orElse(null));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

//こちらからPh2　=======================================================================================================

    /**
     * タレント一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return タレント一覧
     */
    @RequestMapping(value = "/cast/talent/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<TalentDto> getTalentsPage(
    		@PathVariable int pageNumber,
    		@PathVariable int pageSize,
    		@RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
        return databaseService.getTalentsPage(searchColumn.orElse(null), searchValue.orElse(null), sortColumn.orElse(null),pageNumber, pageSize);
    }

	/**
	 * 検索したモデル一覧ページ取得
	 * @PathVariable byte currentPrefecturesId
	 * @PathVariable int heightMin
	 * @PathVariable int heightMax
	 * @param pageNumber ページ番号 (0開始)
	 * @param pageSize ページあたりのアイテム数
	 * @return 検索したモデル一覧
	 */
	@RequestMapping(value = "/cast/model/{pageNumber}/{pageSize}", method = RequestMethod.GET)
	public Page<PrivateModelProfileDto> getModelsPage(
			@RequestParam short minHeight,
			@RequestParam short maxHeight,
			@PathVariable int pageNumber,
			@PathVariable int pageSize,
			@RequestParam Optional<Boolean> searchProfileCode,
            @RequestParam Optional<Boolean> searchAddress,
            @RequestParam Optional<Boolean> searchNickName,
            @RequestParam Optional<Boolean> searchLastName,
            @RequestParam Optional<Boolean> searchFirstName,
            @RequestParam Optional<Boolean> searchAffiliation,
            @RequestParam Optional<Boolean> searchSnsUsername,
            @RequestParam Optional<Boolean> searchTel,
			@RequestParam Optional<String> searchValue,
			@RequestParam Optional<String> sortColumn,
			@RequestParam Optional<String> order,
			@RequestParam Optional<String> genderValue,
			@RequestParam Optional<Byte> userStatus
			) {
        AdminCastModelListSearchForm params = new AdminCastModelListSearchForm();
        params.setSearchValue(searchValue.orElse(null));
        params.setMinHeight(minHeight);
        params.setMaxHeight(maxHeight);
        params.setSearchProfileCode(searchProfileCode.orElse(false));
        params.setSearchAddress(searchAddress.orElse(false));
        params.setSearchNickName(searchNickName.orElse(false));
        params.setSearchLastName(searchLastName.orElse(false));
        params.setSearchFirstName(searchFirstName.orElse(false));
        params.setSearchAffiliation(searchAffiliation.orElse(false));
        params.setSearchSnsUsername(searchSnsUsername.orElse(false));
        params.setSearchTel(searchTel.orElse(false));
        params.setPageNumber(pageNumber);
        params.setPageSize(pageSize);
        params.setOrder(order.orElse(null));
        params.setSortColumn(sortColumn.orElse(null));
        params.setGenderValue(genderValue.orElse(null));
        params.setUserStatus(userStatus.orElse(null));

		return databaseService.getModelsPage(params);
    }
    
	/**
	 * モデル削除（無効化）
	 * @param id モデルID（ユーザーID）
	 * @return モデル優先順位変更
	 */
	@RequestMapping(value = "/cast/model/delete/{id}", method = RequestMethod.PUT)
	@Transactional(readOnly = false)
	public UserLight deleteModelByUserId(@PathVariable long id){
		return databaseService.deleteUserByUserId(id);
	}

	/**
	 * モデル削除(表示対象外)
	 * @param id モデルID
	 * @return モデル削除
	 */
	@RequestMapping(value = "/cast/model/reject/{id}", method = RequestMethod.PUT)
	@Transactional(readOnly = false)
	public ModelDto modelReject(@PathVariable long id){
		return databaseService.modelReject(id);
	}

	/**
	 * モデル優先度変更
	 * @param id モデルID
	 * @return モデル優先順位変更
	 */
	@RequestMapping(value = "/cast/model/priority/{id}", method = RequestMethod.PUT)
	@Transactional(readOnly = false)
	public ModelDto modelPriorityChange(@PathVariable long id,@RequestParam("priority") byte priority){
		return databaseService.modelPriority(id,priority);
	}

    /**
     * Get List extend website of model
     * @param modelId model ID
     * @return extend website
     */
    @RequestMapping(value = "/cast/model/website/{modelId}", method = RequestMethod.GET)
    public Map<String, List<ExtendWebsite>> getModelExtendWebsites(@PathVariable long modelId) {
        Map<String, List<ExtendWebsite>> extendWebsites = new HashMap<>();
        extendWebsites.put("websites", databaseService.getExtendWebsites(modelId));
        return  extendWebsites;
    }

    /**
     * オーガナイザー一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param organizerName オーガナイザ名
     * @param agentCode オーガナイザコード
     * @param sortColumn ソート項目
     * @param order ソート順
     * @return オーガナイザー一覧
     */
    @RequestMapping(value = "/organizer/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OrganizerDto> getOrganizersPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> organizerName,
            @RequestParam Optional<String> agentCode,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order
            ) {
        return databaseService.getOrganizersPage(organizerName.orElse(null),agentCode.orElse(null),
        		sortColumn.orElse(null),order.orElse(null),pageNumber, pageSize);
    }

    /**
     * オファー一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param requestNum 公開状況
     * @param clientName 社名
     * @param kanaClientName 社名(カナ)
     * @param castName キャスト
     * @param jobId 案件ID
     * @param jobName 案件名
     * @param sortColumn ソート項目
     * @param order ソート順
     * @return オファー一覧
     */
    @RequestMapping(value = "/offer/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferClientDto> getTalentOffersPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> requestNum,
            @RequestParam Optional<String> clientName,
            @RequestParam Optional<String> kanaClientName,
			@RequestParam Optional<String> castName,
            @RequestParam Optional<String> jobId,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
        return databaseService.getOffersAdminPage(requestNum.orElse(null),clientName.orElse(null), kanaClientName.orElse(null)
        		,castName.orElse(null), jobId.orElse(null), jobName.orElse(null), sortColumn.orElse(null), order.orElse(null),pageNumber, pageSize);
    }

    /**
     * オファーステータス変更
     * @param id オファーID
     * @param status オファーステータス
	 * @param statusText オファーステータステキスト
     * @return 登録済オファー
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public OfferDto changeOfferStatusByAdmin(@PathVariable long id, @RequestBody AdminChangeOfferStatusForm adminChangeOfferStatusForm, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {

        byte status = adminChangeOfferStatusForm.getStatus();
        Short passLevel = adminChangeOfferStatusForm.getPassLevel();
        String statusText = adminChangeOfferStatusForm.getStatusText();
        Long jobId = adminChangeOfferStatusForm.getJobId();
        String genre = adminChangeOfferStatusForm.getGenre();
        String settlementCompleteAutoMessage = adminChangeOfferStatusForm.getSettlementCompleteAutoMessage();
        Float serviceCastFee = adminChangeOfferStatusForm.getServiceCastFee();
    	// 案件IDとジャンルが指定されてる場合
    	if (jobId != null && genre != null) {
    		Job job = databaseService.getJob(jobId);
    		job.setGenre(genre);
    		jobRepository.save(job);
        }

        Offer offer = databaseService.getOffer(id);

        User receiver = databaseService.getOffer(id).getUserByReceiverId();
        User submitter = databaseService.getOffer(id).getUserBySubmitterId();

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = submitter.getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = true;
        byte typeId = submitter.getTypeId();

        //ステータス更新で承認/否認となるとき、LINE通知を送る
        if(status == (byte)6 || status == (byte)5)
        {
            String lineTitle = status == (byte)6 ? "【承認公開】オファーが承認されました ｜ " : "【否認】オファーが否認されました ｜ ";
            //clientがagency(プロダクションorエージェント)か判別する。
            String agencyCode = offer.getJob().getClient().getAgencyCode();
            //agencyならLINE通知
            if(typeId == 3 || typeId == 8){
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(offer.getJob().getClient().getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(offer.getJob().getClient().getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                        accessToken.getLine(),
                        lineTitle + offer.getName() +" ｜ https://cloudcasting.jp/enterprise/create-offer"
                        );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }
        }
        
        //メール送信設定時のみクライアントにメール送信 
        String mailTitle = "";
        switch(status)
        {
            case (byte)6:
            mailTitle = "承認公開｜クラウドキャスティング｜指名オファーの承認・公開されました";
            break;
            case (byte)5:
            mailTitle = "否認｜クラウドキャスティング｜指名オファーが否認されました";
            break;
            case (byte)1:
            mailTitle = "取下げ｜クラウドキャスティング｜指名オファーが取下げられました";
            break;
        }

        if(isSendEmailToClient)
        {
            if(StringUtils.isNotEmpty(subdomain)){
                mailerService.sendMail(submitter.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminOfferEditMessageAlliance(submitter.getName(),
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
                mailerService.sendMail(submitter.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminOfferEditMessageAgent(submitter.getName(),
                                                                                offer.getJob().getJobName(),
                                                                                status
                                                                                ));
            }
            else if(typeId == 3){
                mailerService.sendMail(submitter.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminOfferEditMessageProduction(submitter.getName(),
                                                                                offer.getJob().getJobName(),
                                                                                status
                                                                                ));
            }
            else{
                mailerService.sendMail(submitter.getEmail(), 
                                    mailTitle, 
                                    mailMessageService.adminOfferEditMessageClient(submitter.getName(),
                                                                                offer.getJob().getJobName(),
                                                                                offer.getJob().getId(),
                                                                                offer.getJob().getJobType(),
                                                                                status
                                                                                ));
            }
        }
        
        if(status == (byte)6 && receiver.getEmail() != null){
			Model model = databaseService.getModel( receiver.getId() );
            Job job = offer.getJob();
            if (job.getRecruitmentStartDatetime().before(new Date())) {
                String recruitmentEndDatetime = new SimpleDateFormat(Constants.DateTimeFormat.OFFER_DEADLINE_FOR_REPLY).format(job.getRecruitmentEndDatetime());
                String receiverName = offer.getUserByReceiverId().getName();

                String mailSubject = "【CLOUDCASTING】" + receiverName + "様に指名オファーが届いています! "
                        + "＜回答締切日時：" + recruitmentEndDatetime + "＞";
                mailerService.sendMail(receiver.getEmail(), mailSubject, mailMessageService.canReadOffer(offer));
                if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), OFFER_GET);
                databaseService.updateRecruitmentStartDatetime(offer.getId());
            }
    	}

        OfferDto result = databaseService.changeOfferStatusAdmin(id, status, statusText, passLevel, settlementCompleteAutoMessage);
        if (serviceCastFee != null) {
            offerService.updateServiceCastFeeOfferByJobId(serviceCastFee, jobId);
        }

    	return result;
    }

    /**
     * オファーステータス一括変更
     */
    @RequestMapping(value = "/offer/updateStatusBatch", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public void changeOfferStatusBatchByAdmin(
        @RequestParam("offerIds") Long[] offerIds,
        @RequestParam(value = "discountNumbers", required = false) Short[] discountNumbers,
        @RequestParam("status") byte status, 
        @RequestParam("passLevel") Short passLevel, 
        @RequestParam(value = "statusText", required = false) String statusText, 
        @RequestParam(value = "genre", required = false) String genre,
        @RequestParam(value = "serviceCastFees" ,required = false) Float[] serviceCastFees,
        @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {

        List<Long> offerIdList = new ArrayList<Long>(Arrays.asList(offerIds));
        List<OfferForMultipleMessage> offers = databaseService.findOfferByOfferIds(offerIdList);
        List<MailToSendDto> mails = new ArrayList<>();

        int count = 0;
        for (int i = 0; i < offers.size(); i++) {

            if(discountNumbers != null && discountNumbers.length == offerIds.length){
                passLevel = discountNumbers[count] != null && discountNumbers[count] > 0 && discountNumbers[count] <= 1000 ? discountNumbers[count] : 0 ;
                count ++;
            }

            long offerId = offers.get(i).getId();
            JobForMultipleMessage job = offers.get(i).getJob();
            SnsLight snsLight = offers.get(i).getSns();
            Long jobId = job.getId();

            // 案件IDとジャンルが指定されてる場合
            if (jobId != null && genre != null) {
                JobForBatch jobForBatch = databaseService.getJobForBatch(jobId);
                jobForBatch.setGenre(genre);
                jobForBatchRepository.saveAndFlush(jobForBatch);
            }

            UserLight submitter = offers.get(i).getUserBySubmitterId();
            UserLight receiver = offers.get(i).getUserByReceiverId();
            mails.add(new MailToSendDto(submitter.getEmail(), "【CLOUDCASTING】指名オファーのステータスが更新されました", mailMessageService.offerStatusChange(auth.getUser().getName(), submitter.getName()), null));
            if(status == (byte)6 && receiver.getEmail() != null){

                if (job.getRecruitmentStartDatetime().before(new Date())) {
                    String recruitmentEndDatetime = new SimpleDateFormat(Constants.DateTimeFormat.OFFER_DEADLINE_FOR_REPLY).format(job.getRecruitmentEndDatetime());
                    String receiverName = receiver.getName();
                    String mailSubject = "【CLOUDCASTING】" + receiverName + "様に指名オファーが届いています! "
                            + "＜回答締切日時：" + recruitmentEndDatetime + "＞";
                    mails.add(new MailToSendDto(receiver.getEmail(), mailSubject, mailMessageService.canReadOfferForBatch(receiver, job), null));
                    if(snsLight != null && snsLight.getLineAccessToken() != null)lineNotify.callEvent(snsLight.getLineAccessToken(), OFFER_GET);
                    databaseService.updateRecruitmentStartDatetime(offerId);
                }
            }
            if (Objects.nonNull(serviceCastFees) && !CollectionUtils.isEmpty(Arrays.asList(serviceCastFees))) {
                offerService.updateServiceCastFeeOfferByJobId(serviceCastFees[i], jobId);
            }
            databaseService.changeOfferStatusAdmin(offerId, status, statusText, passLevel, "");
        }
        mailToSendService.sendOfferBatchMail(mails);
    }

    /**
     * オファーステータス変更
     * @param id オファーID
     * @param status オファーステータス
     * @return 登録済オファー
     */
    @RequestMapping(value = "/offer/decision/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public boolean changeOfferStatusByAdminDecision(@PathVariable long id, @RequestParam("status") byte status, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        OfferForAdminMessage offer = databaseService.getOfferForAdminMessage(id);
        Offer offerEntity = databaseService.getOffer(id);
        byte before = offerEntity.getStatus();
        databaseService.changeOfferStatusAdminDecision(id, status);
    	//Send messages
        sendChangeStatusMessage(null, offer.getId(), offer.getModelId(), auth, status,
                offerEntity.getTalent().getProfileCode());
    	if (status == (byte)8 && offer.getSettlementStatus() >= (byte)1) {
    		status = (byte)10;
    	} else if (status == (byte) 2 && status != before && offer.getEmail() != null) {
            //ステータス:不合格
            mailerService.sendMail(offer.getEmail(), "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessageFromAdmin(offer.getModelName(), offer.getJobName()));
        }

        if (status == Constants.AutoMessageOfferStatus.CONSIDER || status == Constants.AutoMessageOfferStatus.ACCEPT) {
        //send automessage
            autoMessageOfferService.sendAutoMessageOffer(null, offerEntity, status);
        //send mail
            mailToSendService.sendMailNotification(offerEntity, status, true, true);
        }

    	return true;
    }

    /**
     * Send message when admin change status of offer or subscriber
     * @param subscriberId subscriber id
     * @param offerId offer id
     * @param modelId model id
     * @param auth user auth
     * @param status subscriber or offer status
     * @param profileCode profileCode
     */
    private void sendChangeStatusMessage(Long subscriberId, Long offerId, Long modelId, AuthUserDto auth, byte status,
                                         String profileCode) {
        /* Adminからのステータス変更通知 */
        MessageLight fromAdminToClient = new MessageLight(
                subscriberId,
                offerId,
                auth.getUser().getId(),
                Constants.Common.AccountType.ADMIN_ACCOUNT_ID,
                new Date(),
                modelId,
                Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID,
                subscriberId == null ? OfferStatus.getStatusTextMessageAdminClient(status) : this.getAdminMessageByStatusClient(status, subscriberId),
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte) 1,
                null,
                null
        );
        /* Adminからのステータス変更通知 */
        MessageLight fromAdminToCast = new MessageLight(
                subscriberId,
                offerId,
                auth.getUser().getId(),
                Constants.Common.AccountType.ADMIN_ACCOUNT_ID,
                new Date(),
                modelId,
                Constants.Common.AccountType.CLIENT_ACCOUNT_ID,
                subscriberId == null ? OfferStatus.getStatusTextMessageAdminCast(status) : this.getAdminMessageByStatusCast(status, subscriberId),
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte) 2,
                null,
                null
        );
        databaseService.saveMessageLight(fromAdminToClient);
        databaseService.saveMessageLight(fromAdminToCast);

        /* システムからのステータス変更通知（クライアント宛） */
        MessageLight fromSystemToClient = new MessageLight(
                subscriberId,
                offerId,
                0,
                (byte)-1,
                new Date(),
                0,
                (byte)-1,
                subscriberId == null ? String.format(OfferStatus.getSystemMessageToClientByOfferStatus(status),
                        subscriberId != null ? databaseService.getAllianceSubdomainClientBySubscriberId(subscriberId) :
                                databaseService.getAllianceSubdomainClientByOfferId(offerId), profileCode) :
                        String.format(SubscriberStatus.getSystemMessageToClientByStatus(status),
                                subscriberId != null ? databaseService.getAllianceSubdomainClientBySubscriberId(subscriberId) :
                                        databaseService.getAllianceSubdomainClientByOfferId(offerId), profileCode),
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)1,
                null,
                null
        );
        databaseService.saveMessageLight(fromSystemToClient);
        /* システムからのステータス変更通知（キャスト宛） */
        MessageLight fromSystemToCast = new MessageLight(
                subscriberId,
                offerId,
                0,
                (byte)-1,
                new Date(),
                0,
                (byte)-1,
                subscriberId == null ? OfferStatus.getSystemMessageToCastByOfferStatus(status)
                        : SubscriberStatus.getMessageFromSystemToCast(status),
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte)2,
                null,
                null
        );
        databaseService.saveMessageLight(fromSystemToCast);
    }

    /**
     * ジョブ自動メッセージ変更
     * @param id ジョブID
     * @param autoMessageOfferDtoList message list is sent automatically for offer admin update
     * @return 登録済ジョブ
     */
    @RequestMapping(value = "/job/updateAutoMessage/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean updateJobSettlementCompleteAutoMessageByAdmin(@PathVariable long id,
                                                                 @RequestPart("autoMessageOfferDtoList") List<AutoMessageOfferDto> autoMessageOfferDtoList,
                                                                 @ModelAttribute("auth") AuthUserDto auth) throws Exception {
        List<AutoMessageOffer> autoMessageOfferList = new ArrayList<>();

        if (!autoMessageOfferDtoList.isEmpty()) {
            for (AutoMessageOfferDto dto : autoMessageOfferDtoList) {
                String autoMessage = StringUtils.isBlank(dto.getAutoMessage()) ? null : dto.getAutoMessage();
                Byte receiverType = dto.getReceiverType();

                if (!StringUtils.isBlank(autoMessage) && autoMessage.length() > 2000) {
                    throw new Exception("auto message length exceed max length");
                }
                if (dto.getOfferStatus() == Constants.AutoMessageOfferStatus.SETTLEMENT_COMPLETE) {
                    databaseService.updateJobSettlementCompleteAutoMessageByAdmin(id, autoMessage, Objects.isNull(autoMessage) ? null : receiverType);

                } else {
                    AutoMessageOffer autoMessageOffer = databaseService.findAutoMessageOffer(id, dto.getOfferStatus());
                    if (Objects.nonNull(autoMessageOffer)) {
                        autoMessageOffer.setAutoMessage(autoMessage);
                        autoMessageOffer.setReceiverType(Objects.isNull((autoMessage)) ? null : receiverType);
                        autoMessageOfferList.add(autoMessageOffer);
                    } else {
                        autoMessageOfferList.add(new AutoMessageOffer(id, dto.getOfferStatus(), autoMessage, Objects.isNull((autoMessage)) ? null : receiverType));
                    }
                }
            }
            databaseService.saveAutoMessageOfferByAdmin(autoMessageOfferList);
        }
        return true;
    }

    /**
     * ジョブ自動メッセージ取得
     * @param id ジョブID
     * @return ジョブ自動メッセージ
     */
    @RequestMapping(value= "/job/getAutoMessage/{id}", method = RequestMethod.GET)
    public Map<String, Object> getJobSettlementCompleteAutoMessage(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        String message = "";
        Byte receiverType = null;

        OfferItemLight offerItemLight = databaseService.getOfferItemLightByJobId(id);

        if(Objects.nonNull(offerItemLight)) {
            message = offerItemLight.getSettlementCompleteAutoMessage();
            receiverType = offerItemLight.getReceiverType();
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("settlementCompleteAutoMessage", message);
        resultMap.put("receiverType", receiverType);

        return  resultMap;
    }

    /**
     * Get automatic message of offer
     * @param offerId
     * @param offerStatus
     * @return
     */
    @RequestMapping(value= "/job/getAutoMessageOffer/{offerId}/{offerStatus}", method = RequestMethod.GET)
    public Map<String, Object> getAutoMessageOffer(@PathVariable("offerId") Long offerId, @PathVariable("offerStatus") Byte offerStatus) {
        Map<String, Object> result = new HashMap<>();
        String autoMessage = autoMessageOfferService.findAutoMessageOffer(offerId, offerStatus);
        Byte receiverType = autoMessageOfferService.findReceiverType(offerId, offerStatus);
        result.put("autoMessage", autoMessage);
        result.put("receiverType", receiverType);
        return result;
    }

    /**
     * オーガナイザー登録
     * @param organizer オーガナイザーフォーム
     * @return 登録済クライアント
     * @throws MessagingException
     */
    @RequestMapping(value = "/organizer", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public OrganizerDto registerClient(@RequestBody @Valid CreateOrganizerForm organizer, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	String prefecture = databaseService.checkPrefecture(organizer.getPrefectureId());
        mailerService.sendMailAddBccs(organizer.getEmail(), NOTIFY_ADDRESS, "【CLOUDCASTING】アカウントが登録されました。", mailMessageService.organizerRegisterMail(organizer, prefecture));
        return databaseService.addOrganizer(organizer);
    }

    /**
     * オーガナイザー編集
     * @param id オーガナイザーID
     * @param form オーガナイザーフォーム
     * @return 登録済オーガナイザー
     * @throws IOException
     */
    @RequestMapping(value = "/organizer/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public OrganizerDto adminEditOrganizer(
            @PathVariable Long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("organizer") @Valid EditOrganizerForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
    	form.setId(id);
        Client client = databaseService.getClient(form.getId());
    	if(form.isDeleteFlag() == true){
    		databaseService.organizerDelete(form.getId());
    		return new OrganizerDto(client);
    	}
        if (form.getPassword() == null) {
            form.setPassword(client.getUser().getPassword());
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES4, form);
        OrganizerDto dto = databaseService.adminEditOrganizer(form, auth.getUser().getId());
        final String directory = IMAGE_UPLOAD_DIRECTORY4 + "/" + dto.getAgencyCode() + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return dto;
    }


    /**
     * プロダクション振込口座情報の有無を確認
     */
    @RequestMapping(value = "/organizer/has_bank", method = RequestMethod.GET)
    public Map.Entry<String, Boolean> hasBank(@ModelAttribute("auth") AuthModelDto auth) throws IOException {
    	Boolean result = databaseService.hasBankAccountByProfileCode(auth.getProfileCode());
        return new AbstractMap.SimpleEntry<>("result", result);
    }

// XXXXXXXXXXXXXXXXXXXXXXXXXXXXXX CSV OUTPUT START
    /**
     * 代理店CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/agencyCsv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<?> agencyCSV(@ModelAttribute("auth") AuthUserDto auth) throws IOException{
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList(
                "エージェント名",
                "エージェントコード",
                "メールアドレス",
                "登録日時",
                "クライアント登録数",
                "登録クライアントの募集オファー登録数",
                "登録クライアントの指名オファー登録数",
                "登録クライアントのオファー成立数（累積）",
                "登録クライアントのオファー成立数（当月稼働予定）",
                "キャスト登録数",
                "登録キャストの応募数",
                "登録キャストの指名数",
                "登録キャストのオファー成立数（累積）",
                "登録キャストのオファー成立数（当月稼働予定）",
                "権限レベル"));

        for  (AgencyForCsv agency : agencyForCsvRepository.findActiveAgencies()) {
            rows.add(Arrays.asList(
                    agency.getName(),
                    agency.getCode(),
                    agency.getEmail(),
                    new SimpleDateFormat("yyyy/MM/dd").format(agency.getCreated()),
                    agency.getClientCount(), // client num
                    agency.getClientsApplicationCount(),
                    agency.getClientsDesignationCount(),
                    agency.getClientsEstablishmentOfferCount(),
                    agency.getClientsMonthlyEstablishmentOfferCount(),
                    agency.getCastCount(),
                    agency.getCastsApplicationCount(),
                    agency.getCastsDesignationCount(),
                    agency.getCastsEstablishmentOfferCount(),
                    agency.getCastsMonthlyEstablishmentOfferCount(),
                    AuthorityLevel.getTypeText(agency.getAuthorityLevel())
            ));
        }

        return CsvResponseEntityCreator.create("agent", rows);
	}

    /**
     * オーガナイザーCSV出力
     * @return ResponseEntity.ok()
     * @throws　BccCSVParserException
     */
    @RequestMapping(value = "/organizerCsv", method = RequestMethod.GET)
    public ResponseEntity<byte[]> organizerCsvCSV() throws IOException {
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList(
                "プロダクション名",
                "エージェントコード",
                "メールアドレス",
                "登録日時",
                "キャスト登録数",
                "登録キャストの応募数",
                "登録キャストの指名数",
                "登録キャストのオファー成立数（累積）",
                "登録キャストのオファー成立数（当月稼働予定）",
                "最終ログイン日時"));

        for (Client organizer : databaseService.getAllOrganizerList()) {
            final OrganizerCsvDto organizerDto = new OrganizerCsvDto(organizer);
            int countCast = databaseService.getManagementCastCount(null, organizer.getAgencyCode());
            rows.add(Arrays.asList(
                    organizerDto.getName(),
                    organizerDto.getAgencyCode(),
                    organizerDto.getEmail(),
                    new SimpleDateFormat("yyyy/MM/dd").format(organizerDto.getCreated()),
                    countCast,
                    organizerDto.getCastsApplicationCount(),
            		organizerDto.getCastsDesignationCount(),
    				organizerDto.getCastsEstablishmentOfferCount(),
					organizerDto.getCastsMonthlyEstablishmentOfferCount(),
					Objects.isNull(organizerDto.getLastLogin()) ? "" : organizerDto.getLastLogin()
            ));
        }

        return CsvResponseEntityCreator.create("production", rows);
   }

    /**
     * クライアントCSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/clientCsv", method = RequestMethod.GET)
 	@Transactional(readOnly = true)
    public Map.Entry<String, Boolean> clientCSV(
            @ModelAttribute("auth") AuthUserDto auth
    ) throws UnsupportedEncodingException, IOException {
        String filename = "client";
        String servicename = "クライアント";
        String mailAddress = auth.getUser().getEmail();
        AdminCsvOutputThread thread = new AdminCsvOutputThread(filename, servicename, databaseService, mailerService, mailAddress, fileService, awsBucketName);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
    }

    /**
     * オファーCSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/offerCsv", method = RequestMethod.GET)
    @Transactional
    public Map.Entry<String, Boolean> offerCSV(
            @ModelAttribute("auth") AuthUserDto auth
    ) throws UnsupportedEncodingException, IOException {
        String filename = "offer";
        String servicename = "指名案件";
        String mailAddress = auth.getUser().getEmail();
        AdminCsvOutputThread thread = new AdminCsvOutputThread(filename, servicename, databaseService, mailerService, mailAddress, fileService, awsBucketName);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
	}

    // created 20160330
    /**
     * 案件CSV出力
     * @return ResponseEntity.ok()
     * @throws　UnsupportedEncodingException
     */
    @RequestMapping(value = "/jobCsv", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<?> jobCSV(@ModelAttribute("auth") AuthUserDto auth) throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList(
                "クライアントID", // job.client_id or client.id
                "識別コード", // user.alliance_indification_code
                "アライアンスのサブドメ", //HBLAB 20211018 add alliance subdomain
                "代理店コード", // client.agency_code
                "決済方法", //HBLAB 20211018 add client payment type
                "法人略語（有無）", //client.usage_corporate_abbreviation
                "法人略語", //client.corporate_abbreviation
                "クライアント名", // user.name
                "オファーID（乱数）", // job.job_token
                "オファーID", // job.id
                "依頼したいこと", //HBLab 20210121 job.offer_type
                "オファー名", // job.job_name
                "ステータス", // job.approval_status
                "参考URL", // job.url
                "肖像利用期間（開始）", // offer_item.image_usage_start
                "肖像利用期間（終了）", // offer_item.image_usage_end
                "無期限", // offer_item.image_usage_no_limit
                "競合排他有無", // offer_item.accepts_suggestions
                "競合排他期間（開始）", // offer_item.contention_start
                "競合排他期間（終了）", // offer_item.contention_end
                "SNS投稿", //offer_item.sns_usage
                "投稿回数", //offer_item.sns_post_count
                "募集人数", // job.applicant_count
                "応募資格年齢", // job.recruitment_age_min + "-" + job.recruitment_age_max
                "キャスト報酬", // job.appearance_fee
                "稼働開始日", // job.work_start_datetime
                "稼働終了日", // job.work_end_datetime
                "募集開始日", // job.recruitment_start_datetime
                "募集締切日", // job.recruitment_end_datetime
                "選考結果発表日", // job.selection_announcement
                "登録日", // job.register_datetime
                "写真追加依頼１", // job.img1_caption
                "写真追加依頼２", // job.img2_caption
                "動画追加依頼",// job.movie_caption
                "自由質問項目１", // job.free_question1
                "自由質問項目２", // job.free_question2
                "自由質問項目３", // job.free_question3
                "自由質問項目４", // job.free_question4
                "自由質問項目５", // job.free_question5
                "公開設定", // job.open_flag
                "公開範囲", // job.set_limit
                "公開範囲コード", // job.show_agencies
                "決済日時", // List<settlement_order>
                "合格", // subscriber.subscriber_status
                "検討中", // subscriber.subscriber_status
                "不合格", // subscriber.subscriber_status
                "未判定" // subscriber.subscriber_status
                ));

        Map<Byte,String> offerTypes = databaseService.getListOfferTypeCsv();

        for (JobForCsv job: jobForCsvRepository.findForCsv()) {
            rows.add(Arrays.asList(
                    job.createClientToken(), // クライアントID
                    job.getAllianceIndificationCode() != null ? job.getAllianceIndificationCode() : "", // 識別コード
                    job.getAllianceSubdomain() != null ? job.getAllianceSubdomain() : "", //アライアンスのサブドメ
                    job.getAgencyCode(), // 代理店コード
                    job.getClientPaymentType() != null ? Constants.ClientSettlement.PAYMENT_TYPE_SHOWING[Byte.parseByte(job.getClientPaymentType())] : "", //決済方法
                    job.getUsageCorporateAbbreviation() == null ? "" : job.getUsageCorporateAbbreviation() == 0 ? "なし" : job.getUsageCorporateAbbreviation() == 1 ? "先頭に使う" : "末尾に使う", //法人略語（有無）
                    job.getCorporateAbbreviation() != null ? job.getCorporateAbbreviation() : "", //法人略語
                    job.getCompanyName(), //クライアント名
                    BigIntObfuscator.obfuscateForJobId(job.getId(), job.getJobType()), // オファーID（乱数）
                    job.createJobId(), // オファーID
                    job.getOfferType() != null ? offerTypes.get(job.getOfferType().byteValue()) : "", //依頼したいこと
                    job.getJobName(), // オファー名
                    job.getApprovalStatus(), // ステータス
                    job.getUrl(), //参考URL
                    ConvertDateFormatUtil.toDateFormat(job.getImageUsageStart()), //肖像利用期間（開始）
                    ConvertDateFormatUtil.toDateFormat(job.getImageUsageEnd()), //肖像利用期間（終了）
                    job.getImageUsageNoLimit(), //無期限
                    job.getAcceptsSuggestions(), //競合排他有無
                    ConvertDateFormatUtil.toDateFormat(job.getContentionStart()), //競合排他期間（開始）
                    ConvertDateFormatUtil.toDateFormat(job.getContentionEnd()), //競合排他期間（終了）
                    job.getSnsUsage() == null ? "" :  job.getSnsUsage() == 0 ? "任意" : job.getSnsUsage() == 1 ? "あり" : job.getSnsUsage() == 2 ? "なし" : "", //SNS投稿
                    job.getSnsPostCount() != null ? (job.getSnsPostCount() + "回") : "", //投稿回数
                    job.getApplicantCount(), //募集人数
                    job.createAgeString(), //応募資格年齢
                    job.getAppearanceFee(), //キャスト報酬
                    ConvertDateFormatUtil.toDateFormat(job.getWorkStartDatetime()), //稼働開始日
                    ConvertDateFormatUtil.toDateFormat(job.getWorkEndDatetime()), //稼働終了日
                    ConvertDateFormatUtil.toDateFormat(job.getRecruitmentStartDatetime()), //募集開始日
                    ConvertDateFormatUtil.toDateFormat(job.getRecruitmentEndDatetime()), //募集締切日
                    ConvertDateFormatUtil.toDateFormat(job.getSelectionAnnouncement()), //選考結果発表日
                    ConvertDateFormatUtil.toDateFormat(job.getRegisterDatetime()), //登録日
                    job.getImg1Caption(), //写真追加依頼１
                    job.getImg2Caption(), //写真追加依頼２
                    job.getMovieCaption(), //動画追加依頼
                    job.getFreeQuestion1(), //自由質問項目１
                    job.getFreeQuestion2(), //自由質問項目２
                    job.getFreeQuestion3(), //自由質問項目３
                    job.getFreeQuestion4(), //自由質問項目４
                    job.getFreeQuestion5(), //自由質問項目５
                    job.createOpenFlagString(), //公開設定
                    job.createDisplayRange(), //公開範囲
                    job.getShowAgencies(), //公開範囲コード
                    ConvertDateFormatUtil.toDateFormat(job.getSettlementOrderDate()), //決済日時
                    job.getPassedCount(), //合格
                    job.getUnderReviewCount(), //検討中
                    job.getFailureCount(), //不合格
                    job.getUndeterminedCount() //未判定
            ));
        }

        return CsvResponseEntityCreator.create("job", rows);
	}

    /**
     * 応募者CSV出力処理呼出
     * @return ResponseEntity.ok()
     * @throws　BccCSVParserException
     */
    @RequestMapping(value = "/subscriberCsv/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> subscriberCSV(@PathVariable String id, @ModelAttribute("auth") AuthUserDto auth) throws UnsupportedEncodingException {
    	Long jobId = null;
    	if (!"all".equals(id)) {
    	    jobId = Long.parseLong(id);
    	}
        CsvOutputThread thread = new CsvOutputThread("subscriber", jobId, subscriberCsvDtoRepository, mailerService);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
	}

    /**
     * オファーCSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/offerCsv/{id}", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<?> modalOfferCSV(@PathVariable Long id, @ModelAttribute("auth") AuthUserDto auth) throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList(
                "クライアントID",
                "代理店コード",
                "会社名",
                "案件ID",
                "案件トークン",
                "案件名",
                "ステータス",
                "クライアント名",
                "プロフィールコード",
                "参考URL",
                "肖像利用期間（開始）",
                "肖像利用期間（終了）",
                "無期限",
                "競合排他有無",
                "競合排他期間（開始）",
                "競合排他期間（終了）",
                "掲載場所",
                "募集人数",
                "キャスト報酬",
                "稼働開始日",
                "稼働終了日",
                "オファー開始日時",
                "回答締め切り日時",
                "選考結果発表日",
                "登録日",
                "決済日時",
                "確定：稼働終了日",
                "メモ",
                "個別稼働開始日",
                "個別稼働終了日"));

        for (ApplicantListCsv applicantListCsv : databaseService.findDesignationJobForJobIdList(id)) {
            long jobId = 10000000000000L + applicantListCsv.getJobId();
            StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
            StringBuilder clientToken = new StringBuilder(String.valueOf(applicantListCsv.getCalClientId()));

            String dataJobToken = "";
            if(applicantListCsv.getTypeId() == 1) {
                dataJobToken = "OF" + jobToken.delete(0, 1);
            } else if (applicantListCsv.getTypeId() == 3) {
                dataJobToken = "PO" + jobToken.delete(0, 1);
            } else if (applicantListCsv.getTypeId() == 8) {
                dataJobToken = "AO" + jobToken.delete(0, 1);
            }

            rows.add(Arrays.asList(
                    "CC" + clientToken.delete(0, 1),
                    applicantListCsv.getAgencyCode(),
                    applicantListCsv.getName(),
                    dataJobToken,
                    BigIntObfuscator.obfuscateForJobId(applicantListCsv.getJobId(), applicantListCsv.getJobType()),
                    applicantListCsv.getJobName(),
                    applicantListCsv.getStatus(),
                    applicantListCsv.getClientName(),
                    applicantListCsv.getProfileCode(),
                    applicantListCsv.getUrl(),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getImageUsageStart()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getImageUsageEnd()),
                    applicantListCsv.getImageUsageNoLimit(),
                    applicantListCsv.getAcceptsSuggestions(),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getContentionStart()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getContentionEnd()),
                    applicantListCsv.getInformationPlace(),
                    applicantListCsv.getApplicantCount(),
                    applicantListCsv.getAppearanceFee(),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getWorkStartDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getWorkEndDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getRecruitmentStartDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getRecruitmentEndDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getSelectionAnnouncement()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getRegisterDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getTransactionDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getDefinitionWorkEndDatetime()),
                    applicantListCsv.getRemarks(),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getOperationStartDatetime()),
                    ConvertDateFormatUtil.toDateFormat(applicantListCsv.getOperationEndDatetime())
            ));
        }

        return CsvResponseEntityCreator.create("offer", rows);

    }

    /**
     * タグ管理CSV出力
     * @return ResponseEntity.ok()
     * @throws　UnsupportedEncodingException
     */
    @RequestMapping(value = "/genreCsv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<?> genreCSV(@ModelAttribute("auth") AuthUserDto auth, @RequestParam Optional<Integer> min) throws UnsupportedEncodingException {

        // １行目：タイトルカラム
        List<Genretag> genretagList = databaseService.findGenretagListByLimit(min.orElse(1) - 1);
        final List<List<Object>> rows = new ArrayList<>();

        int i=0;
        String[] arrayHeader = new String[genretagList.size()+1];
        arrayHeader[i] = "プロフィールコード";
        for (Genretag genretag : genretagList) {
            arrayHeader[++i] = genretag.getName();
        }
        rows.add(Arrays.asList((Object[])arrayHeader));

        List<UsergenretagCustom> usergenretagList = databaseService.getAllUsergenretagList();
        for (UsergenretagCustom usergenretag : usergenretagList) {
            final UsergenretagCustomDto usergenretagCustomDto = new UsergenretagCustomDto(usergenretag);
            // プロフィールコード追加
            String[] arrayRow = new String[arrayHeader.length];
            i=0;
            arrayRow[i] = usergenretag.getProfileCode();

            // タグのカンマ区切りの文字列を取得
            String[] tag = (usergenretag.getAggregation()).split(",", 0);
            // ジャンルタグIDのマッチング
            for (Genretag genretag : genretagList) {
                boolean isexist = false;
                for (int j = 0; j < tag.length; j++) {
                    if (genretag.getId() == Long.parseLong(tag[j])) {
                        isexist = true;
                    }
                }

                if (isexist) {
                    arrayRow[++i] = "1";
                } else {
                    arrayRow[++i] = "0";
                }
            }
            rows.add(Arrays.asList((Object[])arrayRow));
        }

        return CsvResponseEntityCreator.create("genre", rows);
    }

    /**
     * ADMIN | タグ管理 | タグCSVの作成
     * @return Csv all genre tag
     * @throws IOException
     */
    @RequestMapping(value = "/genreTagListCSV", method = RequestMethod.GET)
    public ResponseEntity<byte[]> genreTagListCSV() throws IOException {

        final List<List<Object>> rows = new ArrayList<>();

        // Add header csv column
        String[] arrayHeader = new String[2];
        arrayHeader[0] = "タグID";
        arrayHeader[1] = "タグ名";
        rows.add(Arrays.asList((Object[]) arrayHeader));

        // Get data genre tag from database
        List<GenreTagListCsv> tagListCsvs = databaseService.getAllGenretagListCsv();
        for (GenreTagListCsv tag : tagListCsvs) {
            // Convert object to string
            String[] arrayRow = new String[arrayHeader.length];
            arrayRow[0] = tag.getId().toString();
            arrayRow[1] = tag.getName();
            // Add column Csv
            rows.add(Arrays.asList((Object[]) arrayRow));
        }

        return CsvResponseEntityCreator.create("genre", rows);
    }


// message exchange 2016.05.17

    /**
     * クライアントとモデルのメッセージやりとり詳細
     * @param id 応募者ID
     */
    @RequestMapping(value = "/job/subscriber/message/{id}", method = RequestMethod.GET)
    public @ResponseBody List<MessageDto> getMessageDetailsInAdmin(@PathVariable Long id) {
    	return databaseService.getMessageExchange(id, Constants.Common.AccountType.ADMIN_ACCOUNT_ID);
    }

    /**
     * メッセージ登録
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/subscriber/message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageLight registerMessage(@RequestBody @Valid CreateMessageForm message, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        Model model = databaseService.getSubscriber(message.getReceiverId()).getModel();
        if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        String email = databaseService.getEmailSubscriber(message.getSubscriberId());
        if(!StringUtils.isEmpty(email)) {
            mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(databaseService.getSubscriber(message.getReceiverId()).getNickname(), "事務局"));
        }

        String messageText = "[事務局からのメッセージ]\n\n" + message.getMessage();
        message.setMessage(messageText);
    	return databaseService.send(message, auth.getUser().getId(), auth.getUser().getTypeId());
    }

    /**
     * オファーメッセージ詳細
     * @param id オファーID
     */
    @RequestMapping(value = "/offer-message/{id}", method = RequestMethod.GET)
    public @ResponseBody List<MessageDto> getOfferMessageDetails(@PathVariable Long id) {
    	return databaseService.getOfferMessageExchange(id, Constants.Common.AccountType.ADMIN_ACCOUNT_ID);
    }

    /**
     * 決済一覧取得
     * @param pageNumber
     * @param pageSize
     * @param　settlementType　決済タイプ
     * @param clientName 社名
     * @param kanaClientName 社名(カナ)
     * @param clientCode クライアントコード
     * @param castName キャスト
     * @param sortColumn ソート項目
     * @param sortOrder ソート順
     * @return 決済一覧
     */
    @RequestMapping(value = "/settlement/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SettlementOrderAdminDto> getSettlementOrderListPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Integer> settlementType,
            @RequestParam Optional<Integer> paymentType,
            @RequestParam Optional<String> clientName,
            @RequestParam Optional<String> kanaClientName,
            @RequestParam Optional<String> jobCode,
            @RequestParam Optional<String> castName,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> sortOrder,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> orderId,
            @RequestParam Optional<String> profileCode,
            @RequestParam Optional<Integer> startAmount, // 金額
            @RequestParam Optional<Integer> endAmount,
            @RequestParam Optional<String> startDate, // 決済日
            @RequestParam Optional<String> endDate,
            @RequestParam Optional<Byte> cancelType // 1: All; 2: Not canceled; 3: Canceled
            ) {
            return databaseService.getSettlementOrdersPage(
                    pageNumber,
                    pageSize,
                    settlementType.orElse(null),
                    paymentType.orElse(null),
                    clientName.orElse(null),
                    kanaClientName.orElse(null),
                    jobCode.orElse(null),
                    castName.orElse(null),
                    sortColumn.orElse(null),
                    sortOrder.orElse(null),
                    jobName.orElse(null),
                    orderId.orElse(null),
                    profileCode.orElse(null),
                    startAmount.orElse(null),
                    endAmount.orElse(null),
                    startDate.orElse(null),
                    endDate.orElse(null),
                    cancelType.orElse(null)
                    );
    }

    /**
     * 決済CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/settlementCsv", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<byte[]> settlementOrderCsvDownload(
            @RequestParam ("periodTargetValue") Byte periodTargetValue,
            @RequestParam ("startLimit") int startLimit,
            @RequestParam ("endLimit") int endLimit
    ) throws IOException {

        final String CHAR_SET = "MS932";
        final String DEALINGS = "取引";
        final String DETAILS = "明細";
        String now = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/csv/settlement/";
        String S3_PATH = "csv/settlement/";

        Path dir = Paths.get(BASE_PATH);
        if (Files.notExists(dir)) Files.createDirectories(dir);

        String filename = "settlement_LIST_" + new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
        CsvBuilder cb = new CsvBuilder();

        // 不要ファイルの削除
        deleteFileList(BASE_PATH, new Date());

        // 出力ファイル
        Path csvPath = Paths.get(BASE_PATH + filename + ".csv");
        Files.deleteIfExists(csvPath);
        Files.createFile(csvPath);
        PrintWriter pw = new PrintWriter(new BufferedWriter
                (new OutputStreamWriter(new FileOutputStream(csvPath.toFile()), Charset.forName(CHAR_SET))));

        // １行目のカラム
        cb.append("取引番号");
        cb.append("取引日");
        cb.append("支払期限");
        cb.append("顧客番号");
        cb.append("顧客企業名");
        cb.append("顧客電話番号");
        cb.append("送付先郵便番号");
        cb.append("送付先都道府県");
        cb.append("送付先住所1");
        cb.append("送付先住所2");
        cb.append("送付先部署名");
        cb.append("送付先担当者肩書");
        cb.append("送付先担当者名");
        cb.append("送付先担当者名（カナ）");
        cb.append("請求書発行日");
        cb.append("郵送");
        cb.append("メール送付");
        cb.append("送付先メールアドレス1[To]");
        cb.append("送付先メールアドレス2[Cc]");
        cb.append("送付先メールアドレス3[Cc]");
        cb.append("送付先メールアドレス4[Cc]");
        cb.append("送付先メールアドレス5[Cc]");
        cb.append("明細");
        cb.append("単価");
        cb.append("数量");
        cb.append("金額");
        cb.append("消費税率");
        cb.append("取引金額");
        cb.append("決済情報メモ");
        cb.append("決済ID");
        cb.append("顧客識別コード");
        cb.append("顧客アライアンス名");
        cb.append("決済方法");
        cb.append("アライアンスのサブドメ"); //HBLAB 20211018 add alliance subdomain
        pw.println(cb.build());
        List<List<String>> cancelAll = new ArrayList<>();
        Long prevJobId = null;
        List<SettlementOrderCsvDto> orderCsvDtoList = databaseService.getSettlementOrderCsvMfList(periodTargetValue, startLimit, endLimit);
        for (SettlementOrderCsvDto orderDto : orderCsvDtoList) {

            long clientId = 1000000 + orderDto.getClientId();
            StringBuilder clientToken = new StringBuilder(String.valueOf(clientId)).delete(0, 1);

            String transactionNo = orderDto.getJobToken() + "-" + String.valueOf(orderDto.getRow());

            Byte usageeCorporateAbbreviation = orderDto.getUsageCorporateAbbreviation() == null ? 0 : orderDto.getUsageCorporateAbbreviation();
            String corporateAbbreviation = orderDto.getCorporateAbbreviation() == null ? "": orderDto.getCorporateAbbreviation();
            String corporateName = orderDto.getClinetName() == null ? "" : orderDto.getClinetName();
            if (usageeCorporateAbbreviation == 1) {
                corporateName = corporateAbbreviation + corporateName;
            } else if (usageeCorporateAbbreviation == 2) {
                corporateName = corporateName + corporateAbbreviation;
            }
            String address = orderDto.getAddress1() == null ? "" : orderDto.getAddress2() == null ? orderDto.getAddress1() : orderDto.getAddress1() + " " + orderDto.getAddress2();

            int successesCount = orderDto.getCount();

            // 各取引金額を算出
            // キャスト報酬
            float consumptionTax = paymentService.getConsumptionTax(orderDto.getTransactionDatetime());
            long remuneration = orderDto.getRemuneration();
            double remunerationTotal = (remuneration * successesCount) + (remuneration * successesCount * consumptionTax);
            // システム手数料：報酬増額の場合は、追加システム手数料のみを表示
            long systemFee = orderDto.getAddSettlementFlag() == (byte)1 ? orderDto.getOverMatchingCommissionCost() : orderDto.getMatchingCommissionCost();
            double systemFeeTotal = (systemFee * successesCount) + (systemFee * successesCount) * consumptionTax;

            // 値引数量：報酬増額の場合は、システム手数料無料人数0
            long commissionFeeCount = orderDto.getAddSettlementFlag() == (byte)1 ? 0 : orderDto.getMatchingCommissionFreeCount();
            // 値引額：案件の決済でシステム手数料無料人数が1以上の場合に単価を表示
            long commissionFee = orderDto.getAddSettlementFlag() == (byte)0 && orderDto.getMatchingCommissionFreeCount() > 0 ? orderDto.getMatchingCommissionCost() : 0;
            double commisionFeeTotal = (commissionFee * commissionFeeCount) + (commissionFee * commissionFeeCount) * consumptionTax;

            // 取引金額 (キャスト報酬+ システム手数料 + 値引 + 消費税)
            double dealingsTotal = remunerationTotal + systemFeeTotal - commisionFeeTotal;
            int unitPrice = orderDto.getRemuneration() < 100000 ? 11000 : (int) (orderDto.getRemuneration() * 0.1 * 1.1);
            int unitPriceSystemFee = orderDto.getAddSettlementFlag() == 0 ? unitPrice : (orderDto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber() ? orderDto.getOverMatchingCommissionCost() : (int) (orderDto.getOverMatchingCommissionCost() * 1.1));
            long systemFeeCC = unitPrice * successesCount;
            long systemFeeIncreaseCC = unitPriceSystemFee * successesCount;
            long discountFee = unitPrice * orderDto.getMatchingCommissionFreeCount();
            long remunerationForCast = orderDto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber() ? orderDto.getRemuneration() : orderDto.getInvoiceAmount() - (orderDto.getAddSettlementFlag() == 0 ? systemFeeCC : systemFeeIncreaseCC) + (commissionFeeCount != 0 && commissionFee != 0 ? discountFee : 0);

            // 明細部分
            String jobName = orderDto.getJobName() == null ? "" : orderDto.getJobName();
            String detailsCommons[] = new String[]{
                    transactionNo,
                    ConvertDateFormatUtil.toDayFormat(orderDto.getTransactionDatetime()),
                    orderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.MANUAL.get()
                        ? ConvertDateFormatUtil.toLastDay(orderDto.getTransactionDatetime(), 1)
                        : "",
                    "CC" + clientToken,
                    corporateName,
                    orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                    orderDto.getClientZip() == null ? "" : orderDto.getClientZip(),
                    Prefecture.getText(orderDto.getPrefectureId()),
                    address,
                    "",
                    orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision(),
                    orderDto.getStaffPosition() == null
                            ? "CC" + clientToken
                            : orderDto.getStaffPosition() + " " + "CC" + clientToken,
                    orderDto.getStaffName() == null ? "" : orderDto.getStaffName(),
                    orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana(),
                    now,
                    "0",
                    "1",
                    orderDto.getEmail() == null ? "" : orderDto.getEmail(),
                    "client-support@cloudcasting.jp",
                    "keiri@bijin-co.jp",
                    "",
                    ""
            };
            final List<List<String>> rows = new ArrayList<>();
            if (Objects.nonNull(prevJobId) && !prevJobId.equals(orderDto.getJobId()) && !cancelAll.isEmpty()) {
                for (List<String> cancelRecord : cancelAll) {
                    rows.add(cancelRecord);
                }
                cancelAll = new ArrayList<>();
            }

            // detail 1

            List<String> detailsList = new ArrayList<>(Arrays.asList(detailsCommons));

            if (orderDto.getAddSettlementFlag() == (byte)0) {
                detailsList.add("キャスト報酬（"+ jobName +"）");
            } else {
                detailsList.add("キャスト報酬増額（"+ jobName +"）");
            }
            
            detailsList.add(String.valueOf(NumericUtils.formatFloatingPoint((double) remunerationForCast / successesCount, 10)));
            detailsList.add(String.valueOf(successesCount));
            detailsList.add(String.valueOf(remunerationForCast));
            detailsList.add("10");
            detailsList.add(String.valueOf(orderDto.getInvoiceAmount()));
            detailsList.add(orderDto.getRemarks());
            detailsList.add(String.valueOf(orderDto.getId()));
            detailsList.add(orderDto.getAllianceIndificationCode());
            detailsList.add(orderDto.getAllianceName());
            detailsList.add(orderDto.getSettlementType());
            detailsList.add(orderDto.getAllianceSubdomain());
            rows.add(detailsList);

            // detail 2 system

            String systemDetailsCommons[] = new String[]{
                    transactionNo,
                    ConvertDateFormatUtil.toDayFormat(orderDto.getTransactionDatetime()),
                    orderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.MANUAL.get()
                            ? ConvertDateFormatUtil.toLastDay(orderDto.getTransactionDatetime(), 1)
                            : "",
                    "CC" + clientToken,
                    corporateName,
                    orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                    orderDto.getClientZip() == null ? "" : orderDto.getClientZip(),
                    Prefecture.getText(orderDto.getPrefectureId()),
                    address,
                    "",
                    orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision(),
                    orderDto.getStaffPosition() == null
                            ? "CC" + clientToken
                            : orderDto.getStaffPosition() + " " + "CC" + clientToken,
                    orderDto.getStaffName() == null ? "" : orderDto.getStaffName(),
                    orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana(),
                    now,
                    "0",
                    "1",
                    orderDto.getEmail() == null ? "" : orderDto.getEmail(),
                    "client-support@cloudcasting.jp",
                    "keiri@bijin-co.jp",
                    "",
                    ""
            };
            detailsList = new ArrayList<>(Arrays.asList(systemDetailsCommons));
            detailsList.add("システム利用料（"+ jobName +"）");
            detailsList.add(String.valueOf(unitPriceSystemFee));
            detailsList.add(String.valueOf(successesCount));
            detailsList.add(String.valueOf(systemFeeIncreaseCC));
            detailsList.add("10");
            detailsList.add("");
            detailsList.add(orderDto.getRemarks());
            detailsList.add("");
            detailsList.add(orderDto.getAllianceIndificationCode());
            detailsList.add(orderDto.getAllianceName());
            detailsList.add(orderDto.getSettlementType());
            detailsList.add(orderDto.getAllianceSubdomain());
            rows.add(detailsList);

            // detail discount

            if (commissionFeeCount!=0 && commissionFee!=0) {
                String discountDetailsCommons[] = new String[]{
                        transactionNo,
                        ConvertDateFormatUtil.toDayFormat(orderDto.getTransactionDatetime()),
                        orderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.MANUAL.get()
                                ? ConvertDateFormatUtil.toLastDay(orderDto.getTransactionDatetime(), 1)
                                : "",
                        "CC" + clientToken,
                        corporateName,
                        orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                        orderDto.getClientZip() == null ? "" : orderDto.getClientZip(),
                        Prefecture.getText(orderDto.getPrefectureId()),
                        address,
                        "",
                        orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision(),
                        orderDto.getStaffPosition() == null
                                ? "CC" + clientToken
                                : orderDto.getStaffPosition() + " " + "CC" + clientToken,
                        orderDto.getStaffName() == null ? "" : orderDto.getStaffName(),
                        orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana(),
                        now,
                        "0",
                        "1",
                        orderDto.getEmail() == null ? "" : orderDto.getEmail(),
                        "client-support@cloudcasting.jp",
                        "keiri@bijin-co.jp",
                        "",
                        ""
                };
                detailsList = new ArrayList<>(Arrays.asList(discountDetailsCommons));
                detailsList.add("システム利用料値引き（" + jobName + "）");
                detailsList.add("-" + unitPrice);
                detailsList.add(String.valueOf(orderDto.getMatchingCommissionFreeCount()));
                detailsList.add("-" + discountFee);
                detailsList.add("10");
                detailsList.add("");
                detailsList.add(orderDto.getRemarks());
                detailsList.add("");
                detailsList.add(orderDto.getAllianceIndificationCode());
                detailsList.add(orderDto.getAllianceName());
                detailsList.add(orderDto.getSettlementType());
                detailsList.add(orderDto.getAllianceSubdomain());
                rows.add(detailsList);
            }

            // cancel

            List<JobCancelEntity> cancelList = jobCancelService.getByOrderIdAndApproved(orderDto.getId());
            if (!cancelList.isEmpty()) {
                List<String> cancelDetail = new ArrayList<>();
                List<String> cancelUseSystemFeeDetail = new ArrayList<>();
                List<String> cancelDiscountDetail = new ArrayList<>();
                List<String> cancelFeeDetail = new ArrayList<>();
                for (int i = 0; i < cancelList.size(); i++) {
                    JobCancelEntity jc = cancelList.get(i);
                    int currentCancel = i + 1;
                    boolean isCancelDiscount = successesCount - currentCancel < orderDto.getMatchingCommissionFreeCount();
                    long transactionAmountRemunerationCancel =
                            (int) (remunerationForCast / successesCount) * -1 +
                                    unitPriceSystemFee * -1 +
                                    (orderDto.getAddSettlementFlag() == 1
                                            ? 0
                                            : isCancelDiscount && commissionFee != 0 && commissionFeeCount != 0 ? unitPrice : 0);
                    String cancelTransactionNo = orderDto.getJobToken()  + "-" + orderDto.getRow() + "-CAN" + (i + 1);
                    String cancelCommons[] = new String[]{
                            cancelTransactionNo,
                            jc.getType() == CancelType.CAST.getValue()
                                    ? jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))
                                    : ConvertDateFormatUtil.toDayFormat(orderDto.getTransactionDatetime()),
                            orderDto.getPaymentType() == Constants.ClientSettlement.PaymentType.MANUAL.get()
                                    ? DateTimeUtils.toLastDay(jc.getUpdatedAt(), 1)
                                    : "",
                            "CC" + clientToken,
                            corporateName,
                            orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                            orderDto.getClientZip() == null ? "" : orderDto.getClientZip(),
                            Prefecture.getText(orderDto.getPrefectureId()),
                            address,
                            "",
                            orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision(),
                            orderDto.getStaffPosition() == null
                                    ? "CC" + clientToken
                                    : orderDto.getStaffPosition() + " " + "CC" + clientToken,
                            orderDto.getStaffName() == null ? "" : orderDto.getStaffName(),
                            orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana(),
                            now,
                            "0",
                            "1",
                            orderDto.getEmail() == null ? "" : orderDto.getEmail(),
                            "client-support@cloudcasting.jp",
                            "keiri@bijin-co.jp",
                            "",
                            ""};

                    // Detail 1 cancel

                    cancelDetail = new ArrayList<>(Arrays.asList(cancelCommons));
                    if (orderDto.getAddSettlementFlag() == (byte)0) {
                        if (jc.getType() == CancelType.CAST.getValue()) {
                            cancelDetail.add("キャスト報酬（" + jobName + "）");
                        }
                        if (jc.getType() == CancelType.CLIENT.getValue()) {
                            cancelDetail.add(jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "クライアント都合キャンセル　キャスト報酬（" + jobName + "）");
                        }
                    } else {
                        if (jc.getType() == CancelType.CAST.getValue()) {
                            cancelDetail.add("キャスト報酬増額（" + jobName + "）");
                        }
                        if (jc.getType() == CancelType.CLIENT.getValue()) {
                            cancelDetail.add(jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "クライアント都合キャンセル　キャスト報酬増額（" + jobName + "）");
                        }
                    }
                    cancelDetail.add("-" + (int) (remunerationForCast / successesCount));
                    cancelDetail.add(String.valueOf(1));
                    cancelDetail.add("-" + (int) (remunerationForCast / successesCount));
                    cancelDetail.add("10");
                    cancelDetail.add(String.valueOf(transactionAmountRemunerationCancel));
                    cancelDetail.add(jc.getRemarks());
                    cancelDetail.add(String.valueOf(jc.getOrderId()));
                    cancelDetail.add(orderDto.getAllianceIndificationCode());
                    cancelDetail.add(orderDto.getAllianceName());
                    cancelDetail.add(orderDto.getSettlementType());
                    cancelDetail.add(orderDto.getAllianceSubdomain());

                    // Detail 2 cancel

                    cancelUseSystemFeeDetail = new ArrayList<>(Arrays.asList(cancelCommons));
                    if (jc.getType() == CancelType.CAST.getValue()) {
                        cancelUseSystemFeeDetail.add("システム利用料（" + jobName + "）");
                    }
                    if (jc.getType() == CancelType.CLIENT.getValue()) {
                        cancelUseSystemFeeDetail.add(jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "クライアント都合キャンセル　システム利用料（" + jobName + "）");
                    }
                    cancelUseSystemFeeDetail.add("-" + unitPriceSystemFee);
                    cancelUseSystemFeeDetail.add(String.valueOf(1));
                    cancelUseSystemFeeDetail.add("-" + unitPriceSystemFee);
                    cancelUseSystemFeeDetail.add("10");
                    cancelUseSystemFeeDetail.add("");
                    cancelUseSystemFeeDetail.add(jc.getRemarks());
                    cancelUseSystemFeeDetail.add("");
                    cancelUseSystemFeeDetail.add(orderDto.getAllianceIndificationCode());
                    cancelUseSystemFeeDetail.add(orderDto.getAllianceName());
                    cancelUseSystemFeeDetail.add(orderDto.getSettlementType());
                    cancelUseSystemFeeDetail.add(orderDto.getAllianceSubdomain());

                    // Detail 3 discount cancel

                    long transactionAmountCancelFeeWithoutTax;
                    long transactionAmountCancelFeeWithTax;
                    if (isCancelDiscount && commissionFee != 0 && commissionFeeCount != 0) {
                        cancelDiscountDetail = new ArrayList<>(Arrays.asList(cancelCommons));
                        if (jc.getType() == CancelType.CAST.getValue()) {
                            cancelDiscountDetail.add("システム利用料値引き（" + jobName + "）");
                        }
                        if (jc.getType() == CancelType.CLIENT.getValue()) {
                            cancelDiscountDetail.add(jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "システム利用料値引き（" + jobName + "）");
                        }
                        cancelDiscountDetail.add(String.valueOf(unitPrice));
                        cancelDiscountDetail.add(String.valueOf(1));
                        cancelDiscountDetail.add(String.valueOf((int) unitPrice));
                        cancelDiscountDetail.add("10");
                        cancelDiscountDetail.add("");
                        cancelDiscountDetail.add(jc.getRemarks());
                        cancelDiscountDetail.add("");
                        cancelDiscountDetail.add(orderDto.getAllianceIndificationCode());
                        cancelDiscountDetail.add(orderDto.getAllianceName());
                        cancelDiscountDetail.add(orderDto.getSettlementType());
                        cancelDiscountDetail.add(orderDto.getAllianceSubdomain());
                    }

                    // Detail 4 cancel

                    if (jc.getType() == CancelType.CLIENT.getValue()) {
                        if (orderDto.getAddSettlementFlag() == (byte) 0) {
                            transactionAmountCancelFeeWithoutTax = (long) ((remuneration + orderDto.getMatchingCommissionCost() - (isCancelDiscount ? orderDto.getMatchingCommissionCost() : 0.0)) * (jc.getRate().doubleValue() / 100));
                            transactionAmountCancelFeeWithTax = transactionAmountCancelFeeWithoutTax + (long) (0.1 * transactionAmountCancelFeeWithoutTax);
                        } else {
                            transactionAmountCancelFeeWithoutTax = (long) ((remuneration + orderDto.getMatchingCommissionCost() + orderDto.getOverMatchingCommissionCost() - (isCancelDiscount ? orderDto.getMatchingCommissionCost() : 0.0)) * (jc.getRate().doubleValue() / 100));
                            transactionAmountCancelFeeWithTax = orderDto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber() ? transactionAmountCancelFeeWithoutTax : transactionAmountCancelFeeWithoutTax + (long) (0.1 * transactionAmountCancelFeeWithoutTax);
                        }
                        cancelFeeDetail = new ArrayList<>(Arrays.asList(cancelCommons));
                        cancelFeeDetail.add(jc.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "キャンセル手数料（" + jc.getRate() + "%）（" + jobName + "）");
                        cancelFeeDetail.add(String.valueOf(transactionAmountCancelFeeWithTax));
                        cancelFeeDetail.add(String.valueOf(1));
                        cancelFeeDetail.add(String.valueOf(transactionAmountCancelFeeWithTax));
                        cancelFeeDetail.add("10");
                        cancelFeeDetail.add(String.valueOf(transactionAmountCancelFeeWithTax));
                        cancelFeeDetail.add(jc.getRemarks());
                        cancelFeeDetail.add(String.valueOf(orderDto.getId()));
                        cancelFeeDetail.add(orderDto.getAllianceIndificationCode());
                        cancelFeeDetail.add(orderDto.getAllianceName());
                        cancelFeeDetail.add(orderDto.getSettlementType());
                        cancelFeeDetail.add(orderDto.getAllianceSubdomain());
                    }

                    if (!cancelDetail.isEmpty()) {
                        cancelAll.add(cancelDetail);
                    }
                    if (!cancelUseSystemFeeDetail.isEmpty()) {
                        cancelAll.add(cancelUseSystemFeeDetail);
                    }
                    if (!cancelDiscountDetail.isEmpty()) {
                        cancelAll.add(cancelDiscountDetail);
                    }
                    if (!cancelFeeDetail.isEmpty()) {
                        cancelAll.add(cancelFeeDetail);
                    }
                }
            }

            prevJobId = orderDto.getJobId();

            for (List<String> row : rows) {
                cb = new CsvBuilder();
                for (String value : row) {
                    cb.append(value);
                }
                pw.println(cb.build());
            }
        }
        List<List<String>> cancelRows = new ArrayList<>();
        if (!cancelAll.isEmpty()) {
            for (List<String> cancelRecord : cancelAll) {
                cancelRows.add(cancelRecord);
            }
            for (List<String> row : cancelRows) {
                cb = new CsvBuilder();
                for (String value : row) {
                    cb.append(value);
                }
                pw.println(cb.build());
            }
        }

        pw.flush();
        pw.close();

        return ZipResponseEntityCreator.createDownload(BASE_PATH, filename, csvPath, fileService, awsBucketName, S3_PATH);
    }

    /**
     * プロフィールコード付き決済CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/settlementCsvAddCast", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<byte[]> settlementOrderCsvAddCastDownload(
            @RequestParam("periodTargetValue") Byte periodTargetValue,
            @RequestParam("startLimit") int startLimit,
            @RequestParam("endLimit") int endLimit
    ) throws IOException {
        String[] header1 = {
                "取引先コード",
                "取引先フリガナ",
                "取引先名1",
                "支払先略称",
                "取引先名2",
                "電話番号",
                "電話番号",
                "郵便番号",
                "住所1",
                "部署名",
                "役職名",
                "担当者名",
                "E-Mail",
                "登録年月日",
                "ホームページ",
                "担当者名カナ",
                "所属エージェントコード",
                "識別コード",
                "アライアンス名",
                "アライアンスのサブドメ",
                "決済ID",
                "決済情報メモ",
                "増額報酬",
                "クライアント都合キャンセル処理日",
                "キャスト都合キャンセル処理日",
                "所属プロダクション名",
                "プロフィールコード",
                "課税・免税",
                "キャストステータス",
                "決済日時",
                "オファーID 1",
                "オファーID 2",
                "オファー名",
                "決済方法",
                "カード種別",
                "成立人数",
                "課税キャスト報酬",
                "キャスト報酬",
                "システム利用料",
                "値引き数量",
                "値引き額",
                "増額",
                "うち消費税",
                "決済額",
                "稼働開始",
                "稼働終了",
                "client完了報告 評価登録日",
                "cast完了報告 お仕事完了日",
                "キャンセルステータス",
                "増額区分",
                "サービス利用料"};

        String[] header2 = {
                "CDBC001",
                "CDBC002",
                "CDBC003",
                "CDBC040",
                "CDBC004",
                "CDBC045",
                "CDBC010",
                "CDBC007",
                "CDBC008",
                "CDBC043",
                "CDBC044",
                "CDBC042",
                "CDBC048",
                "CDBC217",
                "CDBC049",
                "delete01",
                "delete02",
                "delete03",
                "delete04",
                "delete05",
                "delete06",
                "delete07",
                "delete08",
                "delete09",
                "delete10",
                "delete11",
                "delete12",
                "delete13",
                "delete14",
                "delete15",
                "delete16",
                "delete17",
                "delete18",
                "delete19",
                "delete20",
                "delete21",
                "delete22",
                "delete23",
                "delete24",
                "delete25",
                "delete26",
                "delete27",
                "delete28",
                "delete29",
                "delete30",
                "delete31",
                "delete32",
                "delete33",
                "delete34",
                "delete35",
                "delete36"};

        File file = new File("data" + System.currentTimeMillis() + ".csv");

        // create CSVWriter object filewriter object as parameter
        CSVWriter writer;
        OutputStreamWriter o = new OutputStreamWriter(new FileOutputStream(file), "MS932");
        writer = new CSVWriter(o, CSVWriter.DEFAULT_SEPARATOR, CSVWriter.DEFAULT_QUOTE_CHARACTER,
                CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                CSVWriter.DEFAULT_LINE_END);
        writer.writeNext(header1);
        writer.writeNext(header2);

        int matchingCommisionFreeCost = 10000; //ディスカウント設定用の1人あたりの金額


        // 過去の消費税は0.8%にする
        LocalDateTime compare = LocalDateTime.of(2019, 9, 30, 0, 0, 0);
        Integer pageSize = databaseService.getSizeSettlementOrderCsvListAddCast(periodTargetValue, startLimit, endLimit);

        int rowCount = 0;
        int limit = 10000;
        while (pageSize != null && rowCount < pageSize) {
            List<SettlementOrderCsvDto> orderDtoList = databaseService.getSettlementCsvListAddCast(
                    periodTargetValue,
                    startLimit,
                    endLimit,
                    limit,
                    rowCount);

            List<String> profileCodeList = orderDtoList.stream()
                    .map(SettlementOrderCsvDto::getProfileCode)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .collect(Collectors.toList());

            Map<String, SettlementForCsv> settlementCsvMap = invoiceService.getSettlementForCsvMap(profileCodeList);

            for (SettlementOrderCsvDto orderDto : orderDtoList) {
                Byte usageeCorporateAbbreviation = orderDto.getUsageCorporateAbbreviation();
                String dataJobToken = getDataJobToken(orderDto.getJobType(), orderDto.getTypeId(),
                        new StringBuilder(String.valueOf(10000000000000L + orderDto.getJobId())));

                StringBuilder clientToken = new StringBuilder(String.valueOf(1000000 + orderDto.getClientId()));
                //システム利用料　総額
                int totalMatchingCommissionCost = (int) (orderDto.getMatchingCommissionCost() * (orderDto.getCount()
                        - orderDto.getMatchingCommissionFreeCount()) + orderDto.getOverMatchingCommissionCost());


                Instant instant = orderDto.getTransactionDatetime().toInstant();
                LocalDateTime transactionDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

                double consumptionTax = transactionDate.isBefore(compare) ? 0.08 : Double.parseDouble(orderDto.getConsumptionTax());
                //消費税額　総額
                int totalConsumptionTaxCost = (int) (((orderDto.getRemuneration() * orderDto.getCount()) + totalMatchingCommissionCost + orderDto.getAddFeeTotal()) * consumptionTax);
                int remunerationWithTax = (int) (orderDto.getRemuneration() + orderDto.getRemuneration() * paymentService.getConsumptionTax(orderDto.getTransactionDatetime()));
                Float serverCastFeePercent = 0f;
                if (orderDto.getServiceCastFee() != null) {
                    serverCastFeePercent = orderDto.getServiceCastFee() * 100;
                }
                DecimalFormat df = new DecimalFormat("0.#");
                SettlementForCsv settlementForCsv = settlementCsvMap.getOrDefault(
                        orderDto.getProfileCode(), SettlementForCsv.EMPTY);
                String[] data1 = {
                        "CC" + clientToken.delete(0, 1).toString(),
                        orderDto.getClientNameKana(),
                        usageeCorporateAbbreviation == null ? "" : usageeCorporateAbbreviation == 0 ? "なし" : usageeCorporateAbbreviation == 1 ? "先頭に使う" : "末尾に使う",
                        orderDto.getCorporateAbbreviation() == null ? "" : orderDto.getCorporateAbbreviation(),
                        databaseService.getClientNameSettlementCsvAddCast(usageeCorporateAbbreviation, orderDto.getCorporateAbbreviation(), orderDto.getClinetName()),
                        orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                        orderDto.getClientTel() == null ? "" : orderDto.getClientTel(),
                        orderDto.getClientZip() == null ? "" : orderDto.getClientZip(),
                        databaseService.getClientAddressSettlementCsvAddCast(orderDto.getAddress1(), orderDto.getAddress2()),
                        orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision(),
                        orderDto.getStaffPosition() == null ? "" : orderDto.getStaffPosition(),
                        orderDto.getStaffName() == null ? "" : orderDto.getStaffName(),
                        orderDto.getEmail() == null ? "" : orderDto.getEmail(),
                        orderDto.getCreated() == null ? "" : ConvertDateFormatUtil.toDateFormatWithoutZero(orderDto.getCreated()),
                        orderDto.getClientUrl() == null ? "" : orderDto.getClientUrl(),
                        orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana(),
                        orderDto.getAgencyCode() == null ? "" : orderDto.getAgencyCode(),
                        orderDto.getAllianceIndificationCode() == null ? "" : orderDto.getAllianceIndificationCode(),
                        orderDto.getAllianceName() == null ? "" : orderDto.getAllianceName(),
                        orderDto.getAllianceSubdomain() == null ? "" : orderDto.getAllianceSubdomain(),
                        orderDto.getId().toString(),
                        StringUtils.isBlank(orderDto.getRemarkCancel()) ? StringUtils.isBlank(orderDto.getRemarks()) ? "" : orderDto.getRemarks() : orderDto.getRemarkCancel(),
                        orderDto.getAddSettlementFlag() == 1 ? "増額報酬" : "",
                        Objects.isNull(orderDto.getStatusCancel())
                            ? ""
                            : orderDto.getStatusCancel() == CancelStatus.APPROVE.getValue() ? jobCancelService.handleUpdatedAtCancel(orderDto.getStatusCancel(), orderDto.getTypeCancel(), orderDto.getUpdatedAtCancel(), CancelType.CAST.getValue(), CancelType.CLIENT.getValue()) : "",
                        Objects.isNull(orderDto.getStatusCancel())
                            ? ""
                            : orderDto.getStatusCancel() == CancelStatus.APPROVE.getValue() ? jobCancelService.handleUpdatedAtCancel(orderDto.getStatusCancel(), orderDto.getTypeCancel(), orderDto.getUpdatedAtCancel(), CancelType.CLIENT.getValue(), CancelType.CAST.getValue()) : "",
                        settlementForCsv.getProductionName(),
                        orderDto.getProfileCode() == null ? "" : orderDto.getProfileCode(),
                        settlementForCsv.emptyTaxCode() ? "免税" : "T" + settlementForCsv.getTaxCode(),
                        orderDto.getCastStatus() == null ? "" : orderDto.getCastStatus(),
                        ConvertDateFormatUtil.toDateFormat(orderDto.getTransactionDatetime()),
                        orderDto.getJobToken(),
                        dataJobToken,
                        orderDto.getJobName() == null ? "" : orderDto.getJobName(),
                        orderDto.getSettlementType() == null ? "" : orderDto.getSettlementType(),
                        orderDto.getCreditCompanyName() == null ? "" : orderDto.getCreditCompanyName(),
                        orderDto.getCount().toString(),
                        orderDto.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber() ? String.valueOf(orderDto.getRemuneration()) : (settlementForCsv.emptyTaxCode() ? String.valueOf(orderDto.getRemuneration()) : String.valueOf(remunerationWithTax)),
                        String.valueOf(orderDto.getRemuneration()), // キャスト報酬
                        String.valueOf(totalMatchingCommissionCost), // システム利用料
                        orderDto.getMatchingCommissionFreeCount().toString(),
                        String.valueOf(matchingCommisionFreeCost * orderDto.getMatchingCommissionFreeCount()), // 値引き額
                        String.valueOf(orderDto.getAddFeeTotal()),
                        String.valueOf(totalConsumptionTaxCost),
                        String.valueOf(orderDto.getInvoiceAmount()),
                        ConvertDateFormatUtil.toDateFormat(orderDto.getWorkStartDatetime()),
                        ConvertDateFormatUtil.toDateFormat(orderDto.getWorkEndDatetime()),
                        orderDto.getOldestRedisterClientReportDate() == null ? "" : ConvertDateFormatUtil.toDateFormat(orderDto.getOldestRedisterClientReportDate()),
                        orderDto.getOldestRedisterCastReportDate() == null ? "" : ConvertDateFormatUtil.toDateFormat(orderDto.getOldestRedisterCastReportDate()),
                        orderDto.getStatusCancel() == null ? "" : getCancelStatusVaLue(orderDto.getStatusCancel()),
                        orderDto.getAddSettlementFlag() == (byte)1 ? IncreaseRemunerationType.getTypeText(orderDto.getIncreaseType()) : "",
                        df.format(serverCastFeePercent) + "%"
                };
                writer.writeNext(data1);
            }
            rowCount += limit;
        }
        writer.close();
        final String CONTENT_TYPE = "text/csv; charset=MS932";
        final HttpHeaders httpHeaders = new HttpHeaders();
        String filename = "settlement_add".toUpperCase() + "_LIST_" + new SimpleDateFormat("YYYYMMdd").format(new Date()) + ".csv";
        httpHeaders.add("Content-Type", CONTENT_TYPE);
        httpHeaders.setContentDispositionFormData("filename", filename);
        byte[] response = Files.readAllBytes(file.toPath());
        file.delete();
        return new ResponseEntity<>(response, httpHeaders, HttpStatus.OK);
    }

    private String getCancelStatusVaLue(Integer status) {
        if (status == 0) {
            return "未処理";
        } else if (status == 1) {
            return "承認済";
        } else if (status == 2) {
            return "否認";
        } else {
            return "";
        }
    }

    private String getDataJobToken(Byte jobType, Byte typeId, StringBuilder jobToken){
        StringBuilder dataJobToken = new StringBuilder();
        if(jobType == 0) {
            if(typeId == 1) {
                dataJobToken.append("JB");
            } else if(typeId == 3) {
                dataJobToken.append("PJ");
            } else if(typeId == 8) {
                dataJobToken.append("AJ");
            }
        } else if (jobType == 1) {
            if(typeId == 1) {
                dataJobToken.append("OF");
            } else if(typeId == 3) {
                dataJobToken.append("PO");
            } else if(typeId == 8) {
                dataJobToken.append("AO");
            }
        }
        dataJobToken.append(jobToken.delete(0, 1));
        return dataJobToken.toString();
    }


    /**
     * 支払CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/paymentCsv", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> paymentCsvDownload(
            @RequestParam ("periodTargetValue") Byte periodTargetValue,
            @RequestParam ("startLimit") int startLimit,
            @RequestParam ("endLimit") int endLimit,
            @ModelAttribute("auth") AuthUserDto auth
    ) throws IOException {
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        String filename = "settlement_payment";
        String mailAddress = auth.getUser().getEmail();
        if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
            filename += "_keiri";
        } else{
            filename += "_unei";
        }
        PaymentCsvOutputThread thread = new PaymentCsvOutputThread(filename.toUpperCase(), paymentCsvDtoRepository, mailerService, mailAddress, userRole, periodTargetValue, startLimit, endLimit);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
    }


    /**
     * 決済に紐づくキャスト取得
     * @param pageNumber
     * @param pageSize
     */
    @RequestMapping(value = "/settlement/subscriber/{settlementOrderId}/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<SubscriberDto> getCastsBySettlement(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<String> subscriberName,
            @RequestParam Optional<String> order,
            @PathVariable long settlementOrderId,
            @PathVariable long jobId
            ) {
        return databaseService.getSubscribersModalBySettlement(settlementOrderId, jobId, pageNumber, pageSize, sortColumn.orElse(null), subscriberStatus.orElse(null), subscriberName.orElse(null), order.orElse(null));
    }

    /**
     * 応募者の追加決済情報を取得
     * @param pageNumber
     * @param pageSize
     */
    @RequestMapping(value = "/settlement/subscriber/addfee/{id}/{jobType}", method = RequestMethod.GET)
    public List<UpdateFeeDto> getAddFeeBySettlement(
            @PathVariable long id,
            @PathVariable int jobType
            ) {
        return databaseService.getUpdateFeeDtoListByJobDetail(id,jobType);
    }

    /**
     * 応募者ステータス一括変更（決済に紐づく）
     * @param jobId クライアントID
     * @param jobType 案件種別
     * @param beofre 変更前ステータス
     * @param after 変更後ステータス
     * @return 一括変更の結果
     */
    @RequestMapping(value = "/settlement/subscriber", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public boolean changeCastsStatusSettlementByBatch(@RequestParam("jobId") long jobId, @RequestParam("jobType") byte jobType, @RequestParam("before") byte before, @RequestParam("after") byte after) {
        databaseService.changeStatusByBatch(jobId, jobType, before, after);
        return true;
    }

    /**
     * ジャンルタグ一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return ジャンルタグ一覧
     */
    @RequestMapping(value = "/genre/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<GenretagDto> getGenrelList(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> genreTag,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam Optional<Byte> negativeFlag,
            @RequestParam Optional<Byte> status,
            @RequestParam Optional<Long> genreTagId
            ) {
        return databaseService.getGenretags(genreTag.orElse(null), sortColumn.orElse(null)
                , order.orElse(null), pageNumber, pageSize, negativeFlag.orElse(null), status.orElse(null), genreTagId.orElse(null));
    }

    /**
     * ジャンルタグ登録
     * @param genretag ジャンルタグフォーム
     * @return 登録済ジャンルタグ
     */
    @RequestMapping(value = "/genre", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public GenretagDto addGenretag(@RequestBody @Valid CreateGenretagForm genretag) {
        return databaseService.addGenretag(genretag);
    }

    /**
     * ジャンルタグ名称変更
     * @param   id
     * @return ジャンルタグDto
     */
    @RequestMapping(value = "/genre/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public GenretagDto editGenreTagByName(
            @PathVariable long id,
            @RequestBody CreateGenretagForm form) throws IOException{
        GenretagDto dto = databaseService.editGenreTagByName(id, form);
        return dto;
    }

    /**
     * ジャンルタグ画像及び詳細登録
     * @param   id
     * @return タグ画像Dto
     */
    @RequestMapping(value = "/genre/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public GenretagDto setTagImg(
            @PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") CreateGenretagForm form) throws IOException{
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES5, form);
        GenretagDto dto = databaseService.setTagImg(id, form);
        final String directory = TAG_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(id) + "/";;
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return dto;
    }

    /**
     * ジャンルタグステータス変更
     * @param id ジャンルタグID
     * @return 登録済ジャンルタグ
     */
    @RequestMapping(value = "/genre/status/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public GenretagDto changeGenretagStatus(@PathVariable long id, @RequestParam("status") byte status) {
    	return databaseService.changeGenretagStatus(id, status);
    }
    
    /**
     * ジャンルタグステータス変更
     * @param id ジャンルタグID
     * @return 登録済ジャンルタグ
     */
    @RequestMapping(value = "/genre/{id}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public void deleteGenretag(@PathVariable long id) {
    	databaseService.deleteGenretag(id);
    }

    /**
     * 事務局：タグ管理の該当キャストcsvを登録
     */
    @RequestMapping(value = "/genre/registcsv/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> registGenretagCastCsv(
            @PathVariable long id,
            @RequestPart("file") MultipartFile file,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        Boolean result = databaseService.registGenretagForCastCsv(id, CsvReaderUtil.getCsvData(file), auth.getUser().getId());
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * ユーザージャンルタグ設定
     * @param userGenretag ユーザージャンルタグフォーム
     * @return 登録済ユーザージャンルタグ
     * @throws IOException
     */
    @RequestMapping(value = "/user/genre", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> userGenretagConfiguration(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("genre") @Valid UserGenretagForm userGenretag,
            @RequestPart("icons") List<MultipartFile> icons,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, userGenretag.getModel());
        final HashMap<String, MultipartFile> uploadIconList = fileService.compileUploadListAndUpdateForm(icons, IMAGE_NAMES, userGenretag.getModel());

        if(userGenretag.getModel().getBmsImageHash1() != null && userGenretag.getModel().getBmsImageHash1().indexOf("/uploaded/model/" + userGenretag.getUserId() + "/") == -1 && userGenretag.getModel().getBmsImageHash1().indexOf("http://img.bijinand.co.jp") == -1 && userGenretag.getModel().getBmsImageHash1().indexOf("delete") == -1){
            userGenretag.getModel().setBmsImageHash1("/uploaded/model/" + userGenretag.getUserId() + "/" + userGenretag.getModel().getBmsImageHash1());
        }
        if(userGenretag.getModel().getImage2() != null && userGenretag.getModel().getImage2().indexOf("/uploaded/model/" + userGenretag.getUserId() + "/") == -1 && userGenretag.getModel().getImage2().indexOf("http://img.bijinand.co.jp") == -1 && userGenretag.getModel().getImage2().indexOf("delete") == -1){
            userGenretag.getModel().setImage2("/uploaded/model/" + userGenretag.getUserId() + "/" + userGenretag.getModel().getImage2());
        }
        if(userGenretag.getModel().getImage3() != null && userGenretag.getModel().getImage3().indexOf("/uploaded/model/" + userGenretag.getUserId() + "/") == -1 && userGenretag.getModel().getImage3().indexOf("http://img.bijinand.co.jp") == -1 && userGenretag.getModel().getImage3().indexOf("delete") == -1){
            userGenretag.getModel().setImage3("/uploaded/model/" + userGenretag.getUserId() + "/" + userGenretag.getModel().getImage3());
        }
        if(userGenretag.getModel().getImage4() != null && userGenretag.getModel().getImage4().indexOf("/uploaded/model/" + userGenretag.getUserId() + "/") == -1 && userGenretag.getModel().getImage4().indexOf("http://img.bijinand.co.jp") == -1 && userGenretag.getModel().getImage4().indexOf("delete") == -1){
            userGenretag.getModel().setImage4("/uploaded/model/" + userGenretag.getUserId() + "/" + userGenretag.getModel().getImage4());
        }

        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(userGenretag.getUserId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            fileService.uploadFileToS3(awsBucketName, uploadIconList.get(key), directory + "smallImage/" + key);
        }

        //Update changes of model extend websites
        databaseService.updateExtendWebsiteChange(userGenretag.getExtendWebsite(), userGenretag.getUserId());

    	return new AbstractMap.SimpleEntry<>("result", databaseService.UsergenretagConfiguration(userGenretag, auth.getUser().getId()));
    }

    /**
     * 通知一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param title タイトル検索
     * @param sortColumn ソートのカラム
     * @param order ソート順（asc OR desc）
     * @return ジャンルタグ一覧
     */
    @RequestMapping(value = "/notice/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<NoticeDto> getNoticeListPage(@PathVariable int pageNumber, @PathVariable int pageSize, @RequestParam Optional<String> title, @RequestParam Optional<String> sortColumn, @RequestParam Optional<String> order) {
        final String search = title.orElse(null);
        final String searchColumn = search == null ? null : "title";

        return databaseService.getNoticeDtoListPage(pageNumber, pageSize, sortColumn.orElse(null), order.orElse(null), searchColumn, search);
    }

    /**
     * 通知登録
     * @return 通知DTO
     */
    @RequestMapping(value = "notice", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public NoticeDto createNotice(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid CreateNoticeForm form) throws IOException {
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, NOTICE_IMAGE_NAMES, form);
        NoticeDto dto = databaseService.createNotice(form);
        final String directory = NOTICE_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(BigIntObfuscator.deobfuscate(dto.getId())) + "/";
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * Update notice information at admin screen
     * @param files image of notice
     * @param form data edit from admin
     * @param id 通知ID(文字列)
     * @return 通知
     * @throws IOException
     */
    @RequestMapping(value = "/notice/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Notice editNotice(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid CreateNoticeForm form,
            @PathVariable String id) throws IOException {
        Long noticeId = BigIntObfuscator.deobfuscate(id);

        // check if the photo has been changed
        if (Objects.nonNull(files)) {
            final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, NOTICE_IMAGE_NAMES, form);
            final String directory = NOTICE_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(noticeId) + "/";
            for (String key : uploadList.keySet()) {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            }
        }

        return databaseService.editNotice(form, noticeId);
    }

    /**
     * 通知削除
     * @param obfuscatedNoticeId 通知ID(文字列)
     * @return 通知DTO
     */
    @RequestMapping(value = "/notice/delete/{obfuscatedNoticeId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public NoticeDto noticeDelete(@PathVariable String obfuscatedNoticeId) {
        return databaseService.noticeDelete(BigIntObfuscator.deobfuscate(obfuscatedNoticeId));
    }

    /**
     * 通知編集
     * @param noticeId 通知ID(文字列)
     * @return 通知DTO
     */
    @RequestMapping(value = "/notice/edit/{noticeId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public NoticeDto noticeEdit(@PathVariable String noticeId, @RequestParam Optional<Byte> userType) {
        return databaseService.noticeEdit(BigIntObfuscator.deobfuscate(noticeId),userType.orElse(null));
    }

    /**
     * 通知CSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/notice/csv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getNoticeCsv() throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList("タイトル", "通知詳細", "登録日時", "通知範囲", "通知開始日時", "通知終了日時"));

        for (NoticeDto noticeDto : databaseService.getNoticeDtoList()) {
            rows.add(Arrays.asList(
                    noticeDto.getTitle(),
                    noticeDto.getDetail(),
                    noticeDto.getRegisterDatetime(),
                    noticeDto.getTargetPrefectures() == null ? PrefectureHandler.NULL_MEANING : String.join("・", noticeDto.getTargetPrefectures()),
                    noticeDto.getStartDisplayDatetime(),
                    noticeDto.getEndDisplayDatetime()
            ));
        }

        return CsvResponseEntityCreator.create("notice", rows);
    }

    /**
     * キャストCSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/cast/csv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public Map.Entry<String, Boolean> getCastCsv(
        @ModelAttribute("auth") AuthUserDto auth
    ) throws UnsupportedEncodingException, IOException {

        String filename = "cast";
        String servicename = "キャスト";
        String mailAddress = auth.getUser().getEmail();
        AdminCsvOutputThread thread = new AdminCsvOutputThread(filename, servicename, databaseService, mailerService, mailAddress, fileService, awsBucketName);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
    }

    /**
     * CSV結果（ダウンロード）
     */
    @RequestMapping(value = "/csv/download",method = RequestMethod.GET)
    public ResponseEntity<byte[]> downloadZip(@RequestParam ("type") String type, @RequestParam ("filename") String filename) throws Exception {

        String BASE_PATH = "uploaded/csv/";
        String basePath = BASE_PATH + type + "/";
        byte[] zipFile = fileService.getFileFromS3InByteArray(awsBucketName, basePath + filename);
        return ZipResponseEntityCreator.download(zipFile, filename);
    }

    /**
     * CSV結果（削除）
     */
    @RequestMapping(value = "/csv/delete",method = RequestMethod.GET)
    public Map.Entry<String, Boolean> deleteZip(@RequestParam ("type") String type, @RequestParam ("filename") String filename) throws Exception {

        String BASE_PATH = "uploaded/csv/";
        String basePath = BASE_PATH + type + "/";
        boolean result = fileService.deleteFileInS3(awsBucketName, basePath + filename);

        return new AbstractMap.SimpleEntry<>("result", result);
    }


    /**
     * 通報一覧取得
     * @param pageNumber   ページ番号 (0開始)
     * @param pageSize     ページあたりのアイテム数
	 * @param freeWord     検索対象カラム-フリーワード
	 * @param castName     検索対象カラム‐キャスト名
	 * @param profileCode  検索対象カラム‐プロフィールコード
	 * @param jobToken     検索対象カラム‐案件コード
     * @param searchValue  検索キーワード
     * @param sortColumn   ソート列
     * @param order        ソート順
     * @return 通報一覧
     */
    @RequestMapping(value = "/violation/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ViolationDto> getViolationPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam boolean freeWord,
            @RequestParam boolean castName,
            @RequestParam boolean profileCode,
            @RequestParam boolean jobToken,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
    return databaseService.getViolationPage(pageNumber, pageSize, freeWord, castName,
    		profileCode, jobToken, searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * 通報CSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/violationCsv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getViolationCsv() throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList("登録日", "テキスト", "プロフィールコード", "案件ID", "クライアントID", "社名"));

        long jobId;
        String jobCode;
        for (Report report : databaseService.getAllViolationList()) {
            final ViolationDto violationDto = new ViolationDto(report);
            jobId = 10000000000000L + violationDto.getJobId();
            StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));

            String dataJobToken = "";
            if(violationDto.getJobType() == 0) {
                if(violationDto.getClientTypeId() == 1) {
                    dataJobToken = "JB" + jobToken.delete(0, 1).toString();
                } else if(violationDto.getClientTypeId() == 3) {
                    dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
                } else if(violationDto.getClientTypeId() == 8) {
                    dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
                }
            } else if (violationDto.getJobType() == 1) {
                if(violationDto.getClientTypeId() == 1) {
                    dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                } else if(violationDto.getClientTypeId() == 3) {
                    dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                } else if(violationDto.getClientTypeId() == 8) {
                    dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                }
            }

            rows.add(Arrays.asList(
                    ConvertDateFormatUtil.toDateFormat(violationDto.getRegisterDatetime()),
            		violationDto.getViolationDetail(),
            		violationDto.getProfileCode(),
                    dataJobToken,
            		violationDto.getClientId(),
            		violationDto.getClientName()
            ));
        }

        return CsvResponseEntityCreator.create("violation", rows);
    }

    /**
     * メッセージ一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return メッセージ一覧
     */
    @RequestMapping(value = "/message/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<MessageListDto> getMessageOverviewListPageForAdmin(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> status,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> castName,
            @RequestParam Optional<String> jobId,
            @RequestParam Optional<String> profileCode,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        //TODO: pageNumberが0未満にならないように修正
        return databaseService.getMessageOverviewListPageForAdmin(auth.getUser().getId(), pageNumber >= 0 ? pageNumber : 0, pageSize
                , status.orElse(null), jobName.orElse(null), castName.orElse(null), jobId.orElse(null), profileCode.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * 応募者一括メッセージ送信
     * @param jobId 案件ID
     * @param form メッセージ送信フォーム
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/broadcast/{clientId}/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean messageBroadcast(
            @PathVariable long clientId,
            @PathVariable long jobId,
            @RequestBody CreateMessageForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws MessagingException{

        Job job = databaseService.getJob(jobId);

        if (!databaseService.isMessageToCast(form.getReceiverType())) {
            //clientがallianceかどうか判定
            String subdomain = "";
            String allianceName = "";
            String helpEmail = "";
            Client client = job.getClient();
            User user = client.getUser();
            Long allianceId = user.getAllianceId();
            if (allianceId != null) {
                Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                if (clientAlliance.isPresent()) {
                    subdomain = clientAlliance.get().getSubdomain();
                    allianceName = clientAlliance.get().getName();
                    helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                }
            }

            //clientに対してメールを送信するかどうか
            boolean isSendEmailToClient = true;
            //clientがagency(プロダクションorエージェント)か判別する。
            String agencyCode = job.getClient().getAgencyCode();
            byte typeId = job.getClient().getUser().getTypeId();
            //agencyならLINE通知
            if (typeId == 3 || typeId == 8) {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(job.getClient().getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(job.getClient().getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                            accessToken.getLine(),
                            "【お知らせ】事務局さんからメッセージが届きました ｜  " + job.getJobName() + " ｜ https://cloudcasting.jp/enterprise/message-cast"
                    );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }

            //clientに対してメッセージ送信
            sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, user, isSendEmailToClient, typeId);
        }

        // Set receiver Id to client id if message is sent to client
        if (form.getReceiverType() == Constants.Common.AccountType.CLIENT_ACCOUNT_ID) {
            form.setReceiverId(clientId);
        }

        //castに対してメッセージ送信
        if(form.getJobType() == 0){
            List<SubscriberForMultipleMessage> subscribers = databaseService.findSubscriberBatchToMessage(jobId, form.getSubscriberIds(), clientId);
            if (databaseService.isMessageToCast(form.getReceiverType())) {
                MailThread mailThread = new MailThread(subscribers, auth.getUser().getName(), null, "メッセージ送信", mailerService, mailMessageService, databaseService);
                executor.submit(mailThread);
            }
            for (SubscriberForMultipleMessage subscriber : subscribers) {
                form.setSubscriberId(subscriber.getId());
                databaseService.sendFromAdmin(form, auth.getUser().getId(), auth.getUser().getTypeId());
                if (databaseService.isMessageToCast(form.getReceiverType())) {
                    if (subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null) {
                        lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), MESSAGE_SEND);
                    }
                }
            }
        }else{
            List<OfferForMultipleMessage> offers = databaseService.findOfferBatchToMessage(jobId, form.getSubscriberIds());
            if (databaseService.isMessageToCast(form.getReceiverType())) {
                OfferMailThread mailThread = new OfferMailThread(offers, auth.getUser().getName(), null, "メッセージ送信", mailerService, mailMessageService);
                executor.submit(mailThread);
            }
            for (OfferForMultipleMessage offer : offers) {
                form.setOfferId(offer.getId());
                databaseService.sendOfferMessageFromAdmin(form, auth.getUser().getId(), auth.getUser().getTypeId(), offer.getUserByReceiverId().getId(), offer.getUserByReceiverId().getTypeId());
                if (databaseService.isMessageToCast(form.getReceiverType())) {
                    if (offer.getSns() != null && offer.getSns().getLineAccessToken() != null) {
                        lineNotify.callEvent(offer.getSns().getLineAccessToken(), MESSAGE_SEND);
                    }
                }
            }
        }
        return true;
    }

    /**
     * メッセージ詳細
     * @param id 応募者ID
     */
    @RequestMapping(value = "/message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageDto> getMessageDetails(@PathVariable Long id) {
        return databaseService.getMessageExchange(id, Constants.Common.AccountType.ADMIN_ACCOUNT_ID);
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
    public MessageLight registerMessage(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {
        Subscriber subscriber = databaseService.getSubscriber(message.getSubscriberId());

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Client client = subscriber.getJob().getClient();
        User user = client.getUser();
        Long allianceId = user.getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        if (databaseService.isMessageToCast(message.getReceiverType())) {
            Model model = subscriber.getModel();
            sendLineNotifyTocast(model);
            String email = databaseService.getEmailSubscriber(subscriber.getId());
            if(!StringUtils.isEmpty(email)) {
                mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(subscriber.getNickname(), auth.getUser().getName()));
            }
        } else {

            boolean isSendEmailToClient = true;
            //clientがagency(プロダクションorエージェント)か判別する。
            String agencyCode = subscriber.getJob().getClient().getAgencyCode();
            byte typeId = subscriber.getJob().getClient().getUser().getTypeId();
            //agencyならLINE通知
            if (typeId == 3 || typeId == 8) {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(subscriber.getJob().getClient().getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(subscriber.getJob().getClient().getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                            accessToken.getLine(),
                            "【お知らせ】事務局さんからメッセージが届きました ｜  " + subscriber.getJob().getJobName() + " ｜ https://cloudcasting.jp/enterprise/message-cast"
                    );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }

            //clientに対してメッセージ送信
            sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, user, isSendEmailToClient, typeId);
        }

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);

        MessageLight dto = databaseService.sendFromAdmin(message, auth.getUser().getId(), auth.getUser().getTypeId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * Send email to client when admin send message
     *
     * @param subdomain
     * @param allianceName
     * @param helpEmail
     * @param user
     * @param isSendEmailToClient
     * @param typeId
     * @throws MessagingException
     */
    private void sendMessageNoticeMailToClient(String subdomain, String allianceName, String helpEmail, User user, boolean isSendEmailToClient, byte typeId) throws MessagingException {
        String mailTitle = "お知らせ｜クラウドキャスティング｜事務局から新しいメッセージを受信しました";
        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAllianceMessage(user.getName(),
                                subdomain,
                                helpEmail,
                                allianceName
                        ));
            } else if (typeId == 8) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminAgentMessage(user.getName()));
            } else if (typeId == 3) {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminProductionMessage(user.getName()));
            } else {
                mailerService.sendMail(user.getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromAdminClientMessage(user.getName()));
            }
        }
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
    public MessageLight registerOfferMessageForUser(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException, IOException {

        Offer offer = databaseService.getOffer(message.getOfferId());

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
        MessageLight dto = databaseService.sendOfferMessageFromAdmin(message, auth.getUser().getId(), auth.getUser().getTypeId(), offer.getUserByReceiverId().getId(), offer.getUserByReceiverId().getTypeId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Job job = offer.getJob();
        Client client = job.getClient();
        User user =client.getUser();
        Long allianceId = user.getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        if (databaseService.isMessageToCast(message.getReceiverType())) {
            if (offer.getUserByReceiverId().getEmail() != null) {
                Model model = databaseService.getModel(offer.getUserByReceiverId().getId());
                mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), auth.getUser().getName()));
                sendLineNotifyTocast(model);
            }
        } else {

            //clientに対してメールを送信するかどうか
            boolean isSendEmailToClient = true;
            //clientがagency(プロダクションorエージェント)か判別する。
            String agencyCode = client.getAgencyCode();
            byte typeId = user.getTypeId();
            //agencyならLINE通知
            if (typeId == 3 || typeId == 8) {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(client.getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(client.getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                            accessToken.getLine(),
                            "【お知らせ】事務局さんからメッセージが届きました ｜  " + job.getJobName() + " ｜ https://cloudcasting.jp/enterprise/message-cast"
                    );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }

            //clientに対してメッセージ送信
            sendMessageNoticeMailToClient(subdomain, allianceName, helpEmail, user, isSendEmailToClient, typeId);
        }

        return dto;
    }

    private void sendLineNotifyTocast(Model model) {
        if (model.getSns() != null && model.getSns().getLineAccessToken() != null)
            lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
    }

    /**
     * キャストの完了報告一覧取得
     * @param pageNumber   ページ番号 (0開始)
     * @param pageSize     ページあたりのアイテム数
     * @param jobName     検索対象カラム-フリーワード
     * @param profileCode     検索対象カラム‐キャスト名
     * @param jobId  検索対象カラム‐プロフィールコード
     * @param clientId     検索対象カラム‐案件コード
     * @param searchValue  検索キーワード
     * @param sortColumn   ソート列
     * @param order        ソート順
     * @return 通報一覧
     */
    @RequestMapping(value = "/report/cast/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ReportForAdminDto> getCastReportsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam boolean jobName,
            @RequestParam boolean profileCode,
            @RequestParam boolean jobId,
            @RequestParam boolean clientId,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order
    ) {
        return reportForAdminPagingRepository.getReports(pageNumber, pageSize, jobName, profileCode, jobId, clientId, searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * キャスト完了報告CSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/cast/reportCsv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> getCastReportCsv() throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        long jobId;
        String jobCode;
        rows.add(Arrays.asList("登録日", "プロフィールコード", "ニックネーム", "案件ID", "案件名", "お仕事完了日", "評価", "コメント"));
        for (ReportForAdmin report : reportForAdminRepository.findForCsv()) {
            jobId = 10000000000000L + report.getJobId();
            StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
            String dataJobToken = "";

            if(report.getJobType() == 0) {
                if(report.getClientTypeId() == 1) {
                    dataJobToken = "JB" + jobToken.delete(0, 1).toString();
                } else if(report.getClientTypeId() == 3) {
                    dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
                } else if(report.getClientTypeId() == 8) {
                    dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
                }
            } else if (report.getJobType() == 1) {
                if(report.getClientTypeId() == 1) {
                    dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                } else if(report.getClientTypeId() == 3) {
                    dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                } else if(report.getClientTypeId() == 8) {
                    dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                }
            }

            rows.add(Arrays.asList(
                    ConvertDateFormatUtil.toDateFormat(report.getRegisterDatetime()),
                    report.getProfileCode(),
                    report.getCastName(),
                    dataJobToken,
                    report.getJobName(),
                    report.getOperatedDatetime(),
                    report.getEvaluation(),
                    report.getReview()
            ));
        }
        return CsvResponseEntityCreator.create("cast_report", rows);
    }

    /**
     * キャストの完了報告編集
     * @return 完了報告
     */
    @RequestMapping(value = "/report/cast/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto editCastReport(@PathVariable long id,@RequestBody EditReportForm form ) {
        return databaseService.editReport(id, form);
    }

    /**
     * クライアントの完了報告一覧取得
     * @param pageNumber   ページ番号 (0開始)
     * @param pageSize     ページあたりのアイテム数
     * @param jobName     検索対象カラム-フリーワード
     * @param jobId  検索対象カラム‐プロフィールコード
     * @param clientId     検索対象カラム‐案件コード
     * @param searchValue  検索キーワード
     * @param sortColumn   ソート列
     * @param order        ソート順
     * @return 通報一覧
     */
    @RequestMapping(value = "/report/client/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<ClientReportSearchDto> getClientReportsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam boolean jobName,
            @RequestParam boolean jobId,
            @RequestParam boolean clientId,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order) {
        return databaseService.getClientReportPage(pageNumber, pageSize, jobName,
                jobId, clientId, searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * クライアント完了報告CSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/client/reportCsv", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<byte[]> getClientReportCsv() throws UnsupportedEncodingException {
        final List<List<Object>> rows = new ArrayList<>();
        long jobId;
        long clientId;
        String jobCode;
        rows.add(Arrays.asList("登録日", "クライアントID", "社名", "案件ID", "案件名", "成立人数", "キャンセル報告", "未評価"));
        for (ClientReportSearchDto reportDto : databaseService.getClientReportList()) {
            //jobId = 10000000000000L + reportDto.getJob().getId();
            jobId = 10000000000000L + reportDto.getJobId();
            clientId = 1000000 + reportDto.getClientId();
            StringBuilder jobToken = new StringBuilder(String.valueOf(jobId));
            StringBuilder clientToken = new StringBuilder(String.valueOf(clientId));
            String dataJobToken = "";

            if(reportDto.getJobType() == 0) {
                if(reportDto.getClientTypeId() == 1) {
                    dataJobToken = "JB" + jobToken.delete(0, 1).toString();
                } else if(reportDto.getClientTypeId() == 3) {
                    dataJobToken = "PJ" + jobToken.delete(0, 1).toString();
                } else if(reportDto.getClientTypeId() == 8) {
                    dataJobToken = "AJ" + jobToken.delete(0, 1).toString();
                }
            } else if (reportDto.getJobType() == 1) {
                if(reportDto.getClientTypeId() == 1) {
                    dataJobToken = "OF" + jobToken.delete(0, 1).toString();
                } else if(reportDto.getClientTypeId() == 3) {
                    dataJobToken = "PO" + jobToken.delete(0, 1).toString();
                } else if(reportDto.getClientTypeId() == 8) {
                    dataJobToken = "AO" + jobToken.delete(0, 1).toString();
                }
            }

            rows.add(Arrays.asList(
                    ConvertDateFormatUtil.toDateFormat(reportDto.getRegisterDatetime()),
                    "CC" + clientToken.delete(0, 1).toString(),
                    reportDto.getCompanyName(),
                    dataJobToken,
                    //reportDto.getJob().getJobName(),
                    reportDto.getJobName(),
                    reportDto.getCount(),
                    reportDto.getCanselReportCount(),
                    reportDto.getCount() - reportDto.getReportCount()
            ));
        }
        return CsvResponseEntityCreator.create("client_report", rows);
    }

    /**
     * クライアントの完了報告モーダル取得
     * @return 完了報告一覧
     */
    @RequestMapping(value = "/report/client/{id}", method = RequestMethod.GET)
    @Transactional
    public List<ClientReportDto> getClientReports(@PathVariable long id) {
        return databaseService.getClientReports(id);
    }

    /**
     * クライアントの完了報告編集
     * @return 完了報告
     */
    @RequestMapping(value = "/report/client/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto editClientReport(@PathVariable long id,@RequestBody EditReportForm form ) {
        return databaseService.editReport(id, form);
    }

    @RequestMapping(value = "/count/client/{month}/{year}", method = RequestMethod.GET)
    public AdminCountDto getClientCount(
            @PathVariable int month,
            @PathVariable int year) {
        return databaseService.getAdminClientCountData(month,year);
    }


    @RequestMapping(value = "/count/cast/{month}/{year}", method = RequestMethod.GET)
    public AdminCountDto getCastCount(
            @PathVariable int month,
            @PathVariable int year) {
        return databaseService.getAdminCastCountData(month,year);
    }

    @RequestMapping(value = "/count/appointment/{month}/{year}", method = RequestMethod.GET)
    @Transactional
    public AdminCountDto getAppointmentCount(
            @PathVariable int month,
            @PathVariable int year) {
        return databaseService.getAdminAppointmentCountData(month,year);
    }

    /**
     * 口座情報CSV出力
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/bankAccount/csv/workEndDate", method = RequestMethod.GET)
    public ResponseEntity<?> bankAccountCSVByWorkEndDate(@RequestParam("limitStart") int limitStart,@RequestParam("limitEnd") int limitEnd, @RequestParam("type") int type, @ModelAttribute("auth") AuthUserDto auth) throws IOException{
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if(userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")){
            final List<List<Object>> rows = new ArrayList<>();
            rows.add(Arrays.asList(
                    "CDBC001",
                    "CDBC002",
                    "CDBC003",
                    "CDBC004",
                    "CDBC006",
                    "CDBC217",
                    "CDBC007",
                    "CDBC008",
                    "CDBC009",
                    "CDBC109",
                    "CDBC053",
                    "CDBC054",
                    "CDBC055",
                    "CDBC181",
                    "CDBC182",
                    "CDBC183",
                    "CDBC065",
                    "CDBC069",
                    "CDBC070",
                    "CDBC071",
                    "CDBC072",
                    "CDBC073",
                    "CDBC012",
                    "CDBC040",
                    "",
                    ""));
            rows.add(Arrays.asList(
                    "ﾌﾟﾛﾌｨｰﾙｺｰﾄﾞ",
                    "ﾌﾘｶﾞﾅ/ﾆｯｸﾈｰﾑﾌﾘｶﾞﾅ",
                    "本名/ニックネーム",
                    "本名",
                    "本名ﾌﾘｶﾞﾅ",
                    "CC登録日",
                    "郵便番号",
                    "住所",
                    "住所_建物名",
                    "ﾌﾟﾛﾌｨｰﾙｺｰﾄﾞ",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "銀行番号",
                    "支店番号",
                    "口座番号",
                    "口座名義",
                    "名義ﾌﾘｶﾞﾅ",
                    "本名/ニックネーム",
                    "本名/ニックネーム",
                    "最終ログイン日時",
                    "【備考】口座名義が本人と異なる理由"));

            List<Long> castIds = databaseService.selectCastIdForCsv(limitStart,limitEnd,type);

            for (final BankAccountCsvDto bankAccount : bankAccountCsvDtoRepository.findByListByWorkEndDate(castIds)) {

                rows.add(Arrays.asList(
                        bankAccount.getProfileCode(),
                        ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getLastNameKana() + bankAccount.getFirstNameKana()) + "/" + ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getKana()),
                        bankAccount.getLastName() + bankAccount.getFirstName() + "/" + ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getName()),
                        bankAccount.getLastName() + bankAccount.getFirstName(),
                        ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getLastNameKana() + bankAccount.getFirstNameKana()),
                        ConvertDateFormatUtil.toDayFormat(bankAccount.getRegisterDatetime()),
                        bankAccount.getZip(),
                        bankAccount.getCurrentPrefecture() + bankAccount.getAddress1(),
                        bankAccount.getAddress2(),
                        bankAccount.getProfileCode(),
                        bankAccount.getOrganizerId() == 0 ? "2002" : "2001",
                        "1006",
                        "1001",
                        "1006",
                        "1",
                        "99",
                        bankAccount.getOrganizerId() == 0 ? "1" : "0",
                        bankAccount.getBankName(),
                        bankAccount.getBranchName(),
                        bankAccount.getAccountNumber(),
                        bankAccount.getAccountHolderName(),
                        ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getAccountHolderNameKana()),
                        bankAccount.getLastName() + bankAccount.getFirstName() + "/" + ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getName()),
                        bankAccount.getLastName() + bankAccount.getFirstName() + "/" + ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(bankAccount.getName()),
                        ConvertDateFormatUtil.toDateFormat(bankAccount.getLastLogin()),
                        bankAccount.getRemarks()
                ));
            }
            return CsvResponseEntityCreator.create("bankAccount", rows);
        }else{
            return null;
        }
    }

    @RequestMapping(value = "/instagram/upload", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> uploadInstagramCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        Boolean result = databaseService.updateInstagram(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    @RequestMapping(value = "/instagram/validate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<String>> validateCheckInstagramCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        List<String> result = databaseService.validateInstagram(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * キャストCSV一括登録
     * @param zip
     * @param csv
     * @return
     * @throws IOException
     * @throws ParseException
     */
    @RequestMapping(value = "/instagram/zip", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> uploadZip(
            @RequestPart("zip") MultipartFile zip,
            @RequestPart("csv") MultipartFile csv) throws IOException, ParseException {

        List<String> csvRow = CsvReaderUtil.getCsvData(csv);
        Iterator<String> it = csvRow.iterator();
        int n = 0;
        while(it.hasNext()){
            String i = it.next();
            if(i != null){
                if(n < 3){
                    it.remove();
                }else{

                }
            }else{
                it.remove();
            }
            n++;
        }

        ImportCastCsvDto dto = databaseService.addCastList(csvRow);

        File tempFile = File.createTempFile("upload", null);
        zip.transferTo(tempFile);
        ZipIO.meltZip("tmp/model/", "model", tempFile, dto.getHashmap(), dto.getKeyList(), awsBucketName, fileService);
        tempFile.delete();

        Boolean result = true;
        return new AbstractMap.SimpleEntry<>("result", result);
    }


    @RequestMapping(value = "/instagram/register/validate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<String>> validateCheckRegisterCsv(
            @RequestPart("file") MultipartFile file) throws IOException {

        List<String> userData = CsvReaderUtil.getCsvData(file);

        List<String> result = databaseService.validateRegister(userData);
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * Upload CSV file to update cast rank
     *
     * @param file csv
     * @return Cast ranking update
     * @throws IOException
     */
    @RequestMapping(value = "/cast_rank/upload", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> uploadCastRankCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        databaseService.updateCastRank(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", true);
    }

    /**
     * Validate the uploaded csv file
     *
     * @param file csv
     * @return Validated csv file
     * @throws IOException
     */
    @RequestMapping(value = "/cast_rank/validate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<String>> validateCastRankCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        List<String> result = databaseService.validateCastRank(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    @RequestMapping(value = "/reward/upload", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> uploadRewardCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        Boolean result = databaseService.updateReward(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    @RequestMapping(value = "/reward/validate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<String>> validateCheckRewardCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        List<String> result = databaseService.validateReward(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }


    /**
     * 募集案件の報酬を変更
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/subscriber/updatefee/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> editSubscriberUpdateFee(@PathVariable long id,@RequestPart("addFee") AddFeeForm form,@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        form.setJobType(0);
        Subscriber subscriber = databaseService.getSubscriber(id);
        Model model = subscriber.getModel();

        Long clientId = subscriber.getJob().getClient().getUserId();
        String messageToClient = "[事務局からのお知らせ]\n事務局からキャストに増額申請を送りました。\nキャストからの返答をお待ちください。";
        //通知メッセージを作成
        Message messageEntity = new Message(subscriber,1,AccountType.ADMIN_ACCOUNT_ID,new Date(),clientId,Constants.Common.AccountType.CLIENT_ACCOUNT_ID,messageToClient,Constants.Message.ReadFlg.NOT_READ,null,(byte)1,null,null);
        databaseService.saveMessage(messageEntity);

        NumberFormat numFormat = NumberFormat.getNumberInstance();

        String taxText = IncreaseRemunerationType.getTextBehind(form.getIncreaseType());

        String message = "[増額報酬]\n"+numFormat.format(form.getAddFee()) + "円" + taxText + "\n\n" + "[増額条件]\n" + form.getIncreaseCondition();
        message = "[事務局からのメッセージ]\n\n報酬の増額申請が届きました。\n増額報酬の内容を確認し\n【了承／拒否】を選択してください。\n\n※増額報酬とは\n案件内容の報酬に以下の増額報酬を足した金額が\n報酬としてお支払いされます。\n\n" + message;
        Boolean result = databaseService.updateFee(id, form, auth.getUser().getId(),message,AccountType.ADMIN_ACCOUNT_ID);
        if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        String email = databaseService.getEmailSubscriber(id);
        if(!StringUtils.isEmpty(email)) {
            mailerService.sendMail(email, "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(databaseService.getSubscriber(id).getNickname(), "事務局"));
        }

        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 指名案件の報酬を変更
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/offer/updatefee/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> editOfferUpdateFee(@PathVariable long id,@RequestPart("addFee") AddFeeForm form,@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        form.setJobType(1);

        Offer offer = databaseService.getOffer(id);
        Model model = databaseService.getModel( offer.getUserByReceiverId().getId() );

        Long clientId = offer.getUserBySubmitterId().getId();
        String messageToClient = "[事務局からのお知らせ]\n事務局からキャストに増額申請を送りました。\nキャストからの返答をお待ちください。";
        //通知メッセージを作成
        Message messageEntity = new Message(offer,1,AccountType.ADMIN_ACCOUNT_ID,new Date(),clientId,Constants.Common.AccountType.CLIENT_ACCOUNT_ID,messageToClient,Constants.Message.ReadFlg.NOT_READ,null,(byte)1,null,null);
        databaseService.saveMessage(messageEntity);

        NumberFormat numFormat = NumberFormat.getNumberInstance();

        String taxText = IncreaseRemunerationType.getTextBehind(form.getIncreaseType());
        String message = "[増額報酬]\n"+numFormat.format(form.getAddFee()) + "円" + taxText + "\n\n" + "[増額条件]\n" + form.getIncreaseCondition();
        message = "[事務局からのメッセージ]\n\n報酬の増額申請が届きました。\n増額報酬の内容を確認し\n【了承／拒否】を選択してください。\n\n※増額報酬とは\n案件内容の報酬に以下の増額報酬を足した金額が\n報酬としてお支払いされます。\n\n" + message;
        Boolean result = databaseService.updateFee(id, form, auth.getUser().getId(),message,AccountType.ADMIN_ACCOUNT_ID);

        if(offer.getUserByReceiverId().getEmail() != null){
            mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), "事務局"));
            if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        }

        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 募集案件の決済方法を取得
     * @return 決済タイプ 1:カード決済、2:請求書決済
     */
    @RequestMapping(value = "/subscriber/payment/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> getSubscriberPaymentType(@PathVariable long id ) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getSubscriberPaymentType(id));
    }

    /**
     * 指名案件の決済方法を取得
     * @return 決済タイプ 1:カード決済、2:請求書決済
     */
    @RequestMapping(value = "/offer/payment/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> getOfferPaymentType(@PathVariable long id ) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getOfferPaymentType(id));
    }

    /**
     * 
     * @param remarks   決済情報メモ
     * @return boolean
     */
    @RequestMapping(value = "/settlement/update/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public boolean updateSettlementOrderRemarks(
            @PathVariable long id,
            @RequestParam(required = false) String remarks) {
        return databaseService.updateSettlementOrderRemarks(id,remarks);
    }

    /**
     * 支払調書のcsvアップロード
     *
     * @param csv
     * @return
     * @throws IOException
     * @throws ParseException
     */
    @RequestMapping(value = "/payment_record/upload_csv", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> uploadCsv(@RequestPart("csv") MultipartFile csv) throws IOException, ParseException {
    	
    		// role check
		final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.SUPER_ADMIN + Constants.RegexConstants.SELECT_ALL)) {

            List<String> csvRow = getCSVRows(csv);
			databaseService.addAdminPaymentRecord(csvRow);
			return new AbstractMap.SimpleEntry<>("result", true);
		} else {
			return null;
		}
    }

    @RequestMapping(value = "/payment_statement/upload_csv", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> uploadPaymentCsv(@RequestPart("csv") MultipartFile csv) throws IOException, ParseException {

        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.MANAGE_ADMIN + Constants.RegexConstants.SELECT_ALL)) {

            String csvRow1 = CsvReaderUtil.getCsvData(csv).get(0);
            String[] columns = CsvReaderUtil.splitLineWithComma(csvRow1);
            if (!checkEquality(columns, PAYMENT_STATEMENT_CSV_COLUMNS)) {
                return new AbstractMap.SimpleEntry<>("result", 1);
            }
            List<String> csvRow = getCSVRows(csv);
            Integer errorRow = databaseService.addAdminPaymentStatement(csvRow);
            if (errorRow != 0) {
                return new AbstractMap.SimpleEntry<>("result", errorRow);
            }
        }
        return new AbstractMap.SimpleEntry<>("result", 0);
    }

    private List<String> getCSVRows (MultipartFile csv) {
        try {
            List<String> csvRow = CsvReaderUtil.getCsvData(csv);
            Iterator<String> it = csvRow.iterator();
            int n = 0;
            while (it.hasNext()) {
                String i = it.next();
                if (i == null) {
                    it.remove();
                } else {
                    if (n < 1) {
                        it.remove();
                    }
                }
                n++;
            }
            return csvRow;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean checkEquality(String[] s1, String[] s2)
    {
        if (s1 == s2) {
            return true;
        }

        if (s1 == null || s2 == null) {
            return false;
        }

        int n = s1.length;
        if (n != s2.length) {
            return false;
        }

        for (int i = 0; i < n; i++)
        {
            if (!s1[i].equals(s2[i])) {
                return false;
            }
        }

        return true;
    }

    @RequestMapping(value = "/payment_statement_month/upload_csv", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Integer> uploadPaymentMonthCsv(@RequestPart("csv") MultipartFile csv) throws IOException, ParseException {

        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.MANAGE_ADMIN + Constants.RegexConstants.SELECT_ALL)) {

            String csvRow1 = CsvReaderUtil.getCsvData(csv).get(0);
            if (!checkEquality(CsvReaderUtil.splitLineWithComma(csvRow1), PAYMENT_MONTH_CSV_COLUMNS)) {

                return new AbstractMap.SimpleEntry<>("result", 1);
            }
            List<String> csvRow = getCSVRows(csv);
            Integer errorRow = databaseService.addAdminPaymentStatementMonth(csvRow);
            if (errorRow != 0) {
                return new AbstractMap.SimpleEntry<>("result", errorRow);
            }
        }
        return new AbstractMap.SimpleEntry<>("result", 0);
    }

    @RequestMapping(value = "/payment_statement_month/delete/{paymentMonthId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void deleteCastPaymentMonth(@PathVariable String paymentMonthId) {
        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        Long paymentId = BigIntObfuscator.deobfuscate(paymentMonthId);
        if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.SUPER_ADMIN + Constants.RegexConstants.SELECT_ALL)) {
            databaseService.deletePaymentStatementMonth(paymentId);
        }
    }

    /**
     * 支払調書
     */
    @RequestMapping(value = "payment_record/{pageNumber}/{pageSize}",method = RequestMethod.GET)
    @Transactional
    public Page<AdminPaymentRecordDto> getPaymentRecord(
		@PathVariable int pageNumber,
        @PathVariable int pageSize,
        @RequestParam Optional<String> profileCode,
        @RequestParam Optional<String> sort,
        @RequestParam Optional<String> order
		) {
    	
		// role check
		final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.SUPER_ADMIN + Constants.RegexConstants.SELECT_ALL)) {
			Page<AdminPaymentRecordDto> page = databaseService.getPaymentRecordPage(pageNumber, pageSize, profileCode.orElse(null), sort.orElse(null), order.orElse(null));
			return page;
		}
        return null;
    }

    @RequestMapping(value = "payment_statement_month/{pageNumber}/{pageSize}",method = RequestMethod.GET)
    @Transactional
    public Page<CastPaymentStatementMonthDto> getPaymentDetail(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> profileCode,
            @RequestParam Optional<String> sort,
            @RequestParam Optional<String> order
    ) {

        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(Constants.RegexConstants.SELECT_ALL + Constants.User.Role.MANAGE_ADMIN + Constants.RegexConstants.SELECT_ALL)) {
            Page<CastPaymentStatementMonthDto> page = databaseService.getPaymentStatementMonthPage(pageNumber, pageSize, profileCode.orElse(null), sort.orElse(null), order.orElse(null));
            return page;
        }
        return null;
    }

    /**
     * 確定:稼働終了日時を登録、編集
     * @param id 応募者(指名)ID
     * @param jobType 案件種別(0:募集 1:指名)
     * @param workEndDatetime 確定:稼働終了日時
     * @return 変更結果
     */
    @RequestMapping(value = "/subscriber/update/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public boolean updateWorkEndDatetime(
            @PathVariable long id,
            @RequestParam int jobType,
            @RequestParam long workEndDatetime,
            @RequestParam(required = false) String remarks) {
        return databaseService.updateSubscriberWorkEndDatetime(id,jobType,new Date(workEndDatetime),remarks);
    }

    /**
     * 報酬増額申請のステータス変更を行う
     * @param form
     * @return
     * @throws MessagingException 
     */
    @RequestMapping(method = RequestMethod.PUT, value = "/updatePayment/{subscriberid}/{remunerationid}/{status}")
    @Transactional(readOnly = false)
    public Map.Entry<String, Object> updateOrderSubscriber(@PathVariable long subscriberid,@PathVariable long remunerationid,@PathVariable byte status, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        Boolean result = null;
        IncreaseRemuneration entity = increaseRemunerationRepository.findById(remunerationid).orElse(null);

        Job job = entity.getSubscriber() != null ? entity.getSubscriber().getJob() : entity.getOffer().getJob();

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Client client = job.getClient();
        User user = client.getUser();
        Long allianceId = user.getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = true;
        //clientがagency(プロダクションorエージェント)か判別する。
        String agencyCode = job.getClient().getAgencyCode();
        byte typeId = job.getClient().getUser().getTypeId();
        //agencyならLINE通知
        if(typeId == 3 || typeId == 8)
        {
            String lineTitle = status == 1 ? "【承認】増額申請が承認されました｜ " : "【増額否認】増額申請が否認されました｜ ";
            EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(job.getClient().getUserId(), agencyCode);
            // LINE Notify
			EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(job.getClient().getUserId());
			if (Objects.nonNull(accessToken)) {
			    lineNotify.callEvent(
                    accessToken.getLine(),
                    lineTitle+ job.getJobName() +" ｜ https://cloudcasting.jp/enterprise/create-offer"
                    );
            }
            //設定がLINE通知のみならメール送信しないようにする。
            isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
        }
        
        //ステータスによって通知メッセージを変更
        NumberFormat numFormat = NumberFormat.getNumberInstance();
        Model model;
        if (Objects.isNull(entity.getSubscriber())) {
            Offer offer = databaseService.getOffer(subscriberid);
            model = databaseService.getModel(offer.getUserByReceiverId().getId());
        } else {
            model = databaseService.getSubscriber(subscriberid).getModel();
        }

        String taxText = "";
        if (entity.getIncreaseType() == IncreaseRemunerationType.INCREASE_FEE.getTypeNumber()) {
            taxText = "（税抜）";
        } else if (entity.getIncreaseType() == IncreaseRemunerationType.ACTUAL_COST.getTypeNumber()) {
            taxText = "（税込）";
        }
        String message = "[増額報酬]\n"+ numFormat.format(entity.getAddFee()) + "円" + taxText + "\n\n" + "[増額条件]\n" + entity.getIncreaseCondition();
        if(status == 1){
            message = "[事務局からのメッセージ]\n\n報酬の増額申請が届きました。\n増額報酬の内容を確認し\n【了承／拒否】を選択してください。\n\n※増額報酬とは\n案件内容の報酬に以下の増額報酬を足した金額が\n報酬としてお支払いされます。\n\n" + message;
        }else{
            message = "[事務局からのお知らせ]\n増額否認されました。\n内容についてご連絡する場合がございます。\n\n" + message + "\n\n[ステータス]\n事務局否認";
        }

        String emailMessage = mailMessageService.getAdminIncreaseRemunerationResultMessage(user.getName(), subdomain, typeId, job.getJobName(), job.getId(), job.getJobType(), helpEmail, allianceName, status);

        if(entity.getSubscriber() != null){
            //申請ステータスを更新
            result = databaseService.updateCreditFee(subscriberid, remunerationid, auth.getUser().getId(),message, UPDATE_PAYMENT_CLIENT_MESSAGE, status);
            //メッセージ受信の通知メールを送信
            if(status == 1){
                if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
                String email = databaseService.getEmailSubscriber(subscriberid);
                if(!StringUtils.isEmpty(email)) {
                    mailerService.sendMail(email, "【CLOUDCASTING】新しいメッセージを受信しました", mailMessageService.getClientMessage(databaseService.getSubscriber(subscriberid).getNickname(), auth.getUser().getName()));
                }
            }
        }else{
            Offer offer = databaseService.getOffer(subscriberid);
            //申請ステータスを更新
            result = databaseService.updateCreditFee(subscriberid, remunerationid, auth.getUser().getId(),message, UPDATE_PAYMENT_CLIENT_MESSAGE, status);

            //メッセージ受信の通知メールを送信
            if(status == 1){
                if(offer.getUserByReceiverId().getEmail() != null){
                    mailerService.sendMail(offer.getUserByReceiverId().getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(offer.getUserByReceiverId().getName(), auth.getUser().getName()));
                    if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
                }else{
                    User organizer = databaseService.getTalent(offer.getUserByReceiverId().getId()).getUserByOrganizerId();
                    mailerService.sendMail(organizer.getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessageToOrganizer(organizer.getName(), auth.getUser().getName()));
                }
            }
        }

        //clientに対してメッセージ送信
        String mailTitle = status == 1 ? "増額承認｜クラウドキャスティング｜増額申請が事務局により承認されました" : "増額否認｜クラウドキャスティング｜増額申請が事務局により否認されました";
        if(isSendEmailToClient)
        {
            mailerService.sendMail(user.getEmail(), mailTitle, emailMessage);
        }

        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 増額一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 増額一覧
     */
    @RequestMapping(value = "/increaseRemuneration/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<IncreaseRemunerationListDto> getIncreaseRmunerationsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> paymentTiming,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> sortOrder,
            @RequestParam Optional<Byte> approvalStatus,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getSettlementOrdersPage(
                pageNumber, pageSize,
                paymentTiming.orElse(null),
                sortColumn.orElse(null), 
                sortOrder.orElse(null),
                approvalStatus.orElse(null));
    }

    /**
     * 応募者数取得
     * @param jobId
     * @param statuses
     */
    @RequestMapping(value = "/job/{jobId}/count", method = RequestMethod.GET)
    public Map<String, Integer> getSubscriberStatusCount(
            @PathVariable Long jobId,
            @ModelAttribute("auth") AuthUserDto auth
            ) {
            return ImmutableMap.of("result", databaseService.getSubscriberCount(jobId));
    }

    /**
     * 報酬増額を変更
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/increaseRemuneration/editfee/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> editIncreaseRemuneration(@PathVariable long id,@RequestPart("addFee") AddFeeForm form,@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        IncreaseRemuneration entity = increaseRemunerationRepository.findById(id).orElse(null);

        Client client = null;
        if (entity.getSubscriber() != null) {
            client = entity.getSubscriber().getJob().getClient();
        } else if (entity.getOffer() != null) {
            client = entity.getOffer().getJob().getClient();
        }

        boolean result = false;
        if (client != null) {
            NumberFormat numFormat = NumberFormat.getNumberInstance();

            String taxText = IncreaseRemunerationType.getTextBehind(form.getIncreaseType());
            String message = "[事務局からのお知らせ]\n増額申請内容が変更されました。\n\n[増額報酬]\n"+numFormat.format(form.getAddFee()) + "円" + taxText + "\n\n" + "[増額条件]\n" + form.getIncreaseCondition();
            result = databaseService.editUpdateFee(entity, form, client, auth.getUser().getId(), message);
        }
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 増額申請を取下げ
     * @return 変更結果
     * @throws MessagingException 
     */
    @RequestMapping(value = "/increaseRemuneration/cancel/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> cancelIncreaseRemuneration(@PathVariable long id,@ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        boolean result = databaseService.cancelIncreaseRemuneration(id);
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    private String getGenreListString(long jobId) {
    		
    		Job job = databaseService.getJob(jobId);
    		String genreString = job.getGenre();
    		
    		if (genreString == null || genreString.isEmpty()) {
    			return "";
    		} else {
    		
			// for parameter
			List<Long> ids = new ArrayList<Long>();
				
			// split genre id of comma separated and set ids. 
			List<String> genreIds = Arrays.asList(genreString.split(","));
			for (String idString : genreIds) {
				Long genreId = Long.valueOf(idString);
				ids.add(genreId);
			}
				
			// fetch genres of the JOB.
			List<Genre> genres = genreRepository.findByIdInOrderByOrderAsc(ids);
				
			// set genre labels and join them.
			List<String> genreLabels = new ArrayList<String>();
			for (Genre genre : genres) {
				genreLabels.add(genre.getLabel());
			}
			String genreLabelString = String.join(",", genreLabels);

			return genreLabelString;
    		}
    }

    private String createGenreListString(String genreString) {

        if (Objects.isNull(genreString ) || genreString.isEmpty()) {
            return "";
        } else {

            // for parameter
            List<Long> ids = new ArrayList<Long>();

            // split genre id of comma separated and set ids.
            List<String> genreIds = Arrays.asList(genreString.split(","));
            for (String idString : genreIds) {
                Long genreId = Long.valueOf(idString);
                ids.add(genreId);
            }

            // fetch genres of the JOB.
            List<Genre> genres = genreRepository.findByIdInOrderByOrderAsc(ids);

            // set genre labels and join them.
            List<String> genreLabels = new ArrayList<String>();
            for (Genre genre : genres) {
                genreLabels.add(genre.getLabel());
            }
            String genreLabelString = String.join(",", genreLabels);

            return genreLabelString;
        }
    }

    /**
     *
     * @param urlCodeユニークチェック
     * @return
     */
    @RequestMapping(value = "/castlist/check/{urlCode}", method = RequestMethod.GET)
    public Map.Entry<String, Boolean> checkUrlCode(
            @PathVariable String urlCode) throws UnsupportedEncodingException {
        Boolean result = false;
        if (urlCode!=null) {
            if (databaseService.checkUrlCode(urlCode) > 0) result = true;
        }
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * Castlist一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return ジャンルタグ一覧
     */
    @RequestMapping(value = "/castlist/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<TagCastlistListDto> getCastlList(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Boolean> searchUrlCode,
            @RequestParam Optional<Boolean> searchCastlistName,
            @RequestParam Optional<Boolean> searchGenreTagName,
            @RequestParam Optional<Boolean> searchTagId,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order
    ) {
        return databaseService.getCastlistPages(
                searchValue.orElse(null),
                searchUrlCode.orElse(false),
                searchCastlistName.orElse(false),
                searchGenreTagName.orElse(false),
                searchTagId.orElse(false),
                sortColumn.orElse(null),order.orElse(null),pageNumber,pageSize);
    }

    /**
     * castlistの存在可否
     * @param form
     * @return
     * @throws MessagingException
     */
    @RequestMapping(value = "/castlist/exist", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public TagCastlistDto isExist(@RequestBody CreateCastlistForm form) throws IOException {
        return databaseService.isExistCastlistTagId(form.getTagId());
    }

    /**
     *
     * @param 優先順位の取得
     * @return
     */
    @RequestMapping(value = "/castlist/rank", method = RequestMethod.GET)
    public Map.Entry<String, List<TagCastlistDto>> getRank() {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getCastlistRank());
    }

    /**
     * castlist編集
     * @param id 案件ID
     * @param job 案件フォーム
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/castlist/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public TagCastlistDto editCastlist(
            @PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid AdminEditCastlistForm form) throws IOException {

        if (id==0) {
            id = databaseService.getCastlistId();
        }
        form.setId(id);

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, CASTLIST_IMAGE_NAMES, form);
        TagCastlistDto dto = databaseService.adminEditCastlist(form);

        final String directory = CASTLIST_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(id) + "/";
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return dto;
    }

    /**
     * Castlist削除
     * @param id ID
     * @return 削除
     */
    @RequestMapping(value = "/castlist/reject/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public TagCastlistDto castlistReject(@PathVariable long id){
        return databaseService.castlistReject(id);
    }

    /**
     * タグ管理・Castlistの該当キャストcsvバリデーション
     * @param file
     * @return
     * @throws IOException
     */
    @RequestMapping(value = "/bundle/registcsv/validate", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<String>> validateCheckRegistCsv(
            @RequestPart("file") MultipartFile file) throws IOException {
        List<String> result = databaseService.validateBundleRegistCsv(CsvReaderUtil.getCsvData(file));
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * Castlistの該当キャストcsvを登録
     */
    @RequestMapping(value = "/castlist/registcsv/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Boolean> registCastlistCastCsv(
            @PathVariable long id,
            @RequestPart("file") MultipartFile file,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        Boolean result = databaseService.registCastlistForCastCsv(id, CsvReaderUtil.getCsvData(file), auth.getUser().getId());
        return new AbstractMap.SimpleEntry<>("result", result);
    }


    /**
     * For Data Portal キャストCSV出力
     * @return ResponseEntity.ok()
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(value = "/cast/dp_csv", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public Map.Entry<String, Boolean> getDpCastCsv(
            @ModelAttribute("auth") AuthUserDto auth
    ) throws UnsupportedEncodingException, IOException {

        String filename = "dp_cast";
        String servicename = "GDPキャスト";
        String mailAddress = auth.getUser().getEmail();        
        AdminCsvOutputThread thread = new AdminCsvOutputThread(filename, servicename, databaseService, mailerService, mailAddress, fileService, awsBucketName);
        executor.submit(thread);
        return new AbstractMap.SimpleEntry<>("result", true);
    }



    /**
     * 
     * @param jobId
     * @return
     */
    private String getDisplayRange(long jobId) {
		Job job = databaseService.getJob(jobId);
		Byte setLimit = job.getSetLimit();
		
		String rangeStr = "";
		
		if (setLimit != null) {
			switch (setLimit) {
				case 0:
					rangeStr = "全キャスト";
					break;
				case 1:
					rangeStr = "所属コードなし";
					break;
				case 2:
					rangeStr = "制限あり";
					break;
				default:
					rangeStr = "全キャスト";
					break;
			}
		}
    		
		return rangeStr;
    }
    
    /**
     * 
     * @param jobId
     * @return
     */
    private String getShowAgencies(Job job) {
		
		String showAgencies = job.getShowAgencies();
		
		if (showAgencies == null || showAgencies.isEmpty()) {
			return "";
		} else {
			
			// result set
			String agencyNameString = "";
			String productionNameString = "";
		
			// split agency-codes of comma separated and set codes. 
			List<String> codes = Arrays.asList(showAgencies.split(","));
				
			// fetch name of the agency code.
			List<Agency> agencies = agencyRepository.findAgencyByCodes(codes);
				
			// set genre labels and join them.
			List<String> agencyNames = new ArrayList<String>();
			for (Agency agency : agencies) {
				agencyNames.add(agency.getAgencyName());
			}

			// fetch name of the agency code.
			List<Client> productions = clientRepository.findProductionByCodes(codes);
				
			// set genre labels and join them.
			List<String> productionNames = new ArrayList<String>();
			for (Client production : productions) {
				productionNames.add(production.getUser().getName());
			}
			agencyNames.addAll(productionNames);

			String column = String.join(",", agencyNames);
			
			return column;
		}
	}

    /**
     * 該当日以外のファイル削除
     */
    private void deleteFileList(String dirPath, Date date) throws IOException{
        FileSystem fs = FileSystems.getDefault();
        PathMatcher matcher = fs.getPathMatcher("glob:**.{zip,csv}");

        final ArrayList<Path> fileList = new ArrayList();
        Path startDir = Paths.get(dirPath);
        Files.walk(startDir).filter(matcher::matches).forEach(fileList::add);

        String targetDate = new SimpleDateFormat("yyyyMMdd").format(date);
        Pattern p = Pattern.compile(targetDate);

        for (Path path : fileList) {
            String filename = path.getFileName().toString();
            String filedate = filename.substring(filename.length()-16, filename.length()-8);

            Matcher m = p.matcher(filedate);
            if (!m.find()) {
                // 削除対象
                path.toFile().delete();
            }
        }
    }

    /**
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "my_number/{page}/{size}", method = RequestMethod.GET)
    public Page<MyNumberDto> getMyNumberPage(
            @PathVariable int page,
            @PathVariable int size,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order
    ) {
        Page<MyNumberDto> result = myNumberPagingRepository.findMyNumberPage(page, size, searchColumn.orElse(null), searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null));
        return result;
    }

    /**
     * マイナンバーの削除
     * @param id
     * @return
     */
    @RequestMapping(value = "my_number/{id}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public Map.Entry<String, String> deleteMyNumber(@PathVariable long id) {

        String status = "";

        // 対象レコードを取得
        MyNumber entity = myNumberRepository.findOneById(id);
        if (Objects.isNull(entity)) {
            status = "NotFoundEntity: my_number.id: " + id;
            return new AbstractMap.SimpleEntry<>("status", status);
        }

        // 対象のディレクトリを削除
        String path = "uploaded/my_number/" + id;
        fileService.deleteFolderInS3(awsBucketName, path);

        // DBを削除
        //myNumberRepository.deleteById(id);
        myNumberRepository.delete(entity);

        status = "complete";

        return new AbstractMap.SimpleEntry<>("status", status);
    }

    @RequestMapping(value = "tag/production/list", method = RequestMethod.GET)
    public List<ClientSimple> getProductionListForTag(@RequestParam Optional<Long> id) {
        return databaseService.findProductionListForTag(id.orElse(0L));
    }

    @RequestMapping(value = "genretag/{id}", method = RequestMethod.GET)
    public Genretag getGenreTag(@PathVariable long id) {
        return databaseService.findTagById(id);
    }

    /**
     * オファーテンプレート登録
     */
    @RequestMapping(value = "/job-template/register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobTemplateDto registerJobTemplate(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("template") @Valid AdminCreateJobTemplateForm template,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        String fileExtension = "";
        String mainImgName = null; // HBLAB 20210201 set null default name image
        if(files.size() != 0){
            // メイン画像 ファイル名取得
            fileExtension = fileService.getFileExtension(files.get(0)) == null ? "" : "." + fileService.getFileExtension(files.get(0));
            mainImgName = JOB_TEMPLATE_IMAGE_NAMES[0] + fileExtension;
        }

        //HBLAB 20210201 overwrite image name
        template.setMainImg(mainImgName);

        // JobTemplate情報 DBへ登録
        JobTemplateDto dto = databaseService.addJobTemplate(template);
        //HBLAB 20210311 Add record of ccJobTemplate
        if (template.getCcTemplateCheck() != 0) {
            CCJobTemplate ccJobTemplate = new CCJobTemplate();
            ccJobTemplate.setJobTemplateId(dto.getId());
            ccJobTemplateRepository.save(ccJobTemplate);
        }
        //HBLAB 20210311 Add record of AllianceJobTemplate
        for (Integer allianceId : template.getCheckedAllianceIds()) {
            AllianceJobTemplate allianceJobTemplate = new AllianceJobTemplate();
            allianceJobTemplate.setAllianceId(allianceId);
            allianceJobTemplate.setJobTemplateId(dto.getId());
            allianceJobTemplateRepository.save(allianceJobTemplate);
        }

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, JOB_TEMPLATE_IMAGE_NAMES, template);
        final String directory = JOB_TEMPLATE_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            // 指定階層にファイルをアップロード
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * オファーテンプレート編集
     */
    @RequestMapping(value = "/job-template/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobTemplateDto registerJobTemplate(
            @PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("template") @Valid AdminCreateJobTemplateForm template,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        
        // 更新前JobTemplate情報 取得
        JobTemplate jobTemplate = databaseService.getJobTemplate(id);
        
        String fileExtension = "";
        String mainImgName = "";
        if(files.size() != 0){
            // メイン画像 ファイル名取得
            fileExtension = fileService.getFileExtension(files.get(0)) == null ? "" : "." + fileService.getFileExtension(files.get(0));
            mainImgName = JOB_TEMPLATE_IMAGE_NAMES[0] + fileExtension;
        }else{
            boolean isDelete = template.getMainImg() == null ? false : template.getMainImg().equals("delete");
            if(isDelete){
                // 編集で削除されたメイン画像について、ディレクトリに保存されている画像リソースも削除
                String jobTemplateImgPath = "uploaded/job_template/" + id + "/" + jobTemplate.getMainImg();
                fileService.deleteFileInS3(awsBucketName, jobTemplateImgPath);
            }else{
                mainImgName = jobTemplate.getMainImg();
            }
        }
        template.setMainImg(mainImgName);

        // JobTemplate情報 DBへ登録
        JobTemplateDto dto = databaseService.editJobTemplate(id, template);
        //HBLAB 20210311 Add record of ccJobTemplate
        ccJobTemplateRepository.deleteByJobTemplateId(dto.getId());
        if (template.getCcTemplateCheck() != 0) {
            CCJobTemplate ccJobTemplate = new CCJobTemplate();
            ccJobTemplate.setJobTemplateId(dto.getId());
            ccJobTemplateRepository.save(ccJobTemplate);
        }
        //HBLAB 20210309 Delete all allianceJobTemplate records which have the same id as jobTemplate
        allianceJobTemplateRepository.deleteAllByJobTemplateId(dto.getId());
        for (Integer allianceId : template.getCheckedAllianceIds()) {
            AllianceJobTemplate allianceJobTemplate = new AllianceJobTemplate();
            allianceJobTemplate.setAllianceId(allianceId);
            allianceJobTemplate.setJobTemplateId(dto.getId());
            allianceJobTemplateRepository.save(allianceJobTemplate);
        }

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, JOB_TEMPLATE_IMAGE_NAMES, template);
        final String directory = JOB_TEMPLATE_IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";
        for (String key : uploadList.keySet()) {
            // 指定階層にファイルをアップロード
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    @RequestMapping(value = "/job-template/delete/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean deleteJobTemplate(
            @PathVariable long id,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        databaseService.deleteJobTemplate(id);
        return true;
    }

    @RequestMapping(value = "/job-template/get/{id}", method = RequestMethod.GET)
    public AdminEditJobTemplateDto getJobTemplate(
            @PathVariable long id,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        //HBLAB 20210311 Change return value of JobTemplate
        JobTemplate jobtemplate = databaseService.getEditingJobTemplate(id);
        AdminEditJobTemplateDto adminEditJobTemplateDto = new AdminEditJobTemplateDto(jobtemplate);
        List<AllianceJobTemplate> allianceJobTemplates = databaseService.getAllAllianceTemplateStatus(id);
        CCJobTemplate ccJobTemplate = databaseService.getCCCheckedJobTemplateStatus(id);
        adminEditJobTemplateDto.setCcJobTemplateStatus(ccJobTemplate != null);
        adminEditJobTemplateDto.setAllianceIds(allianceJobTemplates);
        return adminEditJobTemplateDto;
    }

    /**
     * アライアンス作成
     */
    @RequestMapping(value = "/alliance/register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public AllianceDto registerAlliance(@RequestPart("alliance") @Valid AdminCreateAllianceForm alliance,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        AllianceDto dto = databaseService.addAlliance(alliance);
        return dto;
    }

    /**
     * アラインアンス取得
     *
     * @param id
     * @param auth
     * @return
     */
    @RequestMapping(value = "/alliance/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public AllianceCustomDto getAlliance(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) {
        List<Long> allianceGenreTagList = databaseService.getAllianceGenreTagList(id);
        AllianceCustomDto allianceCustomDto = new AllianceCustomDto(databaseService.getAlliance(id), allianceGenreTagList);
        return allianceCustomDto;
    }

    /**
     * アライアンス一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return アライアンス一覧
     */
    @RequestMapping(value = "/alliance/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<AllianceListDto> getAlliancePage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize) {
        return databaseService.getAlliancePage(pageNumber,pageSize);
    }

    /**
     * アライアンス編集
     */
    @RequestMapping(value = "/alliance/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean adminEditAllianceCustom(@PathVariable Long id, @RequestPart("file") List<MultipartFile> files,
            @RequestPart("allianceCustom") @Valid AdminEditAllianceCustomForm alliance, @ModelAttribute("auth") AuthUserDto auth)
            throws IOException {
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files,
                IMAGE_NAMES6, alliance);
        boolean result = databaseService.adminEditAllianceCustom(id, alliance);
        final String directory = IMAGE_UPLOAD_DIRECTORY6 + "/" + id + "/";
  
        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return result;
    }

    @RequestMapping(value = "/alliance/profile/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean adminAllianceEditProfileLimited(@PathVariable Long id, @RequestPart("alliance") @Valid AdminEditProfileLimitedForm alliance,
                                                   @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        return databaseService.adminAllianceEditProfileLimited(id, alliance);
    }

    @RequestMapping(value = "/alliance/profile/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public AllianceProfileLimited getAllianceProfileLimited(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getAllianceProfileLimited(id);
    }

    /**
     * ジャンルタグ登録確認
     */
    @RequestMapping(value="/alliance/existsTagId", method = RequestMethod.GET)
    public Map<String, Boolean> existsTagId(@RequestParam("genreTag") String genreTag, @RequestParam("recommendTag") String recommnedTag) throws IOException{
        boolean genreTagResult = databaseService.existsTagId(genreTag);
        boolean recommnedTagResult = databaseService.existsTagId(recommnedTag);
        Map<String, Boolean> result = new HashMap<>();
        result.put("genreTagResult",genreTagResult);
        result.put("recommendTagResult",recommnedTagResult);
        return result;
    }

    /**
     * 決済CSV出力
     * 
     * @return ResponseEntity.ok()
     */
    @RequestMapping(value = "/alliance/settlementCsv", method = RequestMethod.GET)
    @Transactional
    public ResponseEntity<byte[]> settlementOrderAllianceCsvDownload(@RequestParam("alliance_id") int alliance_id) throws IOException {

        final String CHAR_SET = "MS932";
        final String DEALINGS = "取引";
        final String DETAILS = "明細";

        String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/csv/settlement/";
        String S3_PATH = "csv/settlement/";

        Path dir = Paths.get(BASE_PATH);
        if (Files.notExists(dir))
            Files.createDirectories(dir);

        String filename = "settlement_LIST-Alliance-" + alliance_id + "_" + new SimpleDateFormat("yyyyMMddHHmm").format(new Date());
        CsvBuilder cb = new CsvBuilder();

        // 不要ファイルの削除
        deleteFileList(BASE_PATH, new Date());

        // 出力ファイル
        Path csvPath = Paths.get(BASE_PATH + filename + ".csv");
        Files.deleteIfExists(csvPath);
        Files.createFile(csvPath);
        PrintWriter pw = new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(csvPath.toFile()), Charset.forName(CHAR_SET))));

        // １行目のカラム
        cb.append("version");
        cb.append("行形式");
        cb.append("取引番号");
        cb.append("取引日");
        cb.append("支払期限");
        cb.append("顧客番号");
        cb.append("顧客企業名");
        cb.append("顧客電話番号");
        cb.append("送付先郵便番号");
        cb.append("送付先都道府県"); // 都道府県
        cb.append("送付先住所１"); // 住所1
        cb.append("送付先住所２"); // 住所2
        cb.append("送付先部署名");
        cb.append("送付先担当者肩書");
        cb.append("送付先担当者名");
        cb.append("送付先担当者名（カナ）");
        cb.append("請求書発行日");
        cb.append("郵便"); // V列
        cb.append("メール送付"); // W列
        cb.append("送付先メールアドレス1[To]");
        cb.append("送付先メールアドレス2[Cc]");
        cb.append("送付先メールアドレス3[Cc]");
        cb.append("送付先メールアドレス4[Cc]");
        cb.append("送付先メールアドレス5[Cc]");
        cb.append("取引金額");
        cb.append("明細");
        cb.append("単価");
        cb.append("数量");
        cb.append("金額");
        cb.append("決済情報メモ");
        cb.append("決済ID");
        cb.append("顧客識別コード");
        pw.println(cb.build());

        for (SettlementOrderCsvDto orderDto : databaseService.getSettlementOrderCsvAlliance(alliance_id)) {

            long clientId = 1000000 + orderDto.getClientId();
            StringBuilder clientToken = new StringBuilder(String.valueOf(clientId));

            String transactionNo = orderDto.getJobToken() + "-" + String.valueOf(orderDto.getRow());

            Byte usageeCorporateAbbreviation = orderDto.getUsageCorporateAbbreviation() == null ? 0
                    : orderDto.getUsageCorporateAbbreviation();
            String corporateAbbreviation = orderDto.getCorporateAbbreviation() == null ? ""
                    : orderDto.getCorporateAbbreviation();
            String corporateName = orderDto.getClinetName() == null ? "" : orderDto.getClinetName();
            if (usageeCorporateAbbreviation == 1) {
                corporateName = corporateAbbreviation + corporateName;
            } else if (usageeCorporateAbbreviation == 2) {
                corporateName = corporateName + corporateAbbreviation;
            }
            String address = orderDto.getAddress1() == null ? ""
                    : orderDto.getAddress2() == null ? orderDto.getAddress1()
                            : orderDto.getAddress1() + " " + orderDto.getAddress2();

            int successesCount = orderDto.getCount();
            // settlementOrderは 「消費税単価 × 人数」 で登録されるため単価を出力
            int unitConsumptionTax = (int) (orderDto.getConsumptionTaxCost() / successesCount);
            int consumptionTaxCost = orderDto.getConsumptionTaxCost();

            // 取引
            cb = new CsvBuilder();
            cb.append("1.3"); // Version
            cb.append(DEALINGS); // 行形式
            cb.append(transactionNo);
            cb.append(ConvertDateFormatUtil.toDayFormat(orderDto.getTransactionDatetime())); // 取引日
            cb.append(ConvertDateFormatUtil.toLastDay(orderDto.getTransactionDatetime(), 1)); // 支払期限
            cb.append("CC" + clientToken.delete(0, 1).toString());
            cb.append(corporateName);
            cb.append(orderDto.getClientTel() == null ? "" : orderDto.getClientTel());
            cb.append(orderDto.getClientZip() == null ? "" : orderDto.getClientZip());
            cb.append("");
            cb.append(address);
            cb.append("");
            cb.append(orderDto.getStaffDivision() == null ? "" : orderDto.getStaffDivision());
            cb.append(orderDto.getStaffPosition() == null ? "" : orderDto.getStaffPosition());
            cb.append(orderDto.getStaffName() == null ? "" : orderDto.getStaffName());
            cb.append(orderDto.getStaffNameKana() == null ? "" : orderDto.getStaffNameKana());
            cb.append(""); // 請求書発行日
            cb.append("0"); // 固定
            cb.append("1"); // 固定
            cb.append(orderDto.getEmail() == null ? "" : orderDto.getEmail());
            cb.append("client-support@cloudcasting.jp"); // 固定
            cb.append("keiri@bijin-co.jp"); // 固定
            cb.append("");
            cb.append("");

            // 各取引金額を算出
            // キャスト報酬
            long remuneration = orderDto.getRemuneration();
            long remunerationTotal = remuneration * successesCount;
            // システム手数料：報酬増額の場合は、追加システム手数料のみを表示
            long systemFee = orderDto.getAddSettlementFlag() == (byte) 1 ? orderDto.getOverMatchingCommissionCost()
                    : orderDto.getMatchingCommissionCost();
            long systemFeeTotal = systemFee * successesCount;

            // 値引数量：報酬増額の場合は、システム手数料無料人数0
            long commissionFeeCount = orderDto.getAddSettlementFlag() == (byte) 1 ? 0
                    : orderDto.getMatchingCommissionFreeCount();
            // 値引額：案件の決済でシステム手数料無料人数が1以上の場合に単価を表示
            long commissionFee = orderDto.getAddSettlementFlag() == (byte) 0
                    && orderDto.getMatchingCommissionFreeCount() > 0 ? orderDto.getMatchingCommissionCost() : 0;
            long commisionFeeTotal = commissionFee * commissionFeeCount;

            // 取引金額 (キャスト報酬+ システム手数料 + 値引 + 消費税)
            long dealingsTotal = remunerationTotal + systemFeeTotal - commisionFeeTotal + consumptionTaxCost;
            cb.append(dealingsTotal); // 取引金額
            cb.append(""); // 明細
            cb.append(""); // 単価
            cb.append(""); // 数量
            cb.append(""); // 金額
            cb.append(orderDto.getRemarks() == null ? "" : orderDto.getRemarks());
            cb.append(orderDto.getId());
            cb.append(orderDto.getAllianceIndificationCode());
            pw.println(cb.build());

            // 明細部分
            String jobName = orderDto.getJobName() == null ? "" : orderDto.getJobName();
            String detailsCommons[] = new String[] { "", DETAILS, transactionNo, "", "", "", "", "", "", "", "", "", "",
                    "", "", "", "", "", "", "", "", "", "", "", "" };
            final List<List<String>> rows = new ArrayList<>();
            List<String> detailsList = new ArrayList<>(Arrays.asList(detailsCommons));
            detailsList.add("キャスト報酬（" + jobName + "）");
            detailsList.add(String.valueOf(remuneration));
            detailsList.add(String.valueOf(successesCount));
            detailsList.add(String.valueOf(remunerationTotal));
            detailsList.add("");
            detailsList.add("");
            rows.add(detailsList);

            detailsList = new ArrayList<>(Arrays.asList(detailsCommons));
            detailsList.add("システム利用料（" + jobName + "）");
            detailsList.add(String.valueOf(systemFee));
            detailsList.add(String.valueOf(successesCount));
            detailsList.add(String.valueOf(systemFeeTotal));
            detailsList.add("");
            detailsList.add("");
            rows.add(detailsList);

            if (commissionFeeCount != 0 && commissionFee != 0) {
                detailsList = new ArrayList<>(Arrays.asList(detailsCommons));
                detailsList.add("システム利用料 値引き（" + jobName + "）");
                detailsList.add("-" + String.valueOf(commissionFee));
                detailsList.add(String.valueOf(commissionFeeCount));
                detailsList.add("-" + String.valueOf(commisionFeeTotal));
                detailsList.add("");
                detailsList.add("");
                rows.add(detailsList);
            }

            detailsList = new ArrayList<>(Arrays.asList(detailsCommons));
            detailsList.add("消費税");
            detailsList.add(String.valueOf(unitConsumptionTax));
            detailsList.add(String.valueOf(successesCount));
            detailsList.add(String.valueOf(consumptionTaxCost));
            detailsList.add("");
            detailsList.add("");
            rows.add(detailsList);

            for (List<String> row : rows) {
                cb = new CsvBuilder();
                for (String value : row) {
                    cb.append(value);
                }
                pw.println(cb.build());
            }
    }
        pw.flush();
        pw.close();

        return ZipResponseEntityCreator.createDownload(BASE_PATH, filename, csvPath, fileService, awsBucketName, S3_PATH);
    }

    @RequestMapping(value = "/clientActivate/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void activateClient(@PathVariable long id) {
        databaseService.activateClientAccountSilent(id);
    }

    /**
     * HBLAB 20210311
     * Get all active alliances data
     *
     */
    @RequestMapping(value = "/alliance/domains", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<Alliance> getAllAllianceDomains(@ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getAllAllianceDomains();
    }



    @RequestMapping(value = "/offer-type-list/register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public OfferTypeDto registerOfferType(@RequestPart("offerType") @Valid AdminCreateOfferTypeFrom offerTypeFrom,
                                        @ModelAttribute("auth") AuthUserDto auth){
        databaseService.checkExistOfferType(offerTypeFrom.getValue());
        OfferTypeDto dto = databaseService.addOfferType(offerTypeFrom);
        return dto;
    }

    @RequestMapping(value = "/offer-type-list/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public OfferTypeDto getOfferType(@PathVariable long id, @ModelAttribute("auth") AuthUserDto aut) {
        OfferType offerType = databaseService.getOfferType(id);
        OfferTypeDto offerTypeDto = new OfferTypeDto(offerType);
        return offerTypeDto;
    }

    @RequestMapping(value = "/offer-type-list/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public OfferTypeDto updateOfferType(
                                        @PathVariable long id,
                                        @RequestPart("offerType") @Valid AdminCreateOfferTypeFrom offerTypeFrom,
                                        @RequestPart("fieldRequire") OfferFieldRequire offerFieldRequire,
                                        @RequestPart("listAddAllianceOfferType") @Valid List<LinkedHashMap<String,Integer>> listAddAllianceOfferType,
                                        @RequestPart("listDeleteAllianceOfferType") @Valid List<LinkedHashMap<String,Integer>> listDeleteAllianceOfferType,
                                        @ModelAttribute("auth") AuthUserDto auth) throws IOException{
        OfferTypeDto dto = databaseService.adminEditOfferType(id, offerTypeFrom);
        if(listAddAllianceOfferType.size() > 0){
            databaseService.saveListAllianceOfferType(listAddAllianceOfferType);
        }
        if(listDeleteAllianceOfferType.size() > 0){
            databaseService.deleteListAllianceOfferType(listDeleteAllianceOfferType);
        }
        offerFieldRequire.setOfferTypeId(id);
        offerFieldRequireRepository.save(offerFieldRequire);

        return dto;
    }
    @RequestMapping(value = "/offer-type-list/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferTypeDto> getOfferTypePage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize) {
        return databaseService.getOfferTypePage(pageNumber, pageSize);
    }

    // end hblab add 18/03/2021
    //  hblab add 31/03/2021
    @RequestMapping(value = "/offer-type-list", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<OfferType> getListOfferType(@ModelAttribute("auth") AuthUserDto auth) {
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByStatus();
        return offerTypeList;
    }

    //  hblab add 31/03/2021
    @RequestMapping(value = "/alliance/domains/{offerTypeId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<AllianceOfferTypeDto> getListAllianceOfferType(@ModelAttribute("auth") AuthUserDto auth, @PathVariable long offerTypeId) {

        List<AllianceOfferTypeDto> allianceOfferTypeDtoList = new ArrayList<AllianceOfferTypeDto>();

        List<AllianceHasOfferType> allianceHasOfferTypeList;
        
        allianceHasOfferTypeList = allianceHasOfferTypeRepository.getAllianceByOfferTypeId(offerTypeId);

		for (AllianceHasOfferType allianceHasOfferType : allianceHasOfferTypeList){
			allianceOfferTypeDtoList.add(new AllianceOfferTypeDto(allianceHasOfferType));
		}

        return allianceOfferTypeDtoList;
    }

    //  hblab add 31/03/2021
    @RequestMapping(value = "/ccOfferType/{offerTypeId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<CCOfferType> getCCOfferType(@ModelAttribute("auth") AuthUserDto auth, @PathVariable long offerTypeId) {
        List<CCOfferType> cCOfferTypes = databaseService.getCCOfferType(offerTypeId);
        return cCOfferTypes;
    }

    @RequestMapping(value = "/cc-offer-type/register/{offerTypeId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public CCOfferTypeDto registerCCOfferType(@ModelAttribute("auth") AuthUserDto auth, @PathVariable long offerTypeId) throws IOException {
        AdminCreateCCOfferTypeFrom ccCfferTypeFrom = new AdminCreateCCOfferTypeFrom();
        ccCfferTypeFrom.setOfferTypeId(offerTypeId);
        CCOfferTypeDto dto = databaseService.addCCOfferType(ccCfferTypeFrom);
        return dto;
    }

    @RequestMapping(value = "/cc-offer-type/delete/{offerTypeId}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public void deleteCCOfferType(@PathVariable long offerTypeId,@ModelAttribute("auth") AuthUserDto auth) throws IOException {
        databaseService.deleteCCOfferTypeByOfferTypeId(offerTypeId);
    }

    @RequestMapping(value = "/cast-recommend/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferRecommendListDto> getCastRecommendPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize) {
        return databaseService.getRecommendPage(pageNumber,pageSize);
    }

    @RequestMapping(value = "/cast-recommend/detail/{jobId}/{modelId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map<String, Object> getCastRecommendDetail(@ModelAttribute("auth") AuthUserDto auth,
                                                      @PathVariable long jobId,@PathVariable long modelId) {
        CastRecommend castRecommend = databaseService.getCastRecommendByJobId(jobId, modelId);
        if (Objects.isNull(castRecommend)) throw new BCCEntityNotFoundException("Did not find this cast recommend");

        ModelRecommend modelRecommend = databaseService.getUserRecommend(modelId);
        if (Objects.isNull(modelRecommend))
            throw new BCCEntityNotFoundException("Model does not belong to this manager ");

        JobForCastRecommend jobForCastRecommend = databaseService.getJobForCastRecommend(jobId);
        if (Objects.isNull(jobForCastRecommend)) throw new BCCEntityNotFoundException("Did not find this job ");
        jobForCastRecommend.setObfuscatedJobId(BigIntObfuscator.obfuscate(jobId));

        ClientForCastRecommend clientForCastRecommend = databaseService.getClientForCastRecommend(databaseService.getOrganizerIdbyAgencyCodeFromUserId(modelId));
        PublicModelLimitProfileDto limitModelByProfileCode = databaseService.getLimitModelByProfileCode(modelRecommend.getProfileCode());
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("logo", limitModelByProfileCode.getLogo());
        responseData.put("cast", modelRecommend);
        responseData.put("client", clientForCastRecommend);
        responseData.put("recommend", castRecommend);
        responseData.put("job", jobForCastRecommend);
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

    /**
     *
     * @param jobId
     * @param discountNumber
     */
    @RequestMapping(value = "/change-discount-number/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly=false)
    public void changeDiscountNumber(@PathVariable Long jobId, @RequestPart("discountNumber") @Valid Short discountNumber) {
        databaseService.updateJobDiscountNumber(jobId, discountNumber);
    }

    /**
     * Get model like page in admin client
     * @param clientId client id
     * @param pageNumber page number
     * @param pageSize page size
     * @return cast confirm page
     */
    @RequestMapping(value = "/client/cast-confirm/{clientId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ModelLikeInAdmin> getCastConfirmPage(@PathVariable("clientId") Long clientId, @PathVariable int pageNumber, @PathVariable int pageSize) {
        return databaseService.getModelLikeListByClientId(clientId, pageNumber, pageSize);
    }

    /**
     * Delete client cast confirm
     * @param id id in model like table
     */
    @RequestMapping(value = "/client/cast-confirm/delete/{id}", method = RequestMethod.GET)
    @Transactional
    public void deleteCastConfirmOfClient(@PathVariable("id") Long id){
        databaseService.deleteModelLike(id);
    }

    /**
     * Register new cast confirm of client
     * @param clientId client id
     * @param profileCodes string profile codes
     */
    @RequestMapping(value = "/client/cast-confirm/register/{clientId}", method = RequestMethod.POST)
    @Transactional
    public Map<Object, List<String>> registerCastConfirm(@PathVariable long clientId, @RequestPart("profileCodes") String profileCodes)  {
        Set<String> setProfileCode = new HashSet<>(Arrays.asList(profileCodes.split(",")));
        List<String> listProfileCode = new ArrayList<>(setProfileCode);
        List<String> listFailProfileCode = new ArrayList<>();
        Map<Object, List<String>> responseData = new HashMap<>();
        List<ModelLike> listToSave = new ArrayList<>();
        int lastProfileCodeIndex = listProfileCode.size() - 1;
        for (int i = lastProfileCodeIndex; i >= 0; i --) {
            String profileCode = listProfileCode.get(i);
            boolean modelLikeIsNotExist = databaseService.modelLikeIsNotExist(profileCode, clientId);
            boolean modelIsExist = databaseService.modelIsExist(profileCode);
            if (modelLikeIsNotExist && modelIsExist) {
                listToSave.add(new ModelLike(databaseService.getModelIdByProfileCode(profileCode), clientId, Constants.ModelLike.ENABLED));
            }
            if (!modelIsExist && !StringUtils.isEmpty(profileCode)) {
                listFailProfileCode.add(profileCode);
            }
        }
        if (!listToSave.isEmpty()) {
            databaseService.saveModelLike(listToSave);
        }
        responseData.put("listFailToRegister", listFailProfileCode);
        return responseData;
    }

    @GetMapping("/alliance/show-cast-flg")
    public Map<String, Object> getShowCastFlgOption() {
        Map<String, Object> res = new HashMap<>();
        res.put("showCastFlg", databaseService.getShowCastFlgOption());
        return res;
    }

    @RequestMapping(value = "/genre-connection/list", method = RequestMethod.GET)
    public Map<String, Object> getIndustryTypeAndMaterialList(){
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("industryTypeAndMaterialList", industryTypeAndMaterialService.getIndustryTypeAndMaterialList());
        return responseData;
    }

    @RequestMapping(value = "/genre-connection/default-tag-id", method = RequestMethod.GET)
    public Map<String, Object> getDefaultTagId(){
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("defaultTagId", databaseService.getDefaultTag());
        return responseData;
    }

    @RequestMapping(value = "/genre-connection/edit", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public void editTagIdOfIndustryTypeAndMaterial(@RequestParam long id, @RequestParam long tagId){
        industryTypeAndMaterialService.updateTagId(tagId, id);
    }

     @RequestMapping(value = "/genre-connection/update-default-tag", method = RequestMethod.POST)
     @Transactional(readOnly = false)
    public void updateDefaultTag(@RequestParam long tagId){
        databaseService.updateDefaultTag(tagId);
    }

    @RequestMapping(value = "/payment/update-status", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void updateStatusBatchPaymentRecords(@RequestParam("status") Boolean status, @RequestParam("recordSelectedList") List<Long> recordSelectedList) {
        if (status) {
            databaseService.updatePaymentRecordStatus((byte) 1, recordSelectedList);
        } else {
            databaseService.updatePaymentRecordStatus((byte) 0, recordSelectedList);
        }
    }

    @RequestMapping(value = "/sns-post-insight/search", method = RequestMethod.POST)
    public ResponseEntity<BaseResponseDto> searchSnsPostInsight(@RequestBody SnsPostSearchRequest req){
        return ok.response(snsPostInsightService.getSnsPostInsightSearch(req));
    }

    @RequestMapping(value = "/sns-post-draft/search", method = RequestMethod.POST)
    public ResponseEntity<BaseResponseDto> searchSnsPostDraft(@RequestBody SnsPostDraftSearchRequest req){
        return ok.response(snsPostDraftService.getSnsPostDraftSearch(req));
    }
    @RequestMapping(value = "/sns-post-draft/{id}", method = RequestMethod.GET)
    public ResponseEntity<BaseResponseDto> getSnsPostDraftById(@PathVariable long id){
        return ok.response(snsPostDraftService.findById(id));
    }

    @RequestMapping(value = "/sns-post-draft/edit", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void sendEditRequest(@RequestBody AdminDraftResponseForm form) throws MessagingException {
        snsPostDraftService.saveAdminEditRequest(form);
    }

    @RequestMapping(value = "/client/{id}", method = RequestMethod.GET)
    public ClientDto getClientById(@PathVariable String id) {
        return databaseService.getClientsPage(0, 1, true, false, false, false,
                false, false, id, null, null).getContent().get(0);
    }

    @RequestMapping(value = "client/info/{clientId}", method = RequestMethod.GET)
    public ClientDto getClientByClientId(@PathVariable Long clientId) {
        return databaseService.getClientDtoById(clientId);
    }

    @RequestMapping(value = "/sns-report/search", method = RequestMethod.POST)
    public ResponseEntity<BaseResponseDto> searchSnsPostReport(@RequestBody SnsPostSearchRequest req) {
        return ok.response(snsPostReportService.getSnsPostReportSearch(req));
    }

	@RequestMapping(value = "/client/check-alliance-indification-code", method = RequestMethod.GET)
    public Map<String, Boolean> checkAllianceIndificationCodeExists(@RequestParam Long userId, @RequestParam String allianceIndificationcode) {
        boolean existsInDatabase = databaseService.checkAllianceIndificationCodeExists(userId, allianceIndificationcode);
        Map<String, Boolean> result = new HashMap<>();
        result.put("result", existsInDatabase);
        return result;
    }
    @RequestMapping(value = "/operation_detail/{jobId}/{castId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public JobDateDTO getJobDate(@PathVariable long jobId, @PathVariable long castId) {
        return operationDetailService.getJobDate(jobId, castId);
    }

    @RequestMapping(value = "/operation_detail/{jobId}/{castId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public void updateJobDate(@PathVariable Long jobId, @PathVariable Long castId, @RequestBody JobDateUpdateDTO jobDateUpdateDTO) {
        operationDetailService.updateJobDate(jobId, castId, jobDateUpdateDTO);

    }

    /**
     * Handles GET requests to retrieve a paginated list of popup notifications.
     *
     * This endpoint allows fetching a specific page of popup notifications with the given page number and page size.
     *
     * @param pageNumber The page number of popup notifications to retrieve.
     * @param pageSize   The number of popup notifications to include in each page.
     * @return ResponseEntity containing the requested page of popup notifications if found, or an empty response if none exists.
     */
    @RequestMapping(value = "/popup_notification/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ResponseEntity<Page<PopupNotification>> getPopupNotificationPage(@PathVariable int pageNumber, @PathVariable int pageSize) {
        Page<PopupNotification> popupNotifications = popupNotificationService.getPopupNotificationPage(pageNumber, pageSize);
       return ResponseEntity.ok(popupNotifications);
    }

    /**
     * Handles GET requests to retrieve a specific popup notification by its ID.
     *
     * This endpoint allows fetching a popup notification with the specified ID.
     *
     * @param id The unique identifier of the popup notification to be retrieved.
     * @return ResponseEntity containing the requested popup notification if found, or an empty response if none exists.
     */
    @RequestMapping(value = "/popup_notification/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ResponseEntity<PopupNotification> getPopupNotification(@PathVariable long id) {
        PopupNotification popupNotification = popupNotificationService.getPopupNotification(id);
        return ResponseEntity.ok(popupNotification);
    }

    /**
     * Handles POST requests to update or create a popup notification.
     *
     * This endpoint either initializes a new popup notification if the ID in the
     * AdminCreatePopupNotificationForm is null, or updates an existing one if the ID exists.
     *
     * @param form The form containing the data for initializing or updating the popup notification.
     */
    @RequestMapping(value = "/popup_notification", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void updatePopupNotification(@RequestPart("form") AdminCreatePopupNotificationForm form, @RequestPart(value = "image" , required = false) MultipartFile image) {
         popupNotificationService.updatePopupNotification(form, image);
    }

    /**
     * Handles DELETE requests to delete a specific popup notification by its ID.
     *
     * This endpoint allows the deletion of a popup notification with the specified ID,
     * effectively removing it from the system.
     *
     * @param id The unique identifier of the popup notification to be deleted.
     */
    @RequestMapping(value = "/popup_notification/{id}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public void deletePopupNotification(@PathVariable long id) {
        popupNotificationService.deletePopupNotification(id);
    }

    @RequestMapping(value = "/job/service-fee/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void saveCastServiceFee(@PathVariable Long jobId, @RequestParam float serviceCastFee) {
        // Update service cast fee for offers
        if (jobRepository.getJobtype(jobId) == (byte)1) {
            offerService.updateServiceCastFeeOfferByJobId(serviceCastFee, jobId);
        }
        jobRepository.updateCastServiceFeeByJobId(jobId, serviceCastFee);
    }

    @RequestMapping(value = "/cast-detail/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<CastDetailAdminDto> getCastDetailsPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam boolean profileCode,
            @RequestParam boolean modelName,
            @RequestParam boolean orderId,
            @RequestParam boolean jobId,
            @RequestParam boolean jobName,
            @RequestParam boolean firstName,
            @RequestParam boolean lastName,
            @RequestParam Optional<String> searchValue,
            @RequestParam byte searchDateType,
            @RequestParam Optional<String> startDate,
            @RequestParam Optional<String> endDate,
            @RequestParam Optional<Integer> startAmount,
            @RequestParam Optional<Integer> endAmount
    ) {
        AdminCastDetailSearchForm form = new AdminCastDetailSearchForm(profileCode, modelName, orderId, jobId, jobName, firstName, lastName, searchValue.orElse(null), searchDateType, startDate.orElse(null), endDate.orElse(null), startAmount.orElse(null), endAmount.orElse(null));
        return databaseService.getCastDetailPage(pageNumber, pageSize, form);
    }

    @RequestMapping(value = "/validateEmail", method = RequestMethod.GET)
    public BaseResponseDto validateEmail(@RequestParam String email) {
        return new BaseResponseDto(databaseService.checkEmailIsExists(email));
    }

    @RequestMapping(value = "client-carousel", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ClientCarousel registerClientCarousel(@RequestPart("form") @Valid CreateClientCarouselForm form,
                                                 @RequestPart("file") List<MultipartFile> files,
                                                 @ModelAttribute("auth") AuthUserDto auth) {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES_CLIENT_CAROUSEL, form);
        ClientCarousel clientCarousel = clientCarouselService.addClientCarousel(form);
        final String directory = IMAGE_UPLOAD_CLIENT_CAROUSEL + "/" + clientCarousel.getId() + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return clientCarousel;
    }

    @RequestMapping(value = "client-carousel/{id}", method = RequestMethod.DELETE)
    @Transactional(readOnly = false)
    public void deleteClientCarousel(@PathVariable Long id, @ModelAttribute("auth") AuthUserDto auth) {
        clientCarouselService.deleteClientCarousel(id);
        String folderPath = "uploaded/" + IMAGE_UPLOAD_CLIENT_CAROUSEL + "/" + id;
        fileService.deleteFolderInS3(awsBucketName, folderPath);
    }

    @RequestMapping(value = "client-carousel/shiftDisplayOrder/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void shiftDisplayOrder(@PathVariable Long id, @RequestBody @Valid ShiftDisplayOrderDto dto, @ModelAttribute("auth") AuthUserDto auth) {
        clientCarouselService.shiftDisplayOrder(id, dto);
    }

    @RequestMapping(value = "client-carousel/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ClientCarousel updateClientCarousel(@PathVariable Long id,
                                               @RequestPart("form") CreateClientCarouselForm form,
                                               @RequestPart("file") List<MultipartFile> files,
                                               @ModelAttribute("auth") AuthUserDto auth) {
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES_CLIENT_CAROUSEL, form);
        final String directory = IMAGE_UPLOAD_CLIENT_CAROUSEL + "/" + id + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return clientCarouselService.updateClientCarousel(id, form);
    }

    @RequestMapping(value = "client-carousel/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ClientCarousel getClientCarousel(@PathVariable Long id, @ModelAttribute("auth") AuthUserDto auth) {
        return clientCarouselService.getClientCarousel(id);
    }

    @RequestMapping(value = "/genre/tagCastCsv/{tagId}", method = RequestMethod.GET)
    public ResponseEntity<?> tagCastCSV(@ModelAttribute("auth") AuthUserDto auth, @PathVariable Long tagId) throws UnsupportedEncodingException {
        final String fileName = String.format(FILE_TAG_CAST_CSV_PATTERN, tagId);
        final HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("Content-Type", CSV_CONTENT_TYPE_VAL);
        httpHeaders.setContentDispositionFormData("filename", fileName);

        StringBuilder sb = new StringBuilder();
        String tagNane = databaseService.getTagNameById(tagId);
        List<String> profileCodes = databaseService.getProfileCodeByTagId(tagId);
        sb.append(tagNane).append(CSV_NEW_LINE_SEPARATOR);
        for (String profileCode : profileCodes) {
            sb.append(profileCode).append(CSV_NEW_LINE_SEPARATOR);
        }
        return new ResponseEntity<>(sb.toString().getBytes(CSV_CHAR_SET), httpHeaders, HttpStatus.OK);
    }
}
