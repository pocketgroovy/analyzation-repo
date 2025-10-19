package jp.cloudcasting.bijin.portal.controller.web;

import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.sql.Timestamp;
import java.util.*;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.amazonaws.DefaultRequest;
import com.amazonaws.Request;
import com.amazonaws.http.HttpMethodName;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.util.AllianceUtil;
import jp.cloudcasting.bijin.portal.util.ChangeImagePathUtil;
import jp.cloudcasting.bijin.portal.util.MediaTypeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;
import jp.cloudcasting.bijin.portal.Constants.User.Role;


@Controller
@RequestMapping("/")
@Transactional(readOnly = true)
public class RootController {

	public static final String TITLE_DEFAULT_VALUE = "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
	public static final String DISCRIPTION_DEFAULT_VALUE = "14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
	public static final String KEYWORD_DEFAULT_VALUE = "モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会,";
	public static final String URL_DEFAULT_VALUE = "https://cloudcasting.jp/";
	public static final String S3_POST_FIX_ENDPOINT = "s3.ap-northeast-1.amazonaws.com";

	private static Map<Long, String> CAPTURE = new HashMap<>();
	static {
		CAPTURE.put(1L, "商品やサービスをより魅力的に魅せるモデルを探す");
		CAPTURE.put(2L, "コミュニティに発言力があるインフルエンサーを探す");
		CAPTURE.put(3L, "動画に映える表現力豊かな演技ができる俳優・女優を探す");
		CAPTURE.put(4L, "業界に精通し特化したスキルをもつスペシャリストを探す");
		CAPTURE.put(5L, "イベントやコンテンツを楽しく盛り上げる芸人を探す");
		CAPTURE.put(6L, "見る人を惹きつけるステージを創り出すパフォーマーを探す");
		CAPTURE.put(7L, "撮影などのコンテンツ制作をサポートするクリエイターを探す");
		CAPTURE.put(8L, "さまざまなスポーツ種目で活躍する・活躍したアスリートを探す");
	}

	private static Map<String, Long> GENRE = new HashMap<>();
	static {
		GENRE.put("model", 1l);
		GENRE.put("influencer", 2l);
		GENRE.put("actor", 3l);
		GENRE.put("specialist", 4l);
		GENRE.put("comedian", 5l);
		GENRE.put("performer", 6l);
		GENRE.put("creator", 7l);
		GENRE.put("athlete", 8l);
	}

	private static Map<Long, String> GENRE_LABEL  = new HashMap<>();
	static {
		GENRE_LABEL.put(1l, "モデル");
		GENRE_LABEL.put(2l, "インフルエンサー");
		GENRE_LABEL.put(3l, "俳優・女優");
		GENRE_LABEL.put(4l, "スペシャリスト・講師");
		GENRE_LABEL.put(5l, "芸人");
		GENRE_LABEL.put(6l, "パフォーマー");
		GENRE_LABEL.put(7l, "クリエイター");
		GENRE_LABEL.put(8l, "アスリート");
	}

	// 注目のキャストのTAG_ID
	private static long TOP_CAST_LIST_ID = 528;
	// 注目のキャストの表示数
    private static int TOP_CAST_LIST_SIZE = 9;

	@Autowired
	JsonObjectHelper jsonObjectHelper;

	@Autowired
	DatabaseService databaseService;

	@Autowired
	HttpSession session;

	@Autowired
	JobRepository jobRepository;

	@Autowired
	JobSimpleRepository jobSimpleRepository;

	@Autowired
	TagCastlistRepository tagCastlistRepository;

	@Autowired
	AllianceCustomCommonRepository allianceCustomCommonRepository;

	@Autowired
    ModelLimitDtoRepository modelLimitDtoRepository;

	@Autowired
	ChangeImagePathUtil changeImagePathUtil;
	@Autowired
	private ServletContext servletContext;

	@Autowired
	FileService fileService;

	@Autowired
	AllianceCustomRepository allianceCustomRepository;

	/**
	 * Aws bucket name.
	 */
	@Value("${aws.s3.bucket-name}")
	private String awsBucketName;

	/**
	* Aws bucket name.
	*/
	@Value("${aws.s3.local}")
	private Boolean isLocal;
    @Autowired
    private ClientCarouselRepository clientCarouselRepository;

	/**
	 * TOP取得
	 *
	 * @param model
	 * @return
	 */
	@RequestMapping(method = RequestMethod.GET)
	public String root(Model model) {

		// 恣意的なcastlist取得
		List<TagCastlist> productions = tagCastlistRepository.findSelected();
		model.addAttribute("productions", productions);

		// 注目のキャスト
		List<ModelLimitDto> specialCasts = modelLimitDtoRepository.findByTagId(TOP_CAST_LIST_ID, TOP_CAST_LIST_SIZE);

		if (Objects.nonNull(specialCasts)) {
			for (ModelLimitDto modelLimitDto : specialCasts) {
				modelLimitDto.setBmsImageHash1(changeImagePathUtil.setUrlIcon(modelLimitDto.getBmsImageHash1()));
			}
		}

		model.addAttribute("specialCasts", specialCasts);

		// アクティブキャスト数
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("allCastCount", databaseService.getActiveCastCount());

		model.addAttribute("titleValue", Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue", "CM制作・講演会講師・イベント出演・SNSマーケティング など、どんなタレント・キャスティングでも、カンタン、スマートに発注。登録・お仕事依頼は完全無料。日本最大級のタレント・キャスティングのプラットフォーム、それがクラウドキャスティングです。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());

		return "client/_renewal_201908/index";
	}

	/**
	 * アライアンスTOP取得
	 *
	 * @param model
	 * @return
	 */
	@RequestMapping(method = RequestMethod.GET, headers = "X-SUBDOMAIN=alliance")
	public String allianceTop(HttpServletRequest request, Model model) {

		final String subdomain = request.getHeader("X-ALLIANCE");
		AllianceCustom allianceCustom = allianceCustomRepository.findAllianceCustomBySubdomain(subdomain);

		if ("rnp".equals(subdomain)) {
			model.addAttribute("titleValue", StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : "リアプロキャスティング | 不動産事業者のネットマーケティングをサポートするキャスティングサービス");
			model.addAttribute("discriptionCommonValue", StringUtils.isNotBlank(allianceCustom.getDescription()) ? allianceCustom.getDescription() : "リアプロキャスティング | 不動産事業者のネットマーケティングをサポートするキャスティングサービス");
			model.addAttribute("Keyword", "リアプロ,CM制作,番組出演,講師,講演会,イベント出演,SNSマーケティング,オーディション,タレント,芸能人,モデル,インフルエンサー,専門家");
		} else if ("qcasting".equals(subdomain)) {
			model.addAttribute("randomCastList", jsonObjectHelper.generate(databaseService.findRandomCastByRecommendTag(subdomain)));
		} else {
			model.addAttribute("titleValue", StringUtils.isNotBlank(allianceCustom.getTitle()) ? allianceCustom.getTitle() : Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
			model.addAttribute("discriptionCommonValue", StringUtils.isNotBlank(allianceCustom.getDescription()) ? allianceCustom.getDescription() : "CM制作・講演会講師・イベント出演・SNSマーケティング など、どんなタレント・キャスティングでも、カンタン、スマートに発注。登録・お仕事依頼は完全無料。日本最大級のタレント・キャスティングのプラットフォーム、それがクラウドキャスティングです。");
			model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
		}

		model.addAttribute("ogTitle", allianceCustom.getOgTitle());
		model.addAttribute("ogDescription", allianceCustom.getOgDescription());
		if (StringUtils.isNotBlank(allianceCustom.getOgImage())) {
			String origin = request.getScheme() + "://" + request.getServerName();
			model.addAttribute("ogImage", origin + "/uploaded/alliance/" + allianceCustom.getId() + "/" + allianceCustom.getOgImage());
		}
		model.addAttribute("favicon", allianceCustom.getFavicon());
		model.addAttribute("allianceId", allianceCustom.getId());

		model.addAttribute("url", "https://" + subdomain + ".cloudcasting.jp/");

		return "client/alliance/pre_top/" + subdomain;
	}

	/**
	 * カテゴリー
	 *
	 * @param model
	 * @return
	 */
	@RequestMapping(value = "category", method = RequestMethod.GET)
	public String category(Model model) {

		// 恣意的なcastlist取得
		List<TagCastlist> productions = tagCastlistRepository.findSelected();
		model.addAttribute("productions", productions);

		String title = "キャストジャンル一覧｜";
		model.addAttribute("titleValue", title + TITLE_DEFAULT_VALUE);

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());

		return "client/_renewal_201908/category";
	}

	/**
	 * ジャンル一覧
	 *
	 * @param model
	 * @param genreCode
	 * @return
	 */
	@RequestMapping(value = "genre/{genreCode}", method = RequestMethod.GET)
	public String genre(Model model, @PathVariable String genreCode) {

		// codeからgenreIdを取得
		long genreId = GENRE.get(genreCode);
		model.addAttribute("genreId", genreId);

		// ジャンルラベル取得
		String label = GENRE_LABEL.get(genreId);

		String title = "CLOUDCASTINGに登録されている" + CAPTURE.get(genreId) + "事が出来ます。";
		model.addAttribute("titleValue", label + "｜" + TITLE_DEFAULT_VALUE);
		model.addAttribute("discriptionCommonValue", title + DISCRIPTION_DEFAULT_VALUE);

		// 恣意的なcastlist取得
		List<TagCastlist> productions = tagCastlistRepository.findSelected();
		model.addAttribute("productions", productions);

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());

		return "client/_renewal_201908/genre";
    }



	@RequestMapping("sitemap")
	public String getSitemap(Model model) {
		List<TagCastlistDto> dto = databaseService.getCastgenreListPage();
		model.addAttribute("castgenreList", jsonObjectHelper.generate(dto));
		model.addAttribute("titleValue","サイトマップ｜" + Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
		model.addAttribute("Keyword",Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE + ",サイトマップ");
		model.addAttribute("discriptionCommonValue", "モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼、クラウドキャスティング（CLOUDCASTING）のサイトマップです。");
		model.addAttribute("url", URL_DEFAULT_VALUE+"sitemap");
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		// clientログイン判定
		model.addAttribute("isLogin", isLogin());

		return "client/sitemap/index";
	}


	/**
	 * guideをhttps://guide.cloudcasting.jp/に301リダイレクト
	 *
	 * @return
	 */
	@RequestMapping(value = "guide", method = RequestMethod.GET)
	public ModelAndView guide() {

		RedirectView rv = new RedirectView();
		rv.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
		rv.setUrl("https://guide.cloudcasting.jp/");
		ModelAndView mv = new ModelAndView(rv);

		return mv;
	}

	@RequestMapping(value = "uploaded/job/{obfuscatedJobId}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedJobImage(@PathVariable String obfuscatedJobId, @PathVariable String filename, HttpServletRequest request, Authentication authentication, HttpServletResponse response) throws FileNotFoundException {
		final long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
		boolean canFind = false;

		// session取得 (for subscriber list)
		String jobToken = (String)session.getAttribute(BijinSubscriberController.SESSION_KEY);

		if(filename.contains("mainImg")){
			canFind = true;
		}

		if(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN) || request.isUserInRole("ROLE_ORGANIZER") || request.isUserInRole("ROLE_AGENT")){
			canFind = true;
		} else if(request.isUserInRole(Role.CLIENT) || request.isUserInRole("ROLE_ALLIANCE")){
			JobSimple job = jobSimpleRepository.findById(jobId).orElse(null);
			Optional<User> client = databaseService.getClientByEmail(authentication.getName());

//			if(clientId.equals(client.get().getId())){
				canFind = true;
//			}
		} else if (request.isUserInRole(Role.MODEL)){
				canFind = true;
		} else if (jobToken != null) {
			int jobNum = jobRepository.countJobByIdAndToken(jobId, jobToken);
			if (jobNum > 0) {
				canFind = true;
			}
		}

		if(canFind == true){
			String filePath = "uploaded/job/" + jobId + "/" + filename;
			if (isLocal){
				return getFileFromS3LocalENV(filePath);
			}
			setSignURL(response, filePath);
			return null;
		} else {
			throw new FileNotFoundException();
		}
	}

	//CSV出力時のURLからの画像参照
	@RequestMapping(value = "csv/uploaded/subscriber/{obfuscatedJobId}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedSubscriberImage(@PathVariable String obfuscatedJobId, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		final long subscriberId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
		String filePath = "uploaded/subscriber/" + subscriberId + "/" + filename;
		//return file from S3 local
		if (isLocal){
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/subscriber/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE,"video/quicktime","video/mp4"})
	@ResponseBody
	//HBLAB 20200114 change response type
	public  Resource getUploadedSubscriberImage(@PathVariable long id, @PathVariable String filename, HttpServletRequest request, Authentication authentication, HttpServletResponse response) throws Exception {
		//TODO: アクセス制限のロジック：
		/*
		Admin：OK
		クライアント：自分宛先の応募申請（WHERE subscriber.job.client_id = 自分のID）
		モデル：自分の応募申請（WHERE subscriber.email = 自分のemail）
		*/
		boolean canFind = false;
		SubscriberSimpleForUploadedSubscriberImageDto dto = databaseService.selsectSubscriberForUploadedSubscriberImage(id);
		if(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN) || request.isUserInRole("ROLE_ORGANIZER") || request.isUserInRole("ROLE_AGENT")){
			canFind = true;
		}
		if(request.isUserInRole(Role.CLIENT) || request.isUserInRole("ROLE_ALLIANCE")){
			Optional<User> client = databaseService.getClientByEmail(authentication.getName());
			if(dto.getClientUserId().equals(client.get().getId())){
				canFind = true;
			}
		}
		if (request.isUserInRole(Role.MODEL)){
			String modelEmail = authentication.getName();
			//TODO: authentication.getName()がそのままではなぜか使えない←これによりこの部分のみ正常に動作していない
			if(dto.getEmail().equals(modelEmail)){
				canFind = true;
			}
		}

		// 応募者共有リストからはOK
		// session取得 (for subscriber list)
		String jobToken = (String)session.getAttribute(BijinSubscriberController.SESSION_KEY);
		if (jobToken != null) {
			int jobNum = jobRepository.countJobByIdAndToken(dto.getJobId(), jobToken);
			if (jobNum > 0) {
				canFind = true;
			}
		}

		// HBLAB 2021/01/19 check file type before return
		ArrayList<String> movieFileType = new ArrayList<>(2);
		movieFileType.add("mp4");
		movieFileType.add("mov");

		// get file type
		String[] fileType = filename.split("\\.");

		if(canFind == true){
			String filePath = "uploaded/subscriber/" + id + "/" + filename;
			if (isLocal) {
				return getFileFromS3LocalENV(filePath);
			}
			setSignURL(response, filePath);
			return null;
		}else {
			throw new FileNotFoundException();
		}
	}

	@RequestMapping(value = "uploaded/notice/{obfuscatedId}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedNoticeImage(@PathVariable String obfuscatedId, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		final long noticeId = BigIntObfuscator.deobfuscate(obfuscatedId);
		String filePath = "uploaded/notice/" + noticeId + "/" + filename;
		//return file from S3 local
		if (isLocal){
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	/**
	 *
	 * @param id
	 * @param filename
	 * @param request
	 * @return
	 * @throws FileNotFoundException
	 */
	@RequestMapping(value = "uploaded/common-message/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE, "application/pdf"})
	@ResponseBody
	public Resource getMessageImageInCastAndEnterprise(@PathVariable Long id, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) throws FileNotFoundException {
		boolean canFind = false;
		if (request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN)
				|| request.isUserInRole(Role.SUPER_ADMIN) || request.isUserInRole("ROLE_ORGANIZER")
				|| request.isUserInRole(Role.MODEL)){
			canFind = true;
		}

		if (canFind){
			String filePath = "uploaded/common-message/" + id + "/" + filename;
			//return file from S3 local
			if (isLocal){
				return getFileFromS3LocalENV(filePath);
			}
			setSignURL(response, filePath);
			return null;
		}else {
			throw  new FileNotFoundException();
		}
	}

	/**
	 * マイナンバー書類の取得
	 *
	 * @param id
	 * @param filename
	 * @param response
	 * @return
	 * @throws FileNotFoundException
	 */
	@RequestMapping(value = "uploaded/my_number/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "application/pdf"})
	@ResponseBody
	public Resource getUploadedMyNumberImage(@PathVariable String id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.SUPER_ADMIN + ".*")) {
			String filePath = "uploaded/my_number/" + id + "/" + filename;
			//return file from S3 local
			if (isLocal){
				return getFileFromS3LocalENV(filePath);
			}
			setSignURL(response, filePath);
			return null;
		} else {
			throw new FileNotFoundException();
		}
	}


	/**
	 * CLOUDCASTINGについて
	 */
	@RequestMapping(value = "about", method = RequestMethod.GET)
	public String about(Model model, HttpServletRequest request) {

        model.addAttribute("titleValue", "クラウドキャスティングとは｜" + Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue", "クラウドキャスティングは、日本最大級のタレント・キャスティングのプラットフォームです。クライアントには簡単に、簡単に価値ある才能に出会える機会を。キャストには、安心して活躍の舞台を広げる機会をお届けします。");
        model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());
        model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));

		return "client/_renewal_201908/about";
    }

	/**
	 * 芸能事務所の方はこちら
	 */
	@RequestMapping(value = "production", method = RequestMethod.GET)
	public String production(Model model) {

        model.addAttribute("prefix", "production");
        model.addAttribute("titleValue", "芸能事務所の方はこちら｜" + Constants.PreLogin.Meta.TITLE_DEFAULT_VALUE);
        model.addAttribute("discriptionCommonValue", "クラウドキャスティングは、所属タレントの管理・契約や支払業務の軽減など、キャスティングの業務効率化ツールとしてもご利用頂けます。国内100社を超える芸能事務所と提携。お気軽にお問い合わせください。");
		model.addAttribute("Keyword", Constants.PreLogin.Meta.KEYWORD_DEFAULT_VALUE);
		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/_renewal_201908/production";
	}

	/**
	 * 報酬計算画面1
	 */
	@RequestMapping(value = "calculator/1", method = RequestMethod.GET)
	public String calculator(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
		}

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_1";
	}

	/**
	 * 報酬計算画面2
	 */
	@RequestMapping(value = "calculator/2", method = RequestMethod.GET)
	public String calculator2(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
        }

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_2";
	}

	/**
	 * 報酬計算画面3
	 */
	@RequestMapping(value = "calculator/3", method = RequestMethod.GET)
	public String calculator3(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
        }

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_3";
	}

	/**
	 * 報酬計算画面4
	 */
	@RequestMapping(value = "calculator/4", method = RequestMethod.GET)
	public String calculator4(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
        }

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_4";
	}

	/**
	 * 報酬計算画面5
	 */
	@RequestMapping(value = "calculator/5", method = RequestMethod.GET)
	public String calculator5(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
        }

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_5";
	}

	/**
	 * 報酬計算画面6
	 */
	@RequestMapping(value = "calculator/6", method = RequestMethod.GET)
	public String calculator6(Model model, HttpServletRequest request) {

		if (!(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN))){
			return "redirect:/404";
        }

		model.addAttribute("activeCastCount", databaseService.getActivePublicCastNum());
		model.addAttribute("isLogin", isLogin());

		return "client/top/calculator_6";
	}

	@RequestMapping(value = "alliance/api/detail", method = RequestMethod.GET)
	@ResponseBody
	public AllianceCustomDto getAllianceDetail(HttpServletRequest request, Authentication authentication) throws FileNotFoundException {
		return databaseService.getAllianceCustomDto(request.getHeader("X-ALLIANCE"));
	}


	@RequestMapping(value = "home/search/genreTags", method = RequestMethod.GET)
	@ResponseBody
	public List<Genretag> getGenreTags(HttpServletRequest request, Authentication authentication) throws FileNotFoundException {
		return databaseService.findByRecommendTag(request.getHeader("X-ALLIANCE"));
	}

	@RequestMapping(value = "home/search/genreTagsBySubDomain", method = RequestMethod.GET)
	@ResponseBody
	public List<Genretag> getGenreTagsBySubDomain(HttpServletRequest request, Authentication authentication) throws FileNotFoundException {
		return databaseService.findGenreTagsBySubdomain(request.getHeader("X-ALLIANCE"));
	}
	/**
	 * Allianceログイン判定
	 *
	 * @return
	 */
	private boolean isAllianceLogin() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
			return true;
		} else {
			return false;
		}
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

	@RequestMapping(value = "uploaded/cast_recommend/{obfuscatedJobId}/{modeId}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE,"video/quicktime","video/mp4"})
	@ResponseBody
	//HBLAB 20200114 change response type
	public Resource getUploadedCastRecommendImage(@PathVariable String obfuscatedJobId,@PathVariable String modeId, @PathVariable String filename, HttpServletRequest request, Authentication authentication, HttpServletResponse response) throws Exception {
		Long jobId = BigIntObfuscator.deobfuscate(obfuscatedJobId);
		String filePath = "uploaded/cast_recommend/" + jobId + "/" + modeId + "/" + filename;
		//return file from S3 local
		if (isLocal){
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/job_template/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE,MediaType.IMAGE_GIF_VALUE,MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getJobTemplateImage(@PathVariable String id, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) {
		boolean canFind = false;
		if(request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN)){
			canFind = true;
		}
		if (canFind) {
			String filePath = "uploaded/job_template/" + id + "/" + filename;
			//return file from S3 local
			if (isLocal){
				return getFileFromS3LocalENV(filePath);
			}
			setSignURL(response, filePath);
		}
		return null;
	}

	@RequestMapping(value = "download/file/{id}", method = RequestMethod.GET)
	public ResponseEntity<ByteArrayResource> downloadReportFileClient(@PathVariable Long id){
		return downloadReportFile(id);
	}

	public ResponseEntity<ByteArrayResource> downloadReportFile(Long id) {
		HttpHeaders responseHeader = new HttpHeaders();
		MessageFileDownload filename = databaseService.fileName(id);
		try {
			String urls = "uploaded/message/" + id + "/" + filename.getImg();
			// Set mimeType return
			MediaType mediaType = MediaTypeUtils.getMediaTypeForFileName(this.servletContext, filename.getImg());
			responseHeader.add("Content-Type", mediaType + ";charset=UTF-8");
			String encodedFileName = URLEncoder.encode((filename.getFileName() != null) ? filename.getFileName() : "download.pdf", "UTF-8");
			responseHeader.set("Content-disposition", "attachment; filename*=UTF-8''" + encodedFileName);
			byte[] data = fileService.getFileFromS3InByteArray(awsBucketName, urls);
			responseHeader.setContentLength(data.length);
			ByteArrayResource resource = new ByteArrayResource(data);
			return new ResponseEntity<>(resource, responseHeader, HttpStatus.OK);
		} catch (Exception ex) {
			return new ResponseEntity<>(null, responseHeader, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * config properties sign url.
	 * @param response
	 * @param filePath
	 */
	private void setSignURL(HttpServletResponse response, String filePath) {
		String endpoint = fileService.generatePresignedUrl(awsBucketName, filePath);
		response.addHeader("X-Accel-Redirect", "/server_files");
		response.addHeader("signed-url", endpoint);
	}

	@RequestMapping(value = "uploaded/model/{code}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedCastImage(@PathVariable String code, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/model/" + code + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/model/{code}/smallImage/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedCastSmallImage(@PathVariable String code, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) {
		String filePath = "uploaded/model/" + code + "/smallImage/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/message/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE, "application/pdf"})
	@ResponseBody
	public Resource getUploadedMessageImage(@PathVariable long id, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/message/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/snsdraft/{id}/images/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedPostDraftImage(@PathVariable long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/snsdraft/" + id + "/images/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}
	@RequestMapping(value = "uploaded/snsdraft/{id}/video/{filename:.+}", method = RequestMethod.GET, produces = {"video/quicktime","video/mp4"})
	@ResponseBody
	public Resource getUploadedPostDraftVideo(@PathVariable long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/snsdraft/" + id + "/video/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/postreport/{id}/{filename:.+}", method = RequestMethod.GET)
	@ResponseBody
	public Resource getUploadedPostReportImage(@PathVariable long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/postreport/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/postinsignt/{id}/{filename:.+}", method = RequestMethod.GET)
	@ResponseBody
	public Resource getUploadedPostInsigntImage(@PathVariable long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/postinsignt/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/castlist/{code}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedCastlistImage(@PathVariable String code, @PathVariable String filename, HttpServletResponse response) {
		String filePath = "uploaded/castlist/" + code + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/genre/{code}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedGenreImage(@PathVariable String code, @PathVariable String filename, HttpServletResponse response) {
		String filePath = "uploaded/genre/" + code + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	/**
	 * Get icon of client
	 *
	 * @param id
	 * @param code
	 * @param filename
	 * @return
	 */
	@RequestMapping(value = "uploaded/client/{id}/{code}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedClientImage(@PathVariable Long id, @PathVariable String code, @PathVariable String filename, HttpServletResponse response) {
		String filePath = "uploaded/client/" + id + "/" + code + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/alliance/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedAllianceImage(@PathVariable Long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/alliance/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "uploaded/popup/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedPopupNotification(@PathVariable Long id, @PathVariable String filename, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/popup/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	@RequestMapping(value = "cc_sitemap.xml", method = RequestMethod.GET, produces = {MediaType.APPLICATION_XML_VALUE})
	@ResponseBody
	public Resource getSiteMapXml(HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/sitemap/cc_sitemap.xml";
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}

	/**
	* Get file from S3 local environment.
	* @return file
	*/
	private Resource getFileFromS3LocalENV(String filePath) {
		InputStream inputStream = fileService.getFileFromS3(awsBucketName, filePath);
		if (inputStream == null){
			return null;
		}
		return new InputStreamResource(inputStream);
	}

	@PostMapping(value = "home/search")
	@Transactional(readOnly = false)
	@ResponseBody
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

	@RequestMapping(value = "uploaded/clientCarousel/{id}/{filename:.+}", method = RequestMethod.GET, produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_GIF_VALUE, MediaType.IMAGE_PNG_VALUE})
	@ResponseBody
	public Resource getUploadedClientCarouselImage(@PathVariable long id, @PathVariable String filename, HttpServletRequest request, HttpServletResponse response) throws FileNotFoundException {
		String filePath = "uploaded/clientCarousel/" + id + "/" + filename;
		//return file from S3 local
		if (isLocal) {
			return getFileFromS3LocalENV(filePath);
		}
		setSignURL(response, filePath);
		return null;
	}
}
