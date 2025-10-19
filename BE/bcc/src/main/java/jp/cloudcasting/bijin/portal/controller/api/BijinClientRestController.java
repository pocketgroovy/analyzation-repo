package jp.cloudcasting.bijin.portal.controller.api;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.GenreTagCommon;
import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.common.enums.message.SubscriberStatus;
import jp.cloudcasting.bijin.common.exception.BCCEntityNotFoundException;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.exception.InvalidDateTimeException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseAccessTokensRepository;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.MailToSendService;
import jp.cloudcasting.bijin.common.service.SendMailToAddress;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.dto.profile.sns.CastSnsLabelDto;
import jp.cloudcasting.bijin.portal.exception.InvalidRequestException;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.helper.CastHelper;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseCastRecommendService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.thread.MailThread;
import jp.cloudcasting.bijin.portal.thread.OfferMailThread;
import jp.cloudcasting.bijin.portal.util.AllianceUtil;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;

/**
 * クライアント REST API コントローラ
 */
@RestController
@RequestMapping("client/api")
@Secured({Constants.User.Role.CLIENT})
@Transactional(readOnly = true)
public class BijinClientRestController {
    private static String[] IMAGE_NAMES = {"mainImg", "img1", "img2", "img3", "picture1", "picture2"};
    private static String[] IMAGE_NAMES2 = {"img"};
    private static String[] IMAGE_NAMES3 = {"icon", "identification1","identification2","identification3","identification4"};
    private static String IMAGE_UPLOAD_DIRECTORY = "job";
    private static String IMAGE_UPLOAD_DIRECTORY2 = "message";
    private static String IMAGE_UPLOAD_DIRECTORY3 = "client";
    private static String CLIENT_SUPPORT_MAIL = "client-support@cloudcasting.jp";

    @Autowired
    DatabaseService databaseService;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    FileService fileService;

    @Autowired
    ClientService clientService;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    EnterpriseAccessTokensRepository enterpriseAccessTokensRepository;

    @PersistenceContext
    EntityManager entityManager;

    @Autowired
    EnterpriseCastRecommendService enterpriseCastRecommendService;

    @Autowired
    UserService userService;

    @Autowired
    AutoMessageOfferService autoMessageOfferService;

    @Autowired
    MailToSendService mailToSendService;

    @Autowired
    AutoMessageOfferRepository autoMessageOfferRepository;

    @Autowired
    UserForEmailRepository userForEmailRepository;

    @Autowired
    ModelRepository modelRepository;
    
    @Autowired
    SubscriberRepository subscriberRepository;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    CastHelper castHelper;

    @Autowired
    Ok ok;

    @Autowired
    SendMailToAddress sendMailToAddress;

    @Value("${e-scott-settings.apiUrl}")
    private String eScottApiUrl;

    @Value("${e-scott-settings.tokenCode}")
    private String eScottTokenCode;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Value("${server.name}")
    private String serverName;

    private static String MESSAGE_SEND = "新しいメッセージを受信しました。"
                                            +"ログインして「メッセージ」をご確認ください。"
                                            +"メッセージ内容によっては返信が必要な場合があります。"
                                            +"その際は＜至急ご返信＞をお願いします。"
                                            +"https://cloudcasting.jp/cast/login-form";
    private static String STATUS_UPDATE = "【CLOUDCASTING】応募結果が更新されました。CLOUDCASTINGにログインして「あなたのお仕事履歴」「メッセージ」をご確認ください。";
    private static String STATUS_UPDATE_UNDERREVIEW = "応募結果が【検討中】になりました。"
                                            +"「あなたのお仕事履歴」「メッセージ」をご確認ください。"
                                            +"https://cloudcasting.jp/cast/login-form";
    private static String OFFER_GET = "【CLOUDCASTING】あなたに特別な指名オファーが届きました！CLOUDCASTINGにログインして「あなたのお仕事履歴」をご確認ください。";

    //60秒以上使用されていないスレッドは廃棄する
    ExecutorService executor = Executors.newCachedThreadPool();


    /**
     * ログイン前キャスト検索
     * @param modelSearchParam
     * @return
     */
    @PostMapping(value = "/home/search")
    @Transactional(readOnly = false)
    public Page<ModelLimitDto> getSearchModelsPage(
            @RequestBody ModelSearchParamDto modelSearchParam,
            HttpServletRequest request
    ){
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // if the current keyword is valid, save the search keyword
        if (Objects.nonNull(modelSearchParam.getKeyword())) {
            SearchData searchData = new SearchData(
                    modelSearchParam.getKeyword(), null, timestamp
            );
            databaseService.saveSearchData(searchData);
        }

        // タグ検索ではない場合、searchは2（= AND検索）
        if (Objects.isNull(modelSearchParam.getSearchType())) {
            modelSearchParam.setSearchType(Constants.Search.Method.DEFAULT);
        }

        boolean isAlliancePage = Objects.nonNull(request.getHeader("X-ALLIANCE"));
        String subDomain = AllianceUtil.getSubdomain(request);

        Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subDomain);

        return databaseService.getAttentionModelsPage(modelSearchParam, "search", null, isAlliancePage, subDomain, showCastOpenProfileFlg);
    }


    /**
     * ログイン前検索TOP COUNT
     */
    @RequestMapping(value = "home/search/count", method = RequestMethod.GET)
    public Map getPreLoginCastSearchCount(
            @RequestParam(required = false) Byte search,
            @RequestParam(required = false) List<Long> tags,
            HttpServletRequest request
    ){
        ModelSearchParamDto modelSearchParam = new ModelSearchParamDto();
        List<Byte> regionIdList = new ArrayList<Byte>();
        List<String> genderList = new ArrayList<String>();

        // タグ検索ではない場合、tagsは空リスト
        if (Objects.isNull(tags)) {
            tags = new ArrayList<Long>();
        }

        // タグ検索ではない場合、searchは2（= AND検索）
        if (Objects.isNull(search)) {
            modelSearchParam.setSearchType(Constants.Search.Method.DEFAULT);
        }
        Map<String, Integer> map = new HashMap<>();
        boolean isAlliancePage = Objects.nonNull(request.getHeader("X-ALLIANCE"));
        String subDomain = AllianceUtil.getSubdomain(request);
        Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subDomain);

        map.put("count", databaseService.getPreLoginCastSearchCount(modelSearchParam, null, isAlliancePage, subDomain, showCastOpenProfileFlg));
        return map;
    }

    /**
     * 案件一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Page<ClientJobListDto> getJobsWithSubscribersPageByClient(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> requestNum,
            @RequestParam Optional<Byte> jobType,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<Byte> searchType,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
    	/** 呼び先変更
    	 * 掲載前：approbalStatusが承認済以外
    	 * 掲載中：承認済みで募集終了前のもの(募集前の案件も含む)
    	 * 掲載終了：募集終了
    	 */
        return databaseService.getJobsPage(auth.getUser().getId(), pageNumber, pageSize, requestNum.orElse(null), sortColumn.orElse(null), order.orElse(null), searchValue.orElse(null), searchType.orElse(null), jobType.orElse(null));
    }

    /**
     * jobIdで案件取得
     * @param id 案件ID
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/{id}/get", method = RequestMethod.GET)
    public JobDto getJob(@PathVariable long id) throws IOException {
        return new JobDto(databaseService.getJob(id));
    }

    /**
     * 案件編集
     * @param id 案件ID
     * @param job 案件フォーム
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editJob(
    		@PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid EditJobForm job,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException, MessagingException {
        job.setApprovalStatus((byte) 1);
        job.setId(id);
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, job);
        final JobDto dto = databaseService.editJob(job, auth.getUser().getId());
        Date dateDefault = new Date();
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

        // clientがallianceかどうか判定
        String subdomain = "";
        String allianceName = "";
        String helpEmail = "";
        boolean isSendEmailToClient = true;
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "申請完了｜クラウドキャスティング｜募集オファー申請が完了しました";
        Long allianceId = auth.getUser().getAllianceId();

        if (allianceId != null) {
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if (clientAlliance.isPresent()) {
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain())
                        .getContactDestinationEmail();
            }
        }

        if (StringUtils.isNotEmpty(subdomain)) {
            // Allianceの場合
            mailerService.sendMail(auth.getUser().getEmail(), mailTitle,
                    mailMessageService.requestNewJobAllianceMessage(auth.getUser().getName(), subdomain,
                            dto.getJobName(), dto.getId(), dto.getJobType(), helpEmail, allianceName));
        } else {
            // Clientの場合
            mailerService.sendMail(auth.getUser().getEmail(), mailTitle, mailMessageService.requestNewJobClientMessage(
                    auth.getUser().getName(), dto.getJobName(), dto.getId(), dto.getJobType()));
        }

        return dto;
    }

    /**
     * 案件登録
     * @param job 案件フォーム
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/job", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto registerJob(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid CreateJobForm job,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException, MessagingException {

        if(job.getCopyId() != null){
            Job entity = databaseService.getJob(job.getCopyId());
            if(fileService.getFileExtension(files.get(0)) == null){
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
        if("delete".equals(job.getImg1())){
            job.setImg1(null);
        }
        if("delete".equals(job.getImg2())){
            job.setImg2(null);
        }
        if("delete".equals(job.getImg3())){
            job.setImg3(null);
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, job);
        final JobDto dto = databaseService.addJob(job, auth.getUser().getId());

        Date dateDefault = new Date();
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

        // //clientがallianceかどうか判定
        // String subdomain ="";
        // String allianceName = "";
        // String helpEmail = "";
        // boolean isSendEmailToClient = true;
        // byte typeId = auth.getUser().getTypeId();
        // String mailTitle = "申請完了｜クラウドキャスティング｜募集オファー申請が完了しました";
        // Long allianceId = auth.getUser().getAllianceId();

        // if(allianceId != null){
        //     Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
        //     if(clientAlliance.isPresent()){
        //         subdomain = clientAlliance.get().getSubdomain();
        //         allianceName = clientAlliance.get().getName();
        //         helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
        //     }
        // }

        // if (StringUtils.isNotEmpty(subdomain)) {
        //     // Allianceの場合
        //     mailerService.sendMail(auth.getUser().getEmail(), mailTitle,
        //             mailMessageService.requestNewJobAllianceMessage(auth.getUser().getName(), subdomain,
        //                     dto.getJobName(), dto.getId(), dto.getJobType(), helpEmail, allianceName));
        // } else {
        //     // Clientの場合
        //     mailerService.sendMail(auth.getUser().getEmail(), mailTitle, mailMessageService.requestNewJobClientMessage(
        //             auth.getUser().getName(), dto.getJobName(), dto.getId(), dto.getJobType()));
        // }

        return dto;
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
            @RequestPart("job") @Valid DraftSaveJobForm job,
            BindingResult errResult,
            @RequestParam(required = false) Boolean isSavedDraft,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        if (errResult.hasErrors()) {
            for (ObjectError error : errResult.getAllErrors()) {
                System.out.println(error.getDefaultMessage());
            }
            throw new InvalidRequestException(errResult);
        }
        if(job.getCopyId() != null){
            Job entity = databaseService.getJob(job.getCopyId());
            if(fileService.getFileExtension(files.get(0)) == null){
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

        boolean checkWorkStartDate = false;
        if(job.getId() != null){
            Job jobCheck = databaseService.getJob(job.getId());
            if(dto.getWorkStartDatetime() != null && jobCheck.getWorkStartDatetime()!= null) {
                if(dto.getWorkStartDatetime() != jobCheck.getWorkStartDatetime()){
                    checkWorkStartDate = true;
                }
            }
        }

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
                if ((dto.getRecruitmentStartDatetime().after(dto.getWorkStartDatetime()) || dto.getRecruitmentStartDatetime().equals(dto.getWorkStartDatetime())) && !checkWorkStartDate) {
                    throw new InvalidDateTimeException("公開日時は稼働開始日より前の日時を設定してください。");
                }
                if ((dto.getRecruitmentEndDatetime().after(dto.getWorkStartDatetime()) || dto.getRecruitmentEndDatetime().equals(dto.getWorkStartDatetime())) && !checkWorkStartDate) {
                    throw new InvalidDateTimeException("締切日時は稼働開始日より前の日時を設定してください。");
                }
            }
            if (dto.getSelectionAnnouncement() != null && dto.getRecruitmentEndDatetime() != null && dto.getWorkStartDatetime() != null) {
                if (dto.getSelectionAnnouncement().before(dto.getRecruitmentEndDatetime()) && !checkWorkStartDate) {
                    throw new InvalidDateTimeException("選考結果発表日は締切日時より後の日時を設定してください。");
                }
                if ((dto.getSelectionAnnouncement().after(dto.getWorkStartDatetime()) || dto.getSelectionAnnouncement().equals(dto.getWorkStartDatetime())) && !checkWorkStartDate) {
                    throw new InvalidDateTimeException("選考結果発表日は稼働開始日より前の日付を設定してください。");
                }
            }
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
                fileService.deleteFolderInS3(awsBucketName, "uploaded/job/" + id);
                ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());

                Map<String, Object> responseData = new HashMap<>();
                responseData.put("result", result);
                responseData.put("counts", counts);

    	return responseData;
    }


    /**
     * 過去オファー一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/past/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ClientJobListDto> getJobsPastOfferPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Long> clientId,
            @RequestParam Optional<Byte> searchColumn,
            @RequestParam Optional<String> searchValue,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getJobsPastOfferPage(pageNumber, pageSize, clientId.orElse(null), searchColumn.orElse(null), searchValue.orElse(null));
    }

    /**
     * 過去オファーをコピー
     * @param id 案件ID
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/past/copy/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto copyJobsPastOffer(
            @PathVariable long id,
            @RequestParam("kind") byte kind,
            @RequestParam(value="modelIds", required=false) String modelIds,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        JobDto dto = databaseService.copyJobsPast(id, kind, modelIds, auth.getUser().getId());
        return dto;
    }

    /**
     * オファーテンプレートをコピー
     * @param id 案件ID
     * @return 登録済案件
     */
    @RequestMapping(value = "/job/template/copy/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto copyJobTemplate(
            @PathVariable long id,
            @RequestParam("kind") byte kind,
            @RequestParam(value="modelIds", required=false) String modelIds,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        return databaseService.copyJobTemplate(id, kind, modelIds, auth.getUser());
    }

    /**
     * クライアント登録
     * @param client クライアントフォーム
     * @return 登録済クライアント
     * @throws MessagingException
     */
    @RequestMapping(value = "/client", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ClientDto registerClient(@RequestBody @Valid CreateClientForm client, @ModelAttribute("auth") AuthUserDto auth, HttpServletRequest request) {

        userService.validateFamilyInformation(client.getAddress1(), client.getAddress2());

        ClientDto result = databaseService.addClient(client);
        request.getSession().setAttribute("userId", result.getId());
        return result;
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
     * 案件詳細からの応募者一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件に応募した応募者一覧
     */
    @RequestMapping(value = "/job/subscriber/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SubscriberLimitDto> getSubscribersByJob(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<String> subscriberName,
            @PathVariable long jobId) {
         return databaseService.getSubscribersModalLimitByJob(jobId, pageNumber, pageSize, sortColumn.orElse(null),subscriberStatus.orElse(null),subscriberName.orElse(null), order.orElse(null),null);
    }

    @RequestMapping(value = "/job/subscriber/list/{jobId}", method = RequestMethod.GET)
    public List<JobSubscriberLimitDto> getSubscribersByJob(@PathVariable long jobId) {
         return databaseService.getSubscribersListByJob(jobId);
    }

    /**
     * 決済一覧からの応募者一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return 案件に応募した応募者一覧
     */
    @RequestMapping(value = "/settlement/subscriber/{orderId}/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<SubscriberLimitDto> getSubscribersBySettlement(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam Optional<Integer> subscriberStatus,
            @RequestParam Optional<String> subscriberName,
            @PathVariable long orderId,
            @PathVariable long jobId) {
        return databaseService.getSubscribersModalBySettlementForClient(orderId, jobId, pageNumber, pageSize, sortColumn.orElse(null), subscriberStatus.orElse(null), subscriberName.orElse(null), order.orElse(null));
    }

     /**
      * 募集案件登録画面→確認画面の遷移時に入力された値をバリデーションチェック
      * @param job
      * @param errResult
      * @return Object
      */
 	@RequestMapping(value = "/job/validate", method = RequestMethod.POST)
 	public Object checkSubscriber(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("job") @Valid CreateJobForm job,
 			BindingResult errResult) {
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
     *
     * @param id 応募者ID
     * @return
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void changeOfferStatusToFail(@PathVariable long id, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
        Offer offer = databaseService.getOffer(id);
        byte beforeStatus = offer.getStatus();
        databaseService.ChangeOfferStatusToFail(offer);
        databaseService.setDisableMessage(offer);
        databaseService.sendNotificationOfferStatusToFail(offer, auth.getUser().getName(), beforeStatus);
        autoMessageOfferService.sendAutoMessageOffer(null, offer, Constants.AutoMessageOfferStatus.UNSUCCESS);
        //send mail to cast or client setting
        mailToSendService.sendMailNotification(offer, Constants.AutoMessageOfferStatus.UNSUCCESS, false, true);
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
        byte afterStatus = subscriber.getSubscriberStatus();
        byte beforeStatus = entity.getSubscriberStatus();

        SubscriberDto result = databaseService.changeStatus(id, subscriber, auth.getUser().getId());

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

        if (afterStatus == (byte) 3 && afterStatus != beforeStatus) {
            autoMessageOfferService.sendAutoMessageOffer(entity, null, Constants.AutoMessageOfferStatus.CONSIDER);

            //send mail
            AutoMessageOffer autoMessage = autoMessageOfferRepository.findByOfferIdAndOfferStatus(entity.getJob().getId(), Constants.AutoMessageOfferStatus.CONSIDER);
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
            }
            //setting to cast
            if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.SUBSCRIBER_ACCOUNT_ID) {
                //send mail
                mailerService.sendMail(
                        cast.getEmail(),
                        "【クラウドキャスティング】新しいメッセージを受信しました",
                        mailMessageService.getClientMessage(cast.getName(), client.getName()));
            }
        }

    	return result;
    }

    /**
     * 応募者ステータス変更
     * @param id 応募者ID
     * @param subscriber 応募者フォーム
     * @return 登録済応募者
     * @throws MessagingException
     */
    @RequestMapping(value = "/receiver/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SubscriberDto changeReceiverStatus(@PathVariable long id, @RequestBody @Valid EditSubscriberForm subscriber, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	return databaseService.changeReceiverStatus(id, subscriber, auth.getUser().getId());
    }



    /**
     * メッセージ一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return メッセージ一覧
     */
    @RequestMapping(value = "/message/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ListLittleMessageDto> getMessageOverviewListPageForClient(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Byte> status,
            @RequestParam Optional<String> jobName,
            @RequestParam Optional<String> castName,
            @RequestParam Optional<Long> jobId,
            @RequestParam Optional<String> profileCode,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam Optional<Byte> searchType,
            @ModelAttribute("auth") AuthUserDto auth) {
        //TODO: pageNumberが0未満にならないように修正
        return databaseService.getMessageOverviewListPageForClientWithSearchType(auth.getUser().getId(), pageNumber >= 0 ? pageNumber : 0, pageSize
                , status.orElse(null), jobName.orElse(null), castName.orElse(null), jobId.orElse(null), profileCode.orElse(null), sortColumn.orElse(null), order.orElse(null), searchType.orElse(null));
    }

    /**
     * メッセージ詳細
     * @param id 応募者ID
     */
    @RequestMapping(value = "/message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageClientDetailDto> getMessageDetails(@PathVariable Long id) {
        List<MessageClientDetailDto> detailDtos = databaseService.getListMessageDetail(id, Constants.Common.AccountType.CLIENT_ACCOUNT_ID, null);
    	return detailDtos;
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
    public MessageLight registerMessage(@RequestPart("message") @Valid CreateMessageForm message,@RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthUserDto auth, @RequestParam("filename") String filename) throws MessagingException, IOException {
        // Can not send message when job is cancel
        jobCancelService.checkJobCancel(message.getJobId(), message.getModelId(), (byte) 0, false);

        MessageClientDto messageClientDetailDto = databaseService.getMessageClientDto(message.getReceiverId());
        String userName = databaseService.findUserNameByUserId(message.getSenderId());
        if (messageClientDetailDto != null) {
            if (messageClientDetailDto.getLineAccessToken() != null) {
                CompletableFuture<Void> cf = CompletableFuture.runAsync(() -> {
                    lineNotify.callEvent(messageClientDetailDto.getLineAccessToken(), MESSAGE_SEND);
                });
            }
            if (messageClientDetailDto.getEmail() != null) {
                String body = mailMessageService.getClientMessage(messageClientDetailDto.getNickname(), userName);
                CompletableFuture<Void> cf = CompletableFuture.runAsync(() -> {
                    try {
                        mailerService.sendMail(messageClientDetailDto.getEmail(), Constants.Mail.SUBJECT, body);
                    } catch (MessagingException e) {
                        e.printStackTrace();
                    }
                });
            }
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
        MessageLight dto = databaseService.send(message, auth.getUser().getId(), auth.getUser().getTypeId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    /**
     * 検索したモデル一覧ページ取得
     * @return 検索したモデル一覧
     */
    @RequestMapping(value = "/cast/search", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Page<SearchBijinModelDto> getSearchedModelsPageByClient(
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Integer minHeight,
            @RequestParam(required = false) Integer maxHeight,
            @RequestParam(required = false) Integer minInstagramFollower,
            @RequestParam(required = false) Integer maxInstagramFollower,
            @RequestParam(required = false) Integer minTwitterFollower,
            @RequestParam(required = false) Integer maxTwitterFollower,
            @RequestParam(required = false) Integer minTiktokFollower,
            @RequestParam(required = false) Integer maxTiktokFollower,
            @RequestParam(required = false) Integer minYoutubeFollower,
            @RequestParam(required = false) Integer maxYoutubeFollower,
            @RequestParam(required = false) List<String> genderList,
            @RequestParam(required = false) List<String> countryList,
            @RequestParam(required = false) List<Long> currentPrefectureList,
            @RequestParam(required = false) List<Long> bornPrefectureList,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Byte searchType,
            @RequestParam(required = false) List<Long> tags,
            @RequestParam(required = false) String sortColumn,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) Boolean isYoutubeUrl,
            @RequestParam(required = false) List<String> occupationList,
            @RequestParam(required = false) List<String> performanceList,
            @RequestParam(required = false, defaultValue = "0") Integer pageNumber,
            @RequestParam(required = false, defaultValue = "999999999") Integer pageSize,
            @RequestParam(required = false) Integer belong,
            @ModelAttribute("auth") AuthUserDto auth
    ) {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // if the current keyword is valid, save the search keyword
        if (!StringUtils.isBlank(keyword)) {
            SearchData searchData = new SearchData(
                    keyword, auth.getUser().getId(), timestamp
            );
            databaseService.saveSearchData(searchData);
        }

        ModelSearchParamDto modelSearchParam = new ModelSearchParamDto(minAge, maxAge, minHeight, maxHeight, minInstagramFollower, maxInstagramFollower, minTwitterFollower, maxTwitterFollower, minTiktokFollower, maxTiktokFollower, minYoutubeFollower, maxYoutubeFollower, genderList, countryList, currentPrefectureList, bornPrefectureList, keyword, searchType, tags, sortColumn, order, isYoutubeUrl, occupationList, performanceList, pageNumber, pageSize, belong);

        return databaseService.getUsersPage(modelSearchParam);
    }

    /**
     * Convert String[] to List<String>
     * @param countryList country list
     * @return new List of country
     */
    private List<String> convertStringArrayToListCountry(String[] countryList) {
        List<String> listCountry = new ArrayList<>();
        if (Objects.nonNull(countryList)) {
            listCountry.addAll(Arrays.asList(countryList));
        }
        return listCountry;
    }

    @RequestMapping(value = "/cast/search", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
    public Page<SearchBijinModelDto> getSearchedModelsPageByClientAlliance(
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Integer minHeight,
            @RequestParam(required = false) Integer maxHeight,
            @RequestParam(required = false) Integer minInstagramFollower,
            @RequestParam(required = false) Integer maxInstagramFollower,
            @RequestParam(required = false) Integer minTwitterFollower,
            @RequestParam(required = false) Integer maxTwitterFollower,
            @RequestParam(required = false) Integer minTiktokFollower,
            @RequestParam(required = false) Integer maxTiktokFollower,
            @RequestParam(required = false) Integer minYoutubeFollower,
            @RequestParam(required = false) Integer maxYoutubeFollower,
            @RequestParam(required = false) List<String> genderList,
            @RequestParam(required = false) List<String> countryList,
            @RequestParam(required = false) List<Long> currentPrefectureList,
            @RequestParam(required = false) List<Long> bornPrefectureList,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Byte searchType,
            @RequestParam(required = false) List<Long> tags,
            @RequestParam(required = false) String sortColumn,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) Boolean isYoutubeUrl,
            @RequestParam(required = false) List<String> occupationList,
            @RequestParam(required = false) List<String> performanceList,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Byte typeId,
            @RequestParam(required = false) Integer belong,
            HttpServletRequest request
    ) {
        ModelSearchParamDto modelSearchParam = new ModelSearchParamDto(minAge, maxAge, minHeight, maxHeight, minInstagramFollower, maxInstagramFollower, minTwitterFollower, maxTwitterFollower, minTiktokFollower, maxTiktokFollower, minYoutubeFollower, maxYoutubeFollower, genderList, countryList, currentPrefectureList, bornPrefectureList, keyword, searchType, tags, sortColumn, order, isYoutubeUrl, occupationList, performanceList, pageNumber, pageSize, belong);

        if (typeId != null && (typeId.byteValue() < (byte)1 || typeId.byteValue() > (byte)13)) {
            typeId = null;
        }

        String subDomain = AllianceUtil.getSubdomain(request);
        Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subDomain);

        return databaseService.getUsersForAllianacePage(modelSearchParam, auth.getUser().getId(), typeId, showCastOpenProfileFlg);
    }

    /**
     * 平均応答時間の取得
     * @PathVariable long id
     * @PathVariable String profileCode
     * @return 平均応答時間
     */
    @RequestMapping(value = "/cast/model/time/{id}/{profileCode}", method = RequestMethod.GET)
	@Transactional(readOnly = false)
    public Map<String, String> getModelsResponseTimePageByClient(@PathVariable long id,@PathVariable String profileCode) {
    	List<Subscriber> subscriberList = databaseService.getMessagesbyProfileCode(profileCode);
    	List<Offer> offerList = databaseService.getMessagesbyUserId(id);
    	if(databaseService.getResponseTimebySubscriber(subscriberList) == 0 && databaseService.getResponseTimebyOffer(offerList) == 0){
    		return ImmutableMap.of("result", "0秒");
    	}else if(databaseService.getResponseTimebySubscriber(subscriberList) == 0){
    		return ImmutableMap.of("result", databaseService.convertResponseTime(databaseService.getResponseTimebyOffer(offerList)));
    	}else if(databaseService.getResponseTimebyOffer(offerList) == 0){
    		return ImmutableMap.of("result", databaseService.convertResponseTime(databaseService.getResponseTimebySubscriber(subscriberList)));
    	}else{
    		return ImmutableMap.of("result", databaseService.convertResponseTime((databaseService.getResponseTimebySubscriber(subscriberList) + databaseService.getResponseTimebyOffer(offerList)) / 2));
    	}

    }

    /**
     * オファー一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オファー一覧
     */
    @RequestMapping(value = "/offer/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferDto> getOffersPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getOffersPage(auth.getUser().getId(),searchColumn.orElse(null), searchValue.orElse(null), sortColumn.orElse(null),pageNumber, pageSize, order.orElse(null));
    }

    /**
     * タレント情報取得
     * @return タレント情報
     */
    @RequestMapping(value = "/talent/{id}", method = RequestMethod.GET)
    public TalentDto getTalent(@PathVariable long id) {
        return databaseService.getTalentDto(id);
    }


    /**
     * 指名オファー新規作成/編集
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
            executor.execute(() -> {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + fileService.addTimeStampToImageName(key, dateDefault));
                String requestUrl = "https://" + serverName + "/uploaded/" + IMAGE_UPLOAD_DIRECTORY + "/" + jobToken + "/" + fileService.addTimeStampToImageName(key, dateDefault) ;
                fileService.resizeImageJobLambda(requestUrl);
            });

        }

        //clientがallianceかどうか判定
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        boolean isSendEmailToClient = true;
        byte typeId = auth.getUser().getTypeId();
        String mailTitle = "申請完了｜クラウドキャスティング｜指名オファー申請が完了しました";
        Long allianceId = auth.getUser().getAllianceId();

        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        if(StringUtils.isNotEmpty(subdomain)){
            // Allianceの場合
            mailerService.sendMail(auth.getUser().getEmail(),
                                mailTitle,
                                mailMessageService.requestNewJobAllianceMessage(
                                    auth.getUser().getName(),
                                    subdomain,
                                    dto.getJobName(),
                                    dto.getId(),
                                    dto.getJobType(),
                                    helpEmail,
                                    allianceName
                                ));
        }
        else{
            // Clientの場合
            mailerService.sendMail(auth.getUser().getEmail(),
                                mailTitle,
                                mailMessageService.requestNewJobClientMessage(
                                    auth.getUser().getName(),
                                    dto.getJobName(),
                                    dto.getId(),
                                    dto.getJobType()
                                ));
        }



        return dto;

    }

    /**
     * 指名オファー下書き作成/編集
     * @param offer タレントオファーフォーム
     * @return 登録済タレントオファー
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/offer/draft", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto createCastOfferDraft(
            @RequestPart("offer") @Valid CreateOfferDraftForm offer,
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
            // HBLAB 20210201 check empty image name
            if(entity.getMainImg() != null && entity.getMainImg().trim() != "" && fileService.getFileExtension(files.get(0)) == null){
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
            dto = databaseService.EditCastOffer(offer.getCopyId(), offer, auth.getUser().getId());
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
     * オファー編集
     * @param id オファーID
     * @param offer オファーフォーム
     * @return 登録済オファー
     */
    @RequestMapping(value = "/offer/cast/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public JobDto editCastOffer(
    		@PathVariable long id,
            @RequestBody @Valid EditOfferForm offer,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {
        final JobDto dto = databaseService.EditCastOffer(id, offer, auth.getUser().getId());

        return dto;
    }

    /**
     * ステータス変更
     * @param id オファーID
     * @param status オファーステータス
     * @return 変更されたオファー
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer/status/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public OfferDto changeModelOfferStatus(@PathVariable long id, @RequestParam("status") byte status, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {
    	Offer offer = databaseService.getOffer(id);

    	if(offer.getUserByReceiverId().getEmail() != null){
//            Model model = databaseService.getModel( offer.getUserByReceiverId().getId() );
//            if(model.getSns() != null && model.getSns().getLineAccessToken() != null)lineNotify.callEvent(model.getSns().getLineAccessToken(), STATUS_UPDATE);
    	    mailerService.sendMail(databaseService.getOffer(id).getUserByReceiverId().getEmail(), "【CLOUDCASTING】指名オファーのステータスが更新されました", mailMessageService.offerStatusChangeToModel(auth.getUser().getName(), databaseService.getOffer(id).getUserByReceiverId().getName()));
        }else{
    		User organizer = databaseService.getTalent(offer.getUserByReceiverId().getId()).getUserByOrganizerId();
        	mailerService.sendMail(organizer.getEmail(), "【CLOUDCASTING】指名オファーのステータスが更新されました", mailMessageService.offerStatusChangeToTalent(auth.getUser().getName(), organizer.getName()));
        }
    	return databaseService.changeOfferStatus(id, status, null);
    }

    /**
     * 選考結果発表日変更
     * @param id ジョブID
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
        if(subscribers != null){
            Map<Long, String> mapCastInfo = castHelper.handleMapCastInfo(subscribers);
            for(Subscriber subscriber : subscribers){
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
     * オーガナイザーのオファーメッセージ一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return オーガナイザーのオファーメッセージ一覧
     */
    @RequestMapping(value = "/offer-message/talent/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferTalentDto> getTalentMessageListPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getTalentOffersClientPage(auth.getUser().getId(), pageNumber, pageSize, sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * オファーメッセージ詳細
     * @param id オファーID
     */
    @RequestMapping(value = "/offer-message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody List<MessageClientDetailDto> getOfferMessageDetails(@PathVariable Long id) {
        List<MessageClientDetailDto> detailDtos = databaseService.getListOfferMessageDetailExchange(id, Constants.Common.AccountType.CLIENT_ACCOUNT_ID, null);
    	return detailDtos;
    }

    /**
     * モデルのオファーメッセージ一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @return モデルーのオファーメッセージ一覧
     */
    @RequestMapping(value = "/offer-message/model/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<OfferModelDto> getOfferMessageListFromModelForClient(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthUserDto auth) {
        return databaseService.getModelOffersClientPage(auth.getUser().getId(), pageNumber, pageSize, sortColumn.orElse(null), order.orElse(null));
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

        MessageClientDesignatedOfferDto detailDto = databaseService.getMessageClientDesignatedOfferDto(message.getOfferId());

        if (detailDto.getEmail() != null) {
            CompletableFuture<Void> cf = CompletableFuture.runAsync(() -> {
                try {
                    mailerService.sendMail(detailDto.getEmail(), Constants.Mail.SUBJECT, mailMessageService.getClientMessage(detailDto.getName(), auth.getUser().getName()));
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            });
        }
        if (detailDto.getLineAccessToken() != null) {
            CompletableFuture<Void> cf = CompletableFuture.runAsync(() -> {
                lineNotify.callEvent(detailDto.getLineAccessToken(), MESSAGE_SEND);
            });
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
        MessageLight dto = databaseService.sendOfferMessage(message, auth.getUser().getId(), auth.getUser().getTypeId(), detailDto.getUserId(), detailDto.getTypeId());
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        return dto;
    }

    // created 2016.04.25 - changing status by batch
    /**
     * 応募者一括ステータス変更
     * @param jobId 案件ID
     * @param subscriberForm 応募者フォーム
     * @return 登録済応募者
     * @throws MessagingException
     */
    @RequestMapping(value = "/job/status-update/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean changeSubscriberStatusByBatch(
    		@PathVariable long jobId,
    		@RequestBody @Valid EditSubscriberForm subscriberForm,
    		@ModelAttribute("auth") AuthUserDto auth){
    	List<SubscriberForMultipleMessage> list = databaseService.findSubscriberBatch(jobId, auth.getUser().getId());
    	for (SubscriberForMultipleMessage subscriber : list) {
            if(subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null && subscriberForm.getSubscriberStatus() == (byte)3)lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), STATUS_UPDATE_UNDERREVIEW);
	    	databaseService.changeStatusForMultipleMessage(subscriber, subscriberForm.getSubscriberStatus());
		}
        MailThread mailThread = new MailThread(list, auth.getUser().getName(), subscriberForm.getSubscriberStatus(), "応募結果更新", mailerService,mailMessageService, databaseService);
        executor.submit(mailThread);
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
        List<SubscriberForMultipleMessage> list = databaseService.findSubscriberSelectBatchList(subscriberForm.getSubscriberIdList());

        String clientName = auth.getUser().getName();
        String jobName = list.get(0).getJob().getJobName();
        Date workStartDatetime = list.get(0).getJob().getWorkStartDatetime();
        boolean isSentToClient = false;
        byte afterStatus = subscriberForm.getSubscriberStatus();
    	if (subscriberForm.getSubscriberList() != null) {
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
                        String.format(this.getSystemMessageToClientByStatus(afterStatus, subscriber.getProfileCode(), subscriber.getId())
                                , databaseService.getAllianceSubdomainClientBySubscriberId(subscriber.getId())),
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

                    if (afterStatus == (byte) 3) {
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
                            mailToSendService.sendMessageNoticeMailToClientThread(subdomain, allianceName, helpEmail, client, true, typeId);
                            isSentToClient = true;
                        }
                        //setting to cast
                        if (Objects.nonNull(autoMessage) && Objects.nonNull(autoMessage.getReceiverType()) && autoMessage.getReceiverType() == AccountType.SUBSCRIBER_ACCOUNT_ID) {
                            //send mail
                            mailerService.sendMailThread(
                                    cast.getEmail(),
                                    "【クラウドキャスティング】新しいメッセージを受信しました",
                                    mailMessageService.getClientMessage(cast.getName(), client.getName()));
                        }
                    }
                    entityManager.clear();
                    entityManager.close();
        		}
    		}
    		// Send notification mail
            for (SubscriberForMultipleMessage subscriber : canMailList) {
                // 「合格」に更新時は、「検討中 合格候補」となるため、メール送信しない。
                Long modelId = subscriber.getSns().getModelId();
                if (afterStatus == (byte) 3) {
                    // ステータス:検討中
                    if (subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null) {
                        CompletableFuture.runAsync(() -> {
                            lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), STATUS_UPDATE_UNDERREVIEW);
                        }, executor);
                    }

                    if (!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                        String email = mapCastInfo.get(modelId);
                        if (!StringUtils.isEmpty(email)) {
                            mailerService.sendMailThread(email, "【クラウドキャスティング】選考結果＜検討中＞のお知らせ", mailMessageService.subscriberSubstituteMessage(subscriber.getNickname(), clientName, jobName, workStartDatetime));
                        }
                    }
                } else if (afterStatus == (byte) 4) {
                    // ステータス:不合格
                    if (!mapCastInfo.isEmpty() && mapCastInfo.containsKey(modelId)) {
                        String email = mapCastInfo.get(modelId);
                        if (!StringUtils.isEmpty(email)) {
                            mailerService.sendMailThread(email, "【CLOUDCASTING】選考結果＜不合格＞のお知らせ", mailMessageService.subscriberFailMessage(subscriber.getNickname(), clientName, jobName));
                        }
                    }
                }
            }
    	}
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
                databaseService.send(form, auth.getUser().getId(), auth.getUser().getTypeId());
                if(subscriber.getSns() != null && subscriber.getSns().getLineAccessToken() != null)lineNotify.callEvent(subscriber.getSns().getLineAccessToken(), MESSAGE_SEND);
            }
        }else{
            List<OfferForMultipleMessage> offers = databaseService.findOfferBatchToMessage(jobId, form.getSubscriberIds());
            OfferMailThread mailThread = new OfferMailThread(offers,auth.getUser().getName(), null, "メッセージ送信", mailerService,mailMessageService);
            executor.submit(mailThread);
            for (OfferForMultipleMessage offer : offers) {
                form.setOfferId(offer.getId());
                databaseService.sendOfferMessage(form, auth.getUser().getId(), auth.getUser().getTypeId(), offer.getUserByReceiverId().getId(), offer.getUserByReceiverId().getTypeId());
                if(offer.getSns() != null && offer.getSns().getLineAccessToken() != null)lineNotify.callEvent(offer.getSns().getLineAccessToken(), MESSAGE_SEND);
            }
        }
        return true;
    }

//created 2016.05.18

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
                    sb.append(databaseService.getProfileImageUrl(domainName, subscriberDto.getImagePath()) + COMMA_DELIMITER);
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
                    sb.append(databaseService.csvFormatChange(subscriberDto.getMyAppeal()) + COMMA_DELIMITER);
                    sb.append(databaseService.uploadImageUrl(domainName,"subscriber",String.valueOf(subscriberDto.getId()),subscriberDto.getPicture1()) + COMMA_DELIMITER);
                    sb.append(databaseService.uploadImageUrl(domainName,"subscriber",String.valueOf(subscriberDto.getId()),subscriberDto.getPicture2()) + COMMA_DELIMITER);
                    sb.append(Objects.nonNull(subscriberDto.getMovie()) ? databaseService.uploadMovieUrl(domainName, "subscriber", String.valueOf(subscriberDto.getId()), subscriberDto.getMovie()) + COMMA_DELIMITER : subscriberDto.getVideoUrl() + COMMA_DELIMITER); //HBLAB 20210319 Add video label
                    sb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getRegisterDatetime()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + NEW_LINE_SEPARATOR); //HBLAB 20210416 add data negative tag
                }
            }

            String SUBSCRIBER_HEADER = "オファーID" + COMMA_DELIMITER +
                    "プロフィールコード"  + COMMA_DELIMITER +
                    "プロフィールURL" + COMMA_DELIMITER +
                    "プロフィール画像1枚目のimage URL" + COMMA_DELIMITER +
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
                    "自己PR" + COMMA_DELIMITER +
                    "写真1"  + COMMA_DELIMITER +
                    "写真2"  + COMMA_DELIMITER +
                    "動画"  + COMMA_DELIMITER + //HBLAB 20210319 Add video label
                    "登録日時"  + COMMA_DELIMITER +
                    "注意（ネガ）タグ"  + NEW_LINE_SEPARATOR ;  //HBLAB 20210416 add header negative tag

            csvout = SUBSCRIBER_HEADER + sb.toString();
        }else{
            for(SubscriberLimitDto subscriberDto:subscriberDtoList) {
                // 指名の場合、オファーステータスが「6:オファー中」以上のキャストをCSVに出力する。
                if (subscriberDto.getSubscriberStatus() >= (byte)6) {
                    sb.append(String.valueOf(subscriberDto.getJobId()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getProfileCode() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getBijinProfileUrl() + COMMA_DELIMITER);
                    sb.append(databaseService.getProfileImageUrl(domainName, subscriberDto.getImagePath()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatus()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatusText()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getNickname() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getAge() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getHeight()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + NEW_LINE_SEPARATOR); //HBLAB 20210416 add data negative tag
                }
            }

            String SUBSCRIBER_HEADER = "オファーID" + COMMA_DELIMITER +
                    "プロフィールコード"  + COMMA_DELIMITER +
                    "プロフィールURL" + COMMA_DELIMITER +
                    "プロフィール画像1枚目のimage URL" + COMMA_DELIMITER +
                    "6:オファー中 7:検討中 8:決済待ち 10:決済完了"  + COMMA_DELIMITER +
                    "応募者ステータステキスト"  + COMMA_DELIMITER +
                    "ニックネーム"  + COMMA_DELIMITER +
                    "年齢"  + COMMA_DELIMITER +
                    "身長"  + COMMA_DELIMITER +
                    "注意（ネガ）タグ" + NEW_LINE_SEPARATOR; //HBLAB 20210416 add header negative tag

            csvout = SUBSCRIBER_HEADER + sb.toString();
        }

        return new ResponseEntity<>(csvout.getBytes(CHAR_SET), headers, HttpStatus.OK);
	}


    /**
     * 決済一覧取得
     * @param pageNumber
     * @param pageSize
     */
    @RequestMapping(value = "/settlement/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<SettlementClientOrderDto> getSettlementOrderListPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<Integer> settlementType,
            @RequestParam Optional<Integer> settlementStatus,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> sortOrder,
            @ModelAttribute("auth") AuthUserDto auth
            ) {
            return databaseService.getClientSettlementOrdersPage(
                    pageNumber,
                    pageSize,
                    settlementType.orElse(null),
                    settlementStatus.orElse(null),
                    auth.getUser().getId(),
                    null,
                    null,
                    sortColumn.orElse(null),sortOrder.orElse(null)
                   );
    }

    /**
     * 応募者ステータス総数取得
     * @param jobId
     * @param statuses
     */
    @RequestMapping(value = "/job/subscriber/{jobId}/count", method = RequestMethod.GET, params={"statuses"})
    public Map<String, Integer> getSubscriberStatusCount(
            @PathVariable Long jobId,
            @RequestParam List<Byte> statuses,
            @RequestParam(required = false) List<Byte> settlementStatuses,
            @RequestParam Byte jobType,
            @ModelAttribute("auth") AuthUserDto auth
            ) {
            if(jobType == 0){
                return ImmutableMap.of("result", databaseService.getSubscriberStatusCount(jobId, statuses, settlementStatuses));
            }else{
                return ImmutableMap.of("result", databaseService.getOfferStatusCount(jobId, statuses));
            }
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
     * お気に入り一覧取得
     * @param pageNumber ページ番号
     * @param pageSize ページサイズ
     * @param searchColumn ソート列
     * @param order ソート順
     */
    @RequestMapping(value = "/model-like/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<SearchBijinModelDto> getModelLikePage(
    	@PathVariable int pageNumber,
        @PathVariable int pageSize,
        @RequestParam Optional<String> searchColumn,
        @RequestParam Optional<String> order,
        @ModelAttribute("auth") AuthUserDto auth
    	) {
    	return databaseService.getModelLikeList(auth.getUser().getId(),pageNumber,pageSize
    			,searchColumn.orElse(null),order.orElse(null));
    }

    /**
     * クライアントのお気に入り更新
     * @param modelIds
     * @param status
     */
    @RequestMapping(value = "model-like", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public Page<ModelLikeDto> updateModelLike(
    		@RequestParam("modelIds") long[] modelIds,
    		@RequestParam("status") byte status,
            @ModelAttribute("auth") AuthUserDto auth) {
    	return databaseService.changeModelLikeStatus(auth.getUser().getId(),modelIds,status);
    }

    /**
     * クライアント完了報告一覧取得
     * @param jobId 決済ID
     * @param pageNumber ページ番号
     * @param pageSize ページサイズ
     */
    @RequestMapping(value = "/end-job/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<SettlementReportDto> getJobReportPage(
            @PathVariable long jobId,
        	@PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam("status") Optional<Byte> status
    		) {

        //TODO: jobIdは案件IDではなく決済IDが送られる
    	return databaseService.getJobReportList(jobId,pageNumber,pageSize,status.orElse((byte)0));
    }

    /**
     * クライアント完了報告一覧取得
     * @param jobId 決済ID
     * @param status reportステータス
     */
    @RequestMapping(value = "/end-job/{jobId}", method = RequestMethod.GET)
    public List<SettlementReportDto> getJobReportList(
            @PathVariable long jobId,
            @RequestParam("status") Optional<Byte> status
            ) {
        Job job = databaseService.getJob(jobId);
        return databaseService.getJobReportListByJob(jobId, job.getJobType(), status.orElse((byte)0));
    }

    /**
     * キャストへの評価登録
     * @param jobId 案件ID
     * @param modelId モデルID一覧
     * @param evaluation 評価一覧
     * @param status ステータス一覧
     */
    @RequestMapping(value = "/end-job/{jobId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public List<ReportDto> updateSettlementStatus(
    		@PathVariable long jobId,
    		@RequestParam("modelId") long[] modelId,
    		@RequestParam("evaluation") Byte[] evaluation,
            @RequestParam("status") Byte[] status,
            @RequestParam("orderId") long orderId
    		) {
    	return databaseService.changeSettlementStatus(jobId,modelId,evaluation,status,orderId);
    }

    /**
     * キャスト評価編集
     * @param jobId 案件ID
     * @param modelId モデルID一覧
     * @param comment コメント
     */
    @RequestMapping(value = "/end-job/{jobId}/{modelId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto updateClientEvaluation(
    		@PathVariable long jobId,
    		@PathVariable long modelId,
    		@RequestParam("comment") String[] comment
    		) {
    	return databaseService.changeClientEvaluation(jobId,modelId,comment);
    }

    /**
     * キャストへの評価
     * @param jobId 案件ID
     * @param modelId モデルID一覧
     */
    @RequestMapping(value = "/end-job/{jobId}/{modelId}", method = RequestMethod.GET)
    public SettlementReportDto getClientEvaluation(
    		@PathVariable long jobId,
    		@PathVariable long modelId
    		) {
    	return databaseService.getSettlementReportDto(jobId,modelId);
    }

    /**
     * アカウント情報編集
     * @param id クライアントID
     * @throws IOException
     */
    @RequestMapping(value = "/client/edit/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ClientDto editClient2(
            @PathVariable long id,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("client") @Valid EditClientForm form) throws IOException {
    	boolean deleteIcon = false;
        if("delete".equals(form.getIcon())){
            form.setIcon(null);
            deleteIcon = true;
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files,
                Constants.ClientAccount.IMAGE_NAMES, form);
        ClientDto dto = databaseService.editClient(id, form, deleteIcon);
        final String directory = IMAGE_UPLOAD_DIRECTORY3 + "/" + String.valueOf(dto.getId()) + "/" + dto.getToken() + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        return dto;
    }


    /**
     * アカウント情報申請
     * @param id クライアントID
     * @throws IOException
     */
    @RequestMapping(value = "/client/request", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean requestClient(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("form") @Valid RequestClientForm form,
            @ModelAttribute("auth") AuthUserDto auth) throws IOException {

        String subdomain = auth.getSubdomain();

        userService.validateFamilyInformation(form.getAddress1(), form.getAddress2());

        if(auth.getUser().getId() == null) {
            throw new BCCException("not found id");
        }

        if("delete".equals(form.getIdentification4())){
            form.setIdentification4(null);
        }
        if("delete".equals(form.getIdentification3())){
            form.setIdentification3(null);
        }
        if("delete".equals(form.getIdentification2())){
            form.setIdentification2(null);
        }
        if("delete".equals(form.getIdentification1())){
            form.setIdentification1(null);
        }
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, Constants.ClientAccountRequest.IMAGE_NAMES, form);
        final String directory = Constants.ClientAccountRequest.DIRCTORY+ "/" + String.valueOf(auth.getUser().getId()) + "/";

        List<File> attachFiles = new ArrayList<File>();
        for (String key : uploadList.keySet()) {
            fileService.createUploadedFile(uploadList.get(key), directory + key);
            attachFiles.add(new File(System.getProperty("user.dir") + "/src/main/resources/static/uploaded/" + directory + key));
        }

        // 決済方法チェック
        if(StringUtils.isNotEmpty(subdomain)){
            AllianceCustom allianceCustom = databaseService.getAllianceCustom(subdomain);
            if(allianceCustom != null){
                switch(allianceCustom.getBillingType()){
                    case (byte)0:
                        form.setSettlementMethod("請求書発行");
                        break;
                    case (byte)1:
                        form.setSettlementMethod("カード決済");
                        break;
                }
            }else{
                throw new BCCException("AllianceCustom is not found. subdomain : " + subdomain);
            }
        }

        String email = databaseService.findClientEmailById(auth.getUser().getId());

        //Send mail for client and alliance
        ClientForCorporationRequest clientData = databaseService.getClientForCorporationRequestByUserId(auth.getUser().getId());
        sendClientInfoRequestMailForCustomer(form, auth, attachFiles, directory, email, clientData);
        deleteDirectoryForced(new File(System.getProperty("user.dir") + "/src/main/resources/static/uploaded/" + directory));

        return true;
    }

    private void deleteDirectoryForced(File object) {

        // 存在チェック
        if (object.exists()) {

            // ファイルチェック
            if (object.isFile()) {
                //存在したら削除する
                if (object.delete()) {
                    System.out.println("ファイル削除");
                }
            // 対象がディレクトリの場合
            } else if (object.isDirectory()) {

                // ディレクトリ内の一覧を取得
                File[] files = object.listFiles();

                // 存在するファイル数分ループして再帰的に削除
                for (int i = 0; i < files.length; i++) {
                    deleteDirectoryForced(files[i]);
                }

                // ディレクトリを削除する
                if (object.delete()) {
                    System.out.println("ディレクトリ削除成功");
                } else {
                    System.out.println("ディレクトリ削除失敗");
                }
            }
        } else {
            System.out.println("ディレクトリが存在しない");
        }
    }

    /**
     * Send mail of info request
     * @param form
     * @param auth
     * @param attachFiles
     * @param directory
     * @param email
     * @param clientData
     * @return
     */
    private String sendClientInfoRequestMailForCustomer(RequestClientForm form, AuthUserDto auth, List<File> attachFiles, final String directory, String email, ClientForCorporationRequest clientData) {
        String subject = "【CLOUDCASTING】クライアント企業情報変更申請";

        String body = makeClientInfoRequestMailForCustomer(form, auth, clientData);

        try {

            if (form.getUsageCorporateAbbreviation() == (byte) 0) {
                mailerService.sendMailMultiAttachFile(email, subject, body, attachFiles);
                mailerService.sendMailMultiAttachFile(sendMailToAddress.getSupport(), subject, body, attachFiles);
            } else {
                mailerService.sendMail(email, subject, body);
                mailerService.sendMail(sendMailToAddress.getSupport(), subject, body);
            }

            // 事務局

        } catch (Exception e) {
            deleteDirectoryForced(new File(System.getProperty("user.dir") + "/src/main/resources/static/uploaded/" + directory));
            throw new BCCException(e);
        }

        return "";
    }

    /**
     * Make email body for client edit info
     * @param form
     * @param auth
     * @param clientData
     * @return
     */
    private String makeClientInfoRequestMailForCustomer(RequestClientForm form, AuthUserDto auth, ClientForCorporationRequest clientData) {

        String body = auth.getUser().getName() + " 様\n\n";
        body += Constants.ClientAccountRequest.HEADER;
        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";
        body += "\n";

        if (form.getUsageCorporateAbbreviation() == (byte) 0) {
            body += makeInputDataType0(form, auth, clientData);
        } else {
            body += makeInputDataType1(form, auth, clientData);
        }

        body += "\n";
        body += "＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝\n";

        /* 時刻 */

        body += "\n";
        body += Constants.ClientAccountRequest.FOOTER;

        return body;
    }

    /**
     * Make input data type 0 for email body
     * @param form
     * @param auth
     * @param clientData
     * @return
     */
    private String makeInputDataType0(RequestClientForm form, AuthUserDto auth, ClientForCorporationRequest clientData) {
        StringBuilder data = new StringBuilder();
        String identityImage = "本人確認資料";
        form.setEmergencyContact(getRealValueOfRequestString(form.getEmergencyContact()));
        form.setAddress2(getRealValueOfRequestString(form.getAddress2()));
        String clientPrefecture = Prefecture.getText(clientData.getPrefectureId());
        String clientEmergencyContact = Objects.isNull(clientData.getEmergencyContact()) ? "" : clientData.getEmergencyContact();
        // Allianceクライアントの場合のみ表示する項目
        if(auth.isAlliance()){
            data.append("【 アライアンス 】 ").append(auth.getSubdomain()).append("\n");
            if(form.getAllianceIndificationCodeFlg() == (byte)1) data.append("【 識別コード 】 ").append(auth.getUser().getAllianceIndificationCode()).append("\n");
        }
        data.append("【 クライアントID 】 " + "CC").append(new StringBuilder(String.valueOf(1000000 + auth.getUser().getId())).delete(0, 1).toString()).append("\n");
        if (!form.getUsageCorporateAbbreviation().equals(clientData.getUsageCorporateAbbreviation())) {
            data.append("【 法人略語 * 】 " + "無" +"\n");
        }
        if (!form.getName().equals(clientData.getName())) {
            data.append("【 屋号名 * 】 ").append(form.getName()).append("\n");
        }
        if (!form.getKana().equals(clientData.getKana())) {
            data.append("【 屋号名（カナ） * 】 ").append(form.getKana()).append("\n");
        }
        if (Objects.nonNull(form.getIndustryGroup())) {
            data.append("【 業種（大分類） * 】 ").append(form.getIndustryGroup()).append("\n");
        }
        if (Objects.nonNull(form.getIndustryType())) {
            data.append("【 業種（中分類） * 】 ").append(form.getIndustryType()).append("\n");
        }
        if (Objects.nonNull(form.getMaterialInIndustry())) {
            data.append("【 主な取り扱い商材 】 ").append(form.getMaterialInIndustry()).append("\n");
        }
        if (!form.getStaffName().equals(clientData.getStaffName())) {
            data.append("【 代表者名 * 】").append(form.getStaffName()).append("\n");
        }
        if (!form.getStaffNameKana().equals(clientData.getStaffNameKana())) {
            data.append("【 代表者名（全角カナ） * 】 ").append(form.getStaffNameKana()).append("\n");
        }
        if (!form.getZip().equals(clientData.getZip())) {
            data.append("【 郵便番号（半角数字） * 】 ").append(form.getZip()).append("\n");
        }
        if (!form.getPrefectureValue().equals(clientPrefecture)) {
            data.append("【 都道府県 * 】 ").append(form.getPrefectureValue()).append("\n");
        }
        if (!form.getAddress1().equals(clientData.getAddress1())) {
            data.append("【 住所（市区町村）】 ").append(form.getAddress1()).append("\n");
        }
        if (!form.getAddress2().equals(getRealValueOfRequestString(clientData.getAddress2()))) {
            data.append("【番地・建物名】 ").append(form.getAddress2()).append("\n");
        }
        if (!form.getUrl().equals(clientData.getUrl())) {
            data.append("【 作品実績URL（半角） * 】 ").append(form.getUrl()).append("\n");
        }
        if (!form.getTel().equals(clientData.getTel())) {
            data.append("【 電話番号（半角数字） * 】 ").append(form.getTel()).append("\n");
        }
        if (!form.getEmergencyContact().equals(clientEmergencyContact)) {
            data.append("【 緊急時ご連絡先（半角数字） * 】 ").append(form.getEmergencyContact()).append("\n");
        }

        // Allianceクライアントの場合のみ表示する項目
        if(auth.isAlliance()){
            data.append("【 決済方法 * 】").append(form.getSettlementMethod()).append("\n");
        }

        if (form.getIdentification1() != null) {
            data.append(String.format("【 %s%d * 】 有\n", identityImage, 1));
        }
        if (form.getIdentification2() != null) {
            data.append(String.format("【 %s%d * 】 有\n", identityImage, 2));
        }
        if (form.getIdentification3() != null) {
            data.append(String.format("【 %s%d 】 有\n", identityImage, 3));
        }
        if (form.getIdentification4() != null) {
            data.append(String.format("【 %s%d 】 有\n", identityImage, 4));
        }
        return data.toString();
    }

    /**
     * Make input data type 1 for email body
     * @param form
     * @param auth
     * @param clientData
     * @return
     */
    private String makeInputDataType1(RequestClientForm form, AuthUserDto auth, ClientForCorporationRequest clientData) {
        StringBuilder data = new StringBuilder();
        form.setStaffDivision(getRealValueOfRequestString(form.getStaffDivision()));
        form.setStaffPosition(getRealValueOfRequestString(form.getStaffPosition()));
        form.setEmergencyContact(getRealValueOfRequestString(form.getEmergencyContact()));
        form.setAddress2(getRealValueOfRequestString(form.getAddress2()));
        String clientPrefecture = Prefecture.getText(clientData.getPrefectureId());
        String clientEmergencyContact = Objects.isNull(clientData.getEmergencyContact()) ? "" : clientData.getEmergencyContact();

        // Allianceクライアントの場合のみ表示する項目
        if(auth.isAlliance()){
            data.append("【 アライアンス 】 ").append(auth.getSubdomain()).append("\n");
            if(form.getAllianceIndificationCodeFlg() == (byte)1) data.append("【 識別コード 】 ").append(auth.getUser().getAllianceIndificationCode()).append("\n");
        }
        data.append("【 クライアントID 】 " + "CC").append(new StringBuilder(String.valueOf(1000000 + auth.getUser().getId())).delete(0, 1).toString()).append("\n");
        if (!form.getUsageCorporateAbbreviation().equals(clientData.getUsageCorporateAbbreviation())) {
            if (form.getUsageCorporateAbbreviation() == 1) {
                data.append("【 法人略語 * 】 先頭に使う\n");
            } else {
                data.append("【 法人略語 * 】 末尾に使う\n");
            }
        }
        if (!form.getCorporateAbbreviation().equals(clientData.getCorporateAbbreviation())) {
            data.append("【 法人略語（種類） * 】 ").append(form.getCorporateAbbreviation()).append("\n");
        }
        if (!form.getName().equals(clientData.getName())) {
            data.append("【 法人・団体名 * 】 ").append(form.getName()).append("\n");
        }
        if (!form.getKana().equals(clientData.getKana())) {
            data.append("【 法人・団体名（カナ） * 】 ").append(form.getKana()).append("\n");
        }
        if (!(form.getStaffDivision().equals(getRealValueOfRequestString(clientData.getStaffDivision())))) {
            data.append("【 部署 】 ").append(form.getStaffDivision()).append("\n");
        }
        if (!(form.getStaffPosition().equals(getRealValueOfRequestString(clientData.getStaffPosition())))) {
            data.append("【 役職 】 ").append(form.getStaffPosition()).append("\n");
        }
        if (!form.getStaffName().equals(clientData.getStaffName())) {
            data.append("【 担当者名 * 】 ").append(form.getStaffName()).append("\n");
        }
        if (!form.getStaffNameKana().equals(clientData.getStaffNameKana())) {
            data.append("【 担当者名（全角カナ） * 】 ").append(form.getStaffNameKana()).append("\n");
        }
        if (Objects.nonNull(form.getIndustryGroup())) {
            data.append("【 業種（大分類） * 】 ").append(form.getIndustryGroup()).append("\n");
        }
        if (Objects.nonNull(form.getIndustryType())) {
            data.append("【 業種（中分類） * 】 ").append(form.getIndustryType()).append("\n");
        }
        if (Objects.nonNull(form.getMaterialInIndustry())) {
            data.append("【 主な取り扱い商材 】 ").append(form.getMaterialInIndustry()).append("\n");
        }
        if (!form.getZip().equals(clientData.getZip())) {
            data.append("【 郵便番号（半角数字） * 】 ").append(form.getZip()).append("\n");
        }
        if (!form.getPrefectureValue().equals(clientPrefecture)) {
            data.append("【 都道府県 * 】 ").append(form.getPrefectureValue()).append("\n");
        }
        if (!form.getAddress1().equals(clientData.getAddress1())) {
            data.append("【 住所（市区町村）】 ").append(form.getAddress1()).append("\n");
        }
        if (!form.getAddress2().equals(getRealValueOfRequestString(clientData.getAddress2()))) {
            data.append("【番地・建物名】 ").append(form.getAddress2()).append("\n");
        }
        if (!form.getUrl().equals(clientData.getUrl())) {
            data.append("【 企業サイトURL（半角） * 】 ").append(form.getUrl()).append("\n");
        }
        if (!form.getTel().equals(clientData.getTel())) {
            data.append("【 電話番号（半角数字） * 】 ").append(form.getTel()).append("\n");
        }
        if (!form.getEmergencyContact().equals(clientEmergencyContact)) {
            data.append("【 緊急時ご連絡先（半角数字） * 】 ").append(form.getEmergencyContact()).append("\n");
        }
        if (compareSettlementMethod(form.getSettlementMethod(), clientData.getPaymentType())) {
            data.append("【 決済方法 * 】").append(form.getSettlementMethod()).append("\n");
        }
        return data.toString();
    }

    //Return null when input string is blank
    private String getRealValueOfRequestString(String data) {
        return (data == null || data.trim().isEmpty()) ? "" : data;
    }

    /**
     * Compare form settlement method vs old settlement method
     * @param formMethod
     * @param clientPaymentType
     * @return
     */
    private boolean compareSettlementMethod(String formMethod, Byte clientPaymentType) {
        return formMethod.equals("カード決済") && clientPaymentType != 1 || formMethod.equals("請求書発行") && clientPaymentType == 1;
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
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = auth.getUser().getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        String mailTitle = "増額申請｜クラウドキャスティング｜増額申請が完了しました";
        if(StringUtils.isNotEmpty(subdomain)){
            mailerService.sendMail(
                auth.getUser().getEmail(),
                mailTitle,
                mailMessageService.requestNewIncreaseRemunerationAllianceMessage(
                    auth.getUser().getName(),
                    subdomain,
                    subscriber.getJob().getJobName(),
                    subscriber.getJob().getId(),
                    subscriber.getJob().getJobType(),
                    helpEmail,
                    allianceName
                )
            );
        }
        else{
            mailerService.sendMail(
                auth.getUser().getEmail(),
                mailTitle,
                mailMessageService.requestNewIncreaseRemunerationClientMessage(
                    auth.getUser().getName(),
                    subscriber.getJob().getJobName(),
                    subscriber.getJob().getId(),
                    subscriber.getJob().getJobType()
                )
            );
        }


        return new AbstractMap.SimpleEntry<>("result", result);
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
        String subdomain ="";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = auth.getUser().getAllianceId();
        if(allianceId != null){
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if(clientAlliance.isPresent()){
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        String mailTitle = "増額申請｜クラウドキャスティング｜増額申請が完了しました";
        if(StringUtils.isNotEmpty(subdomain)){
            mailerService.sendMail(
                auth.getUser().getEmail(),
                mailTitle,
                mailMessageService.requestNewIncreaseRemunerationAllianceMessage(
                    auth.getUser().getName(),
                    subdomain,
                    offer.getJob().getJobName(),
                    offer.getJob().getId(),
                    offer.getJob().getJobType(),
                    helpEmail,
                    allianceName
                )
            );
        }
        else{
            mailerService.sendMail(
                auth.getUser().getEmail(),
                mailTitle,
                mailMessageService.requestNewIncreaseRemunerationClientMessage(
                    auth.getUser().getName(),
                    offer.getJob().getJobName(),
                    offer.getJob().getId(),
                    offer.getJob().getJobType()
                )
            );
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
     * 決済を行った応募者一覧を取得
     * @return 応募者一覧
     */
    @RequestMapping(value = "/settlement/subscriber/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map.Entry<String, List<SubscriberLimitDto>> getOrderSubscriber(@PathVariable long id ) {
        return new AbstractMap.SimpleEntry<>("result", databaseService.getOrderSubscriberList(id));
    }

    /**
     * 応募者の追加決済情報を取得
     * @param id
     * @param jobType
     */
    @RequestMapping(value = "/settlement/subscriber/addfee/{id}/{jobType}", method = RequestMethod.GET)
    public List<UpdateFeeDto> getAddFeeBySettlement(
            @PathVariable long id,
            @PathVariable int jobType
            ) {
        return databaseService.getUpdateFeeDtoListByJobDetail(id,jobType);
    }

    /**
     * 応募者の増額申請可否を取得
     * @param id
     */
    @RequestMapping(value = "/subscriber/isopen/{id}/{jobType}", method = RequestMethod.GET)
    public Map.Entry<String, Object> getIncreaseRemunerationOpenFlag(@PathVariable long id, @PathVariable int jobType) {
        boolean isOpen = databaseService.isOpenIncreaseRemuneration(id, jobType);
        return new AbstractMap.SimpleEntry<>("isopen", isOpen);
    }

    /**
     * クレジットカード追加決済処理
     * @param form
     * @return
     * @throws MessagingException
     */
    @RequestMapping(value = "/updatePayment/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map.Entry<String, Object> updateOrderSubscriber(@PathVariable long id,@RequestPart("credit") @Valid CreditCardForm credit, @ModelAttribute("auth") AuthUserDto auth) throws MessagingException {

        Boolean result = null;
        result = databaseService.settlmentUpdateFee(id,credit);
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * 案件詳細からの報酬増額一覧ページ取得
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize ページあたりのアイテム数
     * @param jobId 案件ID
     * @return 案件の報酬増額一覧
     */
    @RequestMapping(value = "/job/remuneration/{jobId}/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<IncreaseRemunerationListDto> getIncreaseRemunerationListByJob(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @PathVariable long jobId) {
         return databaseService.getIncreaseRemunerationListPage(pageNumber, pageSize, jobId);
     }

    /**
     * アライアンスクライアント取得
     * @return クライアント
     */
    @RequestMapping(value = "/alliance-client", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map getAllianceClient(@ModelAttribute("auth") AuthUserDto auth) {
        Map<String, Object> map = new HashMap<>();
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        map.put("client", client);
        map.put("auth", auth.getAllianceCustomCommon());
        return map;
    }

    /**
     * クライアント取得
     * @return クライアント
     */
    @RequestMapping(value = "/client", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ClientSimpleDto getClient(@ModelAttribute("auth") AuthUserDto auth) {
    		ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
    		return client;
    }


    /**
     * クライアントヘッダー用情報を取得
     * @return クライアントヘッダー用情報
     */
    @RequestMapping(value = "/client-header-info", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ClientHeaderInfoDto getClientHeaderInfo(@ModelAttribute("auth") AuthUserDto auth) {
        ClientHeaderInfoDto client = new ClientHeaderInfoDto(databaseService.getClientHeaderInfo(auth.getUser().getId()));
        return client;
    }

    /**
     * ログインの有無を取得
     * @return ログイン可否
     */
    @RequestMapping(value = "/is-login", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public boolean isLogin(@ModelAttribute("auth") AuthUserDto auth) {
        return isLogin();
    }

    @RequestMapping(value = "/client/castgenreList", method = RequestMethod.GET)
    public List<TagCastlistDto> getCastgenreList() {
        return databaseService.getCastgenreListPage();
    }

    /**
     * production経由のclient用おすすめキャスト取得
     * @param auth
     * @return Page<RecommendCastDto>
     */
    @RequestMapping(value = "/recommend/casts/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<RecommendCastDto> getRecommendCasts(@PathVariable int pageNumber, @PathVariable int pageSize, @ModelAttribute("auth") AuthUserDto auth) {
    	return databaseService.getRecommendCasts(auth.getUser().getId(), pageNumber, pageSize);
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
    private String getSystemMessageByStatus(byte status, Long subscriberId) {
        // get subscriber.settlement_status
        Byte settlementStatus = (byte) 0;
        if (status == Constants.Subscriber.SubscriberStatus.PASS) {
            settlementStatus = subscriberRepository.getSettlementStatusById(subscriberId);
        }
        return SubscriberStatus.getStatusTextMessageAdminClient(status, settlementStatus);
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
        return SubscriberStatus.getStatusTextMessageAdminCast(status, settlementStatus);
    }

    /**
     * 指定ステータスによってシステムからのメッセージを取得する。(クライアント宛て)
     * @param status
     * @return
     */
    private String getSystemMessageToClientByStatus(byte status, String profileCode, Long subscriberId) {

		String message = "";
    		switch (status) {
    		case (byte)2:
    			message = getSystemMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
    			        + System.getProperty("line.separator")
    					+ "『オファー管理』から決済に進みオファーを確定させてください。";
    			break;

    		case (byte)3:
    			message = getSystemMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
    			        + System.getProperty("line.separator")
    					+ "オファー条件の確認はメッセージ上で行ってください。";
					break;

    		case (byte)4:
    			message = getSystemMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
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
     * 指定ステータスによってシステムからのメッセージを取得する。(キャスト宛て)
     * @param status
     * @return
     */
    private String getSystemMessageToCastByStatus(byte status, Long subscriberId) {

		String message = "";
    		switch (status) {
    		case (byte)2:
    			message = getSystemToCastMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
    			        + System.getProperty("line.separator")
    					+ "クライアントの決済をお待ちください。";
    			break;

    		case (byte)3:
    			message = getSystemToCastMessageByStatus(status, subscriberId) + System.getProperty("line.separator")
    			        + System.getProperty("line.separator")
    					+ "オファー条件の確認はメッセージ上で行ってください。";
					break;

    		case (byte)4:
    			message = getSystemToCastMessageByStatus(status, subscriberId);
    			break;
    		}

    		return message;
    }

    /**
     * オファーテンプレート一覧
     */
    @RequestMapping(value = "job-template/list", method = RequestMethod.GET)
    public List<JobTemplateLight> JobTemplateList(@RequestParam Optional<String> f, Model model, @ModelAttribute("auth") AuthUserDto auth, HttpServletRequest request) {
        //HBLAB 03102021 Add condition for getting templates
        String subdomain = request.getHeader("X-ALLIANCE");
        if (StringUtils.isEmpty(subdomain)) {
            return databaseService.getJobTemplates(f.orElse(null));
        }
        Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
        return databaseService.getAllianceJobTemplates(f.orElse(null), alliance.get().getId());
    }

    @RequestMapping(value = "/offer-type-list", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<OfferType> getListOfferType(@ModelAttribute("auth") AuthUserDto auth) {
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByStatus();
        return offerTypeList;
    }

    @RequestMapping(value = "/cast-recommend/list", method = RequestMethod.GET)
    public Map<String, Object> CastRecommendList(@RequestParam @Valid @NotNull Long jobId,
                                                 @RequestParam(required = false) Integer status, @ModelAttribute("auth") AuthUserDto auth) {
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("cast", databaseService.getCastRecommendListByJobId(jobId, status));
        return responseData;
    }

    @RequestMapping(value = "/cast-recommend/getCastRecommendDetail", method = RequestMethod.GET)
    @Transactional(readOnly=false)
    public Map<String, Object> getCastRecommendDetail(@ModelAttribute("auth") AuthUserDto auth,
                                                      @Valid @NotNull @RequestParam Long modelId,
                                                      @Valid @NotNull @RequestParam Long jobId) {
        CastRecommend castRecommend = databaseService.getCastRecommendByJobId(jobId, modelId);
        if (Objects.isNull(castRecommend)) throw new BCCEntityNotFoundException("キャスト提案は見つかりません");

        ModelRecommend modelRecommend = databaseService.getUserRecommend(modelId);
        if (Objects.isNull(modelRecommend))
            throw new BCCEntityNotFoundException("キャストはこのプロダクションに属しない");

        JobForCastRecommend jobForCastRecommend = databaseService.getJobForCastRecommend(jobId);
        if (Objects.isNull(jobForCastRecommend)) throw new BCCEntityNotFoundException("このジョブは見つかりません");

        jobForCastRecommend.setObfuscatedJobId(BigIntObfuscator.obfuscate(jobId));

        ClientForCastRecommend clientForCastRecommend = databaseService.getClientForCastRecommend(databaseService.getOrganizerIdbyAgencyCodeFromUserId(modelId));
        databaseService.updateSeenFlag(modelId, jobId);
        PublicModelLimitProfileDto limitModelByProfileCode = databaseService.getLimitModelByProfileCode(modelRecommend.getProfileCode());
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("logo", limitModelByProfileCode.getLogo());
        responseData.put("cast", modelRecommend);
        responseData.put("client", clientForCastRecommend);
        responseData.put("recommend", castRecommend);
        responseData.put("job", jobForCastRecommend);
        return responseData;
    }

    @RequestMapping(value = "/cast-recommend/createOfferRecommend", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> createOfferRecommend(@ModelAttribute("auth") AuthUserDto auth,
                                                    @Valid @ModelAttribute CreateOfferRecommendForm createOfferRecommendForm) throws IOException {

        long jobId = createOfferRecommendForm.getJobId();
        long modelId = createOfferRecommendForm.getModelId();
        JobDto job = enterpriseCastRecommendService.createOfferRecommend(jobId, modelId, auth.getUser().getId(), true);

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("jobToken",  BigIntObfuscator.obfuscate(job.getId()));
        return responseData;
    }

    @RequestMapping(value = "/cast-recommend/new-job", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> getRecommendJobToken(@ModelAttribute("auth") AuthUserDto auth,
                                                    @Valid @ModelAttribute CreateOfferRecommendForm createOfferRecommendForm) throws IOException {

        long jobId = createOfferRecommendForm.getJobId();
        long modelId = createOfferRecommendForm.getModelId();

        Long jobIdDisplay = null;
        Long recommendId = enterpriseCastRecommendService.getRecommendId(jobId, modelId);

        Long jobIdDraft = enterpriseCastRecommendService.getJobId(recommendId);

        if (Objects.nonNull(jobIdDraft)) {
            jobIdDisplay = jobIdDraft;
        } else {
            JobDto job = enterpriseCastRecommendService.createOfferRecommend(jobId, modelId, auth.getUser().getId(), false);
            jobIdDisplay = job.getId();
        }


        Map<String, Object> responseData = new HashMap<>();
        responseData.put("jobToken",  BigIntObfuscator.obfuscate(jobIdDisplay));
        return responseData;
    }

    @RequestMapping(value = "/cast-recommend/sendProposal", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public SendRecommendDto getProposal(@ModelAttribute("auth") AuthUserDto auth,
                                                        @RequestParam Long jobId,
                                                        @RequestParam Long modelId) throws IOException {
        return databaseService.getProposal(jobId, modelId);
    }

    @RequestMapping(value = "/cast-recommend/sendProposal", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> sendProposal(@ModelAttribute("auth") AuthUserDto auth,
                                                         @RequestParam Long jobId,
                                                         @RequestParam Long modelId,
                                                         @RequestBody SendRecommendForm sendRecommendForm)
                                                        throws IOException, MessagingException {
        databaseService.sendProposal(sendRecommendForm, jobId, modelId);
        return ok.response();
    }



    @RequestMapping(value = "/subscriber/update/candidateFlag", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public void updateCandidateFlag(
            @RequestPart("subscribers") @Valid List<LinkedHashMap<String, Integer>> listSubscribers,
            @ModelAttribute("auth") AuthUserDto auth){
        if (listSubscribers.size() > 0) {
            databaseService.updateCandidateFlag(listSubscribers);
        }
    }

    @RequestMapping(value = "/job/list-cast/{jobId}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public List<JobSubscriberLimitDto> getSubscriberPagesOfJob(
            @PathVariable Integer jobId, @ModelAttribute("auth") AuthUserDto auth
    ) {
        List<JobSubscriberLimitDto> castList = databaseService.getSubscribersListByJob(jobId);
        return castList;
    }

    @RequestMapping(value = "/subscriber/version/{subscriberId}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public SubscriberForMessage getSubscriberVersion(@PathVariable Long subscriberId) {
        return databaseService.getSubscriberVersion(subscriberId);
    }

    @RequestMapping(value = "/offer/version/{offerId}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public OfferForMessage getOfferVersion(@PathVariable Long offerId) {
        return databaseService.getOfferVersion(offerId);
    }

    private MultipartFile getCopyFile(Long id, String fileName){
        byte[] fileContentBytes = fileService.getFileFromS3InByteArray(awsBucketName, "uploaded/job/" + id + "/" + fileName);
        MultipartFile result = new MockMultipartFile("file",fileName, null, fileContentBytes);
        return result;
    }

    @RequestMapping(value = "job/{jobToken}", method = RequestMethod.GET)
    public Map<String, Object> getJobDetail(@PathVariable String jobToken, @ModelAttribute("auth") AuthUserDto auth,
                                            WebRequest request, SessionStatus status, HttpSession session) {
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        Job entity = databaseService.getJobById(jobId);
        JobDto job = new JobDto(entity);
        //オファーアイテム取得
        OfferItemDto offer = null;
        if (entity.getOfferItem() != null)
            offer = new OfferItemDto(entity.getOfferItem());

        //APIの不具合のため、JobのSubscribers、Offersは件数が合わないため、取得しなおす
        List<JobSubscriberLimitDto> castList = databaseService.getSubscribersListByJob(jobId);

        List<CastRecommendsDto> castRecommendList = databaseService.getCastRecommendListByJobId(jobId, null);

        Map<String, Object> model = new HashMap<>();

        // client取得
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        if (job.getClientId() != client.getId()) {
            model.put("error", true);
            model.put("redirect", authenticationError(request, status, session));
        }
        model.put("client", client);

        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        model.put("job", (job));
        model.put("offerItem", (offer));
        model.put("castList", (castList));
        model.put("castRecommendList", (castRecommendList));
        model.put("counts", (counts));
        model.put("isLogin", this.isLogin());

        return model;
    }

    @RequestMapping(value = "/sns/label", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ResponseEntity<BaseResponseDto> getSnsLabel(@RequestParam String profileCode) throws Exception {
        CastSnsLabelDto snsLabel = databaseService.getSnsLabel(profileCode);
        return ok.response(snsLabel);
    }

    private String authenticationError(WebRequest request, SessionStatus status, HttpSession session){
        status.setComplete();
        request.removeAttribute("auth", WebRequest.SCOPE_SESSION);
        session.invalidate();
        return "/client/login-form";
    }


    /**
	 * Clientログイン判定
	 *
	 * @return
	 */
	private boolean isLogin() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		} else {
			return false;
		}
	}

    //Allianceログイン判定
    private boolean isAllianceLogin() {
        String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            return true;
        }else{
            return false;
        }
    }

    @GetMapping("payment-value")
    public Map<String, Object> getPaymentValue() {
        Map<String, Object> result = new HashMap<>();

        result.put("apiUrl", eScottApiUrl);
        result.put("tokenCode", eScottTokenCode);

        return result;
    }
}
