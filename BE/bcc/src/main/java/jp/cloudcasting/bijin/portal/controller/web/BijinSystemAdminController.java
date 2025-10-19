package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.MyNumberPagingRepository;
import jp.cloudcasting.bijin.common.repository.MyNumberRepository;
import jp.cloudcasting.bijin.common.repository.PopupNotificationRepository;
import jp.cloudcasting.bijin.common.repository.ReportForAdminPagingRepository;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.admin.AdminPaymentRecordDto;
import jp.cloudcasting.bijin.common.repository.AdminPaymentRecordRepository;
import jp.cloudcasting.bijin.portal.dto.admin.CastPaymentStatementMonthDto;
import jp.cloudcasting.bijin.portal.form.admin.AdminCastDetailSearchForm;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;

import jp.cloudcasting.bijin.portal.model.sns.post.insight.request.SnsPostSearchRequest;
import jp.cloudcasting.bijin.portal.service.AdminService;
import jp.cloudcasting.bijin.portal.service.ClientCarouselService;
import jp.cloudcasting.bijin.portal.service.PopupNotificationService;
import jp.cloudcasting.bijin.portal.service.sns.post.draft.SnsPostDraftService;
import jp.cloudcasting.bijin.portal.service.sns.post.insight.SnsPostInsightService;
import jp.cloudcasting.bijin.portal.service.sns.post.report.SnsPostReportService;
import jp.cloudcasting.bijin.portal.model.sns.post.draft.request.SnsPostDraftSearchRequest;
import jp.cloudcasting.bijin.portal.service.ClientService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.v2.client.cci.CciProperties;
import jp.cloudcasting.bijin.v2.model.query.SearchJobCancelQuery;
import jp.cloudcasting.bijin.v2.service.*;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.FilenameFilter;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * 事務局画面 コントローラ
 */
@Controller
@RequestMapping("admin")
@Secured({Constants.User.Role.ADMIN})
@Transactional(readOnly = true)
public class BijinSystemAdminController extends UserTypeController {
    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    AdminPaymentRecordRepository adminPaymentRecordRepository;

    @Autowired
    MyNumberRepository myNumberRepository;

    @Autowired
    MyNumberPagingRepository myNumberPagingRepository;

    @Autowired
    ReportForAdminPagingRepository reportForAdminPagingRepository;

    @Autowired
    SnsPostReportService snsPostReportService;

    @Autowired
    SnsPostDraftService snsPostDraftService;

    @Autowired
    SnsPostInsightService snsPostInsightService;

    @Autowired
    ClientService clientService;

    @Autowired
    JobCancelService jobCancelService;

    @Autowired
    PaymentService paymentService;

    @Autowired
    SettlementOrderService settlementOrderService;

    @Autowired
    CciProperties cciProperties;

    @Autowired
    PopupNotificationService popupNotificationService;

    @Autowired
    ProductionPaymentStatementService productionPaymentStatementService;

    @Autowired
    ProductionPaymentStatementDetailService productionPaymentStatementDetailService;

    @Autowired
    AdminService adminService;

    @Autowired
    ClientCarouselService clientCarouselService;

    /**
     * Aws bucket name.
     */
    @Value("${aws.s3.bucket-name}")
    private String awsBucketName;

    public BijinSystemAdminController() {
        super("admin");
    }

    /**
     * 事務局ログイン
     */
    @RequestMapping("login-form")
    public String getLoginPage() {
        return getLoginPath();
    }

    /**
     * Top
     */
    @RequestMapping("top")
    @Transactional
    public String getLoginAfterTopPage(Model model, @ModelAttribute("auth") AuthUserDto auth, HttpSession session) {
        session.setMaxInactiveInterval(60*60*24*7);
        AdminCountDto count = databaseService.getAdminCountData();
		model.addAttribute("count", jsonObjectHelper.generate(count));
        return "admin/login/login_after_top";
    }

    /**
     * 通知管理
     */
    @RequestMapping(value = "notice", method = RequestMethod.GET)
    public String listNotices(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if((userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) || userRole.matches(".*" + Constants.User.Role.MANAGE_ADMIN + ".*")) {
	    	Page<NoticeDto> page = databaseService.getNoticeDtoListPage(0, Constants.View.SIZE_PER_PAGE, null, null, null, null);
	        model.addAttribute("page", jsonObjectHelper.generate(page));
	        return "admin/notice/notice_list";
        }else{
            return "error";
        }
        
    }

    /**
     * 下書き案件一覧
     */
    @RequestMapping(value = "drafts", method = RequestMethod.GET)
    @Transactional
    public String draftListJobs(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        Page<JobClientLightDto> page = adminService.getJobsPage(0, Constants.View.SIZE_PER_PAGE, (byte)0, null, null, null, null, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // ジャンル
        List<Genre> genre = databaseService.getAllGenres();
        model.addAttribute("genre", jsonObjectHelper.generate(genre));

        // production
        List<Client> production = databaseService.getAllProduction();
        model.addAttribute("production", jsonObjectHelper.generate(production));

        // agency
        List<Agency> agencyWithCode = databaseService.getAgencyCodeAndName();
        model.addAttribute("agencyWithCode", jsonObjectHelper.generate(agencyWithCode));

        return "admin/job/job_draft_list";
    }

    /**
     * 案件一覧
     */
    @RequestMapping(value = "job", method = RequestMethod.GET)
    @Transactional
    public String listJobs(Model model, @ModelAttribute("auth") AuthUserDto auth) {
    		List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        Page<JobClientLightDto> page = adminService.getJobsPage( 0, Constants.View.SIZE_PER_PAGE, null, null, null, null, null, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        
        // ジャンル
        List<Genre> genre = databaseService.getAllGenres();
        model.addAttribute("genre", jsonObjectHelper.generate(genre));

        // production
        List<Client> production = databaseService.getAllProduction();
        model.addAttribute("production", jsonObjectHelper.generate(production));
        
        // agency
        List<Agency> agencyWithCode = databaseService.getAgencyCodeAndName();
        model.addAttribute("agencyWithCode", jsonObjectHelper.generate(agencyWithCode));
        
        return "admin/job/job_list";
    }
    /**
     * 応募者一覧
     */
    @RequestMapping(value = "subscriber", method = RequestMethod.GET)
    public String listSubscribers(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<SubscriberForListDto> page = databaseService.getSubscribersByAdmin(
                0,
                Constants.View.SIZE_PER_PAGE,
                null,
                null,
                null,
                null,
                null,
                null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        model.addAttribute("subscriberTotal", page.getTotalElements());

        return "admin/subscriber/subscriber_list";
    }

    /**
     * クライアント一覧
     */
    @RequestMapping(value = "client", method = RequestMethod.GET)
    public String listClients(Model model) {
    	List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        Page<ClientDto> page = databaseService.getClientsPage(0, Constants.View.SIZE_PER_PAGE, false, false, false, false, false, false, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/client/client_list";
    }

  //***********代理店コード　start
    /**
     * 代理店一覧
     */
    @RequestMapping(value = "agency", method = RequestMethod.GET)
    public String listAgency(Model model) {
        Page<AgencyLightDto> page = databaseService.getPageWithAgencyLight(0, Constants.View.SIZE_PER_PAGE, null, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/agency/agency_list";
    }
  //***********代理店コード　end

    /**
     * パスワード変更画面
     */
    @RequestMapping(value = "password-reset",method = RequestMethod.GET)
    public String list() {
        return "admin/password_reset/password_reset";
    }

    /**
     * オーガナイザー管理画面
     */
    @RequestMapping(value = "organizer",method = RequestMethod.GET)
    public String getOrganizerList(Model model) {
    	Page<OrganizerDto> page = databaseService.getOrganizersPage(null,null,null,null
    			,0, Constants.View.SIZE_PER_PAGE);
    	model.addAttribute("organizerTotal",databaseService.getAllOrganizerCount());
    	model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/organizer/organizer_list";
    }

    /**
     * 下書きオファー管理画面
     */
    @RequestMapping(value = "offer_draft",method = RequestMethod.GET)
    public String getDraftOfferList(Model model) {
        List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        Page<OfferClientDto> page = databaseService.getDraftOffersAdminPage(null,null,null,null,null,null,null,0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));

        // ジャンル
        List<Genre> genre = databaseService.getAllGenres();
        model.addAttribute("genre", jsonObjectHelper.generate(genre));

        return "admin/offer/offer_draft_list";
    }

    /**
     * オファー管理画面
     */
    @RequestMapping(value = "offer",method = RequestMethod.GET)
    public String getOfferList(Model model) {
    	List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
    	Page<OfferClientDto> page = databaseService.getOffersAdminPage(null,null,null,null,null,null,null,null,0, Constants.View.SIZE_PER_PAGE);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
    	
		// ジャンル
        List<Genre> genre = databaseService.getAllGenres();
        model.addAttribute("genre", jsonObjectHelper.generate(genre));
        
        return "admin/offer/offer_list";
    }

    /**
     * モデル一覧画面
     */
    @RequestMapping(value = "cast/model-list",method = RequestMethod.GET)
    public String getModelList(Model model) {
    	Page<PrivateModelProfileDto> page = databaseService.getCastsPage(0, Constants.View.SIZE_PER_PAGE);
    	model.addAttribute("page", jsonObjectHelper.generate(page));
    	List<GenreTagForListDto> genretags = databaseService.getGenretagList("ADMIN");
    	model.addAttribute("genretags", jsonObjectHelper.generate(genretags));
    	List<CastGenreDto> castGenreList =  databaseService.getCastGenreDtoList();
    	model.addAttribute("castGenre", jsonObjectHelper.generate(castGenreList));
    	model.addAttribute("castTotal",page.getTotalElements());
        return "admin/cast/cast_list";
    }
    /**
     * ジャンルタグ管理画面
     */
    @RequestMapping(value = "genre",method = RequestMethod.GET)
    public String getGenrelList(Model model) {
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if((userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) || userRole.matches(".*" + Constants.User.Role.MANAGE_ADMIN + ".*")) {
            Page<GenretagDto> page = databaseService.getGenretags(null, null, null, 0, Constants.View.SIZE_PER_PAGE, null, Constants.Genretag.Status.ACTIVE, null);
	    	model.addAttribute("page", jsonObjectHelper.generate(page));
	    	model.addAttribute("genreTotal",databaseService.getAllTagCount());
	        return "admin/genre/genre_list";
        }else{
            return "error";
        }
    }

    /**
     * Castlist一覧画面
     */
    @RequestMapping(value = "castlist",method = RequestMethod.GET)
    public String getCastlistPages(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if((userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) || userRole.matches(".*" + Constants.User.Role.MANAGE_ADMIN + ".*")) {
            Page<TagCastlistListDto> page = databaseService.getCastlistPages(null,false,false,false, false,null,null,0,Constants.View.SIZE_PER_PAGE);
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "admin/castlist/castlist_list";
        }else{
            return "error";
        }
    }

    /**
     * CSV結果（ダウンロード一覧）
     */
    @RequestMapping(value = "csv/result",method = RequestMethod.GET)
    public String getCsvResultPages(Model model, @ModelAttribute("auth") AuthUserDto auth) throws Exception {
        if (auth.getAdminRole() == 0) {
            throw new Exception("Forbidden Error");
        }
        String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/csv";

        //フィルタ
        FilenameFilter filter = new FilenameFilter(){
            public boolean accept(File file, String str){

                //拡張子でフィルタする
                if(str.endsWith("zip")) {
                    return true;
                } else {
                    return false;
                }
            }
        };

        List<List<String>> filelists = new ArrayList<>();

        File dir = new File(BASE_PATH);
        File[] dirlist = dir.listFiles();

        List<CsvDirectory> directoryList = new ArrayList<>();
        Map<String, Long> filePaths = fileService.getAllFileInPath(awsBucketName, "uploaded/csv");

        for (String filePath : filePaths.keySet()){
            int position = filePath.lastIndexOf("/");
            String filename = filePath.substring(position + 1);

            String[] str = filename.split("_");
            String dt = str[2].substring(0, str[2].indexOf("."));

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
                Date fileDate = sdf.parse(dt);

                Calendar calendar = Calendar.getInstance();
                calendar.setTime(new Date());
                calendar.add(Calendar.DATE, -14);
                Date deleteDate = calendar.getTime();

                //14日以前のファイルは削除対象
                if (fileDate.before(deleteDate)) {
                    fileService.deleteFileInS3(awsBucketName, filePath);
                } else {
                    BigDecimal fileSize = new BigDecimal(filePaths.get(filePath)).divide(new BigDecimal(1048576), 2, BigDecimal.ROUND_HALF_UP);
                    directoryList.add(new CsvDirectory(filename, Long.parseLong(sdf.format(fileDate)), fileSize));
                }
            } catch(ParseException pe) {}
        }

        Comparator<CsvDirectory> dtComparator = Comparator.comparing(CsvDirectory::getDt).reversed();
        List<CsvDirectory> sortedDirectory = directoryList.stream().sorted(dtComparator).collect(Collectors.toList());

        for (CsvDirectory fn : sortedDirectory) {
            List<String> row = new ArrayList<String>();
            String[] str = fn.getName().split("_");

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
                Date fileDate = sdf.parse(String.valueOf(fn.getDt()));
                sdf.applyPattern("yyyy/MM/dd HH:mm");
                row.add(sdf.format(fileDate)); //日時

                //種別名称
                switch (str[0]) {
                    case "cast":
                        row.add("キャスト");
                        break;
                    case "client":
                        row.add("クライアント");
                        break;
                    case "settlement":
                        row.add("決済");
                        break;
                    case "offer":
                        row.add("指名案件");
                        break;
                    default:
                        row.add(str[0]);
                        break;
                }
                row.add(str[0]); //種別
                row.add(fn.getName()); //ファイル名
                row.add(fn.getFs().toString() + "MB"); // ファイルサイズ

                filelists.add(row);
            } catch(ParseException pe) {pe.printStackTrace();}
        }

        model.addAttribute("page", jsonObjectHelper.generate(filelists));
        return "admin/csv/result_list";
    }

    public class CsvDirectory{
        String name;
        long dt;
        BigDecimal fs;
        CsvDirectory(String name, long dt, BigDecimal fs){
            this.name = name;
            this.dt = dt;
            this.fs = fs;
        }

        public String getName() {
            return name;
        }
        public long getDt() {
            return dt;
        }
        public BigDecimal getFs() {
            return fs;
        }
    }

    /**
     * 決済一覧取得
     */
    @RequestMapping(value = "settlement", method = RequestMethod.GET)
    public String getSettlementOrderListPage(
            Model model
            ) {
            Page<SettlementOrderAdminDto> page = databaseService.getSettlementOrdersPage(
                    0,
                    Constants.View.SIZE_PER_PAGE,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
                    );
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "admin/settlement/settlement_list";
    }

    /**
     * 通報管理
     */
    @RequestMapping(value = "violation", method = RequestMethod.GET)
    public String getViolationList(Model model) {
        Page<ViolationDto> page = databaseService.getViolationPage(0, Constants.View.SIZE_PER_PAGE, false, false, false, false, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/violation/violation_list";
    }
    
    /**
     * メッセージ一覧
     */
    @RequestMapping(value = "message", method = RequestMethod.GET)
    public String listMessages(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<MessageListDto> page = databaseService.getMessageOverviewListPageForAdmin(auth.getUser().getId(), 0, Constants.View.SIZE_PER_PAGE, null, null, null, null, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/message/message_list";
    }

    /**
     * 完了報告
     */
    @RequestMapping(value = "report", method = RequestMethod.GET)
    public String getReportList(Model model) {
        Page<ReportForAdminDto> page = reportForAdminPagingRepository.getReports(0, Constants.View.SIZE_PER_PAGE, false, false, false, false, null, null, null);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/report/report_list";
    }

    /**
     * 完了報告
     */
    @RequestMapping(value = "cast-detail", method = RequestMethod.GET)
    public String getCastDetailList(Model model) {
        Page<CastDetailAdminDto> page = databaseService.getCastDetailPage(
                0,
                Constants.View.SIZE_PER_PAGE,
                new AdminCastDetailSearchForm()
        );
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/cast-detail/cast_detail_list";
    }

    /**
     * 口座情報出力
     */
    @RequestMapping(value = "bankAccount", method = RequestMethod.GET)
    public String getBankAccountPage(Model model) {

        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if(userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")){
            return "admin/bank_account/bank_account_output";
        }else{
            return "error";
        }
    }
    
    /**
     * インスタグラムフォロワー数更新
     */
    @RequestMapping(value = "instagram", method = RequestMethod.GET)
    public String getInstagramUpdate() {
        return "admin/instagram/update_instagram";
    }

    /**
     * 著名人実績報酬更新
     */
    @RequestMapping(value = "reward", method = RequestMethod.GET)
    public String getRewardUpdate() {
        return "admin/reward/update_reward";
    }

    /**
     * 支払調書
     */
    @RequestMapping(value = "payment",method = RequestMethod.GET)
    @Transactional
    public String getPaymentRecord(Model model) {
    		// role check
    		final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
			Page<AdminPaymentRecordDto> page = databaseService.getPaymentRecordPage(0, Constants.View.SIZE_PER_PAGE, null, null, null);
			model.addAttribute("page", jsonObjectHelper.generate(page));
			return "admin/payment/payment_list";
        } else {
            return "error";
        }
    }

    @RequestMapping(value = "paymentstatement",method = RequestMethod.GET)
    @Transactional
    public String getPaymentDetails(Model model) {
        // role check
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.MANAGE_ADMIN + ".*")) {
            Page<CastPaymentStatementMonthDto> page = databaseService.getPaymentStatementMonthPage(0, Constants.View.SIZE_PER_PAGE, null, null, null);
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "admin/payment/payment_details";
        }
        return "error";
    }

    @RequestMapping(value = "payment/receipt/{recordId}", method = RequestMethod.GET)
    public String getPaymentRecord(Model model, @PathVariable String recordId, @ModelAttribute("auth") AuthUserDto auth) {
    		// role check
    		final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
			AdminPaymentRecord record = adminPaymentRecordRepository.findById(Long.parseLong(recordId)).orElse(null);
			AdminPaymentRecordDto recordDto = new AdminPaymentRecordDto(record);
			model.addAttribute("record", recordDto);
			return "admin/payment/receipt_for_cast";
        } else {
        		return "error";
        }
    }

    @RequestMapping(value = "payment/receipt_for_admin/{recordId}", method = RequestMethod.GET)
    public String getPaymentRecordForAdmin(Model model, @PathVariable String recordId, @ModelAttribute("auth") AuthUserDto auth) {
    		// role check
    		final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
			AdminPaymentRecord record = adminPaymentRecordRepository.findById(Long.parseLong(recordId)).orElse(null);
			AdminPaymentRecordDto recordDto = new AdminPaymentRecordDto(record);
			model.addAttribute("record", recordDto);
			return "admin/payment/receipt";
        } else {
        		return "error";
        }
    }

    /**
     * 増額管理
     */
    @RequestMapping(value = "increaseRemuneration", method = RequestMethod.GET)
    public String getIncreaseRemunerationListPage(
            Model model
            ) {
            Page<IncreaseRemunerationListDto> page = databaseService.getSettlementOrdersPage(
                    0,
                    Constants.View.SIZE_PER_PAGE,
                    null,
                    null,
                    null,
                    null
                    );

            List<Agency> agency = databaseService.getAgency();
            model.addAttribute("agency", jsonObjectHelper.generate(agency));
            model.addAttribute("page", jsonObjectHelper.generate(page));
            return "admin/increase_remuneration/increase_remuneration";
    }

    /**
     * マイナンバー確認書類画面
     * @param model
     * @return
     */
    @RequestMapping(value = "confirmation-file", method = RequestMethod.GET)
    public String getMyNumberPage(Model model) {

        Page<MyNumberDto> page = myNumberPagingRepository.findMyNumberPage(0, 20, null, null, null, null);

        model.addAttribute("page", jsonObjectHelper.generate(page));

        return "admin/my_number/index";
    }

    /**
     * 画像表示
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "confirmation-file/images/{id}", method = RequestMethod.GET)
    public String images(Model model, @PathVariable long id) {

        MyNumber entity = myNumberRepository.findOneById(id);
        if (Objects.nonNull(entity)) {
            model.addAttribute("myNumber", entity);
        }

        return "my_number/images";
    }

    /**
     * オファーテンプレート一覧
     */
    @RequestMapping(value = "job-template", method = RequestMethod.GET)
    public String JobTemplateList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<JobTemplateLightDto> page = databaseService.getJobTemplatesPage(0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/job_template/list";
    }

    /**
     * アライアンス一覧
     */
    @RequestMapping(value= "alliance", method = RequestMethod.GET)
    public String AllianceList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<AllianceListDto> page = databaseService.getAlliancePage(0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/alliance/list";
    }

    @RequestMapping(value = "offer-type-list", method = RequestMethod.GET)
    public String OfferTypeList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<OfferTypeDto> page = databaseService.getOfferTypePage(0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/offer_type_list/list_offer_type";
    }

    @RequestMapping(value = "cast-recommend", method = RequestMethod.GET)
    public String getCastRecommendList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<OfferRecommendListDto> page  = databaseService.getRecommendPage(0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/cast_recommend/cast_recommend_list";
    }

    @RequestMapping(value = "payment/details/{paymentIdstr}", method = RequestMethod.GET)
    @Transactional
    public String getPaymentStatementDetail(Model model, @ModelAttribute("auth") AuthUserDto auth, @PathVariable String paymentIdstr) {
        final long paymentId = BigIntObfuscator.deobfuscate(paymentIdstr);
        CastPaymentStatementMonthDetailPageDto paymentMonth = databaseService.getPaymentMonthDetail(paymentId);
        String profileCode = paymentMonth.getProfileCode();
        Date paymentDate = paymentMonth.getPaymentDate();
        List<CastPaymentStatementDetailPageDto> paymentDetails = databaseService.getPaymentStatementDetail(profileCode, paymentDate, paymentMonth.getVersion());

        model.addAttribute("paymentMonth", jsonObjectHelper.generate(paymentMonth));
        model.addAttribute("paymentDetail", jsonObjectHelper.generate(paymentDetails));
        if(paymentMonth.getVersion() == 2) {
            return "admin/cast/cast_payment_detail_for_admin_v2";
        }
        return "admin/cast/cast_payment_detail_for_admin";
    }

    /**
     * Top
     */
    @RequestMapping(value = "connection-genre", method = RequestMethod.GET)
    public String getGenreConnection(Model model) {
        return "admin/genre_connection/genre_connection";
    }

    @RequestMapping(value = "post-draft", method = RequestMethod.GET)
    public String getPostDrafts(Model model) {
        SnsPostDraftSearchRequest req = new SnsPostDraftSearchRequest(false,false,false,false,false,"","", 0);
        model.addAttribute("page", jsonObjectHelper.generate(snsPostDraftService.getSnsPostDraftSearch(req)));
        model.addAttribute("draftTotal", snsPostDraftService.getDraftCountForAdmin());
        List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        return "admin/sns_draft/draft_list.html";

    }

    @GetMapping(value = "/sns-post-report/export-csv")
    public void downloadSnsPostReportCsv(
            HttpServletResponse response,
            @RequestParam String jobId) throws Exception {

        response.setContentType("text/csv");
        response.setCharacterEncoding("Shift_JIS");
        response.setHeader("Content-Disposition", "attachment; filename=\"post_report.csv\"");

        snsPostReportService.downloadSnsPostReportCsvByJobId(response, jobId);
    }

    @GetMapping(value = "/sns-post-draft/export-csv")
    public void downloadSnsPostDraftCsv(HttpServletResponse response,
                                        @RequestParam(required = false) String jobId) throws Exception {
        response.setContentType("text/csv");
        response.setCharacterEncoding("Shift_JIS");
        response.setHeader("Content-Disposition", "attachment; filename=\"post_draft.csv\"");
        snsPostDraftService.downloadSnsPostDraftCsv(response, jobId);
    }

    @RequestMapping(value = "post-report", method = RequestMethod.GET)
    public String getPostReports(Model model) {
        SnsPostSearchRequest req = new SnsPostSearchRequest(false, false, false, false, false, 0, "");
        model.addAttribute("page", jsonObjectHelper.generate(snsPostReportService.getSnsPostReportSearch(req)));
        model.addAttribute("reportTotal", snsPostReportService.countReportForAdmin());
        List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        return "admin/sns_report/report_list.html";

    }

    @RequestMapping(value = "post-insight", method = RequestMethod.GET)
    public String getPostInsights(Model model) {
        SnsPostSearchRequest req = new SnsPostSearchRequest(false, false, false, false, false, 0, "");
        model.addAttribute("page", jsonObjectHelper.generate(snsPostInsightService.getSnsPostInsightSearch(req)));
        model.addAttribute("insightTotal", snsPostInsightService.countAllInsightForAdmin());
        List<Agency> agency = databaseService.getAgency();
        model.addAttribute("agency", jsonObjectHelper.generate(agency));
        return "admin/sns_insight/insight_list.html";

    }

    @GetMapping(value = "/sns-post-insight/export-csv")
    public void downloadSnsPostInsightCsv(
            HttpServletResponse response,
            @RequestParam(required = false) String jobId) throws Exception {

        response.setContentType("text/csv");
        response.setCharacterEncoding("Shift_JIS");
        response.setHeader("Content-Disposition", "attachment; filename=\"post_insight.csv\"");

        snsPostInsightService.downloadSnsPostInsightCsvByJobId(response, jobId);
    }



    @RequestMapping(value = "receipt/{encodedKey}", method = RequestMethod.GET)
    @Transactional
    public String getReceiptPage(Model model, @PathVariable String encodedKey) {

        // keyをdecode
        String decodedKey = new String(Base64.getDecoder().decode(encodedKey));
        String[] keys = decodedKey.split("-");
        String decodedId = keys[0];
        long id = new Long(decodedId);
        long clientId = Long.parseLong(keys[1]);

        // client
        ClientDto client = new ClientDto(databaseService.getClient(clientId));

        // 自身の決済かチェック
        SettlementOrderDto order = databaseService.getSettlementOrder(id);
        String jobToken = clientService.getJobToken(order);
        boolean isStartCCInvoice = cciProperties.isStartCCInvoice(order.getJob().getWorkStartDatetime());
        if (isStartCCInvoice) {
            if (order.getPaymentType() == 1) {
                model.addAttribute("settlement", jsonObjectHelper.generate(paymentService.getPaymentConfirmation(encodedKey)));
                model.addAttribute("client", jsonObjectHelper.generate(client));
                model.addAttribute("jobToken", jsonObjectHelper.generate(jobToken));
                model.addAttribute("companyName", jsonObjectHelper.generate(clientService.getCompanyName(client)));
                model.addAttribute("listSettlementReceipt",jsonObjectHelper.generate(settlementOrderService
                        .getSettlementReceipt(id,jobToken,clientService.getCompanyName(client), clientId)));
                model.addAttribute("issueNumber", jsonObjectHelper.generate(clientService.getIssueNumber(jobToken,
                        order.getId().toString(), 1)));
                return "admin/settlement/settlement_receipt";
            } else {
                return "error";
            }
        } else {
            return "error";
        }
    }

    @RequestMapping(value = "cancel", method = RequestMethod.GET)
    public String getJobCancelPage(Model model) {
        SearchJobCancelQuery query = new SearchJobCancelQuery();
        query.setKeyword(null);
        query.setIsSearch(false);
        query.setChooseOrderId(false);
        query.setChooseProfileCode(false);
        query.setChooseJobId(false);
        query.setPageNumber(1);
        query.setPageSize(20);

        model.addAttribute("data", jsonObjectHelper.generate(jobCancelService. getJobCancelPage(query)));
        return "admin/job_cancel/job_cancel_page";
    }
    @RequestMapping(value = "popup-notification", method = RequestMethod.GET)
    public String popupNotificationList(Model model, @ModelAttribute("auth") AuthUserDto auth) {
        Page<PopupNotification> page = popupNotificationService.getPopupNotificationPage(0, Constants.View.SIZE_PER_PAGE);
        model.addAttribute("page", jsonObjectHelper.generate(page));
        return "admin/popup_notification/list";
    }

    @RequestMapping(value = "organizer-paymentstatement", method = RequestMethod.GET)
    @Secured(Constants.User.Role.SUPER_ADMIN)
    public String getPrdPaymentStatement(Model model) {
        Pageable pageable = PageRequest.of(0, 20);
        model.addAttribute("data", jsonObjectHelper.generate(productionPaymentStatementService.getPage(pageable)));
        return "admin/production/payment_statement";
    }

    @RequestMapping(value = "/organizer-payment/detail/{id}", method = RequestMethod.GET)
    @Secured(Constants.User.Role.SUPER_ADMIN)
    public String getPrdPaymentStatement(Model model, @PathVariable("id") long id) {
        model.addAttribute("data", jsonObjectHelper.generate(productionPaymentStatementDetailService.findById(id)));
        return "admin/payment/detail";
    }

    @RequestMapping(value = "/client-carousel", method = RequestMethod.GET)
    @Secured(Constants.User.Role.SUPER_ADMIN)
    public String getClientCarousel(Model model) {
        model.addAttribute("data", jsonObjectHelper.generate(clientCarouselService.getAllClientCarousel()));
        return "admin/client-carousel/client_carousel_list";
    }
}
