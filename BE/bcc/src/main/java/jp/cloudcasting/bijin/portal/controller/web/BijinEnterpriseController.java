package jp.cloudcasting.bijin.portal.controller.web;


import java.io.IOException;
import java.lang.reflect.Array;
import java.util.*;
import java.text.SimpleDateFormat;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.entity.enterprise.*;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.portal.controller.api.BijinEnterpriseRestController;
import jp.cloudcasting.bijin.portal.helper.DateHelper;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.util.CsvResponseEntityCreator;
import jp.cloudcasting.bijin.v2.model.query.GetPaymentStatementByEpQuery;
import jp.cloudcasting.bijin.v2.service.PaymentStatementEpService;
import jp.cloudcasting.bijin.v2.service.ProductionPaymentStatementDetailService;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jp.cloudcasting.bijin.common.entity.enterprise.CastSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.ClientSummaryCount;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseProduction;
import jp.cloudcasting.bijin.common.repository.NoticeRepository;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTags;
import jp.cloudcasting.bijin.common.entity.enterprise.EnterpriseTemplates;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseTagsRepository;
import jp.cloudcasting.bijin.common.repository.enterprise.EnterpriseCastCsvRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.enterprise.EnterpriseDatabaseService;
import jp.cloudcasting.bijin.portal.dto.agent.ClientJobDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastManagementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseOfferDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastAgentManagementDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseMessageListDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.UpdateInformationDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseTagsDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseClientJobListDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterprisePossibleOfferDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseUpdateInformationDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseDoneOfferDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseCastCsvDto;
import jp.cloudcasting.bijin.portal.dto.enterprise.EnterpriseNotificationSettingDto;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.AgentMasterDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.helper.enterprise.WebHelper;
import jp.cloudcasting.bijin.portal.helper.enterprise.SummaryHelper;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.crypto.CryptoConverter;
import jp.cloudcasting.bijin.common.repository.ClientRepository;
import jp.cloudcasting.bijin.common.repository.EnterpriseJobsTagsRepository;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;


/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("enterprise")
@Transactional(readOnly = true)
public class BijinEnterpriseController extends UserTypeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BijinEnterpriseController.class);

    public static final String SUMMARY_DATE_FORMAT = "yyyy/MM";
    public static final String SUMMARY_YEAR_FORMAT = "yyyy";
    private static String CATEGORY = "enterprise";

    @Autowired
    DatabaseService databaseService;

    @Autowired
    EnterpriseDatabaseService enterpriseDatabaseService;

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    WebHelper webHelper;

    @Autowired
    SummaryHelper summaryHelper;

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    EnterpriseTagsRepository enterpriseTagsRepository;

    @Autowired
    EnterpriseJobsTagsRepository enterpriseJobsTagsRepository;

    @Autowired
    EnterpriseCastCsvRepository enterpriseCastCsvRepository;

    @Autowired
    LineNotify lineNotify;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PaymentStatementEpService paymentStatementEpService;

    @Autowired
    ProductionPaymentStatementDetailService productionPaymentStatementDetailService;

    public BijinEnterpriseController() {
        super(CATEGORY);
    }

    /**
     * ログインフォーム
     *
     * @return
     */
    @RequestMapping("login-form")
    public String getLoginPage() {
        return getLoginPath();
    }

    /**
     * ログイン
     *
     * @return
     */
    @RequestMapping(value = "login", method = RequestMethod.GET)
    public String login() {
        return CATEGORY + "/login";
    }

    /**
     * Document Root
     * ホームへリダイレクト
     *
     * @return
     */
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String root() {
        return "redirect:/" + CATEGORY + "/" + EnterpriseConstants.URL.REQUEST_MAPPING_HOME;
    }

    /***********************************************************************
     * ホーム
     ***********************************************************************/

    /**
     * HOME
     * ホーム
     *
     * @param model
     * @param auth
     * @param session
     * @return
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_HOME)
    @Transactional(readOnly = false)
    public String home(Model model, @ModelAttribute("auth") AuthUserDto auth, HttpServletRequest request, HttpSession session) {

        session.setMaxInactiveInterval(60*60*24*7);
        session.setAttribute("name", auth.getUser().getName());

        String agencyCode = getAgencyCode(auth);
        Long agencyId = getAuthAgencyId(auth);

        if (auth.getUser().getTypeId() == 3) {
            String castListImg = clientRepository.findCastListImgByUserId(auth.getUser().getId());
            if (castListImg != null && castListImg != "") {
                session.setAttribute("img", "/uploaded/castlist/" + agencyCode + "/" + castListImg);
            }
        }
        databaseService.updateLastLogin(auth.getUser().getId());

        // 更新情報取得
        Page<EnterpriseUpdateInformationDto> updateInformation = enterpriseDatabaseService.findUpdateInformation(agencyCode, 0, EnterpriseConstants.View.SIZE_OF_UPDATE_ON_HOME);
        model.addAttribute("updateInformation", updateInformation);

        // お知らせ取得
        Page<NoticeForEndUserDto> notices = enterpriseDatabaseService.findNoticesForEnterpriseWithPage(0, EnterpriseConstants.View.SIZE_OF_NOTIFICATION_ON_HOME);
        model.addAttribute("notices", notices);

        // 取得日付生成(Year)
        Date today = new Date();
        Date yesterday = DateHelper.addDay(today, -1);
        List<String> summaryYear = new ArrayList<>();
        summaryYear.add(DateHelper.makeDateString(yesterday, 0, SUMMARY_YEAR_FORMAT));
        summaryYear.add(DateHelper.makeDateString(yesterday, -12, SUMMARY_YEAR_FORMAT));
        model.addAttribute("summaryYear",jsonObjectHelper.generate(summaryYear));

        // 取得日付生成(Date)
        List<String> summaryDate = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat(SUMMARY_DATE_FORMAT);
        for (int i = 0; i < 12; i++) {
            summaryDate.add(DateHelper.makeDateString(yesterday, -i, SUMMARY_DATE_FORMAT));
        }
        model.addAttribute("summaryDate",jsonObjectHelper.generate(summaryDate));

        // 登録URL構築
        model.addAttribute("urlToRegisterCast", webHelper.makeUrlToRegisterCast(request, agencyCode));
        model.addAttribute("urlToRegisterClient", webHelper.makeUrlToRegisterClient(request, agencyCode));
        if(agencyCode != null) model.addAttribute("activeCastCount", summaryHelper.getActiveCastCount(agencyCode));
        if(agencyId > 0) model.addAttribute("activeClientCount", summaryHelper.getActiveClientCount(agencyId));

        model.addAttribute("user", auth);

        return CATEGORY + "/index";
    }

    /***********************************************************************
     * 更新一覧
     ***********************************************************************/

    /**
     * 更新一覧
     *
     * @param model
     * @param auth
     * @param session
     * @return
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_UPDATE)
    public String recent(
            Model model,
            HttpSession session,
            @ModelAttribute("auth") AuthUserDto auth
    ) {
        String agencyCode = getAgencyCode(auth);
        Page<EnterpriseUpdateInformationDto> updateInformation = enterpriseDatabaseService.findUpdateInformation(agencyCode, 0, EnterpriseConstants.View.SIZE_PER_PAGE);
        model.addAttribute("updateInformation", updateInformation);
        model.addAttribute("user", auth);
        return CATEGORY + "/update/index";
    }

    /***********************************************************************
     * お知らせ
     ***********************************************************************/

    /**
     * お知らせ画面
     *
     * @param model
     * @param auth
     * @param session
     * @return
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_INFO)
    public String notification(
            Model model,
            HttpSession session,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) Optional<Integer> p
    ) {
        int pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        Page<NoticeForEndUserDto> notices = enterpriseDatabaseService.findNoticesForEnterpriseWithPage(pageNumber - 1, EnterpriseConstants.View.NOTICE_PAGE_SIZE);
        model.addAttribute("page", jsonObjectHelper.generate(notices));
        model.addAttribute("user", auth);
        return CATEGORY + "/info/index";
    }

    /**
     * Enterprise notification detail
     * @param model
     * @param auth
     * @param notificationId
     * @return
     */
    @RequestMapping(value = "info/{notificationId}", method = RequestMethod.GET)
    public String getNotificationDetail(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable String notificationId) {
        long id = BigIntObfuscator.deobfuscate(notificationId);
        NoticeForEndUserDto notification = databaseService.getNotificationById(id);
        model.addAttribute("notification", notification);
        model.addAttribute("user", auth);
        return CATEGORY + "/info/detail";
    }

    /***********************************************************************
     * キャスト
     ***********************************************************************/

    /**
     * CAST
     * キャスト管理
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CAST_LIST, method = RequestMethod.GET)
    public String cast(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) Integer tid,
            @RequestParam(required = false) Optional<Integer> p,
            @RequestParam(required = false) Optional<Integer> s,
            @RequestParam(required = false) Optional<Integer> o,
            @RequestParam(required = false) Optional<String> q,
            @RequestParam(required = false) Optional<Byte> entry,
            @RequestParam(required = false) String casts
    )
    {
        // オフセット生成
        Integer page = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        page = (page < EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) ? EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER : page;
        int offset = page - 1;

        // ページサイズ
        Integer size = s.orElse(20);
        size = (size < EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE) ? EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE : size;

        // 検索ワード
        String query = q.orElse("");

        // 並び順
        Integer sortIndex = o.orElse(EnterpriseConstants.Cast.SORT_DEFAULT);
        Map<String, String> sort = EnterpriseConstants.Cast.SORT.get(sortIndex);

        // 返却
        model.addAttribute("queryWord", query);
        model.addAttribute("sortBy", sortIndex);

        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.ORGANIZER + ".*")) {
            // production
            Page<EnterpriseCastManagementDto> view = enterpriseDatabaseService.getCastManagementPage(null, null, tid,  null, null, getAuthOrganizerId(auth), getAuthAgencyCode(auth), offset, size, sort.get("column"), sort.get("order"), query, entry.orElse((byte)1));
            boolean isEntryNote = false;
            for (EnterpriseCastManagementDto dto : view.getContent()) {
                if(!dto.isEntryAbleProfileFlg()) {
                    isEntryNote = true;
                    break;
                }
            }
            model.addAttribute("isEntryNote", isEntryNote);
            model.addAttribute("page", jsonObjectHelper.generate(view));
            model.addAttribute("isProduction", jsonObjectHelper.generate(true));
        } else {
            // agency 元々はUserが存在しなかった為、organizer_id(= user_id)はnullになったが、今回の改修でnullにならない為、引っかからない
            Page<EnterpriseCastAgentManagementDto> view = enterpriseDatabaseService.getCastAgentManagementPage(null, null, tid,  null, null, null, getAuthAgencyCode(auth), offset, size,sort.get("column"),sort.get("order"), query);
            model.addAttribute("isEntryNote", false);
            model.addAttribute("page", jsonObjectHelper.generate(view));
            model.addAttribute("isProduction", jsonObjectHelper.generate(false));
        }

        // 設定したタグを全て取得
        List<EnterpriseTags> tags = enterpriseDatabaseService.getTagsByUserId(auth.getUser().getId());
        model.addAttribute("tags", jsonObjectHelper.generate(tags));
        model.addAttribute("selectedTagId", tid);

        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList =  databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        // cast管理判断
        model.addAttribute("isCast", true);

        model.addAttribute("entry", entry.orElse((byte)1));

        model.addAttribute("user", auth);

        if(casts == null) casts = "";
        String[] profileCodes = casts.split(",");
        String agencyCode = getAgencyCode(auth);
        Map<String, PublicModelProfileDto> models = new HashMap<String, PublicModelProfileDto>();
        for (int i = 0; i < profileCodes.length; i++) {
            PublicModelProfileDto modelDto = enterpriseDatabaseService.getModelByProfileCode(agencyCode, profileCodes[i]);
            if (modelDto != null) {
                models.put(modelDto.getProfileCode(), modelDto);
            }
            if(models.size() == 10) {
                break;
            }
        }
        model.addAttribute("models", jsonObjectHelper.generate(models));

        return CATEGORY + "/cast_manage/cast_manage";
    }

    /***********************************************************************
     * タグ
     ***********************************************************************/

    /**
     * CAST
     * タグ管理
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CAST_TAG, method = RequestMethod.GET)
    public String tag(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) Optional<Integer> p,
            @RequestParam(required = false) Optional<Integer> s,
            @RequestParam(required = false) Optional<String> o,
            @RequestParam(required = false) Optional<String> q
    )
    {
        // オフセット生成
        Integer page = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        page = (page < EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) ? EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER : page;
        int offset = page - 1;

        // ページサイズ
        Integer size = s.orElse(20);
        size = (size < EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE) ? EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE : size;

        // 検索ワード
        String query = q.orElse("");

        // 並び順
        String order = o.orElse(EnterpriseConstants.EnterpriseTags.SORT_SELECTED);

        // タグ取得
        Page<EnterpriseTagsDto> tags = enterpriseDatabaseService.getTags(auth.getUser().getId(), offset, size, query, order);
        model.addAttribute("tags", tags);

        // cast管理判断
        model.addAttribute("isCast", false);

        // page情報
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("query", query);
        model.addAttribute("order", order);

        model.addAttribute("user", auth);

        return CATEGORY + "/cast_manage/cast_manage";
    }

    /***********************************************************************
     * エントリー管理
     ***********************************************************************/

    /**
     * ENTRY
     * エントリー管理
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "entry", method = RequestMethod.GET)
    public String entry(Model model, @ModelAttribute("auth") AuthUserDto auth) {

        model.addAttribute("user", auth);

        return CATEGORY + "/offer-nomination";
    }

    /***********************************************************************
     * メッセージ管理
     ***********************************************************************/

    /**
     * MESSAGE
     * メッセージ管理
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_MESSAGE_CAST, method = RequestMethod.GET)
    public String message(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) Optional<Integer> p,
            @RequestParam(required = false) Optional<Integer> s,
            @RequestParam(required = false) Optional<String> o,
            @RequestParam(required = false) Optional<String> q
    ) {
        // オフセット生成
        Integer pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        pageNumber = (pageNumber < EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER) ? EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER : pageNumber;
        int offset = pageNumber - 1;

        // ページサイズ
        Integer size = s.orElse(20);
        size = (size < EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE) ? EnterpriseConstants.View.MINIMUN_SIZE_PER_PAGE : size;

        // 検索ワード
        String query = q.orElse("");

        // 並び順
        String order = o.orElse("latest_sent_at");

        model.addAttribute("query", query);
        model.addAttribute("order", order);

        // agency_code
        String agencyCode = getAgencyCode(auth);

        // キャスト取得
        Page<CastWithMessageDto> page = enterpriseDatabaseService.findCastsWithMessage(auth.getUser().getId(), agencyCode, offset, size, query, order);
        //model.addAttribute("page", page);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // テンプレート取得
        List<EnterpriseTemplates> templates = enterpriseDatabaseService.getTemplates(auth.getUser().getId());
        model.addAttribute("templates", jsonObjectHelper.generate(templates));

        // 自身のUser ID
        model.addAttribute("myUserId", auth.getUser().getId());

        model.addAttribute("user", auth);

        return CATEGORY + "/message/cast/message";
    }

    /**
     * MESSAGE メッセージ管理 (クライアントとのメッセージ)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_MESSAGE_CLIENT, method = RequestMethod.GET)
    public String clientMessage(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @RequestParam(required = false) Optional<Integer> p,
        @RequestParam(required = false) Optional<Integer> s,
        @RequestParam(required = false) Optional<Integer> o,
        @RequestParam(required = false) Optional<String> q,
        @RequestParam(required = false) Optional<Integer> r
        ) {

        // オフセット生成
        int pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        pageNumber --;
        // ページサイズ
        int size = s.orElse(Constants.View.SIZE_PER_PAGE);
        // 検索ワード
        String query = q.orElse("");
        // 並び順
        int order = o.orElse(0);
        // 絞り込み
        int refine = r.orElse(0);

        Page<EnterpriseMessageListDto> page = enterpriseDatabaseService.getClientMessage(getAgencyCode(auth), pageNumber, size, query, order, refine);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        HashMap map = new HashMap<String, String>();
        map.put("query", query);
        map.put("order", order);
        map.put("refine", refine);
        model.addAttribute("queryString", jsonObjectHelper.generate(map));

        model.addAttribute("user", auth);

        return CATEGORY + "/message/message_client";
    }

    /**
     * MESSAGE メッセージ管理 (クライアントとのメッセージ　オファー詳細)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_OFFER_DETAIL, method = RequestMethod.GET)
    public String offerDetail(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @RequestParam(required = false) Optional<Integer> p,
        @RequestParam(required = false) Optional<Integer> s,
        @RequestParam(required = false) Optional<Integer> o,
        @RequestParam(required = false) Optional<String> q,
        @RequestParam(required = false) Optional<Integer> r
        ) {

        // オフセット生成
        int pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        pageNumber --;
        // ページサイズ
        int size = s.orElse(Constants.View.SIZE_PER_PAGE);
        // 検索ワード
        String query = q.orElse("");
        // 並び順
        int order = o.orElse(0);
        // 絞り込み
        int refine = r.orElse(0);

        Page<EnterpriseMessageListDto> page = enterpriseDatabaseService.getClientMessage(getAgencyCode(auth), pageNumber, size, query, order, refine);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        HashMap map = new HashMap<String, String>();
        map.put("query", query);
        map.put("order", order);
        map.put("refine", refine);
        model.addAttribute("queryString", jsonObjectHelper.generate(map));

        model.addAttribute("user", auth);

        return CATEGORY + "/message/offer_detail";
    }

    /**
     * MESSAGE メッセージ管理 (クライアントとのメッセージ　メッセージ詳細)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_MESSAGE_DETAIL, method = RequestMethod.GET)
    public String messageDetail(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @RequestParam(required = false) Optional<Integer> p,
        @RequestParam(required = false) Optional<Integer> s,
        @RequestParam(required = false) Optional<Integer> o,
        @RequestParam(required = false) Optional<String> q,
        @RequestParam(required = false) Optional<Integer> r
        ) {

        // オフセット生成
        int pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        pageNumber --;
        // ページサイズ
        int size = s.orElse(Constants.View.SIZE_PER_PAGE);
        // 検索ワード
        String query = q.orElse("");
        // 並び順
        int order = o.orElse(0);
        // 絞り込み
        int refine = r.orElse(0);

        Page<EnterpriseMessageListDto> page = enterpriseDatabaseService.getClientMessage(getAgencyCode(auth), pageNumber, size, query, order, refine);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        HashMap map = new HashMap<String, String>();
        map.put("query", query);
        map.put("order", order);
        map.put("refine", refine);
        model.addAttribute("queryString", jsonObjectHelper.generate(map));

        model.addAttribute("user", auth);

        return CATEGORY + "/message/message_detail";
    }

    /**
     * MESSAGE メッセージ管理 (クライアントとのメッセージ　レポート)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REPORT, method = RequestMethod.GET)
    public String report(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth
        ) {

        HashMap map = new HashMap<String, String>();

        model.addAttribute("user", auth);

        return CATEGORY + "/message/report";
    }

    /**
     * 投稿原稿管理 (投稿原稿詳細)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_DRAFT_DETAIL, method = RequestMethod.GET)
    public String draftDetail(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable Integer snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_detail";
    }

    /**
     * 投稿原稿管理 (画像設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_IMAGE_DRAFT, method = RequestMethod.GET)
    public String imageDraft(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_image";
    }

    /**
     * 投稿原稿管理 (動画設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_MOVIE_DRAFT, method = RequestMethod.GET)
    public String movieDraft(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_movie";
    }

    /**
     * 投稿原稿管理 (投稿テキスト設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_TEXT_DRAFT, method = RequestMethod.GET)
    public String textDraft(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_text";
    }

    /**
     * 投稿原稿管理 (投稿テキスト設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_TEXT_DRAFT_EDIT, method = RequestMethod.GET)
    public String textDraftEdit(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_text_edit";
    }

    /**
     * 投稿原稿管理 (備考設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_NOTE_DRAFT, method = RequestMethod.GET)
    public String noteDraft(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_note";
    }

    /**
     * 投稿原稿管理 (備考設定)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_NOTE_DRAFT_EDIT, method = RequestMethod.GET)
    public String noteDraftEdit(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_note_edit";
    }

    /**
     * 投稿原稿管理 (クライアントからの回答)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REPLY_DRAFT, method = RequestMethod.GET)
    public String replyDraft(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostDraftId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostDraftId", snsPostDraftId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/draft/draft_reply";
    }

    /**
     * 投稿の報告管理 (投稿の報告詳細)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REPORT_DETAIL, method = RequestMethod.GET)
    public String reportDetail(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostReportId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostReportId", snsPostReportId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/report/report_detail";
    }

    /**
     * 投稿の報告管理 (投稿の報告作成)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CREATE_REPORT, method = RequestMethod.GET)
    public String createReport(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostReportId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostReportId", snsPostReportId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/report/create_report";
    }

    /**
     * 報告インサイト提出管理 (報告インサイト提出)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CREATE_INSIGHT, method = RequestMethod.GET)
    public String createInsight(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @PathVariable String jobId,
        @PathVariable String modelId,
        @PathVariable String snsPostReportId
        ) {

        HashMap map = new HashMap<String, String>();
        map.put("jobId", jobId);
        map.put("modelId", modelId);
        map.put("snsPostReportId", snsPostReportId);

        model.addAttribute("user", auth);

        return CATEGORY + "/message/insight/create_insight";
    }

    /**
     * MESSAGE メッセージ管理 (オファーのメッセージ)
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_MESSAGE_OFFER, method = RequestMethod.GET)
    public String offerMessage(
        Model model, 
        @ModelAttribute("auth") AuthUserDto auth,
        @RequestParam(required = false) Optional<Integer> p,
        @RequestParam(required = false) Optional<Integer> s,
        @RequestParam(required = false) Optional<Byte> o,
        @RequestParam(required = false) Optional<String> q
        ) {

        // オフセット生成
        int pageNumber = p.orElse(EnterpriseConstants.View.DEFAULT_START_PAGE_NUMBER);
        pageNumber --;
        // ページサイズ
        int size = s.orElse(Constants.View.SIZE_PER_PAGE);
        // 検索ワード
        String query = q.orElse("");
        // 並び順
        Byte status = o.orElse((byte)0);

        Page<EnterpriseMessageListDto> page = enterpriseDatabaseService.getOfferMessage(auth.getUser().getId(), getAgencyCode(auth), pageNumber, size, query, status);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        HashMap map = new HashMap<String, String>();
        map.put("query", query);
        map.put("status", status);
        model.addAttribute("queryString", jsonObjectHelper.generate(map));

        model.addAttribute("user", auth);

        return CATEGORY + "/message/message_offer";
    }

    /***********************************************************************
     * キャスト登録
     ***********************************************************************/

    /**
     * CAST REGISTER
     * キャスト登録
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REGISTER_CAST, method = RequestMethod.GET)
    public String registerCast(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("checkItems", jsonObjectHelper.generate(Constants.Model.CHECK_ITEMS));
        model.addAttribute("radioItems1", jsonObjectHelper.generate(Constants.Model.RADIO_ITEMS1));
        model.addAttribute("radioItems2", jsonObjectHelper.generate(Constants.Model.RADIO_ITEMS2));
        //model.addAttribute("me", jsonObjectHelper.generate(checkType(auth)));
        List<CastGenreDto> castGenreList =  databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // skill
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));
        model.addAttribute("skill", null);

        model.addAttribute("user", auth);

        return CATEGORY + "/register_cast/signup";
    }



    /***********************************************************************
     * オファー管理
     ***********************************************************************/

    /**
     * オファーTOP
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CREATE_OFFER, method = RequestMethod.GET)
    public String offerTop(Model model, @ModelAttribute("auth") AuthUserDto auth) {

        Page<EnterpriseClientJobListDto> page = databaseService.getEnterpriseJobsPage(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null, null, null, null, null);
        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("counts", jsonObjectHelper.generate(counts));
        model.addAttribute("typeId", jsonObjectHelper.generate(auth.getUser().getTypeId()));

        model.addAttribute("user", auth);
        
        return CATEGORY + "/offer/offer";
    }

    /**
     * オファー登録（募集）
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "offer-recruit", method = RequestMethod.GET)
    public String offerRecruit(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));

        List<EnterpriseTags> tagsList = enterpriseTagsRepository.findTagsListByUserId(auth.getUser().getId());
        model.addAttribute("tagsList", jsonObjectHelper.generate(tagsList));
        //hblab add 31/03/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        model.addAttribute("user", auth);

        return CATEGORY + "/offer/job-regist_1";
    }
    
    /**
     * オファー入力（募集 : 編集/コピー）
     */
    @RequestMapping(value = "offer-recruit/{jobToken}", method = RequestMethod.GET)
    public String createJobs(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable String jobToken,
            @RequestParam String mode) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("mode", jsonObjectHelper.generate(mode));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));

        List<EnterpriseTags> tagsList = enterpriseTagsRepository.findTagsListByUserId(auth.getUser().getId());
        model.addAttribute("tagsList", jsonObjectHelper.generate(tagsList));

        List<EnterpriseJobsTags> jobsTagsList = enterpriseJobsTagsRepository.findByJobIdInOrderByTagIdAsc(jobId);
        model.addAttribute("jobsTagsList", jsonObjectHelper.generate(jobsTagsList));

        model.addAttribute("user", auth);
        //hblab add 1/04/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        return CATEGORY + "/offer/job-regist_1";
    }

    /**
     * 募集案件入力画面
     */
    @RequestMapping(value = "offer-recruit/{step}/{jobToken}", method = RequestMethod.GET)
    public String createJobs(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable("step") int step,
            @PathVariable String jobToken) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("typeId", jsonObjectHelper.generate(auth.getUser().getTypeId()));
        
        if (step == 1) {

            List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
            model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

            List<EnterpriseTags> tagsList = enterpriseTagsRepository.findTagsListByUserId(auth.getUser().getId());
            model.addAttribute("tagsList", jsonObjectHelper.generate(tagsList));

            List<EnterpriseJobsTags> jobsTagsList = enterpriseJobsTagsRepository.findByJobIdInOrderByTagIdAsc(jobId);
            model.addAttribute("jobsTagsList", jsonObjectHelper.generate(jobsTagsList));
        }

        model.addAttribute("user", auth);

        return CATEGORY + "/offer/job-regist_" + String.valueOf(step);
    }

    /**
     * 指名オファー新規作成
     */
    @RequestMapping(value = "offer-nominate", method = RequestMethod.GET)
    public String getCastOfferCreate(Model model, @ModelAttribute("auth") AuthUserDto auth, @RequestParam(required = false) String casts) {
        if(casts == null) casts = "";
        String[] profileCodes = casts.split(",");
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        List<PublicModelProfileDto> models = new ArrayList<PublicModelProfileDto>();
        String agencyCode = getAgencyCode(auth);
        
        for (int i = 0; i < profileCodes.length; i++) {
            PublicModelProfileDto modelDto = enterpriseDatabaseService.getModelByProfileCode(agencyCode, profileCodes[i]);
            if (modelDto != null) {
                models.add(modelDto);
            }
            if(models.size() == 10) {
                break;
            }
        }
        model.addAttribute("job", jsonObjectHelper.generate(null));
        model.addAttribute("models", jsonObjectHelper.generate(models));
        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));

        model.addAttribute("user", auth);
        //hblab add 11/04/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        return CATEGORY + "/offer/offer-regist_1";
    }

    /**
     * 指名オファー編集
     */
    @RequestMapping(value = "offer-nominate/{step}/{jobToken}", method = RequestMethod.GET)
    public String getCastOfferEdit(Model model, @ModelAttribute("auth") AuthUserDto auth,
            @PathVariable("step") int step, @PathVariable String jobToken, WebRequest request, SessionStatus status,
            HttpSession session) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        if (job.getClientId() != auth.getUser().getId()) {
            return authenticationError(request, status, session);
        }
        model.addAttribute("job", jsonObjectHelper.generate(job));
        List<PublicModelProfileDto> models = new ArrayList<PublicModelProfileDto>();
        for (Long castId : job.getCastIds()) {
            PublicModelProfileDto modelDto = new PublicModelProfileDto(databaseService.getModel(castId));
            models.add(modelDto);
            
        }
        model.addAttribute("models", jsonObjectHelper.generate(models));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));
        model.addAttribute("typeId", jsonObjectHelper.generate(auth.getUser().getTypeId()));
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        model.addAttribute("user", auth);

        return CATEGORY + "/offer/offer-regist_" +  String.valueOf(step);
    }

    /***********************************************************************
     * クライアント管理
     ***********************************************************************/

    /**
     * 登録したクライアント一覧
     * @param model (NotNull)
     * @param auth (NotNull)
     * @return htmlPath
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REGISTER_CLIENT, method = RequestMethod.GET)
    public String getClientPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        // クライアント一覧取得
        Optional.ofNullable(auth.getAgency()).ifPresent(agency -> {
        Page<ClientDto> page = databaseService.getAgencyInClientList(
                    agency.getId(),     // agentId
                    0,                            // pageNumber 初期表示はページ番号「0」を設定
                    Constants.View.SIZE_PER_PAGE, // pageSize
                    null,                         // companyName
                    null,                         // kanaCompanyName
                    null,                         // sortColumn
                    null                          // sortOrder
                    );
            model.addAttribute("registedClientListPage", jsonObjectHelper.generate(page));
        });
        model.addAttribute("isShowClientList", true);

        model.addAttribute("user", auth);

        return CATEGORY + "/client/client-regist";
    }
    
    /**
     * 登録したクライアントのオファー
     * @param model (NotNull)
     * @param auth (NotNull)
     * @return htmlPath
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_CLIENT_OFFER)
    public String getClientOfferListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Optional.ofNullable(auth.getAgency()).ifPresent(agency -> {
            Page<ClientJobDto> page = databaseService.getAgentClientJobsPage(
                    auth.getUser().getId(),               // organizer
                    auth.getAgency(),             // agency
                    0,                            // pageNumber
                    Constants.View.SIZE_PER_PAGE, // pageSize
                    null,                         // requestNum
                    null,                         // sortColumn
                    null,                         // order
                    null,                         // searchValue
                    null,                         // searchColumn
                    (byte)0,                      // jobType
                    false,                        // pageFlag
                    false                         // castFlag
            );
            model.addAttribute("registedClientOfferPage", jsonObjectHelper.generate(page));
        });
        model.addAttribute("isShowClientOffer", true);

        model.addAttribute("user", auth);

        return CATEGORY + "/client/client-regist";
    }


    /***********************************************************************
     * アカウント設定
     ***********************************************************************/

    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_SETTING, method = RequestMethod.GET)
    public String setting(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @ModelAttribute("message") String message
    ) {
        
        model.addAttribute("agencyCode", getAgencyCode(auth));
        EnterpriseProduction enterpriseProduction = enterpriseDatabaseService.getProduction(auth.getUser().getId());
        if (auth.getAgency() != null){
            enterpriseProduction.setName(auth.getAgency().getAgencyName());
            enterpriseProduction.setKana(auth.getAgency().getAgencyKana());
            enterpriseProduction.setEmail(auth.getAgency().getEmail());
        }
        model.addAttribute("enterpriseProduction", jsonObjectHelper.generate(enterpriseProduction));

        List<EnterpriseTemplates> enterpriseTemplates = enterpriseDatabaseService.getTemplates(auth.getUser().getId());
        model.addAttribute("enterpriseTemplates", enterpriseTemplates);
        EnterpriseNotificationSettingDto enterpriseNotificationSetting = enterpriseDatabaseService.getNotification(auth.getUser().getId(), getAgencyCode(auth));
        model.addAttribute("enterpriseNotification", jsonObjectHelper.generate(enterpriseNotificationSetting));

        model.addAttribute("user", auth);

        return CATEGORY + "/setting/setting";
    }

    /**
     * LINE認証callback
     */
    @RequestMapping(value = "/line/callback", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getLineCallbackPage(
            @RequestParam(required = false)String code,
            @RequestParam(required = false) String state,
            @ModelAttribute("auth") AuthUserDto auth,
            RedirectAttributes redirectAttributes
    ) {
        LOGGER.info("*** LINE CALLBACK ***");

        String accessToken = null;

        if (!code.isEmpty()) {
            LOGGER.info("code: " + code);
            accessToken = lineNotify.getAccessTokenAtEnterprise(code);
        }

        if (!accessToken.isEmpty()) {
            lineNotify.callEvent(accessToken,"LINE通知設定が完了しました");
            enterpriseDatabaseService.saveLineAccessToken(accessToken, auth.getUser().getId());
        }

        redirectAttributes.addFlashAttribute("message", "LINE通知設定が完了しました");
        return "redirect:/" + CATEGORY + "/" + EnterpriseConstants.URL.REQUEST_MAPPING_SETTING;
    }
    
    /***********************************************
     * エントリー管理
     ***********************************************/

    /**
     * エントリー可能オファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_ENTRY_OFFER)
    public String getEntryPossibleOfferListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EnterprisePossibleOfferDto> page = enterpriseDatabaseService.getEntryPossibleOfferListPage(
            getAgencyCode(auth),
            0,                            // pageNumber (初期表示は0)
            Constants.View.SIZE_PER_PAGE, // pageSize
            null,                         // sortColumn
            null,                         // erea
            null,                         // offerTypeList
            null
            );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList = databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));
        
        model.addAttribute("user", auth);
        //hblab add 01/04/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        return CATEGORY + "/offer_entry/offer_entry-possible";
  	}

    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_ENTRY_SUGGESTION)
    public String getEntrySuggestionOfferListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EnterprisePossibleOfferDto> page = enterpriseDatabaseService.getEntrySuggestionOfferListPage(
                getAgencyCode(auth),
                0,                            // pageNumber (初期表示は0)
                Constants.View.SIZE_PER_PAGE, // pageSize
                null,                         // erea
                null,                         // offerTypeList
                null
        );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList = databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        model.addAttribute("user", auth);
        //hblab add 01/04/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        return CATEGORY + "/offer_entry/offer_entry_suggestion";
    }

    @RequestMapping(value = "entry-suggestion/{jobId}", method = RequestMethod.GET)
    public String getEntryPossibleOfferConfirm(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EnterprisePossibleOfferDto> page = enterpriseDatabaseService.getEntrySuggestionOfferListPage(
                getAgencyCode(auth),
                0,                            // pageNumber (初期表示は0)
                Constants.View.SIZE_PER_PAGE, // pageSize
                null,                         // erea
                null,                         // offerTypeList
                null
        );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList = databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));

        model.addAttribute("user", auth);
        //hblab add 01/04/2021
        List<OfferType> offerTypeList = databaseService.getListOfferTypeByCC();
        model.addAttribute("listOfferType", jsonObjectHelper.generate(offerTypeList));

        return CATEGORY +  "/offer_entry/offer_entry_suggestion_confirm";
  	}

    /**
     * 応募済みオファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_ENTRY_SUBSCRIBE)
    @Transactional
    public String getEntryDoneOfferListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EnterpriseDoneOfferDto> page = enterpriseDatabaseService.getEntryDoneOfferListPage(
                  getAgencyCode(auth),
                  0,  
                  Constants.View.SIZE_PER_PAGE,                                                 
                  null,
                  null
                  );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // お仕事希望ジャンルのマスタを取得
        List<CastGenreDto> castGenreList = databaseService.getCastGenreDtoList();
        model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));

        // スキルのジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", jsonObjectHelper.generate(skillGenreList));
        
        model.addAttribute("user", auth);
        
        return CATEGORY + "/offer_entry/offer_entry-already";
    }

    /**
     * 指名されたオファー 一覧
     * @param model Model (NotNull)
     * @param auth AuthUserDto (NotNull)
     * @return pagePath (NotNull)
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_ENTRY_NOMINATE)
    public String getEntrySubscribeListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EnterpriseOfferDto> page = enterpriseDatabaseService.getOfferNominationJobPage(
            getAgencyCode(auth),
            0,                            // pageNumber (初期表示は0)
            Constants.View.SIZE_PER_PAGE, // pageSize
            null,                         // sortColumn
            null                          // offerstatus
            );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        model.addAttribute("user", auth);

        return CATEGORY + "/offer_nomination/offer-nomination";
  	}

    /**
     * Get offer history list page
     * @param auth AuthUserDto (NotNull)
     * @return page path
     */
    @RequestMapping(EnterpriseConstants.URL.REQUEST_MAPPING_OFFER_HISTORY)
    public String getOfferHistoryListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<EPJobHistoryDto> page = enterpriseDatabaseService.getJobsAppliedPagesEP(
                auth.getUser().getId(),       // EP user Id
                0,                // pageNumber
                Constants.View.SIZE_PER_PAGE, // pageSize
                null,                     // jobType
                null               // offerStatus
        );
        model.addAttribute("page", jsonObjectHelper.generate(page));

        model.addAttribute("user", auth);

        return CATEGORY + "/offer_history/offer_history";
    }


    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CAST_CSV, method = RequestMethod.GET)
    public ResponseEntity<?> castCsv(@ModelAttribute("auth") AuthUserDto auth) throws IOException {
        String agencyCode = getAgencyCode(auth);
        final List<List<Object>> rows = new ArrayList<>();
        rows.add(Arrays.asList(
                "キャスト名",
                "プロフィールコード",
                "性別",
                "生年月日",
                "在住都道府県",
                "出身都道府県",
                "Twitter username",
                "Twitter follower",
                "Instagram username",
                "Instagram follower",
                "youtube URL",
                "youtube URL",
                "メルマガ配信"
                )
        );

        for (EnterpriseCastCsvDto cast : enterpriseCastCsvRepository.makeCastCsv(agencyCode)) {

            // 在住都道府県IDをクリーニング
            byte currentPrefectureId = cast.getCurrentPrefecturesId();
            if (Prefecture.validPrefectureId(currentPrefectureId)) {
                currentPrefectureId = 0;
            }

            // 出身都道府県IDをクリーニング
            Byte prefectureId = cast.getPrefectureId();
            if ( Prefecture.validPrefectureId(prefectureId)) {
                prefectureId = 0;
            }

            rows.add(Arrays.asList(
                    cast.getName(),
                    cast.getProfileCode(),
                    cast.getGender(),
                    Objects.nonNull(cast.getBirthdate()) ? new SimpleDateFormat("yyyy/MM/dd").format(cast.getBirthdate()) : "",
                    Prefecture.getText(currentPrefectureId),
                    Prefecture.getText(prefectureId),
                    Objects.nonNull(cast.getTwitterName()) ? cast.getTwitterName() : "",
                    cast.getTwitterFollowerCount(),
                    Objects.nonNull(cast.getInstagramAccount()) ? cast.getInstagramAccount() : "",
                    cast.getInstagramFollowerCount(),
                    Objects.nonNull(cast.getYoutubeUrl()) ? cast.getYoutubeUrl() : "",
                    Objects.nonNull(cast.getBlogUrl()) ? cast.getBlogUrl() : "",
                    cast.getMailMagazine() == false ? "なし" : "あり"
            ));
        }

        return CsvResponseEntityCreator.create("enterprise_cast", rows);
    }


    /***********************************************************************
     * 登録ページ
     ***********************************************************************/

    /**
     * 登録ページ - CAST
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REGIST_PAGE_CAST, method = RequestMethod.GET)
    public String registPageEditCast(Model model, @ModelAttribute("auth") AuthUserDto auth) {

        if(auth.getUser().getTypeId() == (byte)3) {
            model.addAttribute("registPage", jsonObjectHelper.generate(enterpriseDatabaseService.getEnterpriseProduction(auth.getUser().getId())));
        } else if(auth.getUser().getTypeId() == (byte)8) {
            model.addAttribute("registPage", jsonObjectHelper.generate(enterpriseDatabaseService.getEnterpriseAgency(auth.getUser().getId())));
        }
        model.addAttribute("user", auth);
        model.addAttribute("agencyCode", getAgencyCode(auth));
        return CATEGORY + "/page_edit/page_edit_cast";
    }

    /**
     * 登録ページ - CLIENT
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_REGIST_PAGE_CLIENT, method = RequestMethod.GET)
    public String registPageEditClient(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("registPage", jsonObjectHelper.generate(enterpriseDatabaseService.getEnterpriseAgency(auth.getUser().getId())));
        model.addAttribute("user", auth);
        model.addAttribute("agencyCode", getAgencyCode(auth));
        return CATEGORY + "/page_edit/page_edit_client";
    }

    /**
     * キャンセルポリシー
     */
    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_CANCEL_POLICY, method = RequestMethod.GET)
    public String cancelPolicy(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("user", auth);
        return CATEGORY + "/cancel_policy";
    }

    @RequestMapping(value = EnterpriseConstants.URL.REQUEST_MAPPING_PAYMENT_STATEMENT, method = RequestMethod.GET)
    public String paymentStatement(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("user", auth);
        GetPaymentStatementByEpQuery query = new GetPaymentStatementByEpQuery(1, 20);
        model.addAttribute("page", jsonObjectHelper.generate(paymentStatementEpService.getPaymentStatementPage(query, getAgencyCode(auth))));
        return CATEGORY + "/payment-statement/payment_statement";
    }

    @RequestMapping(value = "/payment/statement/{id}", method = RequestMethod.GET)
    public String getPrdPaymentStatement(Model model, @PathVariable("id") String id) {
        model.addAttribute("data",
                jsonObjectHelper.generate(
                        productionPaymentStatementDetailService.findById(BigIntObfuscator.deobfuscate(id))
                )
        );
        return CATEGORY +  "/payment/statement/payment_statement_detail";
    }

    /**
     * 共通）認証エラー
     */
    private String authenticationError(WebRequest request, SessionStatus status, HttpSession session) {
        status.setComplete();
        request.removeAttribute("auth", WebRequest.SCOPE_SESSION);
        session.invalidate();
        return "redirect:/" + CATEGORY + "/login-form";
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
        if (Objects.nonNull(auth.getUser())) {
            organizerId = auth.getUser().getId();
        }
        return organizerId;
    }

    private static String getAuthAgencyCode(AuthUserDto auth){
        String agencyCode = null;
        if (Objects.nonNull(auth.getAgency())) {
            agencyCode = auth.getAgency().getAgencyCode();
        }
        return agencyCode;
    }

    private static Long getAuthAgencyId(AuthUserDto auth){
        Long agencyId = (long)0;
        if (Objects.nonNull(auth.getAgency())) {
            agencyId = auth.getAgency().getId();
        }
        return agencyId;
    }

    private static AgentMasterDto checkType(AuthUserDto auth){
        if(auth.getAgency() != null){
            return new AgentMasterDto(auth.getAgency(), null);
        }else{
            return new AgentMasterDto(null, new User());
        }
    }

}
