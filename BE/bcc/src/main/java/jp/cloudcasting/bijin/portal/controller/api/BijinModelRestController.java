package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseAccessToken;
import jp.cloudcasting.bijin.common.enums.message.CancelStatus;
import jp.cloudcasting.bijin.common.enums.message.OfferStatus;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.enterprise.*;
import jp.cloudcasting.bijin.common.service.AuthenticationCommon;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.MailToSendService;
import jp.cloudcasting.bijin.common.service.facebook.FacebookService;
import jp.cloudcasting.bijin.common.service.instagram.InstagramApiService;
import jp.cloudcasting.bijin.common.service.twitter.TwitterService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.model.CastPaymentStatementMonthLightDto;
import jp.cloudcasting.bijin.portal.dto.model.InstagramDetailDto;
import jp.cloudcasting.bijin.portal.dto.model.ModelMessageSearchDto;
import jp.cloudcasting.bijin.portal.dto.model.PaymentDetailDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseNotificationSettingDto;
import jp.cloudcasting.bijin.portal.exception.InvalidRequestException;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.form.model.InstagramSettingForm;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.*;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseCastRecommendService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.service.enterprise.OpenProviderService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.error.ErrorCode;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

@RestController
@RequestMapping("cast/api")
@Secured({Constants.User.Role.MODEL})
@Transactional(readOnly = true)
@Slf4j
public class BijinModelRestController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BijinModelRestController.class);

    private static String[] IMAGE_NAMES = {"picture1", "picture2"};
    private static String[] ENTRY_MOVIE_NAME = {"movie"};
    private static String[] IMAGE_NAMES2 = {"img"};
    private static String[] IMAGE_NAMES3 = {"bmsImageHash1", "image2", "image3", "image4"};
    private static String[] IMAGE_NAMES4 = {"identification1", "identification2", "identification3", "identification4"};
    private static String IMAGE_UPLOAD_DIRECTORY = "subscriber";
    private static String IMAGE_UPLOAD_DIRECTORY2 = "message";
    private static String IMAGE_UPLOAD_DIRECTORY3 = "model";
    private static String SPECIAL_AGENCY_CODE = "GHHm";
    private static Long KODANSHA_CLIENT_ID = 51110l;

    // message
    private static String[] COMMON_MESSAGE_IMAGE_NAMES = {"attached"};
    private static String COMMON_MESSAGE_UPLOAD_DIRECTORY = "common-message";

    @Autowired
    BmsWrapperService bmsWrapperService;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    MailerService mailerService;

    @Autowired
    MailMessageService mailMessageService;

    @Autowired
    FileService fileService;

    @Autowired
    TwitterService twitterService;

    @Autowired
    FacebookService facebookService;

    @Autowired
    InstagramApiService instagramApiService;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    AdminPaymentRecordRepository adminPaymentRecordRepository;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    EnterpriseAccessTokensRepository enterpriseAccessTokensRepository;

    @Autowired
    MessageRepository messageRepository;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    ModelForCastRepository modelForCastRepository;

    @Autowired
    CastGenreRelationRepository castGenreRelationRepository;

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    OfferForCastRepository offerForCastRepository;

    @Autowired
    JobForCastRepository jobForCastRepository;

    @Autowired
    EnterpriseJobForCastRepository enterpriseJobForCastRepository;

    @Autowired
    EnterpriseCastRecommendService enterpriseCastRecommendService;
    @Autowired
    OpenProviderService opService;

    @Autowired
    AutoMessageOfferService autoMessageOfferService;

    @Autowired
    UserService userService;

    @Autowired
    MailToSendService mailToSendService;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    PopupNotificationService popupNotificationService;

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    CciProperties cciProperties;


    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Autowired
    AuthenticationCommon authCommonService;

    @Autowired
    OperationDetailService operationDetailService;

    ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * 案件一覧ページ取得
     *
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return 案件一覧
     */
    @RequestMapping(value = "/job/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<CastJobListNewDto> getJobsForModelPage(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam String[] searchGenreColumn,
            @RequestParam String[] searchRegionColumn,
            @RequestParam Integer searchType,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthModelDto auth) {
        List<String> searchGenreList = Arrays.asList(searchGenreColumn);
        List<String> searchRegionList = Arrays.asList(searchRegionColumn);
        boolean hasTaxCode = invoiceService.checkTaxCode(auth.getUserId());
        int castFeeRatio = auth.getCastFeeRatio();
        boolean inProduction = auth.isInProduction();
        return databaseService.getJobsForModelPage(auth.getProfileCode(), auth.getUserId(), pageNumber, pageSize, searchGenreList, searchRegionList, searchType, sortColumn.orElse(null), order.orElse(null), hasTaxCode, castFeeRatio, inProduction);
    }

    /**
     * 応募画面→確認画面の遷移時に入力された値をバリデーションチェック
     *
     * @param subscriber
     * @param errResult
     * @return Object
     */
    @RequestMapping(value = "job-input", method = RequestMethod.POST)
    public Object checkSubscriber(
            @RequestBody @Valid CheckSubscriberForm subscriber,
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
     * 応募者登録
     *
     * @param subscriber 応募者フォーム
     * @return 登録済クライアント
     * @throws MessagingException
     **/
    @RequestMapping(value = "/subscriber", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SubscriberV2Dto addSubscriber(
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("moviefile") List<MultipartFile> moviefile,
            @RequestPart("subscriber") @Valid CreateSubscriberForm subscriber,
            @ModelAttribute("auth") AuthModelDto auth) throws IOException, MessagingException {
        subscriber.setJob(databaseService.getJob(subscriber.getJobId()));
        subscriber.setProfileCode(auth.getProfileCode());
        subscriber.setImagePath(auth.getImagePath());
        subscriber.setModelId(auth.getUserId());
        subscriber.setCastServiceCommission(databaseService.calcCastServiceCommission(subscriber.getJob().getAppearanceFee(), 0, true, subscriber.getJob().getRegisterDatetime()));
        subscriber.setIsNotified(false);
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, subscriber);
        final HashMap<String, MultipartFile> uploadMovieList = fileService.compileUploadListAndUpdateForm(moviefile, ENTRY_MOVIE_NAME, subscriber);
        SubscriberV2Dto dto = databaseService.addSubscriber(subscriber);
        final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(dto.getId()) + "/";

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
                mailerService.sendMail(email, title, mailMessageService.subscriberRegisterJobMessage(subscriber, auth.getCastFeeRatio(), auth.isInProduction()));
            }
        } else {
            SubscriberVideoConverter videoConverter = new SubscriberVideoConverter("VideoConvert for " + subscriber.getMovie(), directory + subscriber.getMovie(), subscriber, dto.getId(), auth.getCastFeeRatio(), auth.isInProduction(), awsBucketName, fileService);
            applicationContext.getAutowireCapableBeanFactory().autowireBean(videoConverter);
            executor.submit(videoConverter);
        }

        return dto;
    }

    /**
     * 履歴一覧ページ取得
     *
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return 応募者一覧
     */
    @RequestMapping(value = "/subscriber/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ModelJobHistoryDto> getJobsAppliedPages(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> jobType,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam byte searchType,
            @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.getJobsAppliedPages(auth.getUserId(), auth.getProfileCode(), pageNumber, pageSize, jobType.orElse(null), searchColumn.orElse(null)
                , searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null), searchType);
    }

    @RequestMapping(value = "/payment-history/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<CastPaymentStatementMonthLightDto> getPaymentHistoryPages(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam Optional<String> jobType,
            @RequestParam Optional<String> searchColumn,
            @RequestParam Optional<String> searchValue,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @RequestParam byte searchType,
            @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.getPaymentHistoryPages(auth.getUserId(), auth.getProfileCode(), pageNumber, pageSize, jobType.orElse(null), searchColumn.orElse(null)
                , searchValue.orElse(null), sortColumn.orElse(null), order.orElse(null), searchType);
    }

    /**
     * メッセージ一覧ページ取得(軽量版)
     *
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return メッセージ一覧
     */
    @RequestMapping(value = "/message-light/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    public Page<ModelMessageSearchDto> getMessageOverviewListPageForModelLight(
            @PathVariable int pageNumber,
            @PathVariable int pageSize,
            @RequestParam byte searchType,
            @RequestParam Optional<String> sortColumn,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.getAllMessageModelLight(auth.getUserId(), auth.getProfileCode(), pageNumber, Constants.View.SIZE_PER_PAGE, searchType, sortColumn.orElse(null), order.orElse(null));
    }

    /**
     * メッセージ詳細
     *
     * @param id 応募者ID
     */
    @RequestMapping(value = "/message/detail/{id}/{jobType}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody
    List<MessageDto> getMessageDetails(@PathVariable Long id, @PathVariable long jobType) {
        if (jobType == 0) {
            return databaseService.getMessageExchange(id, Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID);
        } else {
            return databaseService.getOfferMessageExchange(id, Constants.Common.AccountType.SUBSCRIBER_ACCOUNT_ID);
        }
    }

    /**
     * Auth情報取得
     */
    @RequestMapping(value = "/auth", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody
    AuthModelDto getCastAuth(@ModelAttribute("auth") AuthModelDto auth) {
        ModelItemsCountDto listNum = databaseService.findNumbersOfModel(auth.getProfileCode(), auth.getUserId());
        auth.setItemCount(listNum);
        return auth;
    }

    @RequestMapping(value = "message", method = RequestMethod.GET)
    public Map<String,Object> listMessages(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        Map<String,Object> map = new HashMap<>();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<ModelMessageSearchDto> page = databaseService.getAllMessageModelLight(auth.getUserId(),auth.getProfileCode(), 0, Constants.View.SIZE_PER_PAGE, (byte)1, null, null);
        map.put("page", jsonObjectHelper.generate(page));
        map.put("auth", jsonObjectHelper.generate(auth));

        // プロダクション/エージェンシー所属の場合、リンクの名前を出すのに必要
        ModelForCast cast = modelForCastRepository.findOneById(auth.getUserId());
        if (Objects.nonNull(cast.getAgencyCode())) {

            if (Objects.nonNull(cast.getOrganizerId())) {
                ClientSimple client = databaseService.getClientSimpleByAgencyCode(cast.getAgencyCode());
                map.put("client", client);
                map.put("enterpriseUserId", client.getId());
            } else {
                ClientSimple agent = databaseService.getClientSimpleAgentByAgencyCode(cast.getAgencyCode());
                if (Objects.nonNull(agent)) {
                    map.put("client", agent);
                    map.put("enterpriseUserId", agent.getId());
                }
            }
        }
        map.put("castUserId", auth.getUserId());

        return map;
    }
    @RequestMapping(value = "message/job/{subscriberId}", method = RequestMethod.GET)
    public Map<String,Object> getMessageExchange(@PathVariable long subscriberId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                     WebRequest request, SessionStatus status, HttpSession session) {
        Map<String, Object> map = new HashMap<>();
        setItemCount(auth);

        MessageListDto dto = new MessageListDto(databaseService.getSubscriber(subscriberId));
        int countCancel = jobCancelService.countCancelAllByCast(auth.getUserId(), dto.getJobId());
        if (countCancel > 0) {
            dto.setSubscriberStatus(CancelStatus.CANCEL_DESIGNATION.getTypeNumber());
        }

        if (!auth.getProfileCode().equals(dto.getProfileCode())) {
            authenticationError(request, status, session);
            map.put("error", true);
            map.put("redirect", "/cast/login-form");
            return map;
        }

        map.put("jobDetailLink", jsonObjectHelper.generate("/cast/job/" + BigIntObfuscator.obfuscateForJobId(dto.getJobId(), Constants.Job.Jobtype.SUBSCRIBE)));
        map.put("jobName", jsonObjectHelper.generate(dto.getJobName()));
        map.put("jobType", Constants.Job.Jobtype.SUBSCRIBE);

        map.put("messages", jsonObjectHelper.generate(dto));
        map.put("auth", jsonObjectHelper.generate(auth));
        return map;
    }

    @RequestMapping(value = "/message/offer/{offerId}", method = RequestMethod.GET)
    public Map<String,Object> getOfferMessagePage(Model model,@PathVariable Long offerId, @ModelAttribute("auth") AuthModelDto auth,
                                      WebRequest request, SessionStatus status, HttpSession session) {
        Map<String, Object> map = new HashMap<>();

        MessageListDto dto = new MessageListDto(databaseService.getOffer(offerId));
        int countCancel = jobCancelService.countCancelAllByCast(auth.getUserId(), dto.getJobId());
        if (countCancel > 0) {
            dto.setSubscriberStatus(CancelStatus.CANCEL_NOMINATION.getTypeNumber());
        }

        if (!auth.getProfileCode().equals(dto.getProfileCode())) {
            authenticationError(request, status, session);
            map.put("error", true);
            map.put("redirect", "/cast/login-form");
            return map;
        }

        setItemCount(auth);

       map.put("jobDetailLink", jsonObjectHelper.generate("/cast/offer/" + BigIntObfuscator.obfuscate(offerId)));
       map.put("jobName", jsonObjectHelper.generate(dto.getJobName()));
       map.put("jobType", Constants.Job.Jobtype.OFFER);

       map.put("messages", jsonObjectHelper.generate(dto));
       map.put("auth", jsonObjectHelper.generate(auth));
        return map;
    }


    /**
     * メッセージ登録
     *
     * @param message メッセージフォーム
     * @return 登録済メッセージ
     * @throws MessagingException
     */
    @RequestMapping(value = "/message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageDto registerMessage(@RequestPart("message") @Valid CreateMessageForm message, @RequestPart("file") List<MultipartFile> files, @ModelAttribute("auth") AuthModelDto auth) throws IOException, MessagingException {
        // Can not send message when job is cancel
        jobCancelService.checkJobCancel(message.getJobId(), message.getModelId(), (byte) 0, false);

        Subscriber subscriber = databaseService.getSubscriber(message.getSenderId());

        //clientがallianceかどうか判定
        String subdomain = "";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = subscriber.getJob().getClient().getUser().getAllianceId();
        if (allianceId != null) {
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if (clientAlliance.isPresent()) {
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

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
                        "【新着メッセージ】" + subscriber.getNickname() + "さんからメッセージが届きました ｜  " + subscriber.getJob().getJobName() + " ｜ https://cloudcasting.jp/enterprise/create-offer"
                );
            }
            //設定がLINE通知のみならメール送信しないようにする。
            isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
        }

        String mailTitle = "新着メッセージ｜クラウドキャスティング｜キャストから新しいメッセージを受信しました";

        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
                mailerService.sendMail(subscriber.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromCastAllianceMessage(subscriber.getJob().getClient().getUser().getName(),
                                subscriber.getNickname(),
                                subdomain,
                                helpEmail,
                                allianceName
                        ));
            } else if (typeId == 8) {
                mailerService.sendMail(subscriber.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromCastAgentMessage(subscriber.getJob().getClient().getUser().getName(),
                                subscriber.getNickname()
                        ));
            } else if (typeId == 3) {
                mailerService.sendMail(subscriber.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromCastProductionMessage(subscriber.getJob().getClient().getUser().getName(),
                                subscriber.getNickname()
                        ));
            } else {
                mailerService.sendMail(subscriber.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveJobMessageFromCastClientMessage(subscriber.getJob().getClient().getUser().getName(),
                                subscriber.getNickname()
                        ));
            }
        }

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
        MessageDto dto = databaseService.sendToClient(message);
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        databaseService.saveResponseTime(auth.getUserId(), (byte) 0, message.getSubscriberId(), dto.getId());

        return dto;
    }

    /**
     * 指名案件　拒否情報追加
     *
     * @param form 拒否情報
     * @return true/false
     */
    @RequestMapping(value = "/offer/reject", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public Map<String, Object> addOfferReject(@RequestPart("form") @Valid AddOfferRejectForm form, @ModelAttribute("auth") AuthModelDto auth) throws IOException {

        boolean result = databaseService.addOfferReject(form, auth.getUserId());
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("result", result);

        return responseData;
    }

    /**
     * オファーステータス変更
     *
     * @param id     オファーID
     * @param status オファーステータス
     * @return 登録済オファー
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public OfferDto changeOfferStatusByModel(@PathVariable long id, @RequestParam("status") byte status, @ModelAttribute("auth") AuthModelDto auth) throws MessagingException {
        Offer offer = databaseService.getOffer(id);

        //clientがallianceかどうか判定
        String subdomain = "";
        String allianceName = "";
        String helpEmail = "";
        Long allianceId = offer.getUserBySubmitterId().getAllianceId();
        if (allianceId != null) {
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if (clientAlliance.isPresent()) {
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = false;
        // 「承認」「否認」の時のみメールを送信する。
        if (status == 8 || status == 2 || status == 3)
            isSendEmailToClient = true;

        //clientがagency(プロダクションorエージェント)か判別に使用。
        String agencyCode = offer.getJob().getClient().getAgencyCode();
        byte typeId = offer.getJob().getClient().getUser().getTypeId();

        //キャストによりオファーが承諾/否認されたときのみLINE通知を行う。
        if (status == 8 || status == 2 || status == 3) {
            String lineTitle = status == 8 ? "【成立】指名オファーをキャストが承諾しました ｜ " : "【不成立】指名オファーをキャストが断りました ｜ ";

            //agencyならLINE通知
            if (typeId == 3 || typeId == 8) {
                EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(offer.getJob().getClient().getUserId(), agencyCode);
                // LINE Notify
                EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(offer.getJob().getClient().getUserId());
                if (Objects.nonNull(accessToken)) {
                    lineNotify.callEvent(
                            accessToken.getLine(),
                            lineTitle + offer.getJob().getJobName() + " ｜ https://cloudcasting.jp/enterprise/create-offer"
                    );
                }
                //設定がLINE通知のみならメール送信しないようにする。
                isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
            }
        }

        String mailTitle = "";
        switch (status) {
            case (byte) 8:
                mailTitle = "成立｜クラウドキャスティング｜指名オファーをキャストが承諾しました";
                break;
            case (byte) 2:
            case (byte) 3:
                mailTitle = "不成立｜クラウドキャスティング｜指名オファーをキャストが断りました";
                break;
        }

        //設定時のみクライアントにメールを送信する。
        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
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
            } else if (typeId == 8) {
                // Agentの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.changeOfferStatusByModelAgentMessage(offer.getJob().getClient().getUser().getName(),
                                offer.getJob().getJobName(),
                                offer.getJob().getId(),
                                status
                        ));
            } else if (typeId == 3) {
                // プロダクションの場合
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.changeOfferStatusByModelProductionMessage(offer.getJob().getClient().getUser().getName(),
                                offer.getJob().getJobName(),
                                offer.getJob().getId(),
                                status
                        ));
            } else {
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
        Message fromSystemToClient = new Message(
                offer,
                0,
                (byte) -1,
                new Date(),
                0,
                (byte) -1,
                this.getSystemMessageToClientByStatus(status),
                Constants.Message.ReadFlg.NOT_READ,
                null,
                (byte) 1,
                null,
                null
        );
        databaseService.saveMessage(fromSystemToClient);

        if (status == (byte) 7 || status == (byte) 3) {
            /* システムからのステータス変更通知（キャスト宛） */
             Message  fromSystemToCast = new Message(
                    offer,
                    0,
                    (byte) -1,
                    new Date(),
                    0,
                    (byte) -1,
                    this.getSystemMessageToCastByStatus(status),
                    Constants.Message.ReadFlg.NOT_READ,
                    null,
                    (byte) 2,
                    null,
                    null
            );
            databaseService.saveMessage(fromSystemToCast);
        }

        if (status == Constants.AutoMessageOfferStatus.CONSIDER || status == Constants.AutoMessageOfferStatus.ACCEPT || status == Constants.AutoMessageOfferStatus.REFUSE) {
            autoMessageOfferService.sendAutoMessageOffer(null, offer, status);

            mailToSendService.sendMailNotification(offer, status, true, true);
        }

    	return databaseService.changeOfferStatus(id, status, null);
    }

    /**
     * オファーメッセージ詳細
     *
     * @param id オファーID
     */
    @RequestMapping(value = "/offer-message/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody
    List<MessageDto> getOfferMessageDetails(@PathVariable Long id) {
        Offer offer = databaseService.getOffer(id);
        return databaseService.getOfferMessageExchange(id, offer.getUserByReceiverId().getTypeId());
    }

    /**
     * オファーメッセージ登録
     *
     * @param message オファーメッセージフォーム
     * @return 登録済オファーメッセージ
     * @throws MessagingException
     */
    @RequestMapping(value = "/offer-message", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public MessageDto registerOfferMessageForModel(@RequestPart("message") @Valid CreateMessageForm message, @ModelAttribute("auth") AuthModelDto auth, @RequestPart("file") List<MultipartFile> files) throws IOException, MessagingException {
        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES2, message);
        MessageDto dto = databaseService.sendOfferMessageToClient(message);
        final String directory = IMAGE_UPLOAD_DIRECTORY2 + "/" + String.valueOf(dto.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }

        //TODO: メール送りたいですが、文章がまだ来てない
        databaseService.saveResponseTime(auth.getUserId(), (byte) 1, message.getOfferId(), dto.getId());

        //clientがallianceかどうか判定
        String subdomain = "";
        String allianceName = "";
        String helpEmail = "";
        Offer offer = databaseService.getOffer(message.getOfferId());
        Long allianceId = offer.getUserBySubmitterId().getAllianceId();
        if (allianceId != null) {
            Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
            if (clientAlliance.isPresent()) {
                subdomain = clientAlliance.get().getSubdomain();
                allianceName = clientAlliance.get().getName();
                helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
            }
        }

        boolean isSendEmailToClient = true;
        //clientがagency(プロダクションorエージェント)か判別する。
        String agencyCode = offer.getJob().getClient().getAgencyCode();
        byte typeId = offer.getJob().getClient().getUser().getTypeId();
        //agencyならLINE通知
        if (typeId == 3 || typeId == 8) {
            EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(offer.getJob().getClient().getUserId(), agencyCode);
            // LINE Notify
            EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(offer.getJob().getClient().getUserId());
            if (Objects.nonNull(accessToken)) {
                lineNotify.callEvent(
                        accessToken.getLine(),
                        "【新着メッセージ】" + auth.getNickname() + "さんからメッセージが届きました ｜  " + offer.getJob().getJobName() + " ｜ https://cloudcasting.jp/enterprise/create-offer"
                );
            }
            //設定がLINE通知のみならメール送信しないようにする。
            isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
        }

        String mailTitle = "新着メッセージ｜クラウドキャスティング｜キャストから新しいメッセージを受信しました";

        if (isSendEmailToClient) {
            if (StringUtils.isNotEmpty(subdomain)) {
                // Allianceの場合の処理
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveOfferMessageFromCastAllianceMessage(offer.getJob().getClient().getUser().getName(),
                                auth.getNickname(),
                                subdomain,
                                helpEmail,
                                allianceName
                        ));
            } else if (typeId == 8) {
                // エージェントの場合の処理
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveOfferMessageFromCastAgentMessage(offer.getJob().getClient().getUser().getName(),
                                auth.getNickname()
                        ));
            } else if (typeId == 3) {
                // プロダクションの場合の処理
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveOfferMessageFromCastProductionMessage(offer.getJob().getClient().getUser().getName(),
                                auth.getNickname()
                        ));
            } else {
                // クライアントの場合の処理
                mailerService.sendMail(offer.getJob().getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.recieveOfferMessageFromCastClientMessage(offer.getJob().getClient().getUser().getName(),
                                auth.getNickname()
                        ));
            }
        }

        return dto;
    }

    /**
     * 完了報告登録
     */
    @RequestMapping(value = "/report", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ReportDto registerReposrt(
            @RequestBody CreateReportForm form,
            @ModelAttribute("auth") AuthModelDto auth) {
        // Can not report complete when job cancel
        Long jobId = BigIntObfuscator.deobfuscate(form.getJobId());
        jobCancelService.checkJobCancel(jobId, auth.getUserId(), (byte) 2, false);

        return databaseService.createReport(form, auth.getProfileCode());
    }

    /**
     * プロフィール情報を更新
     */
    @RequestMapping(value = "profile", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ModelProfileDto inputProfile(
            @RequestBody EditModelProfileForm form,
            @ModelAttribute("auth") AuthModelDto auth) {
        form.setId(auth.getUserId());
        ModelProfileDto dto = databaseService.editCast(form);
        if(Objects.nonNull(form.getSubProfileForm())){
            userService.validateFamilyInformation(form.getBirthdate().getTime(), form.getAddress1(), form.getAddress2(), form.getSubProfileForm().getProtectorAddress());
        }else{
            userService.validateFamilyInformation(form.getAddress1(), form.getAddress2());
        }

        auth.setNickname(dto.getName());
        auth.setLastname(dto.getLastName());
        auth.setFirstname(dto.getFirstName());
        auth.setTel(dto.getTel());
        auth.setZipcode(dto.getZip());
        auth.setAddress(dto.getAddress1() + dto.getAddress2());
        auth.setHeight(dto.getHeight());
        authCommonService.setAuthentication(auth);

        return dto;
    }

    /**
     * New edit method of cast profile
     * @param form
     * @param auth
     * @return ModelProfileDto
     */
    @RequestMapping(value = "profile/edit", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ModelProfileDto editProfile(
            @RequestBody EditModelProfileForm form,
            @ModelAttribute("auth") AuthModelDto auth) {
        form.setId(auth.getUserId());
        ModelProfileDto dto = databaseService.editCast(form);
        auth.setNickname(dto.getName());
        auth.setLastname(dto.getLastName());
        auth.setFirstname(dto.getFirstName());
        auth.setTel(dto.getTel());
        auth.setZipcode(dto.getZip());
        auth.setAddress(dto.getAddress1() + dto.getAddress2());
        auth.setHeight(dto.getHeight());
        authCommonService.setAuthentication(auth);

        return dto;
    }

    /**
     * プロフィール画像を更新
     */
    @RequestMapping(value = "/profile/image", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean inputProfileImage(
            @RequestPart("form") SaveProfileImageForm form,
            @RequestPart("file") List<MultipartFile> files,
            @RequestPart("fileFullSize") List<MultipartFile> fileFullSizes,
            @ModelAttribute("auth") AuthModelDto auth) throws IOException {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(fileFullSizes, IMAGE_NAMES3, form);
        final HashMap<String, MultipartFile> uploadListIcon = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES3, form);
        ModelProfileDto dto = databaseService.updateProfileImage(form, auth.getUserId());
        final String directory = IMAGE_UPLOAD_DIRECTORY3 + "/" + String.valueOf(auth.getUserId()) + "/";

        for (String key : uploadListIcon.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadListIcon.get(key), directory + "smallImage/" + key);
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
        }
        auth.setImagePath(dto.getBmsImageHash1());

        return true;
    }

    /**
     * メール更新
     *
     * @return ModelProfileDto
     */
    @RequestMapping(value = "/email/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ModelProfileDto emailUpdate(@PathVariable Long id, @RequestParam("email") String email, @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.changeModelEmail(auth.getUserId(), email);
    }

    /**
     * YouTube URLの更新
     *
     * @return ModelProfileDto
     */
    @RequestMapping(value = "/movie/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ModelProfileDto updateMovie(@PathVariable Long id, @RequestParam("youtubeUrl") String youtubeUrl, @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.changeMovieUrl(auth.getUserId(), youtubeUrl);
    }

    /**
     * 退会申請
     *
     * @return boolean
     */
    @RequestMapping(value = "/invalid/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public UserDto invalidCastAccount(@PathVariable Long id) {
        return databaseService.userDelete(id);
    }

    /**
     * 口座情報の有無を確認
     */
    @RequestMapping(value = "/has_bank", method = RequestMethod.GET)
    public Map.Entry<String, Boolean> hasBank(@ModelAttribute("auth") AuthModelDto auth) throws IOException {
        Boolean result = databaseService.hasBankAccountById(auth.getUserId());
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * twitter認証処理
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/twitter/signin", method = RequestMethod.GET)
    public void twitterSignIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        twitterService.signIn(request, response);
    }

    /**
     * twitter認証解除
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/twitter/signout", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ModelProfileDto twitterSignOut(@ModelAttribute("auth") AuthModelDto auth) {
        return twitterService.signOut(auth.getUserId());
    }

    /**
     * facebook認証処理
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/facebook/signin", method = RequestMethod.GET)
    public void facebookSignIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        facebookService.signIn(request, response);
    }

    /**
     * instagram認証処理
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/instagram/signin", method = RequestMethod.GET)
    public void instagramSignIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        instagramApiService.signIn(request, response);
    }

    /**
     * 通報
     *
     * @return ModelViolationReportDto
     */
    @RequestMapping(value = "/report/violation/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public ModelViolationReportDto saveViolation(@PathVariable long id, @RequestBody @Valid ViolationForm form, @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.saveViolation(form, id);
    }

    /*
     * LINE通知API利用する上で認証ページへのリダイレクト
     */
    @RequestMapping(value = "/line", method = RequestMethod.GET)
    public boolean sendLineAuthentication(HttpServletResponse response, @ModelAttribute("auth") AuthModelDto auth) throws IOException {
        return lineNotify.getCode(response, auth.getUserId());
    }

    // hblab add delete line 29/04/2021
    @RequestMapping(value = "/line/delete", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public boolean deleteLineAuthentication(@ModelAttribute("auth") AuthModelDto auth, @RequestPart("snsLine") @Valid SnsLight snsLight) throws IOException {
        databaseService.updateSnsLine(snsLight.getModelId());
        return lineNotify.deleteCode(snsLight);
    }

    /*
     * パスワード変更
     */
    @RequestMapping(value = "password", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ModelProfileDto changePassword(@RequestParam("password") String password, @ModelAttribute("auth") AuthModelDto auth) throws IOException {
        return databaseService.changePassword(auth.getUserId(), password);
    }

    /*
     * ブログURL更新
     */
    @RequestMapping(value = "blog", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public ModelProfileDto updateBlogUrl(@RequestParam("blogUrl") String blogUrl, @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.updateBlogUrl(auth.getUserId(), blogUrl);
    }

    /**
     * 明細書一覧ページ取得
     *
     * @param pageNumber ページ番号 (0開始)
     * @param pageSize   ページあたりのアイテム数
     * @return 明細書一覧
     */
    @RequestMapping(value = "/payment/list/{pageNumber}/{pageSize}", method = RequestMethod.GET)
    @Transactional
    public Page<PaymentDetailDto> getPaymentListPage(
            @PathVariable int pageNumber,
            @RequestParam Optional<String> order,
            @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.getPaymentListPage(auth.getUserId(), auth.getProfileCode(), pageNumber, Constants.View.SIZE_PER_PAGE, "month", order.orElse(null));
    }

    /*
     * instagram設定
     */
    @RequestMapping(value = "/instagram/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public InstagramDetailDto settingInstagram(@PathVariable long id, @RequestBody InstagramSettingForm form, @ModelAttribute("auth") AuthModelDto auth) {
        return instagramApiService.settingData(form, id);
    }

    /*
     * popup非表示フラグ更新
     */
    @RequestMapping(value = "/popup/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public Boolean updatePopupFlag(@PathVariable long id, @RequestParam("status") boolean status, @ModelAttribute("auth") AuthModelDto auth) {
        return databaseService.updatePopupFlag(id, status);
    }

    /*
     * 増額申請のキャストステータス更新
     */
    @RequestMapping(value = "/acknowledgment/{id}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public Boolean updateAcknowledgmentFlag(@PathVariable long id, @RequestParam("status") byte status, @ModelAttribute("auth") AuthModelDto auth) throws MessagingException {
        boolean result = databaseService.updateAcknowledgmentFlag(id, status);
        if (!result)
            return result;

        boolean isSendEmailToClient = true;

        //clientがagency(プロダクションorエージェント)か判別する。
        Message message = messageRepository.findById(id).orElse(null);
        Job job = message.getSubscriber() != null ? message.getSubscriber().getJob() : message.getOffer().getJob();
        String agencyCode = job.getClient().getAgencyCode();
        byte typeId = job.getClient().getUser().getTypeId();

        //agencyならLINE通知
        if (typeId == 3 || typeId == 8) {
            String lineTitle = status == 1 ? "【増額承諾】増額申請をキャストが承諾しました｜ " : "【増額不成立】増額申請をキャストが拒否しました｜ ";
            EnterpriseNotificationSettingDto enterprise = enterpriseDatabaseService.getNotification(job.getClient().getUserId(), agencyCode);
            // LINE Notify
            EnterpriseAccessToken accessToken = enterpriseAccessTokensRepository.findAccessTokenByClientId(job.getClient().getUserId());
            if (Objects.nonNull(accessToken)) {
                lineNotify.callEvent(
                        accessToken.getLine(),
                        lineTitle + job.getJobName() + " ｜ https://cloudcasting.jp/enterprise/create-offer"
                );
            }
            //設定がLINE通知のみならメール送信しないようにする。
            isSendEmailToClient = enterprise.getLineOnlyNotificationFlg() == 0;
        }

        // 通知メール
        if (isSendEmailToClient) {
            String mailTitle = status == 1 ? "増額承諾｜クラウドキャスティング｜増額申請をキャストが承諾しました" : "増額不成立｜クラウドキャスティング｜増額申請をキャストが拒否しました";

            //clientがallianceかどうか判定
            String subdomain = "";
            String allianceName = "";
            String helpEmail = "";
            Long allianceId = job.getClient().getUser().getAllianceId();
            if (allianceId != null) {
                Optional<Alliance> clientAlliance = allianceRepository.findById(allianceId);
                if (clientAlliance.isPresent()) {
                    subdomain = clientAlliance.get().getSubdomain();
                    allianceName = clientAlliance.get().getName();
                    helpEmail = allianceCustomRepository.findAllianceCustomBySubdomain(clientAlliance.get().getSubdomain()).getContactDestinationEmail();
                }
            }

            if (StringUtils.isNotEmpty(subdomain)) {
                // Allianceの場合
                mailerService.sendMail(job.getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.chageStatusByAllianceIncreaseRemunerationMessage(
                                job.getClient().getUser().getName(),
                                subdomain,
                                job.getJobName(),
                                job.getId(),
                                job.getJobType(),
                                helpEmail,
                                allianceName,
                                status
                        ));
            } else if (typeId == 8) {
                // Agentの場合
                mailerService.sendMail(job.getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.chageStatusByAgentIncreaseRemunerationMessage(
                                job.getClient().getUser().getName(),
                                job.getJobName(),
                                status
                        ));
            } else if (typeId == 3) {
                // プロダクションの場合
                mailerService.sendMail(job.getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.chageStatusByProductionIncreaseRemunerationMessage(
                                job.getClient().getUser().getName(),
                                job.getJobName(),
                                status
                        ));
            } else {
                // Clientの場合
                mailerService.sendMail(job.getClient().getUser().getEmail(),
                        mailTitle,
                        mailMessageService.chageStatusByClientIncreaseRemunerationMessage(
                                job.getClient().getUser().getName(),
                                job.getJobName(),
                                job.getId(),
                                job.getJobType(),
                                status
                        ));
            }
        }

        return true;
    }

    /**
     * 支払調書レコード有無判定
     *
     * @return Boolean
     * @throws IOException
     */
    @RequestMapping(value = "/payment/receipt", method = RequestMethod.GET)
    public Map.Entry<String, Boolean> countAdminPaymentRecord(@ModelAttribute("auth") AuthModelDto auth) throws IOException {
        Boolean result = false;
        Integer paymentRecordCount = adminPaymentRecordRepository.countPaymentRecord(auth.getProfileCode());
        if (paymentRecordCount != null && paymentRecordCount > 0) {
            result = true;
        }
        return new AbstractMap.SimpleEntry<>("result", result);
    }

    /**
     * プロダクションアイコン取得
     */
    @RequestMapping(value = "/production/icon", method = RequestMethod.GET)
    public ProductionLogoDto getProductionIcon(@ModelAttribute("auth") AuthModelDto auth) throws IOException {
        return databaseService.getProductionIcon(auth.getProductionId());
    }

    /**
     * Skill設定 登録・更新
     *
     * @param id 案件ID
     * @return 登録済案件
     * @throws MessagingException
     */
    @RequestMapping(value = "/skill/update", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public SkillDto editSkill(
            @RequestParam("encId") String encId,
            @RequestBody @Valid EditSkillForm form) throws IOException {
        return databaseService.editSkillData(form);
    }

    /**
     * Skill設定情報を削除
     *
     * @param id ID
     * @return 削除
     */
    @RequestMapping(value = "/skill/reject/{encId}", method = RequestMethod.PUT)
    @Transactional(readOnly = false)
    public SkillDto skillReject(@PathVariable String encId, @ModelAttribute("auth") AuthModelDto auth) { return databaseService.skillReject(encId); }

    /***********************************************************************
     * メッセージ
     ***********************************************************************/

    /**
     * 既読化
     *
     * @param messageIds
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/enterprise/message/read", method = RequestMethod.PATCH)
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
    @RequestMapping(value = "/enterprise/message/{senderId}/{receiverId}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public List<CommonMessage> registerCommonMessage(
            @PathVariable long senderId,
            @PathVariable long receiverId,
            @RequestPart("message") @Valid CreateEnterpriseMessageForm form,
            @RequestPart("file") List<MultipartFile> files,
            @ModelAttribute("auth") AuthModelDto auth,
            @RequestParam("filename") String filename
    ) throws MessagingException, IOException {

        form.setSenderUserId(senderId);
        form.setReceiverUserId(receiverId);

        LOGGER.info("=== register Message in Model ===");

        CommonMessage message = enterpriseDatabaseService.save(form);

        /*
        Model model = databaseService.getSubscriber(message.getReceiverUserId()).getModel();
        if (model.getSns() != null && model.getSns().getLineAccessToken() != null) {
            lineNotify.callEvent(model.getSns().getLineAccessToken(), MESSAGE_SEND);
        }

        mailerService.sendMail(databaseService.getSubscriber(message.getReceiverUserId()).getEmail(), "【クラウドキャスティング】新しいメッセージを受信しました", mailMessageService.getClientMessage(databaseService.getSubscriber(message.getReceiverUserId().getNickname(), databaseService.getClient(message.getSenderId()).getUser().getName()));
        */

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
     * 指定ステータスによってシステムからのメッセージを取得する。(クライアント宛て)
     *
     * @param status
     * @return
     */
    private String getSystemMessageToClientByStatus(byte status) {

        return OfferStatus.getSystemMessageToClientByOfferStatus(status);
    }

    /**
     * 指定ステータスによってシステムからのメッセージを取得する。(キャスト宛て)
     *
     * @param status
     * @return
     */
    private String getSystemMessageToCastByStatus(byte status) {
        return OfferStatus.getSystemMessageToCastByOfferStatus(status);
    }

    @RequestMapping(value = "/offer-type-list", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public List<OfferType> getListOfferType(@ModelAttribute("auth") AuthModelDto auth) {
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByStatus();
        return offerTypeList;
    }

    @RequestMapping(value = "/top", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public  Map<String, Object> getTopPage(@ModelAttribute("auth") AuthModelDto auth, HttpSession session, @ModelAttribute(value = "isConnectOP") Boolean isConnectOP) {
        session.setMaxInactiveInterval(60 * 60 * 24 * 7);
        Map<String, Object> map = new HashMap<>();
        if (auth.getUserId() == null)
            auth.setUserId((long) 0);

        setItemCount(auth);

        // モデル情報取得
        ModelForCast cast = modelForCastRepository.findOneById(auth.getUserId());
        map.put("self", cast);
        map.put("modelOne", jsonObjectHelper.generate(cast));

        // オーガナイザIDの取得
        Long organizerId = cast.getOrganizerId() == null ? 0 : cast.getOrganizerId();

        // お知らせ取得
        map.put("noticeOne", databaseService.getNoticeForModel(cast.getCurrentPrefecturesId()));

        // 指名案件取得
        List<OfferForCast> offerList = offerForCastRepository.findJobs(auth.getUserId());
        boolean hasTaxCode = invoiceService.checkTaxCode(auth.getUserId());
        int castFeeRatio = auth.getCastFeeRatio();
        boolean inProduction = auth.isInProduction();
        List<OfferForCastDto> offers = (offerList.size() > 0) ? offerList.stream().map(offer -> new OfferForCastDto(offer, hasTaxCode, cciProperties.isStartCCInvoice(offer.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
        map.put("offers", jsonObjectHelper.generate(offers));
        List<JobAlertDto> jobAlerts = databaseService.getJobAlerList(auth.getProfileCode(), auth.getUserId());
        map.put("jobAlerts", jsonObjectHelper.generate(jobAlerts));

        // 特殊設定を行うかどうかの分岐
        /* 講談社 */
        if (cast.getIsOpenProfile() == (byte) 0 && cast.getAgencyCode() != null && cast.getAgencyCode().equals(SPECIAL_AGENCY_CODE)) {

            // お知らせ取得
            Page<NoticeForEndUserDto> notices = databaseService.getNomalNoticesForCasts((byte) 2, 0, 3,
                    cast.getCurrentPrefecturesId());
            map.put("notices", notices);

            // 講談社agency取得
            Optional<Agency> agency = databaseService.getAgencyByCode(cast.getAgencyCode());
            if (agency.orElse(null) != null) {

                // 新着
                //List<JobsForModelDto> newJobs = databaseService.getNewArrivalJobsByClient(client.getUserId());
                List<JobsForCastDto> newJobs = databaseService.getNewArrivalJobsByClient(agency.get().getUserId(), hasTaxCode, castFeeRatio, inProduction);
                map.put("newJobs", newJobs);

            }
        } else {

            // 検索条件設定
            // ジャンル
            List<String> castGenreList = new ArrayList<String>();
            for (BigInteger genreId : castGenreRelationRepository.findCastGenreIdByUserId(auth.getUserId())) {
                castGenreList.add(genreId.toString());
            }
            map.put("castGenreList", jsonObjectHelper.generate(castGenreList));

            // エリア
            List<String> regionList = new ArrayList<String>();
            List<Integer> regionListInt = PrefectureHandler.getRegionListByPrefectureIds(cast.getWishWorkPrefectureId());
            if (Objects.nonNull(regionListInt)) {
                for (Integer region : regionListInt) {
                    regionList.add(region.toString());
                }
            }
            map.put("regionList", jsonObjectHelper.generate(regionList));

            // 新着
            List<JobForCast> casts;
            if (Objects.nonNull(cast.getAgencyCode()) && !"".equals(cast.getAgencyCode())) {
                if (organizerId != 0) {
                    casts = jobForCastRepository.getOrganizerNewArrivalJobsByAgencyCodeAndCastTag(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                } else {
                    casts = jobForCastRepository.getAgencyNewArrivalJobsByAgencyCodeAndCastTag(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                }
            } else {
                casts = jobForCastRepository.getNewArrivalJobsByCastTag(cast.getProfileCode(), auth.getUserId());
            }
            List<JobsForCastDto> newJobs = (casts.size() > 0) ? casts.stream().map(job -> new JobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            map.put("newJobs", newJobs);

            // 旧おすすめ
            List<JobForCast> recommendJobs = jobForCastRepository.findRecommendJob();

            List<JobsForCastDto> jobs = (recommendJobs.size() > 0) ? recommendJobs.stream().map(job -> new JobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            map.put("jobs", jsonObjectHelper.generate(jobs));

            // 一押し
            JobForCast pushJob = jobForCastRepository.findOnePressJob();
            if (Objects.nonNull(pushJob)) {
                JobsForCastDto jobOne = new JobsForCastDto(pushJob, hasTaxCode, cciProperties.isStartCCInvoice(pushJob.getWorkStartDatetime()), castFeeRatio, inProduction);
                map.put("jobOne", jsonObjectHelper.generate(jobOne));
            }

            // オススメ（旧）
//            List<JobsForModelDto> recommendations = databaseService.searchCastRecommendJobs(auth.getUserId(), auth.getProfileCode(), 5);
//            map.put("recommendations", recommendations);

            // 新着
            List<EnterpriseJobForCast> epCasts = null;
            if (Objects.nonNull(cast.getAgencyCode()) && !"".equals(cast.getAgencyCode())) {
                if (organizerId != 0) {
                    epCasts = enterpriseJobForCastRepository.getEnterpriseJobsForProduction(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                } else {
                    epCasts = enterpriseJobForCastRepository.getEnterpriseJobsForAgency(cast.getAgencyCode(), cast.getProfileCode());
                }
            }
            List<EnterpriseJobsForCastDto> newEpJobs = (epCasts != null && epCasts.size() > 0) ? epCasts.stream().map(job -> new EnterpriseJobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            map.put("newEpJobs", jsonObjectHelper.generate(newEpJobs));
        }

        if (isConnectOP != null && isConnectOP) {
            opService.setAuthenticationWhenLinkOP(auth);
        }
        map.put("auth", jsonObjectHelper.generate(auth));
        map.put("nickname", auth.getNickname());
        databaseService.updateLastLogin(auth.getUserId());
        return map;
        //return "model/top";
    }

    /**
     * マイページ
     */
    @RequestMapping(value = "mypage", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map<String, Object> getMypage(@ModelAttribute("auth") AuthModelDto auth, HttpSession session) {
        session.setMaxInactiveInterval(60 * 60 * 24 * 7);
        if (auth.getUserId() == null)
            auth.setUserId((long) 0);

        if (auth.getUserId() != (long) 0)
            databaseService.updateLastLogin(auth.getUserId());
        setItemCount(auth);

        Map<String, Object> model = new HashMap<>();

        jp.cloudcasting.bijin.common.entity.Model m = databaseService.getModel(auth.getUserId());
        ModelProfileDto modelOne = new ModelProfileDto(m);
        auth.setImagePath(modelOne.getBmsImageHash1());
        String youtubeUrl = modelOne.getYoutubeUrl();

        ProductionLogoDto logo = null;
        if (m.getOrganizerId() != null && m.getOrganizerId() > 0) {
            logo = databaseService.findProductionLogoByOrganizerId(m.getOrganizerId());
            if (logo != null) {
                modelOne.setLogo(logo);
            }
        }

        model.put("modelOne", modelOne);
        model.put("youtubeUrl", generateDisplayYoutube(youtubeUrl));
        model.put("auth", auth);

        // TODO取得
        List<TodoForCastDto> dto = databaseService.getTodoList(auth.getProfileCode(), auth.getUserId());
        if (dto != null && dto.size() > 5)
            dto = new ArrayList<TodoForCastDto>(dto.subList(0, 5));
        model.put("todos", dto);

        // HBLAB 20210219  change from getNormal to getALL
        Page<NoticeForEndUserDto> notices = databaseService.getAllNoticesForCasts((byte) 2, 0, 5, auth.getCurrentPrefecturesId());
        model.put("notices", notices);

        String profileCode = auth.getProfileCode();
        List<SkillDto> skill = databaseService.findByProfileCodeActive(profileCode);
        model.put("skill", skill);
        model.put("registCnt", skill.size());

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.put("skillGenre", skillGenreList);

        boolean hasBankAccount = databaseService.hasBankAccountById(auth.getUserId());
        model.put("hasBankAccount", hasBankAccount);

        return model;
    }

    /**
     * マイページ - プロフィールページ
     */
    @RequestMapping(value = "mypage/profile", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public Map<String, Object> getMypageProfile(@ModelAttribute("auth") AuthModelDto auth, HttpSession session) {
        session.setMaxInactiveInterval(60 * 60 * 24 * 7);
        if (auth.getUserId() == null) {
            auth.setUserId((long) 0);
        }

        if (auth.getUserId() != (long) 0) {
            databaseService.updateLastLogin(auth.getUserId());
        }
        setItemCount(auth);

        jp.cloudcasting.bijin.common.entity.Model m = databaseService.getModel(auth.getUserId());
        ModelProfileDto modelOne = new ModelProfileDto(m);
        auth.setImagePath(modelOne.getBmsImageHash1());

        ProductionLogoDto logo = null;
        if (m.getOrganizerId() != null && m.getOrganizerId() > 0) {
            logo = databaseService.findProductionLogoByOrganizerId(m.getOrganizerId());
            if (logo != null) {
                modelOne.setLogo(logo);
            }
        }

        Map<String, Object> model = new HashMap<>();

        model.put("modelOne", modelOne);
        List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(modelOne.getUserId());
        model.put("extendWebsites", extendWebsites);
        model.put("youtubeUrl", generateDisplayYoutube(modelOne.getYoutubeUrl()));
        model.put("auth", auth);

        String profileCode = auth.getProfileCode();
        List<SkillDto> skill = databaseService.findByProfileCodeActive(profileCode);
        model.put("skill", skill);
        model.put("registCnt", skill.size());

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.put("skillGenre", skillGenreList);

        return model;
    }

    /**
     * Youtube用のテンプレート変数を生成
     *
     * @param youtubeUrl
     * @return
     */
    private String generateDisplayYoutube(String youtubeUrl) {

        String youtubeId = null;

        if (youtubeUrl != null) {

            Pattern p = Pattern.compile("https?://youtu.be/(.*?)$");
            Matcher m = p.matcher(youtubeUrl);
            if (m.find()) {
                youtubeId = m.group(1);
            } else {
                p = Pattern.compile("https?://.*\\?v=(.*?)$");
                m = p.matcher(youtubeUrl);
                if (m.find()) {
                    youtubeId = m.group(1);
                }
            }
        }
        return youtubeId;
    }

    public void setItemCount(AuthModelDto auth) {
        ModelItemsCountDto listNum = databaseService.findNumbersOfModel(auth.getProfileCode(), auth.getUserId());
        auth.setItemCount(listNum);
    }

    private void authenticationError(WebRequest request, SessionStatus status, HttpSession session){
        status.setComplete();
        request.removeAttribute("auth", WebRequest.SCOPE_SESSION);
        session.invalidate();
    }

    @RequestMapping(value = "mail-magazine", method = RequestMethod.GET)
    public ResponseEntity<BaseResponseDto> getMailMagazine(@ModelAttribute("auth") AuthModelDto auth) {
        BaseResponseDto response;

        jp.cloudcasting.bijin.common.entity.Model model = databaseService.getModel(auth.getUserId());
        if (model != null) {
            response = new BaseResponseDto("Success", model.getMailMagazine());
            return ResponseEntity.ok(response);
        } else {
            response = new BaseResponseDto(404, "Model not found");
            return ResponseEntity.status(404).body(response);
        }
    }

    @RequestMapping(value = "mail-magazine", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public void editMailMagazine(@ModelAttribute("auth") AuthModelDto auth, @RequestParam Boolean mailMagazine) {
        modelRepository.updateMailMagazineByUserId(auth.getUserId(), mailMagazine);
    }


    @RequestMapping(value = "/operation_detail/{jobId}/{castId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public JobDateDTO getJobDate(@PathVariable long jobId, @PathVariable long castId) {
        return operationDetailService.getJobDate(jobId, castId);
    }


    /**
     * Handles GET requests for retrieving public popup notifications.
     *
     * Get popup in cast login
     * This endpoint returns a public popup notification if available.
     *
     * @return ResponseEntity containing the public popup notification if found, or an empty response if none exists.
     */
    @RequestMapping(value = "/popup_notification_public", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public ResponseEntity<PopupNotification> getPublicPopupNotification() {
        PopupNotification popupNotification = popupNotificationService.getPublicPopupNotification();
        return ResponseEntity.ok(popupNotification);
    }
}
