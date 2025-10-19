package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.GenreTagCommon;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.util.BigIntObfuscator;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * キャスト一覧画面 コントローラ
 */
@Controller
@RequestMapping("subscriber")
@Transactional(readOnly = true)
public class BijinSubscriberController extends UserTypeController {
	
	@Autowired
    JsonObjectHelper jsonObjectHelper;
	
	@Autowired
	DatabaseService databaseService;
	
	@Autowired
	HttpSession session;
	
	@Autowired
	SubscriberRepository subscriberRepository;

	@Autowired
	OfferRepository offerRepository;
	
	@Autowired
	JobRepository jobRepository;

	@Autowired
	CandidateDetailRepository candidateDetailRepository;

	@Autowired
	JobForSubscriberLoginRepository jobForSubscriberLoginRepository;

	public BijinSubscriberController() {
		super("subscriber");
	}

    public static final String SESSION_KEY = "job_token";
    
    // 公開プロフィール
    @RequestMapping(value = "{jobToken}/profile/{profileCode}", method = RequestMethod.GET)
    public String getProfile(Model model, @PathVariable String jobToken, @PathVariable String profileCode, HttpServletRequest request) {
    	
    		// check session
    		if (!isValidSession()) {
    			return "redirect:" + "/" + this.generateBasePath(jobToken) + "/login";
    		}

		// get token from session
		String token = (String)session.getAttribute(BijinSubscriberController.SESSION_KEY);

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());
		model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));

		if (this.validate(jobToken, token)) {

			PublicModelLimitProfileDto limitDto = databaseService.getLimitModelByProfileCode(profileCode);
			if (limitDto == null) {
				return "error";
			}
			model.addAttribute("model", jsonObjectHelper.generate(limitDto));
			
			//String obfuscatedJobToken = this.buildJobToken(partJobToken, password);
			long jobId = BigIntObfuscator.deobfuscate(jobToken);
			 
			// job取得＆セット
			Job job = databaseService.getJob(jobId);
			JobDto jobDto = new JobDto(job);
			model.addAttribute("job", jsonObjectHelper.generate(jobDto));
			 
			// subscriber取得＆セット
			SubscriberLimitDto subscriberDto = null;
            if (job.getJobType() == 0) {
                Subscriber subscriber = subscriberRepository.findBySameSubscribersCheck(jobId, profileCode);
                List<CandidateMemo> candidateMemos = databaseService.listCandidateMemosBySubscriberId(subscriber.getId());
                subscriberDto = new SubscriberLimitDto(subscriber, "", "", candidateMemos, null);
                databaseService.setLogoToSubscriberLimitDto(subscriber.getModel().getOrganizerId(), subscriberDto);
            } else if (job.getJobType() == 1) {
                Offer subscriber = offerRepository.findOfferByJobIdAndUserId(jobId, limitDto.getUserId());
                List<CandidateMemo> candidateMemos = databaseService.listCandidateMemosByOfferId(subscriber.getId());
                subscriberDto = new SubscriberLimitDto(subscriber, "", "", candidateMemos, null);
                databaseService.setLogoToSubscriberLimitDto(subscriber.getTalent().getOrganizerId(), subscriberDto);
            }
            model.addAttribute("subscriber", jsonObjectHelper.generate(subscriberDto));

            // 自由な質問サイズ
			model.addAttribute("freeQuestionSize", this.getFreeQuestionSize(jobDto));
			model.addAttribute("hasFreeQuestion", this.hasFreeQuestion(jobDto));
			
			if (StringUtils.isEmpty(limitDto.getBmsImageHash1())) {
				model.addAttribute("image", "");
			} else if (limitDto.getBmsImageHash1().indexOf("uploaded") != -1) {
				model.addAttribute("image", "https://cloudcasting.jp" + limitDto.getBmsImageHash1());
			} else {
				model.addAttribute("image", limitDto.getBmsImageHash1());
			}
			Map<String, String> sliderImages = new HashMap<String, String>(){
				{
					put("sliderImage1",limitDto.getBmsImageHash1());
					put("sliderImage2",limitDto.getImage2());
					put("sliderImage3",limitDto.getImage3());
					put("sliderImage4",limitDto.getImage4());
				}
			};
			model.addAttribute("sliderImages", sliderImages);
			
			return "subscriber/subscriber_profile";
		} else {
			return "redirect:" + this.generateBasePath(jobToken) + "/login";
		}
    }
    
 	/**
 	 * ログイン画面
 	 * 
 	 * @param model
 	 * @param partJobToken
 	 * @return
 	 */
	@RequestMapping(value = "{jobToken}/login", method = RequestMethod.GET)
	public String getPasswordPage(Model model, @PathVariable String jobToken, @RequestParam(required = false) String error, HttpServletRequest request) {
		if (error != null) {
			model.addAttribute("error", "エラー");
		}
		model.addAttribute("jobToken", jobToken);

        long jobId = BigIntObfuscator.deobfuscate(jobToken);
        // Change to return JobForSubscriberLogin
        JobForSubscriberLogin job = jobForSubscriberLoginRepository.getJobForSubscriberLogin(jobId);
        model.addAttribute("job", jsonObjectHelper.generate(job));

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());
		model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));

		return "subscriber/subscriber_login";
	}
    
    /**
     * login
     * 
     * @param model
     * @param partJobToken
     * @param password
     * @return
     */
 	@RequestMapping(value = "login", method = RequestMethod.POST)
 	public String login(Model model, RedirectAttributes attributes, @RequestParam String jobToken, @RequestParam String password, HttpServletRequest request) {

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());
		model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));

 		// redirect base
 		String redirectBase = "/" + this.basePath + "/" + jobToken;
 		
 		// validate
 		if (this.validate(jobToken, password)) {

			 // fetch job
			 long jobId = BigIntObfuscator.deobfuscate(jobToken);
			 JobDto jobDto = new JobDto(databaseService.getJob(jobId));

			 // keep session
			 session.setAttribute(BijinSubscriberController.SESSION_KEY, password);

			 // get cast list
			 return "redirect:" + this.generateBasePath(jobToken);
 		} else {
			 return "redirect:" + this.generateBasePath(jobToken) + "/login";
 		}
 	}
 	
 	/**
 	 * キャスト一覧取得
 	 * 
 	 * @param model
 	 * @param obfuscatedToken
 	 * @return
 	 */
 	@RequestMapping(value = "{jobToken}", method = RequestMethod.GET)
 	public String getPage(Model model,@PathVariable String jobToken, HttpServletRequest request) {

		// clientログイン判定
		model.addAttribute("isLogin", isLogin());
		model.addAttribute("isAllianceLogin", this.isAllianceLogin());
        model.addAttribute("subDomain", request.getHeader("X-ALLIANCE"));

 		// check session
 		if (!isValidSession()) {
			return "redirect:" + this.generateBasePath(jobToken) + "/login";
		}
 		
 		// get password from the session
 		String token = (String)session.getAttribute(BijinSubscriberController.SESSION_KEY);
 		
 		// validate
 		if (this.validate(jobToken, token)) {

			// fetch job
			long jobId = BigIntObfuscator.deobfuscate(jobToken);
			JobDto jobDto = new JobDto(databaseService.getJob(jobId));

			// fetch casts
            Page<SubscriberLimitDto> page = databaseService.getSubscribersModalNotLimitByJob(
                    jobId, null, null, null, null, null);
			
			// fetch casts count :TODO 一度のqueryで
			Map<String, Integer> statuses = databaseService.getSubscriberCountWithStatusByJob(jobId);
			int totalCast = statuses.get("all");
			  
			// set values for template
			model.addAttribute("page", jsonObjectHelper.generate(page));
			model.addAttribute("job", jsonObjectHelper.generate(jobDto));
			model.addAttribute("jobToken", jsonObjectHelper.generate(jobToken));
			model.addAttribute("statuses", statuses);
			model.addAttribute("totalCast", totalCast);

			return "subscriber/subscriber_list";
 		} else {
 			return "redirect:" + "/" + this.generateBasePath(jobToken) + "/" + jobToken;
 		}
 	}

	/**
	 * 応募者CSV出力処理呼出
	 * @return ResponseEntity.ok()
	 * @throws　BccCSVParserException
	 */
    @RequestMapping(value = "/subscriberCsv/{id}", method = RequestMethod.GET)
    @Transactional(readOnly = true)
    public ResponseEntity<?> subscriberCSV(@PathVariable Long id, @RequestParam String domainName) throws UnsupportedEncodingException {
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
        List<SubscriberForCsvDto> subscriberDtoList = new ArrayList<SubscriberForCsvDto>();
        CandidateDetail candidateDetail = null;
        if (job.getJobType() == 0) {
            List<Subscriber> subsciberList = job.getSubscribers();
            for (Subscriber subscriber : subsciberList) {
                candidateDetail = candidateDetailRepository.getCandidateDetailBySubscriberId(subscriber.getId());
                SubscriberForCsvDto subscriberLimitDto = new SubscriberForCsvDto(subscriber, null, null, null, null, ((candidateDetail != null) ? candidateDetail.getExternalCheckFlg() : null));
                subscriberDtoList.add(subscriberLimitDto);
            }
        } else {
            List<Offer> offerList = job.getOffers();
            for (Offer offer : offerList) {
                candidateDetail = candidateDetailRepository.getCandidateDetailByOfferId(offer.getId());
                SubscriberForCsvDto subscriberLimitDto = new SubscriberForCsvDto(offer, null, null, null, null, ((candidateDetail != null) ? candidateDetail.getExternalCheckFlg() : null));
                subscriberDtoList.add(subscriberLimitDto);
            }
        }

        String csvout = "";
        if (job.getJobType() == 0) {
            for (SubscriberForCsvDto subscriberDto : subscriberDtoList) {
                // 応募の場合、応募者ステータスが「4:不合格」以外のキャストをCSVに出力する。
                if (subscriberDto.getSubscriberStatus() != (byte) 4) {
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
                    sb.append(databaseService.uploadImageUrl(domainName, "subscriber", String.valueOf(subscriberDto.getId()), subscriberDto.getPicture1()) + COMMA_DELIMITER);
                    sb.append(databaseService.uploadImageUrl(domainName, "subscriber", String.valueOf(subscriberDto.getId()), subscriberDto.getPicture2()) + COMMA_DELIMITER);
                    sb.append(Objects.nonNull(subscriberDto.getMovie()) ? databaseService.uploadMovieUrl(domainName, "subscriber", String.valueOf(subscriberDto.getId()), subscriberDto.getMovie()) + COMMA_DELIMITER : subscriberDto.getVideoUrl() + COMMA_DELIMITER);
                    sb.append(ConvertDateFormatUtil.toDateFormat(subscriberDto.getRegisterDatetime()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getExternalCheckFlg()) + NEW_LINE_SEPARATOR);
                }
            }

            String SUBSCRIBER_HEADER = "オファーID" + COMMA_DELIMITER +
                    "プロフィールコード" + COMMA_DELIMITER +
                    "プロフィールURL" + COMMA_DELIMITER +
                    "プロフィール画像1枚目のimage URL" + COMMA_DELIMITER +
                    "0:未判定 2:合格 3:検討中" + COMMA_DELIMITER +
                    "応募者ステータステキスト" + COMMA_DELIMITER +
                    "ニックネーム" + COMMA_DELIMITER +
                    "年齢" + COMMA_DELIMITER +
                    "身長" + COMMA_DELIMITER +
                    "自由質問項目1回答" + COMMA_DELIMITER +
                    "自由質問項目2回答" + COMMA_DELIMITER +
                    "自由質問項目3回答" + COMMA_DELIMITER +
                    "自由質問項目4回答" + COMMA_DELIMITER +
                    "自由質問項目5回答" + COMMA_DELIMITER +
                    "自己PR" + COMMA_DELIMITER +
                    "写真1" + COMMA_DELIMITER +
                    "写真2" + COMMA_DELIMITER +
                    "動画" + COMMA_DELIMITER +
                    "登録日時" + COMMA_DELIMITER +
                    "注意（ネガ）タグ" + COMMA_DELIMITER +
                    "外部チェック" + NEW_LINE_SEPARATOR;

            csvout = SUBSCRIBER_HEADER + sb.toString();
        } else {
            for (SubscriberForCsvDto subscriberDto : subscriberDtoList) {
                // 指名の場合、オファーステータスが「6:オファー中」以上のキャストをCSVに出力する。
                if (subscriberDto.getSubscriberStatus() >= (byte) 6) {
                    sb.append(String.valueOf(subscriberDto.getJobId()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getProfileCode() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getBijinProfileUrl() + COMMA_DELIMITER);
                    sb.append(databaseService.getProfileImageUrl(domainName, subscriberDto.getImagePath()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatus()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getSubscriberStatusText()) + COMMA_DELIMITER);
                    sb.append(subscriberDto.getNickname() + COMMA_DELIMITER);
                    sb.append(subscriberDto.getAge() + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getHeight()) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(GenreTagCommon.getBlacklistTagByDisplayAreaCastManagement(subscriberDto.getGenretags())) + COMMA_DELIMITER);
                    sb.append(databaseService.csvFormatChange(subscriberDto.getExternalCheckFlg()) + NEW_LINE_SEPARATOR);
                }
            }

            String SUBSCRIBER_HEADER = "オファーID" + COMMA_DELIMITER +
                    "プロフィールコード" + COMMA_DELIMITER +
                    "プロフィールURL" + COMMA_DELIMITER +
                    "プロフィール画像1枚目のimage URL" + COMMA_DELIMITER +
                    "6:オファー中 7:検討中 8:決済待ち 10:決済完了" + COMMA_DELIMITER +
                    "応募者ステータステキスト" + COMMA_DELIMITER +
                    "ニックネーム" + COMMA_DELIMITER +
                    "年齢" + COMMA_DELIMITER +
                    "身長" + COMMA_DELIMITER +
                    "注意（ネガ）タグ" + COMMA_DELIMITER +
                    "外部チェック" + NEW_LINE_SEPARATOR;


            csvout = SUBSCRIBER_HEADER + sb.toString();
        }

        return new ResponseEntity<>(csvout.getBytes(CHAR_SET), headers, HttpStatus.OK);
    }

	/**
	 * ログインチェック
	 * 
	 * @return
	 */
	private boolean loginDecision() {
		String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
		if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
			return true;
		}else{
			return false;
		}
	}
	
	/**
	 * 該当の案件が存在するか
	 * 
	 * @param obfuscatedToken
	 * @param token
	 * @return
	 */
	private boolean validate(final String obfuscatedToken, final String token) {
		long jobId = BigIntObfuscator.deobfuscate(obfuscatedToken);
		int jobNum = jobRepository.countJobByIdAndToken(jobId, token);
		return (jobNum > 0) ? true : false;
	}
	
	/**
	 * redirectのbaseとなるpathを生成
	 * 
	 * @param jobToken
	 * @return
	 */
	private String generateBasePath(final String jobToken) {
		return "/" + this.basePath + "/" + jobToken;
	}
	
	/**
	 * job token 生成
	 * @param partJobToken
	 * @param password
	 * @return
	 */
	private String buildJobToken(String partJobToken, String password) {
		
		// token生成
		//List<Character> encryptedJobToken = new ArrayList<Character>();
		char[] partJobTokenArr = partJobToken.toCharArray();
		char[] passwordArr = password.toCharArray();
		char[] encryptedJobToken = new char[partJobTokenArr.length + passwordArr.length];

		for (int i = 0; i < partJobTokenArr.length; i++) {
			encryptedJobToken[i * 2] = partJobTokenArr[i];
		}
		
		for (int i = 0; i < passwordArr.length; i++) {
			encryptedJobToken[(i * 2) + 1] = passwordArr[i];
		}
		String jobToken = new String(encryptedJobToken);
		
		return jobToken;
	}
	
	/**
	 * sessionの有効性チェック
	 * 
	 * @return
	 */
	private boolean isValidSession() {
		if (session.isNew()) {
			return false;
		}
		
		String part = (String)session.getAttribute(BijinSubscriberController.SESSION_KEY);
		if (part == null) {
			return false;
		}
		
		return true;
	}
	
	/**
	 * 自由質問を持っているかどうか
	 * 
	 * @param job
	 * @return
	 */
	private boolean hasFreeQuestion(JobDto job) {
		byte freeQuestionSize = this.getFreeQuestionSize(job);
		return (freeQuestionSize > 0) ? true : false;
	}
	
	/**
	 * 自由質問の数を返す
	 * 
	 * @param job
	 * @return
	 */
	private byte getFreeQuestionSize(JobDto job) {
		if (job.getFreeQuestion5() != null) { return 5; }
		if (job.getFreeQuestion4() != null) { return 4; }
		if (job.getFreeQuestion3() != null) { return 3; }
		if (job.getFreeQuestion2() != null) { return 2; }
		if (job.getFreeQuestion1() != null) { return 1; }
		return 0;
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
	    return loginDecision();
	}
}
