package jp.cloudcasting.bijin.portal.controller.web;


import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.exception.BCCBadRequestException;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.exception.BCCOverlapException;
import jp.cloudcasting.bijin.common.repository.ModelForCastRepository;
import jp.cloudcasting.bijin.common.service.IpAddressService;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.common.service.facebook.FacebookService;
import jp.cloudcasting.bijin.common.service.instagram.InstagramApiService;
import jp.cloudcasting.bijin.common.service.twitter.TwitterService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.ErrorMessages;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;
import jp.cloudcasting.bijin.portal.dto.model.*;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseCastRecommendService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.service.enterprise.OpenProviderService;
import jp.cloudcasting.bijin.portal.service.UserService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;

import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.entity.OperationDetailEntity;
import jp.cloudcasting.bijin.v2.service.CastPaymentService;
import jp.cloudcasting.bijin.v2.service.InvoiceService;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.OperationDetailService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.support.SessionStatus;


import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


/**
 * モデル画面 コントローラ
 */
@Controller
@RequestMapping("cast")
@Secured({Constants.User.Role.MODEL})
@Transactional(readOnly = true)
public class BijinModelController extends UserTypeController {
    private static String IMAGE_UPLOAD_DIRECTORY3 = "model";
    private static String[] IMAGE_NAMES3 = {"bmsImageHash1", "image2", "image3", "image4"};
    private static String SPECIAL_AGENCY_CODE = "GHHm";
    private static Long KODANSHA_CLIENT_ID = 51110l;
    private static String NO_OPEN_AGENCY = "Pa3Y";
    private static String CONTACT_DEFAULT_TITLE = "キャストお問い合わせフォーム｜モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
    private static String CONTACT_DEFAULT_DESCRIPTION = "キャストのお問い合わせフォームです。モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTINGキャスト登録・お仕事を受けたい方はこちらから。14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";

    public static final String TITLE_DEFAULT_VALUE = "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
    public static final String DISCRIPTION_DEFAULT_VALUE = "14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
    public static final String KEYWORD_DEFAULT_VALUE = "モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会,";
    public static final String URL_DEFAULT_VALUE = "https://cloudcasting.jp/cast/";
    public static final Byte DEFAULT_SEARCH_TYPE = 3;
    public static final String DEFAULT_JOB_TYPE = "0";
    public static final String DEFAULT_SELECT = "0";


    @Autowired
    JsonObjectHelper jsonObjectHelper;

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
    ModelForCastRepository modelForCastRepository;

    @Autowired
    OfferForCastRepository offerForCastRepository;

    @Autowired
    CastGenreRelationRepository castGenreRelationRepository;

    @Autowired
    JobForCastRepository jobForCastRepository;

    @Autowired
    EnterpriseJobForCastRepository enterpriseJobForCastRepository;

    @Autowired
    EnterpriseCastRecommendService enterpriseCastRecommendService;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    ClientSimpleRepository clientSimpleRepository;

    //HBLAB 20210222 Add modelLimitDtoRepository
    @Autowired
    ModelLimitDtoRepository modelLimitDtoRepository;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    ModelCreateOIDCRepository modelCreateOIDCRepository;

    @Autowired
    InvoiceService invoiceService;

    @Autowired
    HttpSession session;

    @Autowired
    IpAddressService ipAddressService;

    @Autowired
    CciProperties cciProperties;

    @Value("#{${oidc.oauth.agency-code}}")
    private HashMap<Integer, String> agencyCodeMap;

    @Value("#{${oidc.oauth.sytem-type}}")
    private HashMap<Integer, String> systemTypeMap;

    @Value("${oidc.oauth.withlab}")
    private int withlabId;

    @Value("${oidc.oauth.cocreco}")
    private int cocrecoId;

    @Value("${oidc.oauth.common}")
    private int commonId;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    @Autowired
    OpenProviderService opService;

    @Autowired
    UserService modelService;

    @Autowired
    CastPaymentService castPaymentService;

    @Autowired
    OperationDetailService operationDetailService;

    @Autowired
    JobCancelService jobCancelService;

    public BijinModelController() {
        super("cast");
    }

    /**
     * モデルログイン
     */
    @RequestMapping(value = "login-form")
    public String getLoginPage(Model model) {
//        return getLoginPath();
        //SEO
        model.addAttribute("titleValue","キャストログイン｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "キャストログイン");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "キャスト様のログインはこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"login-form");
        return "model/login/login_form";
    }

    /**
     * redirect to login page from withlab
     */
    @RequestMapping(value = "/withlab/login-form")
    public String getLoginPageFromWithLab(Model model) {
        //SEO
        model.addAttribute("titleValue","キャストログイン｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "キャストログイン");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "キャスト様のログインはこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"login-form");
        model.addAttribute("systemId", 171);
        return "model/login/login_form";
    }

    /**
     * redirect to login page from cocreco
     */
    @RequestMapping(value = "/cocreco/login-form")
    public String getLoginPageFromCocreco(Model model) {
        //SEO
        model.addAttribute("titleValue","キャストログイン｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "キャストログイン");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "キャスト様のログインはこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"login-form");
        model.addAttribute("systemId", 384);
        return "model/login/login_form";
    }

    /**
     * Register cast from withlab
     * @param systemConnID
     * @return
     */
    @RequestMapping(value = "public/oidc/register", method = RequestMethod.GET)
    public String registerByOP(@RequestParam(value = "conn_sys_id", required = false) Integer systemConnID) {
        String oauth2AuthenticationUrl = opService.getOauth2AuthenticationUrl(systemConnID, Constants.OpenProvider.PRE_REGISTER_REGISTRATION_ID);
        if (oauth2AuthenticationUrl == null) return "redirect:/cast/public/register";
        return "redirect:" + oauth2AuthenticationUrl;
    }

    /**
     * Login cast from withlab
     * @param systemConnID
     * @return
     */
    @RequestMapping(value = "public/oidc/login", method = RequestMethod.GET)
    public String loginByOP(@RequestParam(value = "conn_sys_id", required = false) Integer systemConnID) {
        String oauth2AuthenticationUrl = opService.getOauth2AuthenticationUrl(systemConnID, Constants.OpenProvider.PRE_LOGIN_REGISTRATION_ID);
        if (oauth2AuthenticationUrl == null) return "redirect:/cast/login-form";
        return "redirect:" + oauth2AuthenticationUrl;
    }

    @RequestMapping(method = RequestMethod.GET)
    public String root(Model model) {
        return "redirect:/cast/";
    }

    /**
     * TOP
     */
    @RequestMapping("top")
    public String getTopPage(Model model, @ModelAttribute("auth") AuthModelDto auth, HttpSession session, @ModelAttribute(value = "isConnectOP") Boolean isConnectOP) {
        session.setMaxInactiveInterval(60*60*24*7);
        if(auth.getUserId() == null)auth.setUserId((long)0);

        // templateセット
        String template = "model/top-default"; // default

        setItemCount(auth);

        // モデル情報取得
        ModelForCast cast = modelForCastRepository.findOneById(auth.getUserId());
        model.addAttribute("self", cast);
        model.addAttribute("modelOne", jsonObjectHelper.generate(cast));

        // オーガナイザIDの取得
        Long organizerId = cast.getOrganizerId() == null ? 0 : cast.getOrganizerId();

        // お知らせ取得
        model.addAttribute("noticeOne", databaseService.getNoticeForModel(cast.getCurrentPrefecturesId()));

        // 指名案件取得
        List<OfferForCast> offerList = offerForCastRepository.findJobs(auth.getUserId());
        boolean hasTaxCode = invoiceService.checkTaxCode(auth.getUserId());
        int castFeeRatio = auth.getCastFeeRatio();
        boolean inProduction = auth.isInProduction();
        List<OfferForCastDto> offers = (offerList.size() > 0) ? offerList.stream().map(offer -> new OfferForCastDto(offer, hasTaxCode, cciProperties.isStartCCInvoice(offer.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
        model.addAttribute("offers", jsonObjectHelper.generate(offers));
        List<JobAlertDto> jobAlerts = databaseService.getJobAlerList(auth.getProfileCode(), auth.getUserId());
        model.addAttribute("jobAlerts", jsonObjectHelper.generate(jobAlerts));

        // 特殊設定を行うかどうかの分岐
        /* 講談社 */
        if (cast.getIsOpenProfile() == (byte)0 && cast.getAgencyCode() != null && cast.getAgencyCode().equals(SPECIAL_AGENCY_CODE)) {

            // お知らせ取得
            Page<NoticeForEndUserDto> notices = databaseService.getNomalNoticesForCasts((byte) 2, 0, 3,
                    cast.getCurrentPrefecturesId());
            model.addAttribute("notices", notices);

            // 講談社agency取得
            Optional<Agency> agency = databaseService.getAgencyByCode(cast.getAgencyCode());
            if (agency.orElse(null) != null) {

                // 新着
                //List<JobsForModelDto> newJobs = databaseService.getNewArrivalJobsByClient(client.getUserId());
                List<JobsForCastDto> newJobs = databaseService.getNewArrivalJobsByClient(KODANSHA_CLIENT_ID, hasTaxCode, castFeeRatio, inProduction);
                model.addAttribute("newJobs", newJobs);

                template = "model/top";
            }
        } else {

            // 検索条件設定
            // ジャンル
            List<String> castGenreList = new ArrayList<String>();
            for (BigInteger genreId : castGenreRelationRepository.findCastGenreIdByUserId(auth.getUserId())) {
                castGenreList.add(genreId.toString());
            }
            model.addAttribute("castGenreList", jsonObjectHelper.generate(castGenreList));

            // エリア
            List<String> regionList = new ArrayList<String>();
            List<Integer> regionListInt = PrefectureHandler.getRegionListByPrefectureIds(cast.getWishWorkPrefectureId());
            for (Integer region : regionListInt) {
                regionList.add(region.toString());
            }
            model.addAttribute("regionList", jsonObjectHelper.generate(regionList));

            // 新着
            List<JobForCast> casts;
            if (Objects.nonNull(cast.getAgencyCode()) && !"".equals(cast.getAgencyCode())) {
                if(organizerId != 0){
                    casts = jobForCastRepository.getOrganizerNewArrivalJobsByAgencyCodeAndCastTag(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                }else{
                    casts = jobForCastRepository.getAgencyNewArrivalJobsByAgencyCodeAndCastTag(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                }
            } else {
                casts = jobForCastRepository.getNewArrivalJobsByCastTag(cast.getProfileCode(), auth.getUserId());
            }
            List<JobsForCastDto> newJobs = (casts.size() > 0) ? casts.stream().map(job -> new JobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            model.addAttribute("newJobs",newJobs);

            // 旧おすすめ
            List<JobForCast> recommendJobs = jobForCastRepository.findRecommendJob();

            List<JobsForCastDto> jobs = (recommendJobs.size() > 0) ? recommendJobs.stream().map(job -> new JobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            model.addAttribute("jobs", jsonObjectHelper.generate(jobs));

            // 一押し
            JobForCast pushJob = jobForCastRepository.findOnePressJob();
            if (Objects.nonNull(pushJob)) {
                JobsForCastDto jobOne = new JobsForCastDto(pushJob, hasTaxCode, cciProperties.isStartCCInvoice(pushJob.getWorkStartDatetime()), castFeeRatio, inProduction);
                model.addAttribute("jobOne", jsonObjectHelper.generate(jobOne));
            }

            // オススメ（旧）
//            List<JobsForModelDto> recommendations = databaseService.searchCastRecommendJobs(auth.getUserId(), auth.getProfileCode(), 5);
//            model.addAttribute("recommendations", recommendations);

            // 新着
            List<EnterpriseJobForCast> epCasts = null;
            if (Objects.nonNull(cast.getAgencyCode()) && !"".equals(cast.getAgencyCode())) {
                if(organizerId != 0){
                    epCasts = enterpriseJobForCastRepository.getEnterpriseJobsForProduction(cast.getAgencyCode(), cast.getProfileCode(), auth.getUserId());
                }else{
                    epCasts = enterpriseJobForCastRepository.getEnterpriseJobsForAgency(cast.getAgencyCode(), cast.getProfileCode());
                }
            }
            List<EnterpriseJobsForCastDto> newEpJobs = (epCasts != null && epCasts.size() > 0) ? epCasts.stream().map(job -> new EnterpriseJobsForCastDto(job, hasTaxCode, cciProperties.isStartCCInvoice(job.getWorkStartDatetime()), castFeeRatio, inProduction)).collect(Collectors.toList()) : null;
            model.addAttribute("newEpJobs", jsonObjectHelper.generate(newEpJobs));
        }

        if (isConnectOP != null && isConnectOP){
            opService.setAuthenticationWhenLinkOP(auth);
        }
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("nickname", auth.getNickname());
        return template;
        //return "model/top";
    }

    /**
     * LP
     */
    @RequestMapping("/")
    public String getLandingPage(Model model) {

        //HBLAB 20210222 Remove code for feature casts and add code for special casts
        List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(528, 9);
        model.addAttribute("specialCasts", specialCasts);

        // アクティブキャスト数
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());

        //SEO
        model.addAttribute("titleValue","キャスト登録・お仕事を受けたい方はこちら｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "キャスト登録・お仕事を受けたい方はこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE);
        return "model/lp";
    }

    /**
     * 利用規約
     */
    @RequestMapping(value = "terms", method = RequestMethod.GET)
    public String getTermsPage() {
        return "model/terms/terms_top";
    }

    /**
     * メールアドレス入力
     */
    @RequestMapping(value = "public/register", method = RequestMethod.GET)
    public String getRegisterPage(Model model,@RequestParam(required = false) Long organizerId, @RequestParam(required = false) String agencyCode) {
        if(organizerId != null){
            model.addAttribute("organizerId", organizerId);
        }
        //SEO
        model.addAttribute("titleValue","キャスト新規登録｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "登録");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "キャスト様向け新規アカウント登録ページです。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE + "public/register");

        if (agencyCode != null) {
            model.addAttribute("agencyCode", agencyCode);

            if (organizerId != null) {
                CastRegisterProduction production = databaseService.getCastRegisterProduction(organizerId);
                if (production != null) {
                    model.addAttribute("agencyPanelImg", production.getCastPanelImg());
                    model.addAttribute("agencyPanelImgFlg", production.getDisplayCastPanelFlg());
                }
            } else {
                // パネル画像表示
                Optional<Agency> agency = databaseService.getAgencyByCode(agencyCode);
                if (agency.isPresent()) {
                    model.addAttribute("agencyPanelImg", agency.get().getCastPanelImg());
                    model.addAttribute("agencyPanelImgFlg", agency.get().getDisplayCastPanelFlg());
                }
            }
        }
        return "model/register/cast_signup";
    }

    /**
     * 仮登録メール再送メールアドレス入力
     */
    @RequestMapping(value = "public/re-register", method = RequestMethod.GET)
    public String getReRegisterPage(Model model,@RequestParam(required = false) Long organizerId, @RequestParam(required = false) String agencyCode) {
        if(organizerId != null){
            model.addAttribute("organizerId", organizerId);
        }
        if(agencyCode != null){
            model.addAttribute("agencyCode", agencyCode);
        }
        return "model/register/cast_signup_retransmission";
    }

    /**
     * 仮登録メールを送信
     * @throws MessagingException
     */
    @RequestMapping(value = "public/register-mail", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String sendRegisterMail(@ModelAttribute CreateModelForm form, RedirectAttributes params) throws MessagingException {
        form.setEmail(form.getEmail().trim());
        final String email = form.getEmail();

        try {
    	    User user = databaseService.addModel(form);
            final String mailBody = Long.toString(user.getId()) + "/" + user.getToken();
            List<String> bccs = Arrays.asList(databaseService.getUser(1L).getEmail(), "cast-support@bijin-co.jp");
            mailerService.sendMailAddBccs(email, bccs, "【CLOUDCASTING】仮登録が完了しました", mailMessageService.modelRegisterMessage(mailBody));

            return "model/register/cast_mail";
        } catch (BCCOverlapException e) {
    	    final List<String> errorMessages = new ArrayList<>();
    	    errorMessages.add(ErrorMessages.MAIL_ALREADY_REGISTERED_MESSAGE);
    	    params.addAttribute("errors", errorMessages);

            return "redirect:register";
        }
    }

    /**
     * 仮登録メールを再送信
     * @throws MessagingException
     */
    @RequestMapping(value = "public/again-register-mail", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String sendAgainRegisterMail(@ModelAttribute CreateModelForm form, RedirectAttributes params) throws MessagingException {
        form.setEmail(form.getEmail().trim());
        final String email = form.getEmail();
        User user = databaseService.getModelByMailAddress(email);

        if(user == null){
            final List<String> errorMessages = new ArrayList<>();
            errorMessages.add(ErrorMessages.MAIL_NOTFOUND_MESSAGE);
            params.addAttribute("errors", errorMessages);

            return "redirect:re-register";
        }else if(user.getUserStatus() == 1){
            final List<String> errorMessages = new ArrayList<>();
            errorMessages.add(ErrorMessages.MAIL_ALREADY_REGISTERED_MESSAGE2);
            params.addAttribute("errors", errorMessages);

            return "redirect:re-register";
        }else{
            databaseService.changeReregisterPassword(form, user.getId());

            final String mailBody = Long.toString(user.getId()) + "/" + user.getToken();
            mailerService.sendMailAddBcc(email, databaseService.getUser(1L).getEmail(), "【CLOUDCASTING】仮登録が完了しました", mailMessageService.modelRegisterMessage(mailBody));

            return "model/register/cast_mail";
        }


    }

    /**
     * アカウント確認
     */
    @RequestMapping(value = "public/activation/{id}/{token}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String provisionalActivateModeltAccount(@PathVariable long id, @PathVariable String token,RedirectAttributes attributes) {
        attributes.addAttribute("token",token);
        attributes.addAttribute("id",id);
        attributes.addAttribute("agencyType",databaseService.getAgencyTypeByModelId(id));

        return databaseService.provisionalActivateModelAccount(id, token, null, null);
    }

    @RequestMapping(value = "public/activation/{id}/{token}/{sysId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String provisionalActivateModeltAccountOIDC(@PathVariable long id, @PathVariable String token, @PathVariable Long sysId, RedirectAttributes attributes) {
        attributes.addAttribute("token", token);
        attributes.addAttribute("id", id);
        attributes.addAttribute("sysId", sysId);
        attributes.addAttribute("agencyType", databaseService.getAgencyTypeByModelId(id));

        return databaseService.provisionalActivateModelAccountOIDC(id, token, null, null, sysId);
    }

    /**
     * agencyCodeを持ったキャストを登録
     */
    @RequestMapping(value = "public/register/agency", method = RequestMethod.GET)
    public String registerClient(Model model, @RequestParam(required = false) String code,@RequestParam(required = false) String sent,RedirectAttributes attributes) {
        Optional<Agency> agency = databaseService.getAgencyByCode(code);
        Optional<Client> client = databaseService.getOrganizerByCode(code);
        if(agency.orElse(null) != null || client.orElse(null) != null){
            if(agency.orElse(null) == null){
                attributes.addAttribute("agencyCode", client.get().getAgencyCode());
            }else{
                attributes.addAttribute("agencyCode", agency.get().getAgencyCode());
            }
        }
        if(client.orElse(null) != null){
            attributes.addAttribute("organizerId", client.get().getUserId());
        }
        return "redirect:/cast/public/register";
    }

    /**
     * プロフィールフォームを表示
     */
    @RequestMapping(value = "public/profile", method = RequestMethod.GET)
    public String inputProfilePage01(@ModelAttribute("requestParams") CreateModelForm form,Model model,@RequestParam(required = false) Long id, @RequestParam(required = false) String token, @RequestParam(required = false) String agencyType, @RequestParam(required = false) String sysId) {

    	List<Long> castGenreList = new ArrayList<Long>();
        if(id != null){
            model.addAttribute("id", jsonObjectHelper.generate(id));
            Optional<ModelCreateOIDC> cast = modelCreateOIDCRepository.findById(id);
            model.addAttribute("cast", jsonObjectHelper.generate(cast.get()));
            List<CastGenreRelation> list = databaseService.getModel(id).getCastGenreList();
            for (CastGenreRelation cgr : list) {
            	castGenreList.add(cgr.getGenreId());
            }
        }
        model.addAttribute("token", jsonObjectHelper.generate(token));
        model.addAttribute("agencyType", jsonObjectHelper.generate(agencyType));
        model.addAttribute("sysId", jsonObjectHelper.generate(sysId));
        return "model/register/cast_signup_one_page";
    }

    /**
     * キャスト登録１
     * キャストジャンル選択
     * @param id
     * @param castGenre
     * @return
     */
    @RequestMapping(value = "public/profile/register/regist/01/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String editProfile01(Model model, @PathVariable long id,@PathVariable @RequestParam(required = true) String castGenre, @RequestParam(required = false) Long sysId ) {
    	List<Long> castGenreList = new ArrayList<Long>();
    	if(castGenre != null){
    		String[] strList = castGenre.split(",");
    		for (int i = 0; i < strList.length; i++) {
    			castGenreList.add(new Long(strList[i]));
    		}
    	}
    	databaseService.updateCastProfile01(id, castGenreList);
        if(sysId != null){
            Optional<jp.cloudcasting.bijin.common.entity.Model> cast = modelRepository.findById(id);
            model.addAttribute("cast", jsonObjectHelper.generate(cast));
            model.addAttribute("sysId", jsonObjectHelper.generate(sysId));
        }
    	return "redirect:/cast/public/profile/register/02/" + id;
    }

    /**
     * プロフィールフォーム02を表示
     */
    @RequestMapping(value = "public/profile/register/02/{id}", method = RequestMethod.GET)
    public String inputProfilePage02(Model model, @PathVariable Long id, RedirectAttributes attributes,@ModelAttribute @RequestParam(required = false, value = "sys_id") Long sysId) {
        attributes.addAttribute("id",id);
        if(sysId != null){
            Optional<ModelCreateOIDC> cast = modelCreateOIDCRepository.findById(id);
            model.addAttribute("cast", jsonObjectHelper.generate(cast.get()));
            model.addAttribute("sysId", jsonObjectHelper.generate(sysId));
        }
        return "model/register/cast_signup02";
    }

    /**
     * キャスト登録２
     * 基本情報登録
     * @throws ParseException
     * @throws MessagingException
     */
    @RequestMapping(value = "public/profile/register/regist/02/{id}", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String editProfile02(RedirectAttributes attributes, @PathVariable long id, @RequestPart("form") CreateModelBasicForm form, @RequestPart(required = false,value = "sysId") Long sysId) throws ParseException {
        form = databaseService.activateModelAccountBasic(form.getId(),form.getToken(),form);

        if (Objects.isNull(form.getSubProfileForm())) {
            modelService.validateFamilyInformation(form.getAddress1(), form.getAddress2());
        } else {
            modelService.validateFamilyInformation(form.getBirthdate().getTime(), form.getAddress1(), form.getAddress2(), form.getSubProfileForm().getProtectorAddress());
        }



        if(sysId != null){
            attributes.addAttribute("sysId", sysId);
        }
        return "redirect:/cast/public/profile/register/03/" + id;

    }

    /**
     * プロフィールフォーム03を表示
     */
    @RequestMapping(value = "public/profile/register/03/{id}", method = RequestMethod.GET)
    public String inputProfilePage03(Model model, @PathVariable Long id, RedirectAttributes attributes, @RequestParam(required = false, value = "sys_id") Long sysId) {
        attributes.addAttribute("id",id);
        if(sysId != null) {
            model.addAttribute("sysId", sysId);
        }
        jp.cloudcasting.bijin.common.entity.Model modelOptional = modelRepository.findOneByUserId(id);
        if (modelOptional != null) {
            Client client = null;
            if (modelOptional.getAgencyCode() != null) {
                client = databaseService.getOrganizerByCode(modelOptional.getAgencyCode()).orElse(null);
            }
            AuthModelDto authModelDto = new AuthModelDto(modelOptional, client);
            model.addAttribute("auth", authModelDto);
        }
        return "model/register/cast_signup03";
    }

    /**
     * キャスト登録
     * @throws ParseException
     * @throws MessagingException
     */
    @RequestMapping(value = "public/cast/register", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String editProfile(@RequestPart("form") CreateModelDetailForm form,@RequestPart("file") List<MultipartFile> files, @RequestPart("fileFullSize") List<MultipartFile> fileFullSizes) throws ParseException, IOException, MessagingException {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES3, form);
        final HashMap<String, MultipartFile> uploadFullSizeList = fileService.compileUploadListAndUpdateForm(fileFullSizes, IMAGE_NAMES3, form);
        final String directory = IMAGE_UPLOAD_DIRECTORY3 + "/" + String.valueOf(form.getId()) + "/";

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + "smallImage/" + key);
            fileService.uploadFileToS3(awsBucketName, uploadFullSizeList.get(key), directory + key);
        }

        form = databaseService.activateModelAccount(form.getId(),form.getToken(),form);

        if(form.getEmail() != null && form.getPassword() != null){
            //htmlメール送信
            mailerService.sendHtmlMail(form.getEmail(), "【CLOUDCASTING】★要保存★本登録完了のお知らせ", mailMessageService.castRegisterHtmlMail());

            // 講談社対応　講談社経由の場合公開フラグを折る
            // 2019-7/31 Beneseも公開フラグを折る
            // TODO:(対象agency_codeをproperty化)
            jp.cloudcasting.bijin.common.entity.Model modelEntity = databaseService.getModel(form.getId());
            if (modelEntity.getAgencyCode() != null && (modelEntity.getAgencyCode().equals(SPECIAL_AGENCY_CODE) || modelEntity.getAgencyCode().equals(NO_OPEN_AGENCY))) {
                // 公開フラグをアップデート
                jp.cloudcasting.bijin.common.entity.Model model = databaseService.setOpenFlag(form.getId(), false);
            }

            if(form.getAgencyCode() != null){
                //エージェントURL経由の際にエージェントへアラートメール送信
                Optional<Agency> agency = databaseService.getAgencyByCode(form.getAgencyCode());
                if(agency.isPresent() && agency.get().getEmail() != null){
                    mailerService.sendMail(agency.get().getEmail(), "【CLOUDCASTING】新しいキャストが登録されました", mailMessageService.castActivateAlertForAgent(agency.get().getAgencyName()));
                }
            }

            return "model/register/model_registed";
        }else{
            return "error";
        }

    }

    @RequestMapping(value = "public/cast/register/all", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String registerProfile(@RequestPart("form") CreateModelRegisterForm form, @RequestPart("file") List<MultipartFile> files, @RequestPart("fileFullSize") List<MultipartFile> fileFullSizes) throws ParseException, IOException, MessagingException {

        final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES3, form);
        final HashMap<String, MultipartFile> uploadFullSizeList = fileService.compileUploadListAndUpdateForm(fileFullSizes, IMAGE_NAMES3, form);
        final String directory = IMAGE_UPLOAD_DIRECTORY3 + "/" + String.valueOf(form.getId()) + "/";

        if (Objects.isNull(form.getSubProfileForm())) {
            modelService.validateFamilyInformation(form.getAddress1(), form.getAddress2());
        } else {
            modelService.validateFamilyInformation(form.getBirthdate().getTime(), form.getAddress1(), form.getAddress2(), form.getSubProfileForm().getProtectorAddress());
        }

        for (String key : uploadList.keySet()) {
            fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + "smallImage/" + key);
            fileService.uploadFileToS3(awsBucketName, uploadFullSizeList.get(key), directory + key);
        }

        form = databaseService.registerModelAccount(form.getId(),form.getToken(),form);

        if(form.getEmail() != null && form.getPassword() != null){
            mailerService.sendHtmlMail(form.getEmail(), "【CLOUDCASTING】★要保存★本登録完了のお知らせ", mailMessageService.castRegisterHtmlMail());

            jp.cloudcasting.bijin.common.entity.Model modelEntity = databaseService.getModel(form.getId());
            if (modelEntity.getAgencyCode() != null && (modelEntity.getAgencyCode().equals(SPECIAL_AGENCY_CODE) || modelEntity.getAgencyCode().equals(NO_OPEN_AGENCY))) {
                jp.cloudcasting.bijin.common.entity.Model model = databaseService.setOpenFlag(form.getId(), false);
            }

            if(form.getAgencyCode() != null){
                Optional<Agency> agency = databaseService.getAgencyByCode(form.getAgencyCode());
                if(agency.isPresent() && agency.get().getEmail() != null){
                    mailerService.sendMail(agency.get().getEmail(), "【CLOUDCASTING】新しいキャストが登録されました", mailMessageService.castActivateAlertForAgent(agency.get().getAgencyName()));
                }
            }

            return "model/register/model_registed";
        }else{
            return "error";
        }

    }

    /**
     * 案件一覧
     */
    @RequestMapping(value = "job", method = RequestMethod.GET)
    public String listJobs(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        int defaultSearchType = 1;

        List<String> castGenreList = new ArrayList<String>();
        for (CastGenreRelation entity : databaseService.getModel(userId).getCastGenreList()) {
        	castGenreList.add(new Long(entity.getGenreId()).toString());
        }
        model.addAttribute("castGenreList", jsonObjectHelper.generate(castGenreList));

        List<String> regionList = new ArrayList<String>();
        List<Integer> regionListInt = PrefectureHandler.getRegionListByPrefectureIds(databaseService.getModel(userId).getWishWorkPrefectureId());
        for (Integer region : regionListInt) {
            regionList.add(region.toString());
        }
        model.addAttribute("regionList", jsonObjectHelper.generate(regionList));

        boolean hasTaxCode = invoiceService.checkTaxCode(auth.getUserId());
        int castFeeRatio = auth.getCastFeeRatio();
        boolean inProduction = auth.isInProduction();
        Page<CastJobListNewDto> page = databaseService.getJobsForModelPage(auth.getProfileCode(), auth.getUserId(), 0, Constants.View.SIZE_PER_PAGE, castGenreList, regionList, defaultSearchType, null, null, hasTaxCode, castFeeRatio, inProduction);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/job/job_list";
    }

    /**
     * 案件一覧（検索条件設定）
     */
    @RequestMapping(value = "job/search", method = RequestMethod.GET)
    public String getJobListRefined(Model model, @RequestParam String genre, @RequestParam String region, @RequestParam(required = false) String tgt, @ModelAttribute("auth") AuthModelDto auth) {

        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        int defaultSearchType = (StringUtils.isNotEmpty(tgt) && tgt.equals("audition")) ? 2 : 1;
        model.addAttribute("defaultSearchType", jsonObjectHelper.generate(defaultSearchType));

        List<String> castGenreList = Arrays.asList(genre.split(","));
        model.addAttribute("castGenreList", jsonObjectHelper.generate(castGenreList));

        List<String> regionList = Arrays.asList(region.split(","));
        model.addAttribute("regionList", jsonObjectHelper.generate(regionList));

        boolean hasTaxCode = invoiceService.checkTaxCode(auth.getUserId());
        int castFeeRatio = auth.getCastFeeRatio();
        boolean inProduction = auth.isInProduction();
        Page<CastJobListNewDto> page = databaseService.getJobsForModelPage(auth.getProfileCode(), auth.getUserId(), 0, Constants.View.SIZE_PER_PAGE, castGenreList, regionList, defaultSearchType, null, null, hasTaxCode, castFeeRatio, inProduction);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/job/job_list";
    }

    /**
     *  案件検索条件設定
     */
    @RequestMapping(value = "job/search/refine", method = RequestMethod.GET)
    public String getJobRefine(Model model, @RequestParam String genre, @RequestParam String region, @RequestParam String type, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        // 出しわけ
        model.addAttribute("type", jsonObjectHelper.generate(type));

        List<RegionDto> list = databaseService.getPrefctureCount(auth.getProfileCode(), auth.getUserId());
        model.addAttribute("regions", jsonObjectHelper.generate(list));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/job/job_refine";
    }

    /**
     * 案件詳細
     */
    @RequestMapping(value = "job/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getJobDetails(@PathVariable String obfuscatedJobId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        // hblab add 26/02/2021
        OfferItem offerItem = databaseService.getOfferItem(jobId);

        int btnSubmit = 0;
        if (offerItem.getAuditionFlag() == 1 && offerItem.getAuditionExternalLinkFlag() == 1) {
            btnSubmit = 2;
        }
        if (offerItem.getAuditionFlag() == 1 && offerItem.getAuditionExternalLinkFlag() != 1) {
            btnSubmit = 1;
        }
        model.addAttribute("btnSubmit", btnSubmit);
        // end hblab add 26/02/2021
        JobsForModelDto job = databaseService.getJob(auth.getProfileCode(), jobId);

        ClientSimple clientSimple = clientSimpleRepository.findClient(job.getClientId());
        model.addAttribute("client", jsonObjectHelper.generate(clientSimple));
        boolean isStartCCInvoice =
                cciProperties.isStartCCInvoice(job.getWorkStartDatetime());
        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        if (isStartCCInvoice) {
            model.addAttribute("hasTaxCode", invoiceService.checkTaxCode(userId));
        }

        OfferDto offer = null;
        if (job!=null && job.getJobType() == 0) {
            model.addAttribute("job", jsonObjectHelper.generate(job));
            SubscriberDto subscriberDto = databaseService.getSubscriberDto(jobId,auth.getProfileCode());
            boolean commissionFlag = databaseService.adaptedServiceCommissionCheck(subscriberDto, job.getJobType(), job.getRegisterDatetime());
            model.addAttribute("subscriber", jsonObjectHelper.generate(subscriberDto));
            model.addAttribute("commissionFlag", jsonObjectHelper.generate(commissionFlag));
            if(subscriberDto != null){
                job.setAddFeeList(databaseService.getUpdateFeeDtoListByJobDetail(subscriberDto.getId(), 0));
            }

        } else if (job == null || (job != null && job.getJobType() == 1)) {
            Offer offerEntity = databaseService.getOfferDetail(jobId, userId);
            if (offerEntity!=null) offer = new OfferDto(offerEntity);
            if(offer != null){
                offer.getJob().setAddFeeList(databaseService.getUpdateFeeDtoList(offer.getId(), 1));
                model.addAttribute("job", jsonObjectHelper.generate(offer.getJob()));
            }else{
                return authenticationError(request, status, session);
            }
            model.addAttribute("offer", jsonObjectHelper.generate(offer));
        }

        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("castValidated", databaseService.validateModelInformation(auth.getUserId()));
        return "model/job/job_detail";
    }

    /**
     * オファー詳細
     */
    @RequestMapping(value = "offer/{id}", method = RequestMethod.GET)
    public String getOfferPage(Model model, @PathVariable String id, @ModelAttribute("auth") AuthModelDto auth,
                               WebRequest request, SessionStatus status, HttpSession session) {
        Date dateNow = new Date();
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        final long offerId = BigIntObfuscator.deobfuscate(id);

        OfferDto offer = new OfferDto(databaseService.getOffer(offerId));
        if(offer != null){
            offer.getJob().setAddFeeList(databaseService.getUpdateFeeDtoList(offer.getId(), 1));

            if (!auth.getProfileCode().equals(offer.getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }

        ClientSimple clientSimple = clientSimpleRepository.findClient(offer.getSubmitterId());
        boolean negotiationFlag = databaseService.isNegotiationFlag(offerId);
        HashMap offerMap = new HashMap<String, Object>();
        offerMap.put("status", offer.getStatus());
        offerMap.put("id", offer.getId());
        offerMap.put("recruitmentEndDatetime", offer.getRecruitmentEndDatetime());
        boolean isStartCCInvoice =
                cciProperties.isStartCCInvoice(offer.getJob().getWorkStartDatetime());
        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        if (isStartCCInvoice) {
            model.addAttribute("hasTaxCode", invoiceService.checkTaxCode(userId));
        }
        model.addAttribute("job", jsonObjectHelper.generate(offer.getJob()));
        model.addAttribute("subscriber", null);
        model.addAttribute("offer", jsonObjectHelper.generate(offerMap));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("client", jsonObjectHelper.generate(clientSimple));
        model.addAttribute("negotiationFlag", jsonObjectHelper.generate(negotiationFlag));

        return "model/job/job_detail";
    }

    /**
     * オファー詳細
     */
    @RequestMapping(value = "offerDetail/{id}", method = RequestMethod.GET)
    public String getOfferDetailPage(Model model, @PathVariable String id, @ModelAttribute("auth") AuthModelDto auth,
                                     WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        final long jobId = BigIntObfuscator.deobfuscate(id);

        Offer entity = databaseService.getOfferDetail(jobId, auth.getUserId());
        OfferDto offer = null;
        if (entity!= null) {
            offer = new OfferDto(entity);
        } else {
            return authenticationError(request, status, session);
        }
        HashMap offerMap = new HashMap<String, Object>();
        offerMap.put("status", offer.getStatus());
        offerMap.put("id", offer.getId());
        boolean isStartCCInvoice =
                cciProperties.isStartCCInvoice(offer.getJob().getWorkStartDatetime());
        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        if (isStartCCInvoice) {
            model.addAttribute("hasTaxCode", invoiceService.checkTaxCode(userId));
        }
        model.addAttribute("subscriber", null);
        model.addAttribute("offer", jsonObjectHelper.generate(offerMap));
        model.addAttribute("job", jsonObjectHelper.generate(offer.getJob()));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/job/job_detail";
    }

    /**
     * 案件応募
     */
    @RequestMapping(value = "job-input/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getJobInputPage(Model model, @PathVariable String obfuscatedJobId, @ModelAttribute("auth") AuthModelDto auth,
                                  WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        JobsForModelDto job = databaseService.getJob(auth.getProfileCode(), jobId);
        SubscriberDto subscriberDto = databaseService.getSubscriberDto(jobId,auth.getProfileCode());
        if(subscriberDto != null){
            job.setAddFeeList(databaseService.getUpdateFeeDtoListByJobDetail(subscriberDto.getId(), 0));
        }
        ClientSimple clientSimple = clientSimpleRepository.findClient(job.getClientId());

        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("client", jsonObjectHelper.generate(clientSimple));

        return "model/job/job_input";
    }

    /**
     * 案件応募確認
     */
    @RequestMapping("job-confirm")
    public String getJobConfirmPage() {
        return "model/job/job_confirm";
    }

    /**
     * 案件応募完了
     */
    @RequestMapping("job-finish")
    public String getJobFinishPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {

        List<JobsForModelDto> recommendations = databaseService.searchCastRecommendJobs(auth.getUserId(), auth.getProfileCode(), 3);
        model.addAttribute("recommendations", jsonObjectHelper.generate(recommendations));

        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        return "model/job/job_finish_modal";
    }

    /**
     * 案件応募完了
     */
    @RequestMapping("job-applying")
    public String getJobApplyingPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {

        List<JobsForModelDto> recommendations = databaseService.searchCastRecommendJobs(auth.getUserId(), auth.getProfileCode(), 3);
        model.addAttribute("recommendations", jsonObjectHelper.generate(recommendations));

        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        return "model/job/job_applying_modal";
    }

    /**
     * Android用ページ
     */
    @RequestMapping("job-android")
    public String getAndroidPage() {
        return "model/job/job_android";
    }

    /**
     * お問い合わせ
     */
    @RequestMapping("info")
    public String getInfoPage() {
        return "model/info/info_top";
    }

    /**
     * 履歴一覧
     */
    @RequestMapping(value = "history", method = RequestMethod.GET)
    public String listJobsApplied(Model model,@ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        // 検索条件設定
        // ジャンル
        List<String> castGenreList = new ArrayList<String>();
        for (CastGenreRelation entity : databaseService.getModel(auth.getUserId()).getCastGenreList()) {
            castGenreList.add(new Long(entity.getGenreId()).toString());
        }
        model.addAttribute("castGenreList", jsonObjectHelper.generate(castGenreList));

        // エリア
        List<String> regionList = new ArrayList<String>();
        List<Integer> regionListInt = PrefectureHandler.getRegionListByPrefectureIds(databaseService.getModel(auth.getUserId()).getWishWorkPrefectureId());
        for (Integer region : regionListInt) {
            regionList.add(region.toString());
        }
        model.addAttribute("regionList", jsonObjectHelper.generate(regionList));

        Page<ModelJobHistoryDto> page = databaseService.getJobsAppliedPages(auth.getUserId(),auth.getProfileCode(), 0
                , Constants.View.SIZE_PER_PAGE, DEFAULT_JOB_TYPE, "subscriberStatus", DEFAULT_SELECT, null, "desc", DEFAULT_SEARCH_TYPE);

        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("initJobType",jsonObjectHelper.generate(DEFAULT_JOB_TYPE));
        model.addAttribute("initSelect",jsonObjectHelper.generate(DEFAULT_SELECT));
        model.addAttribute("initSortType",jsonObjectHelper.generate("0"));
        model.addAttribute("searchType", jsonObjectHelper.generate(DEFAULT_SEARCH_TYPE));

        return "model/history/cast_job_history";
    }


    /**
     * 履歴詳細（募集）
     * @param obfuscatedJobId
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "history/job/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getJobHistoryDetails(@PathVariable String obfuscatedJobId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                       WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        JobsForModelDto job = databaseService.getJob(auth.getProfileCode(), jobId);
        SubscriberDto subscriberDto = databaseService.getSubscriberDto(jobId,auth.getProfileCode());

        if (Objects.isNull(subscriberDto)) return authenticationError(request, status, session);

        if(databaseService.getSubscriberDto(jobId,auth.getProfileCode()) != null){
            job.setAddFeeList(databaseService.getUpdateFeeDtoListByJobDetail(databaseService.getSubscriberDto(jobId,auth.getProfileCode()).getId(), 0));
        }

        ClientSimple clientSimple = clientSimpleRepository.findClient(job.getClientId());
        boolean commissionFlag = databaseService.adaptedServiceCommissionCheck(subscriberDto, job.getJobType(), job.getRegisterDatetime());
        boolean checkCastHasReport = castPaymentService.checkCastHasReport(null, auth.getProfileCode(), jobId, job.getJobType());
        boolean isStartCCInvoice = cciProperties.isStartCCInvoice(job.getWorkStartDatetime());
        boolean canViewDetail = !jobCancelService.checkJobCancel(jobId, userId, null, false);
        boolean canReportComplete = !jobCancelService.checkJobCancel(jobId, userId, null, true);
        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        if (isStartCCInvoice) {
            model.addAttribute("hasTaxCode", invoiceService.checkTaxCode(userId));
        }
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("subscriber", jsonObjectHelper.generate(subscriberDto));
        model.addAttribute("offer", null);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("client", jsonObjectHelper.generate(clientSimple));
        model.addAttribute("commissionFlag", jsonObjectHelper.generate(commissionFlag));
        model.addAttribute("checkCastHasReport", jsonObjectHelper.generate(checkCastHasReport));
        model.addAttribute("canViewDetail", jsonObjectHelper.generate(canViewDetail));
        model.addAttribute("canReportComplete", jsonObjectHelper.generate(canReportComplete));

        return "model/job/job_detail";
    }

    /**
     * エントリー詳細
     *
     * @param obfuscatedJobId
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "history/entry/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getEntryHistory(@PathVariable String obfuscatedJobId, Model model,
            @ModelAttribute("auth") AuthModelDto auth , WebRequest request, SessionStatus status, HttpSession session) {

        //HBLAB 20210119 add code entry_detail
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        JobsForModelDto job = databaseService.getJob(auth.getProfileCode(), jobId);
        SubscriberDto subscriberDto = databaseService.getSubscriberDto(jobId,auth.getProfileCode());

        if (Objects.isNull(subscriberDto)) return authenticationError(request, status, session);

        if(databaseService.getSubscriberDto(jobId,auth.getProfileCode()) != null){
            job.setAddFeeList(databaseService.getUpdateFeeDtoListByJobDetail(databaseService.getSubscriberDto(jobId,auth.getProfileCode()).getId(), 0));
        }

        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("subscriber", jsonObjectHelper.generate(subscriberDto));

        return "model/job/entry_detail";
    }

    /**
     * 履歴詳細（指名）
     * @param obfuscatedJobId
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "history/offer/{id}", method = RequestMethod.GET)
    public String getOfferHistoryDetails(@PathVariable String id, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                         WebRequest request, SessionStatus status, HttpSession session) {

        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        final long offerId = BigIntObfuscator.deobfuscate(id);

        Offer offerEntity = databaseService.getOffer(offerId);

        Job jobEntity = databaseService.getJob(offerEntity.getJob().getId());

        OfferDto offer = new OfferDto(offerEntity, jobEntity);
        if(offer != null){
            offer.getJob().setAddFeeList(databaseService.getUpdateFeeDtoList(offer.getId(), 1));

            if (!auth.getProfileCode().equals(offer.getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }

        setItemCount(auth);

        ClientSimple clientSimple = clientSimpleRepository.findClient(offer.getSubmitterId());
        boolean negotiationFlag = databaseService.isNegotiationFlag(offerId);
        boolean checkCastHasReport = castPaymentService.checkCastHasReport(userId, null, offerId, jobEntity.getJobType());
        HashMap offerMap = new HashMap<String, Object>();
        offerMap.put("status", offer.getStatus());
        offerMap.put("id", offer.getId());
        offerMap.put("recruitmentEndDatetime", offer.getRecruitmentEndDatetime());
        offerMap.put("settlementOrderId", offer.getSettlementOrderId());
        offerMap.put("checkCastHasReport", checkCastHasReport);
        boolean isStartCCInvoice =
                cciProperties.isStartCCInvoice(offer.getJob().getWorkStartDatetime());
        boolean canViewDetail = !jobCancelService.checkJobCancel(jobEntity.getId(), userId, null, false);
        boolean canReportComplete = !jobCancelService.checkJobCancel(jobEntity.getId(), userId, null, true);

        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        if (isStartCCInvoice) {
            model.addAttribute("hasTaxCode", invoiceService.checkTaxCode(userId));
        }
        model.addAttribute("job", jsonObjectHelper.generate(offer.getJob()));
        model.addAttribute("subscriber", null);
        model.addAttribute("offer", jsonObjectHelper.generate(offerMap));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("client", jsonObjectHelper.generate(clientSimple));
        model.addAttribute("negotiationFlag", jsonObjectHelper.generate(negotiationFlag));
        model.addAttribute("checkCastHasReport", jsonObjectHelper.generate(checkCastHasReport));
        model.addAttribute("canViewDetail", jsonObjectHelper.generate(canViewDetail));
        model.addAttribute("canReportComplete", jsonObjectHelper.generate(canReportComplete));

        return "model/job/job_detail";
    }


    /**
     * 応募中の履歴一覧
     */
    @RequestMapping(value = "history/applicants", method = RequestMethod.GET)
    public String listJobsAppliedByApplicants(Model model,@ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<AllMessageListDto> page = databaseService.getJobsAppliedPage(auth.getUserId(),auth.getProfileCode(), 0
                , Constants.View.SIZE_PER_PAGE, "0","subscriberStatus", "0", null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("initJobType",jsonObjectHelper.generate("0"));
        model.addAttribute("initSelect",jsonObjectHelper.generate("0"));
        return "model/history/history_list";
    }

    /**
     * 指名オファーの履歴一覧
     */
    @RequestMapping(value = "history/offer", method = RequestMethod.GET)
    public String listJobsAppliedByOffer(Model model,@ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<AllMessageListDto> page = databaseService.getJobsAppliedPage(auth.getUserId(),auth.getProfileCode(), 0
                , Constants.View.SIZE_PER_PAGE, "1", "jobType", "5", null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("initJobType",jsonObjectHelper.generate("1"));
        model.addAttribute("initSelect",jsonObjectHelper.generate("0"));
        return "model/history/history_list";
    }

    /**
     * オファー成立済みの履歴一覧
     */
    @RequestMapping(value = "history/payment", method = RequestMethod.GET)
    public String listJobsAppliedByPayment(Model model,@ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<AllMessageListDto> page = databaseService.getJobsAppliedPage(auth.getUserId(),auth.getProfileCode(), 0
                , Constants.View.SIZE_PER_PAGE, null, "payment", "2", null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("initJobType",jsonObjectHelper.generate(""));
        model.addAttribute("initSelect",jsonObjectHelper.generate("2"));
        return "model/history/history_list";
    }

    /**
     * メッセージ一覧
     */
    @RequestMapping(value = "message", method = RequestMethod.GET)
    public String listMessages(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<ModelMessageSearchDto> page = databaseService.getAllMessageModelLight(auth.getUserId(),auth.getProfileCode(), 0, Constants.View.SIZE_PER_PAGE, (byte)1, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        // プロダクション/エージェンシー所属の場合、リンクの名前を出すのに必要
        ModelForCast cast = modelForCastRepository.findOneById(auth.getUserId());
        if (Objects.nonNull(cast.getAgencyCode())) {

            if (Objects.nonNull(cast.getOrganizerId())) {
                ClientSimple client = databaseService.getClientSimpleByAgencyCode(cast.getAgencyCode());
                model.addAttribute("client", client);
                model.addAttribute("enterpriseUserId", client.getId());
            } else {
                ClientSimple agent = databaseService.getClientSimpleAgentByAgencyCode(cast.getAgencyCode());
                if (Objects.nonNull(agent)) {
                    model.addAttribute("client", agent);
                    model.addAttribute("enterpriseUserId", agent.getId());
                }
            }
        }
        model.addAttribute("castUserId", auth.getUserId());

        return "model/message/message_list";
    }

    /**
     * メッセージ詳細
     */
    @RequestMapping(value = "message/job/{subscriberId}", method = RequestMethod.GET)
    public String getMessageExchange(@PathVariable long subscriberId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                     WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        MessageListDto dto = new MessageListDto(databaseService.getSubscriber(subscriberId));

        if (!auth.getProfileCode().equals(dto.getProfileCode())) {
            return authenticationError(request, status, session);
        }

        model.addAttribute("jobDetailLink", jsonObjectHelper.generate("/cast/job/" + BigIntObfuscator.obfuscateForJobId(dto.getJobId(), Constants.Job.Jobtype.SUBSCRIBE)));
        model.addAttribute("jobName", jsonObjectHelper.generate(dto.getJobName()));
        model.addAttribute("jobType", Constants.Job.Jobtype.SUBSCRIBE);

        model.addAttribute("messages", jsonObjectHelper.generate(dto));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/message/message_detail";
    }

    /**
     * オファーメッセージ詳細
     * @param offerId オファーID
     */
    @RequestMapping(value = "/message/offer/{offerId}", method = RequestMethod.GET)
    public String getOfferMessagePage(Model model,@PathVariable Long offerId, @ModelAttribute("auth") AuthModelDto auth,
                                      WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}

        MessageListDto dto = new MessageListDto(databaseService.getOffer(offerId));

        if (!auth.getProfileCode().equals(dto.getProfileCode())) {
            return authenticationError(request, status, session);
        }

        setItemCount(auth);

        model.addAttribute("jobDetailLink", jsonObjectHelper.generate("/cast/offer/" + BigIntObfuscator.obfuscate(offerId)));
        model.addAttribute("jobName", jsonObjectHelper.generate(dto.getJobName()));
        model.addAttribute("jobType", Constants.Job.Jobtype.OFFER);

        model.addAttribute("messages", jsonObjectHelper.generate(dto));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/message/message_detail";
    }

    /**
     * 完了報告
     */
    @RequestMapping(value = "report", method = RequestMethod.GET)
    public String getReportPostPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/report/cast_offer_report";
    }

    /**
     * 完了報告-送信完了
     */
    @RequestMapping(value = "/report/confirm/{id}", method = RequestMethod.GET)
    public String reportConfirmPage(@PathVariable long id, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                    WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}

        ReportDto report = new ReportDto(databaseService.getReport(id));

        if (report.getOffer()!=null) {
            if (!auth.getProfileCode().equals(report.getOffer().getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }else if(report.getSubscriber()!=null) {
            if (!auth.getProfileCode().equals(report.getSubscriber().getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }

        setItemCount(auth);

        model.addAttribute("report", jsonObjectHelper.generate(report));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/report/cast_offer_report_confirm";
    }

    /**
     * 違反行為に関する通報
     */
    @RequestMapping(value = "/violation/{id}", method = RequestMethod.GET)
    public String violationPage(@PathVariable long id, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        ReportDto report = new ReportDto(databaseService.getReport(id));

        if (report.getOffer()!=null) {
            if (!auth.getProfileCode().equals(report.getOffer().getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }else if(report.getSubscriber()!=null) {
            if (!auth.getProfileCode().equals(report.getSubscriber().getProfileCode())) {
                return authenticationError(request, status, session);
            }
        }

        setItemCount(auth);

        model.addAttribute("report", jsonObjectHelper.generate(report));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/report/cast_offer_report_violation";
    }

    /**
     * 違反行為に関する通報-送信完了
     */
    @RequestMapping(value = "/violation/confirm", method = RequestMethod.GET)
    public String violationConfirmPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/report/cast_offer_report_violation_confirm";
    }

    /**
     * お知らせ一覧
     */
    @RequestMapping(value = "notice", method = RequestMethod.GET)
    public String getNoticePage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<NoticeForEndUserDto> page = databaseService.getAllNoticesForCasts((byte)2, 0, Constants.View.SIZE_PER_PAGE, databaseService.getModel(auth.getUserId()).getCurrentPrefecturesId());
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/notice/notice_list";
    }

    /**
     * お知らせ詳細
     */
    @RequestMapping(value = "notice/{id}", method = RequestMethod.GET)
    public String getNoticeDetails(@PathVariable String id, Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        NoticeForEndUserDto dto = new NoticeForEndUserDto(databaseService.getNotice(BigIntObfuscator.deobfuscate(id)));
        model.addAttribute("notice", jsonObjectHelper.generate(dto));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/notice/notice_detail";
    }

    /**
     * マイページ
     */
    @RequestMapping(value = "mypage", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getMypage(Model model, @ModelAttribute("auth") AuthModelDto auth, HttpSession session) {
        session.setMaxInactiveInterval(60*60*24*7);
        if(auth.getUserId() == null)auth.setUserId((long)0);

        if(auth.getUserId() != (long)0)databaseService.updateLastLogin(auth.getUserId());
        setItemCount(auth);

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

        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("youtubeUrl", generateDisplayYoutube(youtubeUrl));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        // TODO取得
        List<TodoForCastDto> dto = databaseService.getTodoList(auth.getProfileCode(), auth.getUserId());
        if(dto != null && dto.size() > 5) dto = new ArrayList<TodoForCastDto>(dto.subList(0, 5));
        model.addAttribute("todos", jsonObjectHelper.generate(dto));

        // HBLAB 20210219  change from getNormal to getALL
        Page<NoticeForEndUserDto> notices = databaseService.getAllNoticesForCasts((byte)2, 0, 5, auth.getCurrentPrefecturesId());
        model.addAttribute("notices", notices);

        String profileCode = auth.getProfileCode();
        List<SkillDto> skill = databaseService.findByProfileCodeActive(profileCode);
        model.addAttribute("skill", jsonObjectHelper.generate(skill));
        model.addAttribute("registCnt", jsonObjectHelper.generate(skill.size()));

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        boolean hasBankAccount = databaseService.hasBankAccountById(auth.getUserId());
        model.addAttribute("hasBankAccount", hasBankAccount);

        return "model/cast/mypage";
    }

    /**
     * マイページ:合格率アップのヒント
     */
    @RequestMapping(value = "mypage/hint", method = RequestMethod.GET)
    public String getMypageHint(Model model, @ModelAttribute("auth") AuthModelDto auth) {
    	Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
        auth.setImagePath(modelOne.getBmsImageHash1());

        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/cast_mypage_hint";
    }

    /**
     * マイページ - プロフィールページ
     */
    @RequestMapping(value = "mypage/profile", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getMypageProfile(Model model, @ModelAttribute("auth") AuthModelDto auth, HttpSession session) {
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

        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(modelOne.getUserId());
        model.addAttribute("extendWebsites", jsonObjectHelper.generate(extendWebsites));
        model.addAttribute("youtubeUrl", generateDisplayYoutube(modelOne.getYoutubeUrl()));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        String profileCode = auth.getProfileCode();
        List<SkillDto> skill = databaseService.findByProfileCodeActive(profileCode);
        model.addAttribute("skill", jsonObjectHelper.generate(skill));
        model.addAttribute("registCnt", jsonObjectHelper.generate(skill.size()));

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        return "model/cast/mypage_profile";
    }

    /**
     * Youtube用のテンプレート変数を生成
     *
     * @param model
     * @param dto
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

    /**
     * プロフィール:基本情報編集画面
     */
    @RequestMapping(value = "profile/info", method = RequestMethod.GET)
    public String getProfileInfo(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
        List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(modelOne.getUserId());
        modelOne.setExtendWebsite(extendWebsites);
        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/cast_setting_info";
    }

    /**
     * プロフィール:プロフィール編集画面
     */
    @RequestMapping(value = "profile/profile", method = RequestMethod.GET)
    public String getProfileProfile(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);

        ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
        List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(modelOne.getUserId());
        modelOne.setExtendWebsite(extendWebsites);
        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/cast_setting_profile";
    }

    /**
     * 各種設定画面
     */
    @RequestMapping(value = "setting", method = RequestMethod.GET)
    public String getSettingPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if (userId == null) {
            userId = (long) 0;
        }
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        String agencyCode = modelRepository.findAgencyCodeByUserId(userId);
        boolean hasWithlabAgencyCode = false;
        boolean hasCocrecoAgencyCode = false;
        if (agencyCode != null && agencyCode.equals(agencyCodeMap.get(withlabId))) {
            hasWithlabAgencyCode = true;
        }
        Integer existConnect = databaseService.existsSystemIdConnect(auth.getUserId(),cocrecoId);
        if (existConnect != null) {
            hasCocrecoAgencyCode = true;
        }
        boolean isBelongToEnterprise = auth.isInProduction();
        

        model.addAttribute("hasWithlabAgencyCode", hasWithlabAgencyCode);
        model.addAttribute("hasCocrecoAgencyCode", hasCocrecoAgencyCode);
        model.addAttribute("isBelongToEnterprise", isBelongToEnterprise);

        return "model/setting/cast_mypage_setting";
    }

    /**
     * キャンセルポリシー画面
     */
    @RequestMapping(value = "cancel-policy", method = RequestMethod.GET)
    public String getCancelPolicy(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/setting/cancel_policy";
      }

    /**
     * TODO一覧画面
     */
    @RequestMapping(value = "todo", method = RequestMethod.GET)
    public String getTodoPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {

        List<TodoForCastDto> dto = databaseService.getTodoList(auth.getProfileCode(), auth.getUserId());
        setItemCount(auth);
        model.addAttribute("todoList", jsonObjectHelper.generate(dto));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/todo/list";
    }

    /**
     * パスワード再発行メール送信画面
     */
    @RequestMapping(value = "/public/password-reset", method = RequestMethod.GET)
    public String getPasswordResetPage(Model model) {
        //SEO
        model.addAttribute("titleValue","パスワードの再発行｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "パスワード,再発行");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE + "public/password-reset");
        return "model/public/password_reset";
    }

    /**
     * パスワード再発行画面メール送信
     */
    @Transactional(readOnly = false)
    @RequestMapping(value = "public/send-password-reset-mail", method = RequestMethod.POST)
    public String sendResetPasswordMail(@RequestParam String email) {
        String result;

        try {
            User model = databaseService.getModelByEmail(email).get();
            if (model == null) {
                return "redirect:password-reset?notfound";
            }
            final String mailBody = Long.toString(model.getId()) + "/" + model.getToken();
            mailerService.sendMail(email, "【CLOUDCASTING】パスワード再設定", mailMessageService.forgetModelPassword(model.getName(),mailBody));
            return "model/public/password_reset_mail";
        } catch (Exception e) {
            result = "error";
        }

        return "redirect:password-reset?" + result;
    }

    /**
     * パスワード再発行メール記載URL画面表示
     */
    @RequestMapping(value = "public/password-reset/{id}/{token}", method = RequestMethod.GET)
    public String showResetPassword(@PathVariable long id, @PathVariable String token,Model model) {
        model.addAttribute("modelId", id);
        model.addAttribute("modelToken", token);
        return "model/public/password_input";
    }

    /**
     * パスワード再発行処理
     */
    @Transactional(readOnly = false)
    @RequestMapping(value = "public/password-reset/{id}/{token}/send", method = RequestMethod.POST)
    public String executePasswordReset(@PathVariable long id, @PathVariable String token, @RequestParam String password) {
        if (databaseService.resetCastPassword(id, token, password)) {
            return "model/public/password_reset_finished";
        }
        return "error";
    }

    /**
     * プロフィール:プロフィール画像編集画面
     */
    @RequestMapping(value = "/profile/image", method = RequestMethod.GET)
    public String getProfileImages(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/cast_setting_photo";
    }

    /**
     * プロフィール:お仕事希望条件編集画面
     */
    @RequestMapping(value = "/profile/jobconditions", method = RequestMethod.GET)
    public String getProfileJobConditions(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
        List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(modelOne.getUserId());
        modelOne.setExtendWebsite(extendWebsites);
        model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/cast_setting_jobconditions";
    }

    /**
     * スキル設定画面
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/skilllist", method = RequestMethod.GET)
    public String getSkill(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        String profileCode = auth.getProfileCode();

        //プロフィールコードを取得できなければERROR
        if ( profileCode!=null ) {
            List<SkillDto> list = databaseService.findByProfileCodeActive(profileCode);
            model.addAttribute("list", jsonObjectHelper.generate(list));
            model.addAttribute("registCnt", jsonObjectHelper.generate(list.size()));

            List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
            model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

            setItemCount(auth);
            model.addAttribute("auth", jsonObjectHelper.generate(auth));
            return "model/cast/cast_skilllist";
        } else {
            return "redirect:/404";
        }
    }

    /**
     * スキル設定新規登録
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/skill/edit", method = RequestMethod.GET)
    public String newSkill(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        String profileCode = auth.getProfileCode();

        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));
        model.addAttribute("skill", null);

        int regPin = databaseService.numPinOn(profileCode);
        model.addAttribute("regPin", jsonObjectHelper.generate(regPin));

        return "model/cast/cast_setting_skills";
    }


    /**
     * スキル設定編集
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/skill/edit/{encId}", method = RequestMethod.GET)
    public String editSkill(Model model, @ModelAttribute("auth") AuthModelDto auth, @PathVariable String encId,
                            WebRequest request, SessionStatus status, HttpSession session) {
        String profileCode = auth.getProfileCode();

        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        //プロフィールコードを取得できなければERROR
        if ( profileCode!=null) {
            //IDで検索
            SkillDto dto = databaseService.getSkillById(encId);

            if (!profileCode.equals(dto.getProfileCode())) {
                return authenticationError(request, status, session);
            }
            model.addAttribute("skill", jsonObjectHelper.generate(dto));

            int regPin = databaseService.numPinOn(profileCode);
            model.addAttribute("regPin", jsonObjectHelper.generate(regPin));

            return "model/cast/cast_setting_skills";
        } else {
            return "redirect:/404";
        }
    }

    /*
     * 出演動画編集画面
     */
     @RequestMapping(value = "/setting/movie", method = RequestMethod.GET)
     public String getMoviePage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
         Long userId = auth.getUserId();
         if(userId == null){ userId = (long)0;}
         setItemCount(auth);
         ModelProfileDto modelOne = new ModelProfileDto(databaseService.getModel(auth.getUserId()));
         model.addAttribute("modelOne", jsonObjectHelper.generate(modelOne));
         model.addAttribute("auth", jsonObjectHelper.generate(auth));
         return "model/setting/movie";
     }

    /**
     * LINE通知設定
     */
    @RequestMapping("/setting/line")
    @Transactional(readOnly = false)
    public String getLinePage(Model model, @ModelAttribute("auth") AuthModelDto auth) throws IOException {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        // hblab add 29/04/2021
        SnsLight sns = databaseService.getSnsByUserId(userId);
        boolean hasLine = (sns != null && sns.getLineAccessToken()!= null) ? lineNotify.checkCode(sns) : false;
        model.addAttribute("sns", jsonObjectHelper.generate(sns));
        model.addAttribute("hasLine", jsonObjectHelper.generate(hasLine));
        //return "model/setting/line_certification";
        return "model/setting/cast_setting_LINE";
    }

    @RequestMapping("/id-connect/{code}")
    @Transactional(readOnly = false)
    public String getWithLabConnectPage(Model model, @ModelAttribute("auth") AuthModelDto auth,  @PathVariable Integer code,
                                        @SessionAttribute(value = "uidHashed", required = false) String uidHashed) throws IOException {
        boolean hasLinkedOP = false;
        String authenticationUrl = opService.getOauth2AuthenticationUrl(code, Constants.OpenProvider.PRE_CONNECT_REGISTRATION_ID);
        Integer connectSystemId = null;
        String agencyCode = modelRepository.findAgencyCodeByUserId(auth.getUserId());
        Integer existConnect = databaseService.existsSystemIdConnect(auth.getUserId(),code);
        List<Integer> list = new ArrayList<Integer>(systemTypeMap.keySet());
        if (agencyCode == null && code != cocrecoId)
            throw new BCCBadRequestException("Agency_codeがみつかりません。");
        if ( systemTypeMap.containsKey(code) && (agencyCode.equals(agencyCodeMap.get(code)) || (code == cocrecoId && existConnect != null))) {
            connectSystemId = code;
        } else {
            throw new BCCBadRequestException("agency_code が正しくないです。");
        }
         if (databaseService.hasLinked(auth.getUserId(), code)) {
            hasLinkedOP = true;
        }

        Integer isConnect = databaseService.findSystemIdConnect(auth.getUserId(), connectSystemId);
        setItemCount(auth);
        model.addAttribute("authenticationUrl", authenticationUrl);
        model.addAttribute("connectSystemId", connectSystemId);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("hasLinkedOP", hasLinkedOP);
        model.addAttribute("isConnect", isConnect != null);
        model.addAttribute("uidHashed", jsonObjectHelper.generate(uidHashed));
        session.setAttribute(Constants.OpenProvider.SESSION_AUTH, SecurityContextHolder.getContext().getAuthentication());
        session.removeAttribute("uidHashed");
        return "model/setting/cast_setting_connect_system";
    }

    /**
     * LINE認証callback
     */
    @RequestMapping(value = "/line/callback", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getLineCallbackPage(Model model, @RequestParam(required = false) String code,@RequestParam(required = false) String state, @ModelAttribute("auth") AuthModelDto auth) {
        String accessToken = null;

        if(!code.isEmpty())accessToken = lineNotify.getAccessToken(code);

        if(!accessToken.isEmpty()){
            lineNotify.callEvent(accessToken,"LINE通知設定が完了しました");
            databaseService.saveLineAccessToken(accessToken, auth.getUserId());
        }
        //return "model/terms/terms_top";

        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/setting/cast_setting_LINE_done";
    }

     /**
     * メアド変更画面
     */
    @RequestMapping(value = "/setting/mail", method = RequestMethod.GET)
    public String getMailPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        ModelItemsCountDto listNum = databaseService.findNumbersOfModel(auth.getProfileCode(), userId);
        auth.setItemCount(listNum);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("mail", jsonObjectHelper.generate(databaseService.getModel(auth.getUserId()).getUser().getEmail()));
        return "model/setting/cast_setting_mail";
    }

    /**
     * 登録解除の確認画面
     */
    @RequestMapping(value = "/setting/invalid", method = RequestMethod.GET)
    public String getInvalidPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if (userId == null) {
            userId = (long) 0;
        }
        setItemCount(auth);

        int countDoingJob = databaseService.countDoingJob(userId);
        boolean canExit = countDoingJob == 0;
        if (!Objects.equals(databaseService.countOfferPassedInThePast(userId), databaseService.countReportFinishForCast(userId))) {
            canExit = false;
        }

        model.addAttribute("exit", canExit);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/setting/invalid";
    }

    /**
     * パスワード設定画面
     */
    @RequestMapping(value = "/setting/password", method = RequestMethod.GET)
    public String getPasswordChangePage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/setting/cast_setting_password";
    }

    /**
     * sns設定画面
     */
    @RequestMapping(value = "/setting/sns", method = RequestMethod.GET)
    public String getSnsPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        jp.cloudcasting.bijin.common.entity.Model entity = databaseService.getModel(auth.getUserId());

        if(entity!=null) {
        	model.addAttribute("sns", jsonObjectHelper.generate(new SnsDto(entity)));
        }

        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        return "model/setting/sns";
    }

    /**
     * instagram設定画面
     */
    @RequestMapping(value = "/setting/sns/instagram", method = RequestMethod.GET)
    public String getInstagramSettingPage(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        jp.cloudcasting.bijin.common.entity.Model entity = databaseService.getModel(auth.getUserId());

        if(entity!=null) {
            model.addAttribute("instagram", jsonObjectHelper.generate(new InstagramDetailDto(entity)));
        }
        model.addAttribute("auth", jsonObjectHelper.generate(auth));

        return "model/setting/sns_instagram_input";
    }

    /**
     * twitter認証callback先
     * @param oauth_token
     * @param oauth_verifier
     * @param request
     * @param response
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/twitter/callback", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String twitterCallback(
                        @RequestParam(value = "oauth_token", required = false) String oauth_token,
                        @RequestParam(value = "oauth_verifier", required = false) String oauth_verifier,
                        HttpServletRequest request,
                        HttpServletResponse response,
                        Model model,
                        @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        ModelItemsCountDto listNum = databaseService.findNumbersOfModel(auth.getProfileCode(), userId);
        auth.setItemCount(listNum);
        twitterService.update(auth.getUserId(), oauth_token, oauth_verifier, request, response);
        return "redirect:/cast/profile/profile";
    }

    /**
     * facebook認証callback先
     * @param code
     * @param state
     * @param request
     * @param response
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value ="/facebook/callback", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String facebookCallback(
                        @RequestParam(value = "code", required = false) String code,
                        @RequestParam(value = "state", required = false) String state,
                        HttpServletRequest request,
                        HttpServletResponse response,
                        Model model,
                        @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        facebookService.getAccessToken(auth.getUserId(), code, state, request, response);
        model.addAttribute("sns", jsonObjectHelper.generate(new SnsDto(databaseService.getModel(auth.getUserId()))));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/setting/sns";
    }

    /**
     * instagram認証callback先
     * @param code
     * @param request
     * @param response
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value ="/instagram/callback", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String instagramCallback(
            @RequestParam(value = "code", required = false) String code,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            @ModelAttribute("auth") AuthModelDto auth) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        instagramApiService.getAccessToken(auth.getUserId(), code);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("sns", jsonObjectHelper.generate(new SnsDto(databaseService.getModel(auth.getUserId()))));
        return "model/setting/sns";
    }

    /**
     * 支払情報画面
     */
    @RequestMapping(value = "job/payment/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getpaymentDetailPage(@PathVariable String obfuscatedJobId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                       WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        BankAccountDto bankAccount = new BankAccountDto(databaseService.getModel(auth.getUserId()));
        SubscriberDto subscriberDto = null;
        OfferDto offer = null;
        if(job.getJobType() == 0){
            subscriberDto = databaseService.getSubscriberDto(jobId,auth.getProfileCode());
            model.addAttribute("subscriber", jsonObjectHelper.generate(subscriberDto));
            model.addAttribute("offer", null);
        }else{
            offer = new OfferDto(databaseService.getOfferDetail(jobId,auth.getUserId()));
            model.addAttribute("subscriber", null);
            model.addAttribute("offer", jsonObjectHelper.generate(offer));
        }

        if (subscriberDto==null && offer == null) {
            return authenticationError(request, status, session);
        }

        setItemCount(auth);

        boolean commissionFlag = databaseService.adaptedServiceCommissionCheck(subscriberDto, job.getJobType(), job.getRegisterDatetime());
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("bankAccount", jsonObjectHelper.generate(bankAccount));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("commissionFlag", jsonObjectHelper.generate(commissionFlag));
        return "model/job/payment_detail";
    }

    /**
     * お仕事明細書一覧画面
    */
    @RequestMapping(value = "/payment/list", method = RequestMethod.GET)
    @Transactional
    public String getPaymentListPage( Model model, @ModelAttribute("auth") AuthModelDto auth) {
    	Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        setItemCount(auth);
        Page<PaymentDetailDto> page = databaseService.getPaymentListPage(auth.getUserId(),auth.getProfileCode()
                , 0,Constants.View.SIZE_PER_PAGE,"month", "desc");

        Integer paymentRecordCount = adminPaymentRecordRepository.countPaymentRecord(auth.getProfileCode());

        model.addAttribute("page", jsonObjectHelper.generate(page));
        //model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("workEndTimeList", jsonObjectHelper.generate(databaseService.getUpdateWorkEndDatetimeDto(auth.getUserId(),auth.getProfileCode())));
        model.addAttribute("initJobType",jsonObjectHelper.generate(""));
        model.addAttribute("initSelect",jsonObjectHelper.generate("2"));
        model.addAttribute("paymentRecordCount", jsonObjectHelper.generate(paymentRecordCount));
        return "model/payment/payment_list";
    }

    /**
     * お仕事明細書詳細画面
     */
    @RequestMapping(value = "/payment/detail/{obfuscatedJobId}", method = RequestMethod.GET)
    public String getpaymentDetail(@PathVariable String obfuscatedJobId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                   WebRequest request, SessionStatus status, HttpSession session) {
        Long userId = auth.getUserId();
        if(userId == null){ userId = (long)0;}
        final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
        Job entity = databaseService.getJob(jobId);
        SubscriberDto subscriber = null;
        OfferDto offer = null;
        int addFee = 0;
        List<UpdateFeeDto> dto = new ArrayList<>();
        List<UpdateFeeDto> updateFeedto = new ArrayList<>();

        int cntReporter = 0;

        if(entity.getJobType() == 0){
            subscriber = databaseService.getSubscriberDto(jobId,auth.getProfileCode());
            model.addAttribute("subscriber", jsonObjectHelper.generate(subscriber));
            model.addAttribute("offer", null);
            dto = databaseService.getUpdateFeeDtoList(subscriber.getId(),entity.getJobType());
            updateFeedto = databaseService.getUpdateFeeDtoListByAddFee(subscriber.getId(),entity.getJobType());
            for(UpdateFeeDto updateFee : updateFeedto){
                if(updateFee.isIncreaseFlag()){
                    addFee = addFee + updateFee.getAddFee();
                }else{
                    addFee = addFee + (updateFee.getAddFee() * -1);
                }
            }

            cntReporter = databaseService.numReportSubscriberForJobId(jobId);
        }else{
            Offer offerEntity = databaseService.getOfferDetail(jobId,auth.getUserId());
            if (offerEntity!=null) {
                offer = new OfferDto(offerEntity);
                dto = databaseService.getUpdateFeeDtoList(offer.getId(),entity.getJobType());
                updateFeedto = databaseService.getUpdateFeeDtoListByAddFee(offer.getId(),entity.getJobType());
                for(UpdateFeeDto updateFee : updateFeedto){
                    if(updateFee.isIncreaseFlag()){
                        addFee = addFee + updateFee.getAddFee();
                    }else{
                        addFee = addFee + (updateFee.getAddFee() * -1);
                    }
                }

                cntReporter = databaseService.numReportOffer(offer.getId());
            }
            model.addAttribute("subscriber", null);
            model.addAttribute("offer", jsonObjectHelper.generate(offer));
        }

        if (subscriber==null && offer == null) {
            return authenticationError(request, status, session);
        }

        setItemCount(auth);

        PaymentDetailDto job = new PaymentDetailDto(entity,addFee,dto,auth.getUserId());
        JobDto job2 = new JobDto(databaseService.getJob(jobId));
        ClientDto client = new ClientDto(databaseService.getClient(job2.getClientId()));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        model.addAttribute("cntReporter", jsonObjectHelper.generate(cntReporter));
        model.addAttribute("updateOrder", jsonObjectHelper.generate(updateFeedto));

        LocalDateTime workStartDateTime = DateTimeUtils.toLocalDateTime(entity.getWorkStartDatetime());
        OperationDetailEntity operation = operationDetailService.getOperationDetailByJobIdAndModelId(jobId, userId);
        if (ObjectUtils.isNotEmpty(operation) && ObjectUtils.isNotEmpty(operation.getOperationStartDatetime())) {
            workStartDateTime = DateTimeUtils.toLocalDateTime(operation.getOperationStartDatetime());
        }

        // Start Invoice 1/10/2023
        if (cciProperties.isStartCCInvoice(workStartDateTime)) {
            jp.cloudcasting.bijin.v2.model.dto.PaymentDetailDto paymentDetail =
                    castPaymentService.getPaymentDetail(jobId, auth.getUserId(), false);
            model.addAttribute("paymentDetail", jsonObjectHelper.generate(paymentDetail));

            return "model/payment/cast_offer_payment_detail_v2";
        } else {
            return "model/payment/cast_offer_payment_detail";
        }
    }

    @RequestMapping(value = "/payment/statement/{obfuscatedPaymentId}", method = RequestMethod.GET)
    @Transactional
    public String getpaymentStatementDetail(@PathVariable String obfuscatedPaymentId, Model model, @ModelAttribute("auth") AuthModelDto auth,
                                   WebRequest request, SessionStatus status, HttpSession session) {

        Long userId = auth.getUserId();
        if(userId == null){ userId = 0L;}
        setItemCount(auth);
        final long paymentId = BigIntObfuscator.deobfuscate(obfuscatedPaymentId);
        CastPaymentStatementMonthDetailPageDto paymentMonth = databaseService.getPaymentMonthDetail(paymentId);
        String profileCode = paymentMonth.getProfileCode();
        Date paymentDate = paymentMonth.getPaymentDate();
        Calendar cal = Calendar.getInstance();
        cal.setTime(paymentDate);
        List<CastPaymentStatementDetailPageDto> paymentDetails = databaseService.getPaymentStatementDetail(profileCode, paymentDate, paymentMonth.getVersion());

        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        model.addAttribute("paymentMonth", jsonObjectHelper.generate(paymentMonth));
        model.addAttribute("paymentDetail", jsonObjectHelper.generate(paymentDetails));
        if(paymentMonth.getVersion() == 2) {
            return "model/payment/cast_payment_detail_v2";
        }
        return "model/payment/cast_payment_detail";
    }

    /**
     * 支払調書
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "/payment/receipt", method = RequestMethod.GET)
    public String getPaymentReceipt(Model model, @ModelAttribute("auth") AuthModelDto auth) {
    		Long userId = auth.getUserId();
        if (userId == null) { userId = (long)0; }
        AdminPaymentRecord record = adminPaymentRecordRepository.findOneByProfileCode(auth.getProfileCode());
        AdminPaymentRecordDto recordDto = new AdminPaymentRecordDto(record);
        model.addAttribute("record", recordDto);
        return "admin/payment/receipt_for_cast";
    }

    /**
     * キャンペーン遷移用
     */
    @RequestMapping(value = "/campaign", method = RequestMethod.GET)
    public String getCampaign(Model model, @ModelAttribute("auth") AuthModelDto auth) {
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        return "model/cast/campaign_new_client";
    }


    /**
     * エンタープライズ用のメッセージ
     *
     * @param model
     * @param auth
     * @param senderId
     * @param receiverId
     * @return
     */
    @RequestMapping(value = "/enterprise/message/{enterpriseUserId}/{castUserId}", method = RequestMethod.GET)
    public String getEnterpriseMessage(
            Model model,
            @ModelAttribute("auth") AuthModelDto auth,
            @PathVariable long enterpriseUserId,
            @PathVariable long castUserId
    ) {
        setItemCount(auth);
        model.addAttribute("auth", jsonObjectHelper.generate(auth));
        ModelForCast cast = modelForCastRepository.findOneById(auth.getUserId());
        if (Objects.nonNull(cast.getAgencyCode())) {

            if(Objects.nonNull(cast.getOrganizerId())) {
                ClientSimple client = databaseService.getClientSimpleByAgencyCode(cast.getAgencyCode());
                model.addAttribute("client", client);
            } else {
                ClientSimple agent = databaseService.getClientSimpleAgentByAgencyCode(cast.getAgencyCode());
                if (Objects.nonNull(agent)) {
                    model.addAttribute("client", agent);
                }
            }
        }

        List<CommonMessage> messages = enterpriseDatabaseService.getCommonMessages(enterpriseUserId, castUserId);
        model.addAttribute("messages", jsonObjectHelper.generate(messages));

        model.addAttribute("enterpriseUserId", enterpriseUserId);
        model.addAttribute("castUserId", castUserId);

        return "model/message/enterprise_message_detail";
    }

    /**
     *
     *
     * @param agencyCode
     * @return
     */
    private Long getUserIdByAgencyCode(String agencyCode) {
        Optional<Agency> agency = databaseService.getAgencyByCode(agencyCode);
        if (agency.isPresent()) {
            return agency.get().getUserId();
        } else {
            ClientSimple client = databaseService.getClientSimpleByAgencyCode(agencyCode);
            if (Objects.nonNull(client)) {
                return client.getId();
            }
        }
        return null;
    }

    /**
     * 共通）認証エラー
     */
    private String authenticationError(WebRequest request, SessionStatus status, HttpSession session){
        status.setComplete();
        request.removeAttribute("auth", WebRequest.SCOPE_SESSION);
        session.invalidate();
        return "redirect:/cast/login-form";
    }

    /**
     * contactインデックス
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "/support", method = RequestMethod.GET)
    public String top(Model model) {

        model.addAttribute("titleValue", CONTACT_DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", CONTACT_DEFAULT_DESCRIPTION);

        return "contact/model/contact_top";
    }

    @RequestMapping(value = "/support/thanks", method = RequestMethod.GET)
    public String thanks(Model model) {

        model.addAttribute("titleValue", CONTACT_DEFAULT_TITLE);
        model.addAttribute("discriptionCommonValue", CONTACT_DEFAULT_DESCRIPTION);

        return "contact/model/contact_thanks";
    }

    /**
     * @param form
     * @param files
     * @return
     * @throws MessagingException
     * @throws IOException
     */
    @RequestMapping(value = "/support/mail", method = RequestMethod.POST)
    public String sendMailSupport(
            @RequestPart("form") CastSupportForm form
            , @RequestPart("files") List<MultipartFile> files
            , HttpServletRequest request) throws IOException {
        List<String> imageNames = new ArrayList<>();
        String subject = "【CLOUDCASTING】お問い合わせありがとうございました。";
        String body = makeMailBodyForCastSupport(form, files, imageNames, ipAddressService.getIpAddress(request));
        String directory = getImageUploadDirectory();
        List<File> attachFiles = getFileListAttachInLine(files, imageNames, form, directory);
        CompletableFuture<Void> mailThread = CompletableFuture.runAsync(() -> {
            try {
                //Send mail to cast support address
                mailerService.sendHtmlMailMultiAttachFileInLine(Constants.CastSupport.MAIL_TO, subject, body, attachFiles);
                //Send mail to cast address
                mailerService.sendHtmlMailMultiAttachFileInLine(
                        form.getEmail(),
                        subject,
                        makeMailBodyForCastSupport(form, files, imageNames, null),
                        attachFiles);
            } catch (MessagingException e) {
                e.printStackTrace();
            } finally {
                fileService.deleteDirectoryForced(new File(System.getProperty("user.dir") + "/src/main/resources/static/uploaded/" + directory));
            }
        });
        return "redirect:/cast/support/thanks";
    }

    /**
     *
     * @return
     */
    public String getImageUploadDirectory(){
        Random random = new Random();
        int folderId = random.nextInt(1000000);
        return Constants.CastSupport.DIRECTORY + "/" + folderId + "/";
    }

    /**
     * @param files
     * @param nameList
     * @param form
     * @param directory
     * @return
     * @throws IOException
     */
    public List<File> getFileListAttachInLine(List<MultipartFile> files, List<String> nameList, CastSupportForm form, String directory) throws IOException {
        List<File> attachFiles = new ArrayList<>();
        if (files != null && files.size() != 0) {
            String[] imageNames = new String[nameList.size()];
            imageNames = nameList.toArray(imageNames);
            final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, imageNames, form);
            for (String key : uploadList.keySet()) {
                fileService.createUploadedFile(uploadList.get(key), directory + key);
                attachFiles.add(new File(System.getProperty("user.dir") + "/src/main/resources/static/uploaded/" + directory + key));
            }
        }
        return attachFiles;
    }

    /**
     * Create mail body for cast support
     *
     * @param form
     * @param files
     * @return
     */
    public String makeMailBodyForCastSupport(
            CastSupportForm form
            , List<MultipartFile> files
            , List<String> imageNames
            , String ip) {
        StringBuilder body = new StringBuilder();
        body.append("<div style=\"color:#000000;display:block;\">");
        body.append(form.getRealName() + " 様<br/><br/>");
        body.append("この度はCLOUDCASTINGにお問い合わせいただき、ありがとうございました。<br/>");
        body.append("できるだけ早くCLOUDCASTING キャスト事務局よりご回答させていただきます。<br/><br/>");
        body.append("※メールでのお問い合わせは、お時間をいただく場合がございます。<br/>");
        body.append("今しばらくお待ちいただければ幸いです。<br/><br/><br/>");
        body.append("以下の内容でお問い合わせを受付いたしました。<br/><br/>");
        body.append("＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝<br/><br/>");
        if (form.getProfileCode() != null) body.append("【 プロフィールコード 】" + form.getProfileCode());
        body.append("<br/>【 本名 】 " + form.getRealName());
        body.append("<br/>【 登録ニックネーム 】" + form.getNickName());
        body.append("<br/>【 生年月日 】 " + form.getBirthDay());
        body.append("<br/>【 Email 】 " + form.getEmail());
        long inquiryType = Optional.ofNullable(form.getContactOption()).orElse(0L);
        body.append("<br/>【 お問い合わせ種別 】 " + Constants.CastSupport.CONTACT_TYPE_LABEL.get(inquiryType));
        if (inquiryType == 1L && form.getReceivableEmail() != null) {
            body.append("<br/>【 新しく登録するメールアドレス 】 " + form.getReceivableEmail());
        }

        if (inquiryType == 2L) {
            setDeviceInfoToMailSupport(body, form.getDevice(), form.getOsVersion());
            setImageIntoMailSupport(files, body, imageNames);
        }

        if ((inquiryType == 3L || inquiryType == 4L || inquiryType == 6L)) {
            setOfferIDToMailSupport(body, form.getOfferId());
        }

        if (inquiryType == 5L) {
            setDeviceInfoToMailSupport(body, form.getDevice(), form.getOsVersion());

        }

        if (inquiryType == 7L) {
            setOfferIDToMailSupport(body, form.getOfferId());
            if (form.getOfferName() != null) body.append("<br/>【 オファー名 】 " + form.getOfferName());
            if (form.getClientName() != null) body.append("<br/>【 クライアント名 】 " + form.getClientName());
            setImageIntoMailSupport(files, body, imageNames);
        }

        if (form.getMessage() != null) {
            body.append("<br/><div style=\"display: flex;white-space: pre-line;\">【 内容 】 <span>" + form.getMessage() + "</span></div>");
        }

        String currentTime = getCurrentTime();
        body.append("<br/>＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝<br/><br/>");
        if (ip != null){
            body.append("<br/>送信元IP: ").append(ip);
        }
        body.append("<br/>＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝＝<br/><br/>");
        body.append("送信日時：").append(currentTime);
        body.append("<br/><br/><br/><br/>");
        body.append("━━━━━━━━━━━━━━━━━━━━━<br/><br/>");
        body.append("クラウドキャスティング｜CLOUDCASTING<br/>");
        body.append(" https://cloudcasting.jp/cast/<br/><br/>");
        body.append("クラウドキャスティング事務局<br/>");
        body.append(" 平日 10:00 〜 19:00 （土日祝日休み）<br/><br/>");
        body.append("運営会社");
        body.append("　BIJIN&Co.株式会社(ビジンアンドカンパニー)<br/>");
        body.append("　https://www.bijin-co.jp<br/>");
        body.append("　〒153-0064<br/>");
        body.append("　東京都目黒区下目黒1-2-18<br/>");
        body.append("　横河ビルヂング2F<br/>");
        body.append("━━━━━━━━━━━━━━━━━━━━━");
        body.append("<span style=\"opacity: 0\"> ").append(currentTime).append(" </span></div>");
        return body.toString();
    }

    /**
     * Set image in line in mail support
     *
     * @param files
     * @param body
     */
    public void setImageIntoMailSupport(List<MultipartFile> files, StringBuilder body, List<String> imageNames) {
        for (int i = 0; i < files.size(); i++) {
            if (files.get(i) != null) {
                String filename = files.get(i).getOriginalFilename();
                int index = filename.lastIndexOf('.');
                String fileNameIgnoreExtension = filename.substring(0, index);
                imageNames.add(fileNameIgnoreExtension);
                body.append("<br/>" + Constants.CastSupport.PROFILE_IMAGE_LABEL.get(fileNameIgnoreExtension));
                body.append("<img style=\"width:180px;min-height:100px;display: block;margin-left: 9px;margin-top: 5px;\" src=\"cid:" + filename + "\"></img>");
            }
        }
    }


    /**
     * Set offer info in body mail support
     *
     * @param body
     * @param offerId
     */
    public void setOfferIDToMailSupport(StringBuilder body, String offerId) {
        if (offerId != null) {
            body.append("<br/>【 オファーID 】 " + offerId);
        }
    }

    /**
     * Set device info in body mail support
     *
     * @param body
     * @param device
     * @param osVersion
     */
    public void setDeviceInfoToMailSupport(StringBuilder body, String device, String osVersion) {
        if (device != null) {
            body.append("<br/>【 お使いの端末 】 " + device);
        }
        if (osVersion != null) {
            body.append("<br/>【 お使いの端末のOSバージョン 】 " + osVersion);
        }
    }

    /**
     * @return current time
     */
    public String getCurrentTime() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd (EEE) HH:mm:ss");
        Date currentTime = new Date();
        return dateFormat.format(currentTime);
    }

    public void setItemCount(AuthModelDto auth){
        ModelItemsCountDto listNum = databaseService.findNumbersOfModel(auth.getProfileCode(), auth.getUserId());
        auth.setItemCount(listNum);
    }

}
