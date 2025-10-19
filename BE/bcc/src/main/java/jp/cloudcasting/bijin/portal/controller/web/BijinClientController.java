package jp.cloudcasting.bijin.portal.controller.web;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.service.twitter.TwitterService;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.client.ClientToDoDto;
import jp.cloudcasting.bijin.portal.dto.research.SearchedInformation;
import jp.cloudcasting.bijin.portal.dto.research.TalentSummary;
import jp.cloudcasting.bijin.portal.form.ClientPasswordForm;
import jp.cloudcasting.bijin.portal.form.CreateClientForm;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.BmsWrapperService;
import jp.cloudcasting.bijin.portal.service.ClientCarouselService;
import jp.cloudcasting.bijin.portal.service.ClientService;
import jp.cloudcasting.bijin.portal.service.UserService;
import jp.cloudcasting.bijin.portal.util.*;

import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.dto.CastPaymentCancelDto;
import jp.cloudcasting.bijin.v2.model.dto.JobCancelResponseDto;
import jp.cloudcasting.bijin.v2.service.JobCancelService;
import jp.cloudcasting.bijin.v2.service.SettlementOrderService;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.validation.BindingResult;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.bind.support.SessionStatus;


import javax.mail.MessagingException;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;

// for analyze
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

/**
 * クライアント画面 コントローラ
 */
@Controller
@RequestMapping("client")
@Secured({Constants.User.Role.CLIENT})
@Transactional(readOnly = true)
public class BijinClientController extends UserTypeController {

    @Autowired
    private ClientService clientService;
    private static String IMAGE_UPLOAD_DIRECTORY = "client";
    private static String[] IMAGE_NAMES = {"icon", "identification1","identification2","identification3","identification4"};

    public static final String TITLE_DEFAULT_VALUE = "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
    public static final String DISCRIPTION_DEFAULT_VALUE = "14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
    public static final String KEYWORD_DEFAULT_VALUE = "モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会,";
    public static final String URL_DEFAULT_VALUE = "https://cloudcasting.jp/";

    private static long TOP_CAST_LIST_ID = 265;
    private static int TOP_CAST_LIST_SIZE = 9;

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
	BmsWrapperService bmsWrapperService;

    @Autowired
    TwitterService twitterService;

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    ModelSearchedSkillRepository modelSearchedSkillRepository;

    @Autowired
    TagCastlistRepository tagCastlistRepository;

    @Autowired
    ClientToDoRepository clientToDoRepository;

    @Autowired
    ModelLimitDtoRepository modelLimitDtoRepository;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceCustomRepository allianceCustomRepository;

    @Autowired
    AllianceGenreTagRepository allianceGenreTagRepository;

    @Autowired
    ModelRepository modelRepository;

    @Autowired
    AllianceModelSearchRepository allianceModelSearchRepository;

    @Autowired
    ChangeImagePathUtil changeImagePathUtil;

    @Autowired
    UserService userService;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    SettlementOrderService settlementOrderService;

    @Autowired
    CciProperties cciProperties;

    @Autowired
    ClientCarouselService clientCarouselService;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    public BijinClientController() {
        super("client");
    }

    /**
     * クライアントログイン
     */
    @RequestMapping("login-form")
    public String getLoginPage(Model model) throws IOException {

        model.addAttribute("titleValue","クライアントログイン｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "クライアントログイン");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " キャスティング依頼をご検討の企業様ログインはこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"client/login-form");
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", isLogin());

        return getLoginPath();
    }

    /**
     * クライアントログイン　(Alliance)
     */
    @RequestMapping(value = "login-form", headers = "X-SUBDOMAIN=alliance")
    public String getAllianceLoginPage(HttpServletRequest request, Model model) throws IOException {

        final String subdomain = request.getHeader("X-ALLIANCE");

        model.addAttribute("titleValue","アライアンスクライアントログイン｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "アライアンスクライアントログイン");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " キャスティング依頼をご検討の企業様ログインはこちらから。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"client/login-form");
        model.addAttribute("isLogin", isAllianceLogin());
        model.addAttribute("subdomain", subdomain);
        model.addAttribute("allianceCustom", databaseService.getAllianceCustom(subdomain));
        

        return getAllianceLoginPath();
    }

    /**
     * 利用規約
     */
    @RequestMapping(value = "terms", method = RequestMethod.GET)
    public String getTermsPage() {
        return "client/terms/terms_top";
    }

    /**
     * ログイン前TOP画面
     */
    @RequestMapping(value = "home/index", method = RequestMethod.GET)
    public String getIndexPage(Model model) {
        model.addAttribute("titleValue",TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + "" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE);
        return "redirect:/";
    }

    /**
     * モデル/タレント検索画面(ログイン前)
     */
    @RequestMapping(value = "home/search", method = RequestMethod.GET)
    public String getSearchModelsPage(Model model, @RequestParam(required = false) String keyword, 
                                                   @RequestParam(required = false) Integer minAge,
                                                   @RequestParam(required = false) Integer maxAge,
                                                   @RequestParam(required = false) Integer minHeight,
                                                   @RequestParam(required = false) Integer maxHeight,
                                                   @RequestParam(required = false) Integer maxInstagramFollower,
                                                   @RequestParam(required = false) Integer minInstagramFollower,
                                                   @RequestParam(required = false) Integer minTwitterFollower,
                                                   @RequestParam(required = false) Integer maxTwitterFollower,
                                                   @RequestParam(required = false) Integer minTiktokFollower,
                                                   @RequestParam(required = false) Integer maxTiktokFollower,
                                                   @RequestParam(required = false) Integer minYoutubeFollower,
                                                   @RequestParam(required = false) Integer maxYoutubeFollower,
                                                   @RequestParam(required = false) String[] gender,
                                                   @RequestParam(required = false) List<String> countryList,
                                                   @RequestParam(required = false) List<Long> currentPrefectureId,
                                                   @RequestParam(required = false) List<Long> bornPrefectureId,
                                                   @RequestParam(required = false) String sortColumn,
                                                   @RequestParam(required = false) String order,
                                                   @RequestParam(required = false) Integer number,
                                                   @RequestParam(required = false) Integer size,
                                                   @RequestParam(required = false) int[] regionIds,
                                                   @RequestParam(required = false) Byte search,
                                                   @RequestParam(required = false) List<Long> tags,
                                                   @RequestParam(required = false) Long regectTag,
                                                   HttpServletRequest request
                                                   )
    {
        if (Objects.isNull(minAge)) { minAge = 0; }
        if (Objects.isNull(maxAge)) { maxAge = 0; }

        if (Objects.isNull(minHeight)) { minHeight = 0; }
        if (Objects.isNull(maxHeight)) { maxHeight = 0; }

        if (Objects.isNull(minInstagramFollower)) { minInstagramFollower = 0; }
        if (Objects.isNull(maxInstagramFollower)) { maxInstagramFollower = 0; }

        if (Objects.isNull(minTwitterFollower)) { minTwitterFollower = 0; }
        if (Objects.isNull(maxTwitterFollower)) { maxTwitterFollower = 0; }

        if (Objects.isNull(minTiktokFollower)) { minTiktokFollower = 0; }
        if (Objects.isNull(maxTiktokFollower)) { maxTiktokFollower = 0; }

        if (Objects.isNull(minYoutubeFollower)) { minYoutubeFollower = 0; }
        if (Objects.isNull(maxYoutubeFollower)) { maxYoutubeFollower = 0; }

        if (Objects.isNull(number)) { number = 0; }
        if (Objects.isNull(size)) { size = 0; }

        List<Byte> regionIdList = new ArrayList<Byte>();
        if(Objects.nonNull(regionIds)){
            for(int regionId : regionIds) {
                regionIdList.add((byte)regionId);
            }
        }
        List<String> genderList = new ArrayList<String>();
        if(Objects.nonNull(gender)){
            for(String i : gender) {
                genderList.add(i);
            }
        }

        // タグ検索ではない場合、tagsは空リスト
        if (Objects.isNull(tags)) {
            tags = new ArrayList<Long>();
        }

        // タグ検索ではない場合、searchは2（= AND検索）
        if (Objects.isNull(search)) {
            search = Constants.Search.Method.DEFAULT;
        }

        if (Objects.isNull(countryList)) {
            countryList = new ArrayList<String>();
        }

        if (Objects.isNull(currentPrefectureId)) {
            currentPrefectureId = new ArrayList<Long>();
        }

        if (Objects.isNull(bornPrefectureId)) {
            bornPrefectureId = new ArrayList<Long>();
        }

        ModelSearchParamDto modelSearchParam = new ModelSearchParamDto(regionIdList, minAge, maxAge, minHeight, maxHeight, minInstagramFollower, maxInstagramFollower, minTwitterFollower, maxTwitterFollower, minTiktokFollower, maxTiktokFollower, minYoutubeFollower, maxYoutubeFollower, genderList, countryList, currentPrefectureId, bornPrefectureId, keyword, search, tags, sortColumn, order, regectTag, number, Constants.View.SIZE_PER_PAGE);

        boolean isAlliancePage = Objects.nonNull(request.getHeader("X-ALLIANCE"));
        String subDomain = AllianceUtil.getSubdomain(request);
        Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subDomain);

        Page<ModelLimitDto> page = databaseService.getAttentionModelsPage(modelSearchParam, "search", null, isAlliancePage, subDomain, showCastOpenProfileFlg);
        model.addAttribute("titleValue","キャスト検索｜"+TITLE_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " キャストの一覧を掲載しております。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("keyword", jsonObjectHelper.generate(keyword));
        model.addAttribute("minAge", jsonObjectHelper.generate(minAge));
        model.addAttribute("maxAge", jsonObjectHelper.generate(maxAge));
        model.addAttribute("minHeight", jsonObjectHelper.generate(minHeight));
        model.addAttribute("maxHeight", jsonObjectHelper.generate(maxHeight));        
        model.addAttribute("minInstagramFollower", jsonObjectHelper.generate(minInstagramFollower));
        model.addAttribute("maxInstagramFollower", jsonObjectHelper.generate(maxInstagramFollower));
        model.addAttribute("minTwitterFollower", jsonObjectHelper.generate(minTwitterFollower));
        model.addAttribute("maxTwitterFollower", jsonObjectHelper.generate(maxTwitterFollower));
        model.addAttribute("minTiktokFollower", jsonObjectHelper.generate(minTiktokFollower));
        model.addAttribute("maxTiktokFollower", jsonObjectHelper.generate(maxTiktokFollower));
        model.addAttribute("minYoutubeFollower", jsonObjectHelper.generate(minYoutubeFollower));
        model.addAttribute("maxYoutubeFollower", jsonObjectHelper.generate(maxYoutubeFollower));
        model.addAttribute("gender", jsonObjectHelper.generate(gender));
        model.addAttribute("countryList", jsonObjectHelper.generate(countryList));
        model.addAttribute("currentPrefectureId", jsonObjectHelper.generate(currentPrefectureId));
        model.addAttribute("bornPrefectureId", jsonObjectHelper.generate(bornPrefectureId));
        model.addAttribute("sortColumn", jsonObjectHelper.generate(sortColumn));
        model.addAttribute("order", jsonObjectHelper.generate(order));
        model.addAttribute("regionIds", jsonObjectHelper.generate(regionIds));
        model.addAttribute("search", search);
        model.addAttribute("tags", jsonObjectHelper.generate(tags));
        model.addAttribute("regectTag", jsonObjectHelper.generate(regectTag));
        model.addAttribute("url", URL_DEFAULT_VALUE+ "client/home/search");
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("role", loginDecision());
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));
        if (isAlliancePage) {
            model.addAttribute("genreTagsByRecommendTag", jsonObjectHelper.generate(databaseService.findByRecommendTag(request.getHeader("X-ALLIANCE"))));
            model.addAttribute("genreTagsBySubdomain", jsonObjectHelper.generate(databaseService.findGenreTagsBySubdomain(request.getHeader("X-ALLIANCE"))));
            model.addAttribute("isAlliancePage", isAlliancePage);
            model.addAttribute("subDomain", jsonObjectHelper.generate(request.getHeader("X-ALLIANCE")));
        }

        //HBLAB 20211201 add new banner
        model.addAttribute("castTags", databaseService.getCastgenreByPositiveList());
        List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(528, TOP_CAST_LIST_SIZE);

        if (Objects.nonNull(specialCasts)) {
            for (ModelLimitDto modelLimitDto : specialCasts) {
                modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
            }
        }

        model.addAttribute("specialCasts", specialCasts);

        return "client/home/search";
    }


    /**
     * ログイン前検索TOP
     */
    @RequestMapping(value = "home/search-top", method = RequestMethod.GET)
    public String getPreLoginSearchTopPage(Model model, HttpServletRequest request) {

        model.addAttribute("titleValue", "キャストを探す｜" + Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue", "クラウドキャスティングには、さまざまなスキルや実績を持つタレント・キャストが登録しています。CM制作・講演会講師・イベント出演・SNSマーケティング など、プロジェクトにぴったりなキャストを探しましょう。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("tags", databaseService.getCastgenreByPositiveList());
        model.addAttribute("screen", "searchTop");
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));
        
        return "client/home/search_top";
    }

    /**
     * クライアントトップ
     */
    @RequestMapping(value = "top", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getTalentPage(HttpServletRequest request ,Model model, @ModelAttribute("auth") AuthUserDto auth,HttpSession session) {
        session.setMaxInactiveInterval(60*60*24*7);//ToDo: Fix.
        model.addAttribute("isLogin", this.isLogin());

        //Allianceクライアントと通常クライアントで処理分岐
        if(auth.isAlliance()){
            // 進行中のオファー
            List<JobDto> job = databaseService.getJobListByClientTop(auth.getUser().getId());
            model.addAttribute("job", jsonObjectHelper.generate(job));

            // TODOリスト
            ClientToDoDto todo = clientToDoRepository.findById(auth.getUser().getId());
            model.addAttribute("todo", todo);

            // お知らせ
            List<NoticeForEndUserDto> notice = databaseService.getClientImportantNoticeList();
            model.addAttribute("notifications", notice);

            // 最終ログイン日時更新
            databaseService.updateLastLogin(auth.getUser().getId());

            //アライアンスのドメイン名取得
            final String subdomain = auth.getSubdomain();

            if(StringUtils.isNotEmpty(subdomain)){
                //アライアンスおすすめタグ取得
                AllianceCustom allianceCustom = databaseService.getAllianceCustom(subdomain);
                long recommendTag = allianceCustom.getRecommendTag();        
                model.addAttribute("recommendTag", recommendTag);

                String mvLink = allianceCustom.getMvLink();
                if (Objects.isNull(mvLink)) {
                    model.addAttribute("mvLink", "");
                } else {
                    model.addAttribute("mvLink", mvLink);
                }

                //関連タグのキャスト抽出
                List<Usergenretag> usergenreTag = databaseService.getAllianceEntityList(recommendTag);
                if(usergenreTag.size() > 0){
                    //ランダムに抽出
                    Random rand = new Random();                
                    List<Usergenretag> shuffledUsertag = new ArrayList<>();
                    if(usergenreTag.size() > 8){
                        for (int i = 0; i < 9; i++) {
                            int usergenreTagCount = usergenreTag.size(); 
                            int index = rand.nextInt(usergenreTagCount);                         
                            Usergenretag element = usergenreTag.get(index);
                            shuffledUsertag.add(element); 
                            int lastIndex = usergenreTagCount - 1; 
                            Usergenretag lastElement = usergenreTag.remove(lastIndex); 
                            if (index < lastIndex) {
                                usergenreTag.set(index, lastElement); 
                            }
                        }
                    }else{
                        shuffledUsertag = usergenreTag;
                    }
                    List<AllianceModelProfileLightDto> dto = allianceModelSearchRepository.findModelByGenretag(shuffledUsertag);
                    model.addAttribute("recommendModels", jsonObjectHelper.generate(dto));                
                }

                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<GenreTagForListDto> genretagNameList = databaseService.getTagnameList(genreList);
                        model.addAttribute("genretagNames", jsonObjectHelper.generate(genretagNameList));  
                    }
                }
                model.addAttribute("allianceCustomCommon", jsonObjectHelper.generate(auth.getAllianceCustomCommon()));
                model.addAttribute("titleValue", allianceCustom.getTitle());
                model.addAttribute("discriptionCommonValue", allianceCustom.getDescription());
                model.addAttribute("ogTitle", allianceCustom.getOgTitle());
                model.addAttribute("ogDescription", allianceCustom.getOgDescription());
                if (StringUtils.isNotBlank(allianceCustom.getOgImage())) {
                    String origin = request.getScheme() + "://" + request.getServerName();
                    model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
                }
                model.addAttribute("favicon", allianceCustom.getFavicon());
                model.addAttribute("allianceId", allianceCustom.getId());
            }
            return "client/alliance/top/top";
        }else{
            // 進行中のオファー
            List<JobDto> job = databaseService.getJobListByClientTop(auth.getUser().getId());
            model.addAttribute("job", jsonObjectHelper.generate(job));

            // TODOリスト
            ClientToDoDto todo = clientToDoRepository.findById(auth.getUser().getId());
            model.addAttribute("todo", todo);

            // 注目のキャスト
            Optional<TagCastlist> castList = tagCastlistRepository.findById(TOP_CAST_LIST_ID);
            if (castList.isPresent()) {
                List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(castList.get().getTagId(), TOP_CAST_LIST_SIZE);
                if (Objects.nonNull(specialCasts)) {
                    for (ModelLimitDto modelLimitDto : specialCasts) {
                        modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
                    }
                }
                model.addAttribute("specialCasts", specialCasts);
                model.addAttribute("castList", castList.get());
            }

            Client client = clientRepository.findById(auth.getUser().getId()).orElse(null);
            //production経由のclientかの判定
            boolean isDisplayRecommendCasts = databaseService.isProductionRecommendCast(client);
            if (isDisplayRecommendCasts) {
                // production経由のclient用おすすめキャスト取得
                Page<RecommendCastDto> page = databaseService.getRecommendCasts(auth.getUser().getId(), 0, 15);
                model.addAttribute("page", jsonObjectHelper.generate(page));
            }

            // お知らせ
            List<NoticeForEndUserDto> notice = databaseService.getClientNoticeList();
            model.addAttribute("notifications", notice);

            // キャンペーンキャスト
            boolean openCampaignFlag = false;
            if (client.getProfileCode() != null) {
                PublicModelProfileDto cast = databaseService.getModelByProfileCode(client.getProfileCode());
                model.addAttribute("cast", jsonObjectHelper.generate(cast));
                openCampaignFlag = true;
            }
            model.addAttribute("openCampaignFlag", openCampaignFlag);

            // Walkthrough表示フラグ
            boolean openWTFlag = false;
            User user = databaseService.getUser(auth.getUser().getId());
            if (user.getLastLogin() == null) {
                openWTFlag = true;
            }
            model.addAttribute("openWTFlag", openWTFlag);

            List<ClientCarousel> clientCarousels = clientCarouselService.getAllClientCarousel();
            model.addAttribute("clientCarousels", jsonObjectHelper.generate(clientCarousels));

            // 最終ログイン日時更新
            databaseService.updateLastLogin(auth.getUser().getId());

            return "client/top/top";
        }
    }

    /**
     * キャストプロフィール(LIMITEDクリック) リダイレクト用
     * @return
     */
    @RequestMapping(value = "profile/{profileCode}/limited", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getProfileLimited(@PathVariable String profileCode, @ModelAttribute("auth") AuthUserDto auth) {

        String redirectPath = "redirect:/profile/" + profileCode + "/limited";
        return redirectPath;
    }

    /**
     * キャストプロフィール(お気に入りボタンクリック) リダイレクト用
     * @return
     */
    @RequestMapping(value = "profile/{profileCode}/like", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getProfile(@PathVariable String profileCode, @RequestParam(value="modelId", required=false) Long modelId, @ModelAttribute("auth") AuthUserDto auth) {

        Byte status = databaseService.reverseModelLikeStatus(auth.getUser().getId(),modelId);
        String redirectPath = "redirect:/profile/" + profileCode + "?isAlert=true";
        return redirectPath;
    }

    /**
     * お知らせ一覧画面
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "notification", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String getNotifications(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        //Allianceクライアントと通常クライアントで処理分岐
        if(auth.isAlliance()){
            List<NoticeForEndUserDto> notifications = databaseService.getImportantNoticeForClient();
            model.addAttribute("notifications", notifications);
            model.addAttribute("isLogin", this.isLogin());
            return "client/notification/notification";
        }else{
            List<NoticeForEndUserDto> notifications = databaseService.getNoticeForClient();
            //model.addAttribute("notice", jsonObjectHelper.generate(notice));
            model.addAttribute("notifications", notifications);
            model.addAttribute("isLogin", this.isLogin());
            return "client/notification/notification";
        }
    }

    /**
     * お知らせ詳細画面
     *
     * @param model
     * @param auth
     * @param notificationId
     * @return
     */
    @RequestMapping(value = "notification/{notificationId}", method = RequestMethod.GET)
    public String getNotificationDetail(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable String notificationId) {
        long id = BigIntObfuscator.deobfuscate(notificationId);
        NoticeForEndUserDto notification = databaseService.getNotificationById(id);
        model.addAttribute("notification", notification);
        model.addAttribute("isLogin", this.isLogin());
        return "client/notification/notification_detail";
    }

    /**
     * 案件作成
     */
    @RequestMapping(value = "create/offer", method = RequestMethod.GET)
    public String createOffer(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("isLogin", this.isLogin());

        return "client/recruitment/offer_00";
    }

    /**
     * 募集案件入力画面（新規）
     */
    @RequestMapping(value = "recruitment", method = RequestMethod.GET)
    public String createJobs(Model model, @ModelAttribute("auth") AuthUserDto auth, HttpServletRequest request) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));
        model.addAttribute("isLogin", this.isLogin());
        // hblab add 21/04/2021
        model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(request)));

        return "client/recruitment/job_create_1";
    }

    /**
     * 募集案件入力画面（編集/コピー）
     */
    @RequestMapping(value = "recruitment/{jobToken}", method = RequestMethod.GET)
    public String createJobs(Model model, @ModelAttribute("auth") AuthUserDto auth,
                             @PathVariable String jobToken, @RequestParam String mode, HttpServletRequest request) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("mode", jsonObjectHelper.generate(mode));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));
        model.addAttribute("isLogin", this.isLogin());
        // hblab add 21/04/2021
        model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(request)));

        return "client/recruitment/job_create_1";
    }

    /**
     * 募集案件入力画面
     */
    @RequestMapping(value = "recruitment/{step}/{jobToken}", method = RequestMethod.GET)
    public String createJobs(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable("step") int step, @PathVariable String jobToken, HttpServletRequest request) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        model.addAttribute("job", jsonObjectHelper.generate(job));

        if(step == 1){
            // hblab add 21/04/2021
            model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(request)));
        }

        if (step == 2) {
            model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));
        }
  
        model.addAttribute("isLogin", this.isLogin());

        return "client/recruitment/job_create_" + String.valueOf(step);
    }

    /**
     * 募集案件入力画面　SP プレビュー
     */
    @RequestMapping(value = "recruitment/sp/{jobToken}", method = RequestMethod.GET)
    public String createJobsSp(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable String jobToken) {
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("isLogin", this.isLogin());

        return "client/recruitment/job_create_sp";
    }

    /**
     * 案件一覧
     */
    @RequestMapping(value = "job", method = RequestMethod.GET)
    @Transactional
    public String listJobs(Model model, @RequestParam Byte tab, @ModelAttribute("auth") AuthUserDto auth) {
        long userId = auth.getUser().getId();
        Page<ClientJobListDto> page = databaseService.getJobsPage(userId
                , 0, Constants.View.SIZE_PER_PAGE, tab, null, null, null, null, null);
        ClientJobCountDto counts = databaseService.getJobCounts(userId);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("counts", jsonObjectHelper.generate(counts));
        model.addAttribute("isLogin", this.isLogin());

        return "client/job/job_list";
    }

    /**
     * 案件詳細
     */
    @RequestMapping(value = "job/{jobToken}", method = RequestMethod.GET)
    public String getJobDetail(Model model, @PathVariable String jobToken, @ModelAttribute("auth") AuthUserDto auth,
                               WebRequest request, SessionStatus status, HttpSession session) {
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        Job entity = databaseService.getJobById(jobId);
        JobDto job = new JobDto(entity);
        //オファーアイテム取得
        OfferItemDto offer = null;
        if (entity.getOfferItem()!=null) offer = new OfferItemDto(entity.getOfferItem());

        //APIの不具合のため、JobのSubscribers、Offersは件数が合わないため、取得しなおす
        List<JobSubscriberLimitDto> castList = databaseService.getSubscribersListByJob(jobId);

        List<CastRecommendsDto> castRecommendList = databaseService.getCastRecommendListByJobId(jobId, null);

        // client取得
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        if (job.getClientId() != client.getId()) {
            return authenticationError(request, status, session);
        }
        model.addAttribute("client", jsonObjectHelper.generate(client));

        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("offerItem", jsonObjectHelper.generate(offer));
        model.addAttribute("castList", jsonObjectHelper.generate(castList));
        model.addAttribute("castRecommendList", jsonObjectHelper.generate(castRecommendList));
        model.addAttribute("counts", jsonObjectHelper.generate(counts));
        model.addAttribute("isLogin", this.isLogin());

        return "client/job/job_detail";
    }

    /**
     * メッセージ一覧
     */
    @RequestMapping(value = "message", method = RequestMethod.GET)
    public String listMessages(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("isLogin", this.isLogin());

        return "client/message/message_list";
    }

    /**
     * メッセージ詳細
     */
    @RequestMapping(value = "message/detail", method = RequestMethod.GET)
    public String getMessagesDetail(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        model.addAttribute("isLogin", this.isLogin());

        return "client/message/message_detail";
    }

    /**
     * オファー管理画面
     */
    @RequestMapping(value = "offer",method = RequestMethod.GET)
    public String getOfferList(Model model, @ModelAttribute("auth") AuthUserDto auth) {

    	Page<OfferDto> page = databaseService.getOffersPage(auth.getUser().getId(),null,null,null,0, Constants.View.SIZE_PER_PAGE,null);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("isLogin", this.isLogin());

        return "client/offer/offer_list";
    }

    /**
     * インフルエンサーオファーメッセージ
    */
    @RequestMapping(value = "offer-message/influencer-message-list", method = RequestMethod.GET)
    public String getInfluencerMessageListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
    	Page<OfferTalentDetailDto> page = databaseService.getOfferMessageInfluencersClientPage(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("isLogin", this.isLogin());

        return "client/offer_message/influencer_message_list";
    }
    /**
     * タレントオファーメッセージ
    */
    @RequestMapping(value = "offer-message/talent-message-list", method = RequestMethod.GET)
    public String getTalentMessageListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
    	Page<OfferTalentDetailDto> page = databaseService.getOfferMessageTalentsClientPage(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("isLogin", this.isLogin());

        return "client/offer_message/talent_message_list";
    }
    /**
     *  モデルオファーメッセージ
    */
    @RequestMapping(value = "offer-message/model-message-list", method = RequestMethod.GET)
    public String getModelMessageListPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
    	Page<OfferModelDto> page = databaseService.getModelOffersClientPage(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("isLogin", this.isLogin());

        return "client/offer_message/model_message_list";
    }

    /**
     * パスワード変更(メール通知)
     */
    @RequestMapping(value = "public/password-reset", method = RequestMethod.GET)
    public String showResetPasswordEmailPage(Model model) {
        model.addAttribute("titleValue","パスワードの再設定｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE +"パスワード,再設定");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " パスワードの再設定ページです。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"client/public/password-reset");
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());

        return "client/password_reset/password_reset";
    }

    /**
     * パスワード変更(メール通知) アライアンス
     */
    @RequestMapping(value = "public/password-reset", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
    public String allianceShowResetPasswordEmailPage(HttpServletRequest request, Model model) {

        model.addAttribute("allianceCustom", databaseService.getAllianceCustomDto(request.getHeader("X-ALLIANCE")));
        model.addAttribute("titleValue","パスワードの再設定｜" + TITLE_DEFAULT_VALUE);
        model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE +"パスワード,再設定");
        model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " パスワードの再設定ページです。" + DISCRIPTION_DEFAULT_VALUE);
        model.addAttribute("url", URL_DEFAULT_VALUE+"client/public/password-reset");
        model.addAttribute("isLogin", this.isAllianceLogin());

        return "client/alliance/pre_login/password_reset";
    }

    /**
      * パスワード変更(メール通知)
      */
     @RequestMapping(value = "public/send-password-reset-mail", method = RequestMethod.POST)
     public String sendResetPasswordMail(Model model, @RequestParam String email) {
         String result;

         model.addAttribute("isLogin", this.isLogin());

         try {
             User client = databaseService.getClientByEmail(email).get();
             final String mailBody = Long.toString(client.getId()) + "/" + client.getToken() + "/";
             mailerService.sendMail(email, "【CLOUDCASTING】パスワード変更受付", mailMessageService.forgetClientPassword(client.getName(),mailBody, "client"));
             //result = "sent";
             return "client/password_reset/password_reset_sent";
         } catch (Exception e) {
             result = "error";
         }

         return "redirect:password-reset?" + result;
     }

    /**
      * パスワード変更(メール通知) アライアンス
      */
      @RequestMapping(value = "public/send-password-reset-mail", method = RequestMethod.POST, headers = "X-SUBDOMAIN=alliance")
      public String allianceSendResetPasswordMail(HttpServletRequest request, Model model, @RequestParam String email) {
          String result;
 
          final String subdomain = request.getHeader("X-ALLIANCE");

          model.addAttribute("allianceCustom", databaseService.getAllianceCustomDto(subdomain));
  
          model.addAttribute("isLogin", this.isAllianceLogin());
 
        try {
            User client = databaseService.getClientByEmail(email).get();
            final String mailBody = Long.toString(client.getId()) + "/" + client.getToken() + "/";
            mailerService.sendMail(email, "【クラウドキャスティング】パスワード再設定のご案内", mailMessageService.allianceForgetClientPassword(client.getName(),mailBody, "client",subdomain));
            //result = "sent";
            return "client/alliance/pre_login/password_reset_sent";
        } catch (Exception e) {
            result = "error";
        }
 
          return "redirect:password-reset?" + result;
      }
 
    /**
      * パスワード変更(メール通知)
      */
	@RequestMapping(value = "public/password-reset/{id}/{token}/", method = RequestMethod.GET)
	public String showResetPassword(@PathVariable long id, @PathVariable String token,Model model) {
		model.addAttribute("clientId", id);
		model.addAttribute("clientToken", token);
        model.addAttribute("isLogin", this.isLogin());

        return "client/password_reset/password_input";
	}

    /**
      * パスワード変更(メール通知) アライアンス
      */
	@RequestMapping(value = "public/password-reset/{id}/{token}/", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
	public String allianceShowResetPassword(@PathVariable long id, @PathVariable String token,Model model) {
		model.addAttribute("clientId", id);
		model.addAttribute("clientToken", token);
        model.addAttribute("isLogin", this.isAllianceLogin());

        return "client/alliance/pre_login/password_input";
	}

    /**
     * パスワード変更(メール通知)
     */
     @Transactional(readOnly = false)
     @RequestMapping(value = "public/password-reset/{id}/{token}/send", method = RequestMethod.POST)
     public String executePasswordReset(Model model, @PathVariable long id, @PathVariable String token, @RequestParam String password) {

         model.addAttribute("isLogin", this.isLogin());

         if (databaseService.resetClientPassword(id, token, password)) {
        	 	return "client/password_reset/password_reset_finished";
         }

         return "error";
     }

    /**
     * パスワード変更(メール通知) アライアンス
     */
    @Transactional(readOnly = false)
    @RequestMapping(value = "public/password-reset/{id}/{token}/send", method = RequestMethod.POST, headers = "X-SUBDOMAIN=alliance")
    public String allianceExecutePasswordReset(Model model, @PathVariable long id, @PathVariable String token, @Valid @ModelAttribute ClientPasswordForm form, BindingResult result) {

        if (result.hasErrors()) {
            model.addAttribute("validationError", "半角英数字8文字以上で入力してください。");
            return allianceShowResetPassword(id, token, model);
        }

        if (!form.getPassword().equals(form.getPasswordConfirm())){
            model.addAttribute("validationError", "パスワードと確認用パスワードが一致しません。");
            return allianceShowResetPassword(id, token, model);
        }

        model.addAttribute("isLogin", this.isAllianceLogin());
        ClientSimple client = databaseService.getClientSimple(id);
        if (databaseService.resetClientPassword(id, token, form.getPassword())) {
            try {
                mailerService.sendMail(client.getEmail(), "【クラウドキャスティング】ログインパスワード再設定完了のご案内",
                        mailMessageService.allianceForgetClientPasswordFinished(client.getName()));
                return "client/alliance/pre_login/password_reset_finished";
            } catch (Exception e) {
                return "error";
            }
        }

        return "error";
    }

     /**
      * 新規クライアント登録
      */
     @RequestMapping(value = "public/register", method = RequestMethod.GET)
     public String registerClient(@ModelAttribute("requestParams") CreateClientForm form,@RequestParam(required = false) String sent,Model model, HttpSession session) {
         model.addAttribute("titleValue","クライアント新規登録（無料）｜"+ TITLE_DEFAULT_VALUE);
         model.addAttribute("Keyword",KEYWORD_DEFAULT_VALUE + "登録");
         model.addAttribute("discriptionCommonValue",TITLE_DEFAULT_VALUE + " キャスティングをご検討の企業様向け新規アカウント登録ページです。" + DISCRIPTION_DEFAULT_VALUE);
         model.addAttribute("url", URL_DEFAULT_VALUE+"client/public/register");
         model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
         model.addAttribute("isLogin", this.isLogin());

         if(sent != null){
             model.addAttribute("sent",sent);
             model.addAttribute("userId", session.getAttribute("userId"));
             return "client/client/client_send";
         }
         return "client/client/client_input";
     }


	/**
	 * 新規クライアント登録 (Alliance)
	 */
	@RequestMapping(value = "public/register", method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
	public String registerAllianceClient(HttpServletRequest request, @ModelAttribute("requestParams") CreateClientForm form,
			@RequestParam(required = false) String sent, Model model, HttpSession session) {
		
		String subdomain = request.getHeader("X-ALLIANCE");
		AllianceCustom allianceCustom = databaseService.getAllianceCustom(subdomain);

		model.addAttribute("titleValue", "クライアント新規登録（無料）｜" + TITLE_DEFAULT_VALUE);
		model.addAttribute("Keyword", KEYWORD_DEFAULT_VALUE + "登録");
		model.addAttribute("discriptionCommonValue",
				TITLE_DEFAULT_VALUE + " キャスティングをご検討の企業様向け新規アカウント登録ページです。" + DISCRIPTION_DEFAULT_VALUE);
		model.addAttribute("url", URL_DEFAULT_VALUE + "client/public/register");
		model.addAttribute("isLogin", this.isAllianceLogin());
		if(allianceCustom != null) model.addAttribute("allianceCustom", jsonObjectHelper.generate(allianceCustom));


        if(sent != null){
            model.addAttribute("sent",sent);
            model.addAttribute("userId", session.getAttribute("userId"));
            return "client/alliance/pre_login/client_send";
        }
		return "client/alliance/pre_login/client_input";
	}


    /**
     * 新規クライアント登録
     */
    @RequestMapping(value = "public/register/agency", method = RequestMethod.GET)
    public String registerClient(@ModelAttribute("requestParams") CreateClientForm form,Model model, @RequestParam(required = false) String code,@RequestParam(required = false) String sent) {
    	Optional<Agency> agency = databaseService.getAgencyByCode(code);

        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        
        // client login
        model.addAttribute("isLogin", this.isLogin());

        // hidden common header
        model.addAttribute("hideHeader", true);

        //エージェンシーコード付登録画面
        if(agency.isPresent()){
    		model.addAttribute("agencyId", jsonObjectHelper.generate(agency.get().getId()));
    		model.addAttribute("agencyName", agency.get().getAgencyName());
    		model.addAttribute("agencyType", jsonObjectHelper.generate(agency.get().getType()));
    		model.addAttribute("agencyCode", agency.get().getAgencyCode());
    		model.addAttribute("titleValue",agency.get().getAgencyName()+"｜"+ TITLE_DEFAULT_VALUE);
            model.addAttribute("url", URL_DEFAULT_VALUE+"client/public/register/agency?code="+agency.get().getAgencyCode());
            if(agency.get().getDescription() != null) {
                model.addAttribute("discriptionCommonValue", agency.get().getDescription() + "　" + TITLE_DEFAULT_VALUE + "　" + DISCRIPTION_DEFAULT_VALUE);
            }
            //エージェント情報
            Map<String, String> agent = new HashMap<String, String>(){
                {
                    put("name",agency.get().getAgencyName());
                    put("code",agency.get().getAgencyCode());
                    put("logoImg",agency.get().getClientLogoImg());
                    put("catchPhrase",agency.get().getCatchPhrase());
                    put("aboutImg1",agency.get().getClientAboutImg1());
                    put("aboutImg2",agency.get().getClientAboutImg2());
                    put("aboutLede",agency.get().getAboutLede());
                    put("backgroundImg", agency.get().getClientBackgroundImg());
                }
            };
            model.addAttribute("agent",jsonObjectHelper.generate(agent));
            //エージェントキャスト
            List<ModelLimitDto> cast = databaseService.getModelByAgencyCode(code);
            //HBLAB 20211201 add special casts banner
            if (cast.size() == 0) {
                List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(528, 12);
                if (Objects.nonNull(specialCasts)) {
                    for (ModelLimitDto modelLimitDto : specialCasts) {
                        modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
                    }
                }
                model.addAttribute("casts",jsonObjectHelper.generate(specialCasts));
            } else {
                for (ModelLimitDto modelLimitDto : cast) {
                    modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
                }
                model.addAttribute("casts",jsonObjectHelper.generate(cast));
            }

            return "client/client/client_agent_input";
    	}
    	return "redirect:/404";
    }

    /**
     * 新規クライアント登録
     */
    @RequestMapping(value = "public/register/agency/form", method = RequestMethod.GET)
    public String registerClientForm(@ModelAttribute("requestParams") CreateClientForm form,Model model, @RequestParam(required = false) String code,@RequestParam(required = false) String sent) {
    	Optional<Agency> agency = databaseService.getAgencyByCode(code);
        
        // client login
        model.addAttribute("isLogin", this.isLogin());

        // hidden common header
        model.addAttribute("hideHeader", true);

        //エージェンシーコード付登録画面
        if(agency.isPresent()){
    		model.addAttribute("agencyId", jsonObjectHelper.generate(agency.get().getId()));
    		model.addAttribute("agencyCode", agency.get().getAgencyCode());
    		model.addAttribute("titleValue",agency.get().getAgencyName()+"｜"+ TITLE_DEFAULT_VALUE);
            model.addAttribute("url", URL_DEFAULT_VALUE+"client/public/register/agency/form?code="+agency.get().getAgencyCode());
            if(agency.get().getDescription() != null) {
                model.addAttribute("discriptionCommonValue", agency.get().getDescription() + "　" + TITLE_DEFAULT_VALUE + "　" + DISCRIPTION_DEFAULT_VALUE);
            }

    	} else {
            return "redirect:/404";
        }
    	return "client/client/client_form";
    }

    /**
     * 新規クライアント登録（キャンペーン対応）
     */
    @RequestMapping(value = "public/register/campaign", method = RequestMethod.GET)
    public String registerClientWithCast(@ModelAttribute("requestParams") CreateClientForm form,Model model, @RequestParam(required = false) String pcode,@RequestParam(required = false) String sent) {
        /*
        PublicModelProfileDto cast = databaseService.getModelByProfileCode(pcode);
        if(cast != null){
            model.addAttribute("profileCode", jsonObjectHelper.generate(cast.getProfileCode()));
            model.addAttribute("name", jsonObjectHelper.generate(cast.getName()));
            model.addAttribute("cast", jsonObjectHelper.generate(cast));
        }
        return "client/client/client_input";
        */

        // client login
        model.addAttribute("isLogin", this.isLogin());

        return "redirect:/invitation/" + pcode;
    }

    /**
      * クライアント登録メール送信
      */
    @RequestMapping(value = "public/send-registration-mail", method = RequestMethod.POST)
    @Transactional(readOnly = false)
    public String sendClientRegisterMail(
            Model model,
            @RequestPart("form") @Valid CreateClientForm form,
            @RequestPart("file") List<MultipartFile> files,
            HttpServletRequest request

            ) {
        String result;
        ClientDto client;

        // client login
        model.addAttribute("isLogin", this.isLogin());

        userService.validateFamilyInformation(form.getAddress1(), form.getAddress2());

        try {
            final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files, IMAGE_NAMES, form);

            form.setPassword(passwordEncoder.encode(form.getPassword()));
            client = databaseService.addClient(form);
            request.getSession().setAttribute("userId", client.getId());
            final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(client.getId()) + "/" + client.getToken() +"/";

            for (String key : uploadList.keySet()) {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            }
            
            final String mailBody = Long.toString(client.getId()) + "/" + form.getToken();
            mailerService.sendMailAddBcc(form.getEmail(), databaseService.getUser(1L).getEmail(), "【CLOUDCASTING】仮登録完了 / 本登録をお願い致します", mailMessageService.clientRegisterMessage(mailBody));
            if(form.getAgencyId() != null){
                Optional<Agency> agency = databaseService.getActiveAgency(form.getAgencyId());

                //エージェントURL経由の際にエージェントへアラートメール送信
                if(agency.isPresent() && agency.get().getEmail() != null){
                    mailerService.sendMail(agency.get().getEmail(), "【CLOUDCASTING】新しいクライアントが登録されました", mailMessageService.clientActivateAlertForAgent(agency.get().getAgencyName()));
                }
            }

            // profileCodeがある場合はお気に入りへ
            if (form.getProfileCode() != null) {
                PublicModelProfileDto cast = databaseService.getModelByProfileCode(form.getProfileCode());
                long[] modelIds = {cast.getUserId()};
                byte status = (byte)1;
                databaseService.changeModelLikeStatus(client.getId(), modelIds, status);
            }
        } catch (Exception e) {
        	if(form.getAgencyId() != null){
        		result = "code="+databaseService.getAgencyById(form.getAgencyId()).getAgencyCode()+"&error";
                if(databaseService.mailcheck(form.getEmail()).isPresent()){
                    result = result + "&failure";
                };
                return null;
        	}else{
        		result = "error";
                if(databaseService.mailcheck(form.getEmail()).isPresent()){
                    result = result + "&failure";
                };
                return null;
        	}
        }
        //return "redirect:register";
        model.addAttribute("userId", client.getId());
        return "client/client/client_send";
    }

    /**
     * クライアント登録メール送信 (alliance)
     */
    @RequestMapping(value = "public/send-registration-mail", method = RequestMethod.POST, headers = "X-SUBDOMAIN=alliance")
    @Transactional(readOnly = false)
    public String sendClientRegisterMailForAlliance(HttpServletRequest request, Model model, @RequestPart("form") @Valid CreateClientForm form,@RequestPart("file") List<MultipartFile> files) {

        String result;
        ClientDto client;

        // client login
        model.addAttribute("isLogin", this.isAllianceLogin());

        userService.validateFamilyInformation(form.getAddress1(), form.getAddress2());
        try {

            final String subdomain = request.getHeader("X-ALLIANCE");

            final HashMap<String, MultipartFile> uploadList = fileService.compileUploadListAndUpdateForm(files,
                    IMAGE_NAMES, form);

            form.setPassword(passwordEncoder.encode(form.getPassword()));
            client = databaseService.addAlliance(form, subdomain);
            request.getSession().setAttribute("userId", client.getId());
            final String directory = IMAGE_UPLOAD_DIRECTORY + "/" + String.valueOf(client.getId()) + "/"
                    + client.getToken() + "/";

            for (String key : uploadList.keySet()) {
                fileService.uploadFileToS3(awsBucketName, uploadList.get(key), directory + key);
            }

            final String mailBody = Long.toString(client.getId()) + "/" + form.getToken();
            mailerService.sendMailAddBcc(form.getEmail(), databaseService.getUser(1L).getEmail(),
                    "【CLOUDCASTING】仮登録完了 / 本登録をお願い致します", mailMessageService.clientRegisterMessageAlliance(mailBody,subdomain));
            if (form.getAgencyId() != null) {
                Optional<Agency> agency = databaseService.getActiveAgency(form.getAgencyId());

                // エージェントURL経由の際にエージェントへアラートメール送信
                if (agency.isPresent() && agency.get().getEmail() != null) {
                    mailerService.sendMail(agency.get().getEmail(), "【CLOUDCASTING】新しいクライアントが登録されました",
                            mailMessageService.clientActivateAlertForAgent(agency.get().getAgencyName()));
                }
                return "redirect:register/agency";
            }

        } catch (Exception e) {
            if (form.getAgencyId() != null) {
                result = "code=" + databaseService.getAgencyById(form.getAgencyId()).getAgencyCode() + "&error";
                if (databaseService.mailcheck(form.getEmail()).isPresent()) {
                    result = result + "&failure";
                }
                ;
                return null;
            } else {
                result = "error";
                if (databaseService.mailcheck(form.getEmail()).isPresent()) {
                    result = result + "&failure";
                }
                ;
                return null;
            }
        }
        // return "redirect:register";
        model.addAttribute("userId", client.getId());
        return "client/client/client_send";
    }
  


    /**
     * クライアントアカウント確認
     */
    @RequestMapping(value = "public/activation/{id}/{token}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public String activateClientAccount(Model model, @PathVariable long id, @PathVariable String token) throws MessagingException {

        // client login
        model.addAttribute("isLogin", this.isLogin());

        ClientRegisterAlertDto clientRegisterAlertDto = databaseService.getClientRegisterById(id);

        // send email alert client register
        if (Objects.nonNull(clientRegisterAlertDto)) {
            mailerService.sendMailAddBcc(Constants.Mail.RECEIVER_NOTICES_CLIENT_REGISTRATION, Constants.Mail.RECEIVER_NOTICES_CLIENT_REGISTRATION, Constants.Mail.SUBJECT_OF_CUSTOMER_REGISTRATION, mailMessageService.clientRegisterMessageAlert(clientRegisterAlertDto));
        }

        return databaseService.activateClientAccount(id, token);
    }

    /**
     * クライアントアカウント確認
     */
    @RequestMapping(value = "public/activation/test", method = RequestMethod.GET)
    public String activateClientAccountTest(Model model) {
        return "client/client/client_registed";
    }


    /**
     * 決済一覧取得
     * @param model
     * @param auth
     */
    @RequestMapping(value = "settlement", method = RequestMethod.GET)
    @Transactional
    public String getSettlementOrderListPage(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth
            ) {
            Page<SettlementClientOrderDto> page = databaseService.getClientSettlementOrdersPage(
                    0,
                    Constants.View.SIZE_PER_PAGE,
                    null,
                    null,
                    auth.getUser().getId(),
                    null,
                    null,
                    null,
                    null
            );
            Map<Long, Boolean> completeStatusMap = databaseService.getCompleteStatusMap(page.getContent());
            ClientSettlementCountDto counts = databaseService.getSettlementCounts(auth.getUser().getId());
            model.addAttribute("page", jsonObjectHelper.generate(page));
            model.addAttribute("counts", jsonObjectHelper.generate(counts));
            model.addAttribute("completeStatus", jsonObjectHelper.generate(completeStatusMap));
            model.addAttribute("isLogin", this.isLogin());
            return "client/settlement/settlement_list";
    }

    /**
     * 決済内容詳細
     * @param model
     * @param auth
     */
    @RequestMapping(value = "settlement/detail/{encodedKey}", method = RequestMethod.GET)
    @Transactional
    public String getSettlementOrderDetailPage(Model model, @PathVariable String encodedKey, @ModelAttribute("auth") AuthUserDto auth,
                                               WebRequest request, SessionStatus status, HttpSession session) {
        // keyをdecode
        String decodedKey = new String(Base64.getDecoder().decode(encodedKey));
        String[] keys = decodedKey.split("-");
        String decodedId = keys[0];
        long id = new Long(decodedId);
        int countCancelByCast = 0, countCanCelByClient = 0;
        Date lastDateCanCel = null;
        SettlementOrderDto order = databaseService.getSettlementOrder(id);
        List<JobCancelResponseDto> jobCancels = jobCancelService.findJobCancelByStatusAndOrderId((byte) 1, id);

        if (!jobCancels.isEmpty()) {
            lastDateCanCel = DateTimeUtils.toDate(jobCancels.get(jobCancels.size() - 1).getUpdatedAt());
        }
        List<CastPaymentCancelDto> cancelByCastDetails = jobCancelService.getCancelByCast(jobCancels);
        List<CastPaymentCancelDto> cancelByClientDetails = jobCancelService.getCancelByClient(jobCancels);
        countCancelByCast = cancelByCastDetails.size();
        countCanCelByClient = cancelByClientDetails.size();

        if (order.getJob().getClientId() != auth.getUser().getId()) {
            return authenticationError(request, status, session);
        }
        boolean isStartCCInvoice =
                cciProperties.isStartCCInvoice(order.getJob().getWorkStartDatetime());

        model.addAttribute("isStartCCInvoice", isStartCCInvoice);
        model.addAttribute("settlement", jsonObjectHelper.generate(order));
        model.addAttribute("isLogin", this.isLogin());

        if (isStartCCInvoice) {
            model.addAttribute("settlementOrderCancels",
                    jsonObjectHelper.generate(settlementOrderService.getSettlementOrderCancels(id)));
            model.addAttribute("jobCancels", jsonObjectHelper.generate(jobCancels));
            model.addAttribute("lastDateCanCel", jsonObjectHelper.generate(lastDateCanCel));
            model.addAttribute("countCancelByCast", jsonObjectHelper.generate(countCancelByCast));
            model.addAttribute("countCanCelByClient", jsonObjectHelper.generate(countCanCelByClient));
            model.addAttribute("cancelByCastDetails", jsonObjectHelper.generate(cancelByCastDetails));
            model.addAttribute("cancelByClientDetails", jsonObjectHelper.generate(cancelByClientDetails));
            return "client/settlement/settlement_detail";
        }
        return "client/settlement/settlement_detail_old";
    }

    /*
     * クライアント編集画面
     * @param auth
     */
    @RequestMapping(value = "edit", method = RequestMethod.GET)
    public String getClientEditPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {

        //Allianceクライアントと通常クライアントで処理分岐
        if(auth.isAlliance()){
            AllianceCustom allianceCustom = databaseService.getAllianceCustom(auth.getSubdomain());
            ClientDto client = new ClientDto(databaseService.getClientLightByUserId(auth.getUser().getId()));
            ClientSettlementLightForClientEdit entity = databaseService.findSettlementAccountTypeByUserId(auth.getUser().getId());
            client.setAccountType(entity.getAccountType());
            client.setPaymentType(entity.getPaymentType());
            model.addAttribute("client", jsonObjectHelper.generate(client));
            model.addAttribute("isLogin", this.isLogin());
            model.addAttribute("allianceIndificationCode",auth.getUser().getAllianceIndificationCode());
            if(allianceCustom != null) model.addAttribute("allianceCustom", jsonObjectHelper.generate(allianceCustom));
            return "client/alliance/edit/edit_form";
        }else{
            ClientDto client = new ClientDto(databaseService.getClientLightByUserId(auth.getUser().getId()));
            ClientSettlementLightForClientEdit entity = databaseService.findSettlementAccountTypeByUserId(auth.getUser().getId());
            client.setAccountType(entity.getAccountType());
            client.setPaymentType(entity.getPaymentType());
            model.addAttribute("client", jsonObjectHelper.generate(client));
            model.addAttribute("isLogin", this.isLogin());
            return "client/edit/edit_form";
        }

    }

    /**
     * Get client account edit page
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "account-edit", method = RequestMethod.GET)
    public String getClientAccountEditPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        ClientForEmailEdit client = databaseService.getClientForEmailEditByUserId(auth.getUser().getId());
        client.setEmail(databaseService.findClientEmailById(client.getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        model.addAttribute("isLogin", this.isLogin());
        //Allianceクライアントと通常クライアントで処理分岐
        if(auth.isAlliance()) {
            return "client/alliance/edit/account_edit";
        }
        return "client/edit/account_edit";
    }

    /**
     * Get Client corporate info page
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "corporate-info-request", method = RequestMethod.GET)
    public String getClientCorporateInfoRequestPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        ClientDto client = new ClientDto(databaseService.getClientLightByUserId(auth.getUser().getId()));
        ClientSettlementLightForClientEdit entity = databaseService.findSettlementAccountTypeByUserId(auth.getUser().getId());
        client.setAccountType(entity.getAccountType());
        client.setPaymentType(entity.getPaymentType());
        model.addAttribute("client", jsonObjectHelper.generate(client));
        model.addAttribute("isLogin", this.isLogin());
        if(auth.isAlliance()) {
            AllianceCustom allianceCustom = databaseService.getAllianceCustom(auth.getSubdomain());
            model.addAttribute("allianceIndificationCode",auth.getUser().getAllianceIndificationCode());
            if(allianceCustom != null) model.addAttribute("allianceCustom", jsonObjectHelper.generate(allianceCustom));
            return "client/alliance/edit/corporate_info_request";
        }
        return "client/edit/corporate_info_request";
    }

    /*
     * クライアント完了報告一覧取得
     */
    @RequestMapping(value = "job/report/{jobToken}", method = RequestMethod.GET)
    public String getClientReportListPage(Model model, @PathVariable String jobToken, @ModelAttribute("auth") AuthUserDto auth,
                                          WebRequest request, SessionStatus status, HttpSession session) {
        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        JobDto job = new JobDto(databaseService.getJob(jobId));
        if (job.getClientId() != auth.getUser().getId()) {
            return authenticationError(request, status, session);
        }

        List<SettlementReportDto> reportList = databaseService.getJobReportListByJob(jobId, job.getJobType(), (byte)0);
        ClientJobCountDto counts = databaseService.getJobCounts(auth.getUser().getId());
        model.addAttribute("job", jsonObjectHelper.generate(job));
        model.addAttribute("reportList", jsonObjectHelper.generate(reportList));
        model.addAttribute("counts", jsonObjectHelper.generate(counts));
        model.addAttribute("isLogin", this.isLogin());

        return "client/job/job_report";
    }

    /**
     * キャスト検索トップ
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast",method = RequestMethod.GET)
    public String getCastSearchPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        int numActiveUser = databaseService.getActivePublicCastNum();
        model.addAttribute("castTotal", numActiveUser);

        // 恣意的なcastlist取得
        List<TagCastlist> castlist = tagCastlistRepository.findSelected();
        model.addAttribute("castlist", castlist);

        //アライアンスのドメイン名取得
        final String subdomain = auth.getSubdomain();

        if(StringUtils.isNotEmpty(subdomain)){
            //アライアンスおすすめタグ取得
            AllianceCustom allianceCustom = databaseService.getAllianceCustom(subdomain);
            long recommendTag = allianceCustom.getRecommendTag();        
            model.addAttribute("recommendTag", recommendTag);

            //関連タグのキャスト抽出
            List<Usergenretag> usergenreTag = databaseService.getAllianceEntityList(recommendTag);
            if(usergenreTag.size() > 0){
                //ランダムに抽出
                Random rand = new Random();                
                List<Usergenretag> shuffledUsertag = new ArrayList<>();
                if(usergenreTag.size() > 8){
                    for (int i = 0; i < 9; i++) {
                        int usergenreTagCount = usergenreTag.size(); 
                        int index = rand.nextInt(usergenreTagCount);                         
                        Usergenretag element = usergenreTag.get(index);
                        shuffledUsertag.add(element); 
                        int lastIndex = usergenreTagCount - 1; 
                        Usergenretag lastElement = usergenreTag.remove(lastIndex); 
                        if (index < lastIndex) {
                            usergenreTag.set(index, lastElement); 
                        }
                    }
                }else{
                    shuffledUsertag = usergenreTag;
                }
                List<AllianceModelProfileLightDto> dto = allianceModelSearchRepository.findModelByGenretag(shuffledUsertag);
                model.addAttribute("recommendModels", jsonObjectHelper.generate(dto));                
            }

            //アライアンス関連タグ取得
            Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
            if(alliance.isPresent()){
                List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                if(genreList.size() > 0){
                    List<GenreTagForListDto> genretagNameList = databaseService.getTagnameList(genreList);
                    model.addAttribute("genretagNames", jsonObjectHelper.generate(genretagNameList));  
                }
            }
        }
        // TODO: 2019/8/28現在はスキップ
        model.addAttribute("hasSns", false);
        model.addAttribute("isLogin", this.isLogin());

        return "client/cast/cast_search_top";
    }

    /**
     * キャスト検索結果（フリーワード）
     *
     * @param model
     * @param word
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/search", method = RequestMethod.GET)
    public String getSearchedPageByFreeword(
            Model model,
    		@RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Byte typeId,
            @RequestParam(required = false) String word,
    		@RequestParam(required = false) Integer minHeight,
    		@RequestParam(required = false) Integer maxHeight,
    		@RequestParam(required = false) Integer minAge,
    		@RequestParam(required = false) Integer maxAge,
    		@RequestParam(required = false) Integer averageEvaluation,
    		@RequestParam(required = false) Integer appointments,
    		@RequestParam(required = false) boolean isYoutubeUrl,
    		@RequestParam(required = false) long[] currentPrefectureId,
    		@RequestParam(required = false) String[] countryList,
    		@RequestParam(required = false) String[] occupation,
    		@RequestParam(required = false) String[] performance,
    		@RequestParam(required = false) long[] bornPrefectureId,
    		@RequestParam(required = false) String[] genreTagName,
            @RequestParam(required = false) String sortColumn,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) String[] gender,
            @RequestParam(required = false) String referencePrice,
            @RequestParam(required = false) String minReferencePrice,
            @RequestParam(required = false) String maxReferencePrice,
            @RequestParam(required = false) Byte search,
            @RequestParam(required = false) List<Long> tags,
            @RequestParam(required = false) Integer belong,
            @RequestParam(required = false) Integer maxInstagramFollower,
            @RequestParam(required = false) Integer minInstagramFollower,
            @RequestParam(required = false) Integer minTwitterFollower,
            @RequestParam(required = false) Integer maxTwitterFollower,
            @RequestParam(required = false) Integer minTiktokFollower,
            @RequestParam(required = false) Integer maxTiktokFollower,
            @RequestParam(required = false) Integer minYoutubeFollower,
            @RequestParam(required = false) Integer maxYoutubeFollower,
            @ModelAttribute("auth") AuthUserDto auth,
            HttpServletRequest request
    ) {

        //Allianceクライアントと通常クライアントで処理分岐
        if(auth.isAlliance()){
            if (Objects.isNull(pageNumber)) { pageNumber = 0; }
            if (Objects.isNull(pageSize)) { pageSize = 0; }
            if (Objects.isNull(minHeight)) { minHeight = 0; }
            if (Objects.isNull(maxHeight)) { maxHeight = 0; }
            if (Objects.isNull(minAge)) { minAge = 0; }
            if (Objects.isNull(maxAge)) { maxAge = 0; }
            if (Objects.isNull(averageEvaluation)) { averageEvaluation = 0; }
            if (Objects.isNull(appointments)) { appointments = 0; }
            if (Objects.isNull(sortColumn) || sortColumn == "") { sortColumn = "priority"; }
            if (Objects.isNull(order) || order == "") { order = "desc"; }
            
            // タグ検索ではない場合、tagsは空リスト
            if (Objects.isNull(tags)) {
                tags = new ArrayList<Long>();
            }

            // タグ検索ではない場合、searchは2（= AND検索）
            if (Objects.isNull(search)) {
                search = Constants.Search.Method.DEFAULT;
            }
        
            List<String> tagList = new ArrayList<String>();
            if(Objects.nonNull(genreTagName)){
                for(String i : genreTagName) {
                    if(!i.equals("0")){
                        tagList.add(i);
                    }
                }
            }

            List<String> occupationList = new ArrayList<String>();
            if(Objects.nonNull(occupation)){
                for(String i : occupation) {
                occupationList.add(i);
                }
            }

            List<String> performanceList = new ArrayList<String>();
            if(Objects.nonNull(performance)){
                for(String i : performance) {
                    performanceList.add(i);
                }
            }

            List<Long> currentPrefectureList = new ArrayList<Long>();
            if(Objects.nonNull(currentPrefectureId)){
                for(long i : currentPrefectureId) {
                    currentPrefectureList.add(i);
                }
            }

            List<Long> bornPrefectureList = new ArrayList<Long>();
            if(Objects.nonNull(bornPrefectureId)){
                for(long i : bornPrefectureId) {
                    bornPrefectureList.add(i);
                }
            }


            List<String> genderList = new ArrayList<String>();
            if(Objects.nonNull(gender)){
                for(String i : gender) {
                    genderList.add(i);
                }
            }
            
            if (typeId != null && (typeId.byteValue() < (byte)1 || typeId.byteValue() > (byte)13)) {
                typeId = null;
            }

            // Convert string[] to list
            List<String> listCountry = convertStringArrayToListCountry(countryList);

            ModelSearchParamDto modelSearchParamDto = new ModelSearchParamDto(minAge, maxAge, minHeight, maxHeight, minInstagramFollower, maxInstagramFollower, minTwitterFollower, maxTwitterFollower, minTiktokFollower, maxTiktokFollower, minYoutubeFollower, maxYoutubeFollower, genderList, listCountry, currentPrefectureList, bornPrefectureList, word, search, tags, sortColumn, order, isYoutubeUrl, occupationList, performanceList, pageNumber, Constants.View.SIZE_PER_PAGE, belong);

            String subDomain = AllianceUtil.getSubdomain(request);

            Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subDomain);

            Page<SearchBijinModelDto> page = databaseService.getUsersForAllianacePage(
                    modelSearchParamDto, auth.getUser().getId(), typeId, showCastOpenProfileFlg
            );
                
            model.addAttribute("word", jsonObjectHelper.generate(word));
            model.addAttribute("isLogin", this.isLogin());

            model.addAttribute("page", jsonObjectHelper.generate(page));
            model.addAttribute("selectedGenre", jsonObjectHelper.generate(null));
            model.addAttribute("search", search);
            model.addAttribute("tags", jsonObjectHelper.generate(tags));

            Map<String, Object> searchMap = new HashMap<String, Object>();
            searchMap.put("pageNumber", pageNumber);
            searchMap.put("pageSize", pageSize);
            searchMap.put("typeId", typeId);
            searchMap.put("word", word);
            searchMap.put("minHeight", minHeight);
            searchMap.put("maxHeight", maxHeight);
            searchMap.put("minAge", minAge);
            searchMap.put("maxAge", maxAge);
            searchMap.put("averageEvaluation", averageEvaluation);
            searchMap.put("appointments", appointments);
            searchMap.put("isYoutubeUrl", isYoutubeUrl);
            searchMap.put("countryList", countryList);
            searchMap.put("currentPrefectureId", currentPrefectureId);
            searchMap.put("occupation", occupation);
            searchMap.put("performance", performance);
            searchMap.put("bornPrefectureId", bornPrefectureId);
            searchMap.put("genreTagName", genreTagName);
            searchMap.put("sortColumn", sortColumn);
            searchMap.put("order", order);
            searchMap.put("gender", gender);
            searchMap.put("referencePrice", referencePrice);
            searchMap.put("minReferencePrice", minReferencePrice);
            searchMap.put("maxReferencePrice", maxReferencePrice);
            searchMap.put("belong", belong);
            model.addAttribute("isAlliancePage", true);
            model.addAttribute("genreTagsByRecommendTag", jsonObjectHelper.generate(databaseService.findByRecommendTag(request.getHeader("X-ALLIANCE"))));
            model.addAttribute("genreTagsBySubdomain", jsonObjectHelper.generate(databaseService.findGenreTagsBySubdomain(request.getHeader("X-ALLIANCE"))));
            model.addAttribute("searchMap", jsonObjectHelper.generate(searchMap));

            return "client/cast/cast_list";
        }else{
            if (Objects.isNull(pageNumber)) { pageNumber = 0; }
            if (Objects.isNull(pageSize)) { pageSize = 0; }
            if (Objects.isNull(minHeight)) { minHeight = 0; }
            if (Objects.isNull(maxHeight)) { maxHeight = 0; }
            if (Objects.isNull(minAge)) { minAge = 0; }
            if (Objects.isNull(maxAge)) { maxAge = 0; }
            if (Objects.isNull(averageEvaluation)) { averageEvaluation = 0; }
            if (Objects.isNull(appointments)) { appointments = 0; }
            if (Objects.isNull(sortColumn) || sortColumn == "") { sortColumn = "priority"; }
            if (Objects.isNull(order) || order == "") { order = "desc"; }
            
            // タグ検索ではない場合、tagsは空リスト
            if (Objects.isNull(tags)) {
                tags = new ArrayList<Long>();
            }

            // タグ検索ではない場合、searchは2（= AND検索）
            if (Objects.isNull(search)) {
                search = Constants.Search.Method.DEFAULT;
            }
        
            List<String> tagList = new ArrayList<String>();
            if(Objects.nonNull(genreTagName)){
                for(String i : genreTagName) {
                    if(!i.equals("0")){
                        tagList.add(i);
                    }
                }
            }

            List<String> occupationList = new ArrayList<String>();
            if(Objects.nonNull(occupation)){
                for(String i : occupation) {
                occupationList.add(i);
                }
            }

            List<String> performanceList = new ArrayList<String>();
            if(Objects.nonNull(performance)){
                for(String i : performance) {
                    performanceList.add(i);
                }
            }

            List<Long> currentPrefectureList = new ArrayList<Long>();
            if(Objects.nonNull(currentPrefectureId)){
                for(long i : currentPrefectureId) {
                    currentPrefectureList.add(i);
                }
            }

            List<Long> bornPrefectureList = new ArrayList<Long>();
            if(Objects.nonNull(bornPrefectureId)){
                for(long i : bornPrefectureId) {
                    bornPrefectureList.add(i);
                }
            }


            List<String> genderList = new ArrayList<String>();
            if(Objects.nonNull(gender)){
                for(String i : gender) {
                    genderList.add(i);
                }
            }

            // Convert string[] to list
            List<String> listCountry = convertStringArrayToListCountry(countryList);
            
            if (typeId != null && (typeId.byteValue() < (byte)1 || typeId.byteValue() > (byte)13)) {
                typeId = null;
            }

            ModelSearchParamDto modelSearchParamDto = new ModelSearchParamDto(minAge, maxAge, minHeight, maxHeight, minInstagramFollower, maxInstagramFollower, minTwitterFollower, maxTwitterFollower, minTiktokFollower, maxTiktokFollower, minYoutubeFollower, maxYoutubeFollower, genderList, listCountry, currentPrefectureList, bornPrefectureList, word, search, tags, sortColumn, order, isYoutubeUrl, occupationList, performanceList, pageNumber, Constants.View.SIZE_PER_PAGE, belong);

            Page<SearchBijinModelDto> page = databaseService.getUsersPage(modelSearchParamDto);
                
            model.addAttribute("word", jsonObjectHelper.generate(word));
            model.addAttribute("isLogin", this.isLogin());

            model.addAttribute("page", jsonObjectHelper.generate(page));
            model.addAttribute("selectedGenre", jsonObjectHelper.generate(null));
            model.addAttribute("search", search);
            model.addAttribute("tags", jsonObjectHelper.generate(tags));

            Map<String, Object> searchMap = new HashMap<String, Object>();
            searchMap.put("pageNumber", pageNumber);
            searchMap.put("pageSize", pageSize);
            searchMap.put("typeId", typeId);
            searchMap.put("word", word);
            searchMap.put("minHeight", minHeight);
            searchMap.put("maxHeight", maxHeight);
            searchMap.put("minAge", minAge);
            searchMap.put("maxAge", maxAge);
            searchMap.put("minInstagramFollower", minInstagramFollower);
            searchMap.put("maxInstagramFollower", maxInstagramFollower);
            searchMap.put("minTwitterFollower", minTwitterFollower);
            searchMap.put("maxTwitterFollower",maxTwitterFollower);
            searchMap.put("minTiktokFollower", minTiktokFollower);
            searchMap.put("maxTiktokFollower", maxTiktokFollower);
            searchMap.put("minYoutubeFollower", minYoutubeFollower);
            searchMap.put("maxYoutubeFollower", maxYoutubeFollower);
            searchMap.put("averageEvaluation", averageEvaluation);
            searchMap.put("appointments", appointments);
            searchMap.put("isYoutubeUrl", isYoutubeUrl);
            searchMap.put("countryList", countryList);
            searchMap.put("currentPrefectureId", currentPrefectureId);
            searchMap.put("occupation", occupation);
            searchMap.put("performance", performance);
            searchMap.put("bornPrefectureId", bornPrefectureId);
            searchMap.put("genreTagName", genreTagName);
            searchMap.put("sortColumn", sortColumn);
            searchMap.put("order", order);
            searchMap.put("gender", gender);
            searchMap.put("referencePrice", referencePrice);
            searchMap.put("minReferencePrice", minReferencePrice);
            searchMap.put("maxReferencePrice", maxReferencePrice);
            searchMap.put("belong", belong);

            model.addAttribute("searchMap", jsonObjectHelper.generate(searchMap));

            return "client/cast/cast_list";
        }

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

    /**
     * 検索結果0件
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/cast_result_none", method = RequestMethod.GET)
    public String castResultNone(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        return "client/cast/cast_result_none";
    }

    /**
     * スキル検索トップ
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/skill_search_top", method = RequestMethod.GET)
    public String getSkillSearchTop(Model model, @ModelAttribute("auth") AuthUserDto auth) {

        int numActiveUser = databaseService.getActivePublicCastNum();
        model.addAttribute("castTotal", numActiveUser);

        // スキルジャンル取得
        List<SkillGenre> skillGenres = databaseService.getSkillGenreList();
        model.addAttribute("skillGenres", skillGenres);

        // 恣意的なcastlist取得
        List<TagCastlist> castlist = tagCastlistRepository.findSelected();
        model.addAttribute("castlist", castlist);

        // TODO: 2019/8/28現在はスキップ
        model.addAttribute("hasSns", false);
        model.addAttribute("isLogin", this.isLogin());

        return "client/cast/skill_search_top";
    }

    /**
     * スキル検索（ワード）
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/skill_list", method = RequestMethod.GET)
    public String skillListByWord(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = false) String word,
            @RequestParam(required = false) Integer p,
            @RequestParam(required = false) Integer s,
            @RequestParam(required = false, defaultValue = "created") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(required = false, defaultValue = "casts") String casts
    )
    {
        // デフォルトページ
        if (Objects.isNull(p)) { p = 1; }
        if (Objects.isNull(s)) { s = 20; }
        Pageable pageable = new PageRequest(p - 1, s);

        // フリーワード検索
        Page<ModelSearchedSkillDto> page = modelSearchedSkillRepository.findModelsBySkillWord(word, pageable, sort, order);

        if(casts == null) casts = "";
        String[] profileCodes = casts.split(",");
        Map<String, PublicModelProfileDto> models = new HashMap<String, PublicModelProfileDto>();
        for (int i = 0; i < profileCodes.length; i++) {
            PublicModelProfileDto modelDto = databaseService.getModelByProfileCode(profileCodes[i]);
            if (modelDto != null) {
                models.put(modelDto.getProfileCode(), modelDto);
            }
            if(models.size() == 10) {
                break;
            }
        }
        model.addAttribute("models", jsonObjectHelper.generate(models));

        model.addAttribute("word", jsonObjectHelper.generate(word));
        model.addAttribute("sort", jsonObjectHelper.generate(sort));
        model.addAttribute("order", jsonObjectHelper.generate(order));
        model.addAttribute("isLogin", this.isLogin());

        if (page.getTotalElements() > 0) {
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "client/cast/skill_list";
        } else {
            List<SkillGenre> skillGenres = databaseService.getSkillGenreList();
            model.addAttribute("skillGenres", skillGenres);
            return "client/cast/skill_result_none";
        }
    }

    /**
     * スキル検索（スキルジャンルID）
     *
     * @param model
     * @param genreId
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/skill_list_by_genre_id", method = RequestMethod.GET)
    public String skillListByGenreId(
            Model model,
            @ModelAttribute("auth") AuthUserDto auth,
            @RequestParam(required = true) long genreId,
            @RequestParam(required = false) Integer p,
            @RequestParam(required = false) Integer s,
            @RequestParam(required = false, defaultValue = "created") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(required = false, defaultValue = "casts") String casts
    )
    {
        // デフォルトページ
        if (Objects.isNull(p)) { p = 1; }
        if (Objects.isNull(s)) { s = 20; }
        Pageable pageable = new PageRequest(p - 1, s);

        // ジャンルID検索
        Page<ModelSearchedSkillDto> page = modelSearchedSkillRepository.findModelsBySkillId(genreId, pageable, sort, order);

        if(casts == null) casts = "";
        String[] profileCodes = casts.split(",");
        Map<String, PublicModelProfileDto> models = new HashMap<String, PublicModelProfileDto>();
        for (int i = 0; i < profileCodes.length; i++) {
            PublicModelProfileDto modelDto = databaseService.getModelByProfileCode(profileCodes[i]);
            if (modelDto != null) {
                models.put(modelDto.getProfileCode(), modelDto);
            }
            if(models.size() == 10) {
                break;
            }
        }
        model.addAttribute("models", jsonObjectHelper.generate(models));

        model.addAttribute("genreId", genreId);
        model.addAttribute("sort", jsonObjectHelper.generate(sort));
        model.addAttribute("order", jsonObjectHelper.generate(order));
        model.addAttribute("isLogin", this.isLogin());
        if (page.getTotalElements() > 0) {
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "client/cast/skill_list";
        } else {
            List<SkillGenre> skillGenres = databaseService.getSkillGenreList();
            model.addAttribute("skillGenres", skillGenres);
            return "client/cast/skill_result_none";
        }
    }

    /**
     * タレント検索トップ
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/talent_search_top", method = RequestMethod.GET)
    public String getTalentSearchTop(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        int numActiveUser = databaseService.getActivePublicCastNum();
        model.addAttribute("castTotal", numActiveUser);

        // 恣意的なcastlist取得
        List<TagCastlist> castlist = tagCastlistRepository.findSelected();
        model.addAttribute("castlist", castlist);

        // TODO: 2019/8/28現在はスキップ
        model.addAttribute("hasSns", false);
        model.addAttribute("isLogin", this.isLogin());

        return "client/cast/talent_search_top";
    }

    /**
     * タレント検索結果
     */
    @RequestMapping(value = "search/talent", method = RequestMethod.GET)
    public String searchTalents(
            Model model,
            @RequestParam(required = false) String word,
            @RequestParam(defaultValue = "instagram") String o,
            @RequestParam(defaultValue = "1") String p,
            @RequestParam(required = false) String mia,
            @RequestParam(required = false) String maa,
            @RequestParam(required = false) String mimc,
            @RequestParam(required = false) String mamc,
            @ModelAttribute("auth") AuthUserDto auth
    ) {

        // あとで策定
        String host = "http://35.187.204.44/";

        if (word == null || word == "") {
            word = "all";
        }

        // search talents options
        String option = "";
        if (mia != null) {
            option += "&mia=" + mia;
        }
        if (maa != null) {
            option += "&maa=" + maa;
        }
        if (mimc != null) {
            option += "&mimc=" + mimc;
        }
        if (mamc != null) {
            option += "&mamc=" + mamc;
        }

        // search talents information
        String searchTalentInformationApiUrl = host + "api/talent/search_information/" + word + "?p=" + p + "&o=" + o;
        searchTalentInformationApiUrl += option;
        RestTemplate searchedTalentInformationRt = new RestTemplate();
        ResponseEntity<SearchedInformation> searchedTalentInformationResponse = searchedTalentInformationRt.exchange(searchTalentInformationApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<SearchedInformation>() {});
        SearchedInformation searchedTalentInformation = searchedTalentInformationResponse.getBody();
        model.addAttribute("search_information", searchedTalentInformation);
        model.addAttribute("isLogin", isLogin());

        if (searchedTalentInformation.getTotal() > 0) {

            // search talents
            String url = host + "api/talent/search/" + word + "?p=" + p + "&o=" + o;
            String searchTalentApiUrl = url + option;
            RestTemplate searchedTalentRt = new RestTemplate();
            ResponseEntity<List<TalentSummary>> searchedTalentResponse = searchedTalentRt.exchange(searchTalentApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<TalentSummary>>() {
            });
            List<TalentSummary> searchedTalents = searchedTalentResponse.getBody();
            model.addAttribute("talents", searchedTalents);

            return "client/cast/talent_list";
        } else {
            return "client/cast/talent_result_none";
        }
    }

    /**
     * タレント検索結果0件
     *
     * @param model
     * @param auth
     * @return
     */
    @RequestMapping(value = "cast/talent_result_none", method = RequestMethod.GET)
    public String talentResultNone(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        return "client/cast/talent_result_none";
    }

  /**
   * キャスト確認画面
   */
  @RequestMapping(value = "cast-confirm", method = RequestMethod.GET)
  public String getCastConfirmPage(Model model, @ModelAttribute("auth") AuthUserDto auth) {
      Page<SearchBijinModelDto> page = databaseService.getModelLikeList(auth.getUser().getId(),0,Constants.View.SIZE_PER_PAGE,null,null);
      model.addAttribute("page", jsonObjectHelper.generate(page));
      model.addAttribute("isLogin", this.isLogin());

      return "client/cast/cast_confirm";
  }

  /**
   * 指名オファー新規作成
   * casts:カンマ(,)区切りの文字列でprofileCodeを受け取る
   */
  @RequestMapping(value = "cast-offer", method = RequestMethod.GET)
  public String getCastOfferCreate(Model model, @ModelAttribute("auth") AuthUserDto auth, @RequestParam String casts, HttpServletRequest request) {

    //Allianceクライアントと通常クライアントで処理分岐
    if(auth.isAlliance()){
        String[] profileCodes = casts.split(",");
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        List<PublicModelProfileDto> models = new ArrayList<PublicModelProfileDto>();
        for (int i = 0; i < profileCodes.length; i++) {
                PublicModelProfileDto modelDto = databaseService.getModelByProfileCodeAlliance(profileCodes[i], auth.getUser().getAllianceId());
            models.add(modelDto);
        }
        model.addAttribute("job", jsonObjectHelper.generate(null));
        model.addAttribute("models", jsonObjectHelper.generate(models));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));
        model.addAttribute("isLogin", this.isLogin());
        // hblab add 21/04/2021
        model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(request)));
        return "client/cast/designation_offer_01";
    }else{
        String[] profileCodes = casts.split(",");
        ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(auth.getUser().getId()));
        model.addAttribute("client", jsonObjectHelper.generate(client));
        List<PublicModelProfileDto> models = new ArrayList<PublicModelProfileDto>();
        for (int i = 0; i < profileCodes.length; i++) {
                PublicModelProfileDto modelDto = databaseService.getModelByProfileCode(profileCodes[i]);
            models.add(modelDto);
        }
        model.addAttribute("job", jsonObjectHelper.generate(null));
        model.addAttribute("models", jsonObjectHelper.generate(models));

        String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
        model.addAttribute("c", jsonObjectHelper.generate(created));
        model.addAttribute("isLogin", this.isLogin());
        // hblab add 21/04/2021
        model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(request)));
        return "client/cast/designation_offer_01";
    }
  }
  // hblab add 21/04/2021
  public List<OfferType> listOfferType(HttpServletRequest request){

      // hblab add 06/04/2021
      List<OfferType> offerTypeList = new ArrayList<>();

      String subdomain = request.getHeader("X-ALLIANCE");
      if(subdomain != null){
          Long idAlliance = databaseService.getIdAlliance(subdomain);
          offerTypeList = databaseService.getListOfferTypeBySubdomain(idAlliance);
      }else {
          offerTypeList = databaseService.getListOfferTypeByCC();
      }
      return offerTypeList;
  }




  /**
   * 指名オファー編集
   */
  @RequestMapping(value = "cast-offer/{step}/{jobToken}", method = RequestMethod.GET)
  public String getCastOfferEdit(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable("step") int step,
          @PathVariable String jobToken, WebRequest request, SessionStatus status, HttpSession session, HttpServletRequest httpServletRequest) {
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

      if (step == 2) {
          model.addAttribute("subDomain", httpServletRequest.getHeader("X-ALLIANCE"));
      }

      String created = ConvertDateFormatUtil.toYearFormat(auth.getUser().getCreated());
      // hblab add 21/04/2021
      model.addAttribute("listOfferType", jsonObjectHelper.generate(listOfferType(httpServletRequest)));
      model.addAttribute("c", jsonObjectHelper.generate(created));
      model.addAttribute("isLogin", this.isLogin());

      return "client/cast/designation_offer_0" + String.valueOf(step);
  }

  /**
   * 指名オファー編集 sp プレビュー
   */
  @RequestMapping(value = "cast-offer/sp/{jobToken}", method = RequestMethod.GET)
  public String getCastOfferEditSp(Model model, @ModelAttribute("auth") AuthUserDto auth,
          @PathVariable String jobToken, WebRequest request, SessionStatus status,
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
      model.addAttribute("isLogin", this.isLogin());

      return "client/cast/designation_offer_sp";
  }

  /**
   * アカウント情報編集
   */
  @RequestMapping(value = "public/mailcheck", method = RequestMethod.POST)
  @ResponseBody
  @Transactional(readOnly = false)
  public Map<String, Boolean> mailChack(
          @RequestBody @Valid String mail) {
      Optional<User> mailcheck = databaseService.mailcheck(mail);
      boolean userFlag = mailcheck.orElse(null) == null ? false : true;
      return ImmutableMap.of("result", userFlag);
  }
  
  /**
   * 領収書出力
   */
  @RequestMapping(value = "receipt/{encodedKey}", method = RequestMethod.GET)
  @Transactional
  public String getReceiptPage(Model model, @PathVariable String encodedKey, @ModelAttribute("auth") AuthUserDto auth) {
	  
	  // keyをdecode
	  String decodedKey = new String(Base64.getDecoder().decode(encodedKey));
	  String[] keys = decodedKey.split("-");
	  String decodedId = keys[0];
	  long id = new Long(decodedId);
	  
	  // client
	  ClientDto client = new ClientDto(databaseService.getClient(auth.getUser().getId()));
	  // 自身の決済かチェック
	  SettlementOrderDto order = databaseService.getSettlementOrder(id);
      String jobToken = clientService.getJobToken(order);
      model.addAttribute("isLogin", this.isLogin());
      boolean isStartCCInvoice =
              cciProperties.isStartCCInvoice(order.getJob().getWorkStartDatetime());
      if (auth.getUser().getId() == order.getJob().getClientId() && order.getPaymentType() == 1) {
          if (isStartCCInvoice) {
              model.addAttribute("jobToken", jsonObjectHelper.generate(jobToken));
              model.addAttribute("companyName", jsonObjectHelper.generate(clientService.getCompanyName(client)));
              model.addAttribute("listSettlementReceipt",jsonObjectHelper.generate(settlementOrderService
                      .getSettlementReceipt(id,jobToken,clientService.getCompanyName(client), auth.getUser().getId())));
              model.addAttribute("issueNumber", jsonObjectHelper.generate(clientService.getIssueNumber(jobToken,
                      order.getId().toString(), 1)));
              return "client/settlement/settlement_receipt";
          } else {
              model.addAttribute("settlement", jsonObjectHelper.generate(order));
              model.addAttribute("client", jsonObjectHelper.generate(client));
              return "client/settlement/settlement_receipt_old";
          }
	  } else {
		  return "error";
	  }
		  
	  
  }

    /**
     * LP advertisement
     */
    @RequestMapping(value = "advertisement", method = RequestMethod.GET)
    public String getAdvertisementPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "advertisement");
        model.addAttribute("titleValue", "広告・CM｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getDescription())) ? allianceCustom.getDescription() : "テレビCMからホームページまで、タレント・モデルの出演依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/advertisement";
    }

    /**
     * LP media
     */
    @RequestMapping(value = "media", method = RequestMethod.GET)
    public String getMediaPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "media");
        model.addAttribute("titleValue", "テレビ・ラジオ番組｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getDescription())) ? allianceCustom.getDescription() : "テレビ・ラジオなど、タレントへの番組出演を依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/media";
    }

    /**
     * LP lecture
     */
    @RequestMapping(value = "lecture", method = RequestMethod.GET)
    public String getLecturePage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "lecture");
        model.addAttribute("titleValue", "講演会・特別講師｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getDescription())) ? allianceCustom.getDescription() : "PRイベントから学園祭まで、タレント・アーティストへの出演依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/lecture";
    }

    /**
     * LP event
     */
    @RequestMapping(value = "event", method = RequestMethod.GET)
    public String getEventPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "event");
        model.addAttribute("titleValue", "イベント・催事｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", "PRイベントから学園祭まで、タレント・アーティストへの出演依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/event";
    }

    /**
     * LP sns-marketing
     */
    @RequestMapping(value = "sns-marketing", method = RequestMethod.GET)
    public String getSnsMarketingPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "sns-marketing");
        model.addAttribute("titleValue", "SNSマーケティング｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", "アンバサダーからモニターまで、インフルエンサーへの依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/sns-marketing";
    }

    /**
     * LP youtuber
     */
    @RequestMapping(value = "youtuber", method = RequestMethod.GET)
    public String getYoutuberPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "youtuber");
        model.addAttribute("titleValue", "Youtubeタイアップ｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", "ユーチューバーを起用したタイアップの依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/youtuber";
    }

    /**
     * LP audition
     */
    @RequestMapping(value = "audition", method = RequestMethod.GET)
    public String getAuditionPage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "audition");
        model.addAttribute("titleValue", "オーディション｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", "モデル・タレントのオーディション依頼はお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/audition";
    }

    /**
     * LP gather-people
     */
    @RequestMapping(value = "gather-people", method = RequestMethod.GET)
    public String getGatherPeoplePage(Model model, HttpServletRequest request)
    {
        String subdomain = request.getHeader("X-ALLIANCE");
        AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);
        model.addAttribute("prefix", "gather-people");
        model.addAttribute("titleValue", "集客・動員｜" + (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE));
        model.addAttribute("discriptionCommonValue", "地域でのイベント集客や動員の依頼ならお任せ。登録・お仕事依頼は完全無料。お気軽にお問い合わせください。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
        model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
        model.addAttribute("isLogin", this.isLogin());
        model.addAttribute("ogTitle", Objects.nonNull(allianceCustom) ? allianceCustom.getOgTitle() : "");
        model.addAttribute("ogDescription", Objects.nonNull(allianceCustom) ? allianceCustom.getOgDescription() : "");
        if (Objects.nonNull(allianceCustom) && StringUtils.isNotBlank(allianceCustom.getOgImage())) {
            String origin = request.getScheme() + "://" + request.getServerName();
            model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
        }
        model.addAttribute("favicon", Objects.nonNull(allianceCustom) ? allianceCustom.getFavicon() : "");
        model.addAttribute("allianceId", Objects.nonNull(allianceCustom) ? allianceCustom.getId() : "");
        return "client/_renewal_201908/lp/gather-people";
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

    //ログイン判定
    private boolean loginDecision() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		}else{
			return false;
		}
	}

	private boolean isLogin() {
      return this.loginDecision();
    }

    /**
     * 共通）認証エラー
     */
    private String authenticationError(WebRequest request, SessionStatus status, HttpSession session){
        status.setComplete();
        request.removeAttribute("auth", WebRequest.SCOPE_SESSION);
        session.invalidate();
        return "redirect:/client/login-form";
    }

    @RequestMapping(value = "public/shopIdCheck", method = RequestMethod.POST)
    @ResponseBody
    @Transactional(readOnly = false)
    public Map<String, Boolean> checkExistingShopId(@RequestBody Map<String,String> map) {
        boolean isExistingShopId = false;
        String allianceIdStr = map.get("allianceId");
        String shopId = map.get("shopId");
        Long allianceId = null;
        try {
            allianceId = Long.parseLong(allianceIdStr);
        }catch (Exception ignored){
        }
        if (allianceId != null) {
            isExistingShopId = databaseService.isExistingShopId( allianceId, shopId);
        }
        return ImmutableMap.of("result", isExistingShopId);
    }

}
