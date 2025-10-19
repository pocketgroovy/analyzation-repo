package jp.cloudcasting.bijin.portal.controller.web;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.research.*;
import jp.cloudcasting.bijin.common.repository.AllianceRepository;
import jp.cloudcasting.bijin.common.repository.AllianceGenreTagRepository;
import jp.cloudcasting.bijin.common.repository.AllianceGenreTagListRepository;

import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.helper.WebAnalyticsHelper;
import jp.cloudcasting.bijin.portal.helper.SnsGraphHelper;

import jp.cloudcasting.bijin.portal.util.ChangeImagePathUtil;
import org.apache.commons.lang3.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.core.ParameterizedTypeReference;

import java.util.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.Calendar;
import java.util.GregorianCalendar;

import javax.servlet.http.HttpServletRequest;

/**
 * プロフィール画面コントローラ
 */
@Controller
@RequestMapping("profile")
@Transactional(readOnly = true)
public class BijinProfileController extends UserTypeController {

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    WebAnalyticsHelper webAnalyticsHelper;

    @Autowired
    SnsGraphHelper snsGraphHelper;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceGenreTagRepository allianceGenreTagRepository;
    
    @Autowired
    AllianceGenreTagListRepository allianceGenreTagListRepository;

    @Autowired
    ChangeImagePathUtil changeImagePathUtil;

	public BijinProfileController() {
		super("profile");
	}

	// snsのサーバー
    private String host = "http://35.187.204.44/";

	private static int ENGAGEMENT_AVERAGE_NUM = 5;

    /**
     * TOPページ
     *
     * @param profileCode
     * @param model
     * @return
     */
    @RequestMapping(value = "{profileCode}", method = RequestMethod.GET)
    public String inputProfilePage(@PathVariable String profileCode,HttpServletRequest request, Model model,  @RequestParam(value="isAlert", required=false) Boolean isEnableForLikeAlert) {

        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {

            isClient = true;
            model.addAttribute("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for offers(evaluation)
            model = generateDisplayOffers(model, dto, (byte)4, (byte)3);

            // for skills
            model = generateDisplaySkills(model, dto, (byte)2);

            // for youtube
            model = generateDisplayYoutube(model, dto);

        } else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;
            model.addAttribute("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for offers(evaluation)
            model = generateDisplayOffers(model, dto, (byte)4, (byte)3);

            // for skills
            model = generateDisplaySkills(model, dto, (byte)2);

            // for youtube
            model = generateDisplayYoutube(model, dto);

            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }

        } else {

            // modelを取得
            PublicModelLimitProfileDto limitDto = databaseService.getLimitModelByProfileCode(profileCode);
            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(limitDto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);
            if (Objects.isNull(limitDto)) {
                return "error";
            } else if (limitDto.getIsOpenProfile() == 0)  {
                model.addAttribute("role", isClient);
                return "profile/unavailable";
            }
            model.addAttribute("model", limitDto);

            model.addAttribute("imageSmall", getSmallImageUrl(limitDto));

            // 共通
            model = generateDisplayValues(model, limitDto);

            // for SEO
            model = generateDisplayValuesForSeo(model, limitDto);

            // for Image
            model = generateDisplayValuesForImages(model, limitDto);

            // for offers(evaluation)
            model = generateDisplayOffers(model, limitDto, (byte)4, (byte)3);

            // for skills
            model = generateDisplaySkills(model, limitDto, (byte)2);

            // for youtube
            model = generateDisplayYoutube(model, limitDto);

            // アライアンスのチェック
            final String subdomain = request.getHeader("X-ALLIANCE");            
            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =limitDto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }
        }
        
        model.addAttribute("role", isClient);
        model.addAttribute("isClient", isClient);
        model.addAttribute("isLogin", isClient);
        model.addAttribute("isEnableForLikeAlert",isEnableForLikeAlert);

        return "profile/top";
    }

    /**
     * Split a list to two list
     * @param list
     * @param <T>
     * @return
     */
    private static<T> List[] splitList(List<T> list)
    {
        int separatePoint = 2;

        List<List<T>> lists = new ArrayList<>(
                list.stream()
                        .collect(Collectors.partitioningBy(s -> list.indexOf(s) > separatePoint))
                        .values()
        );

        // return an array containing both lists
        return new List[] {lists.get(0), lists.get(1)};
    }


    /**
     * スキルページ
     * @param profileCode
     * @param model
     * @return
     */
    @RequestMapping(value = "{profileCode}/skill", method = RequestMethod.GET)
    public String profileSkill(@PathVariable String profileCode,HttpServletRequest request, Model model) {

        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {

            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for skills
            model = generateDisplaySkills(model, dto, (byte)10);

        } else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;
            model.addAttribute("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for skills
            model = generateDisplaySkills(model, dto, (byte)2);

            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }

        }  else {

            Integer showCastOpenProfileFlg = 0;

            // サブドメイン取得
            final String subdomain = request.getHeader("X-ALLIANCE");
            if(StringUtils.isNotEmpty(subdomain)){
                // 非公開キャスト表示フラグ取得
                showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subdomain);
            }

            // modelを取得
            PublicModelLimitProfileDto limitDto = databaseService.getLimitModelByProfileCode(profileCode);
            if (Objects.isNull(limitDto)) {
                return "error";
            } else if (limitDto.getIsOpenProfile() == 0 && showCastOpenProfileFlg == 0)  {
                model.addAttribute("role", isClient);
                return "profile/unavailable";
            }

            model.addAttribute("model", limitDto);
            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(limitDto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(limitDto));

            // 共通
            model = generateDisplayValues(model, limitDto);

            // for SEO
            model = generateDisplayValuesForSeo(model, limitDto);

            // for Image
            model = generateDisplayValuesForImages(model, limitDto);

            // for skills
            model = generateDisplaySkills(model, limitDto, (byte)10);

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =limitDto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }
        }

        model.addAttribute("role", isClient);
        model.addAttribute("isClient", isClient);
        model.addAttribute("isLogin", isClient);

        return "profile/skill";
    }

    /**
     * 写真ページ
     * @param profileCode
     * @param model
     * @return
     */
    @RequestMapping(value = "{profileCode}/photo", method = RequestMethod.GET)
    public String profilePhoto(@PathVariable String profileCode,HttpServletRequest request, Model model) {

        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {

            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

        }else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;
            model.addAttribute("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);
            
            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }

        } else {

            Integer showCastOpenProfileFlg = 0;
            
            // サブドメイン取得
            final String subdomain = request.getHeader("X-ALLIANCE");
            if(StringUtils.isNotEmpty(subdomain)){
                // 非公開キャスト表示フラグ取得
                showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subdomain);
            }

            // modelを取得
            PublicModelLimitProfileDto limitDto = databaseService.getLimitModelByProfileCode(profileCode);
            if (Objects.isNull(limitDto)) {
                return "error";
            } else if (limitDto.getIsOpenProfile() == 0 && showCastOpenProfileFlg == 0)  {
                model.addAttribute("role", isClient);
                return "profile/unavailable";
            }

            model.addAttribute("model", limitDto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(limitDto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(limitDto));

            // 共通
            model = generateDisplayValues(model, limitDto);

            // for SEO
            model = generateDisplayValuesForSeo(model, limitDto);

            // for Image
            model = generateDisplayValuesForImages(model, limitDto);

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =limitDto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }
        }

        model.addAttribute("role", isClient);
        model.addAttribute("isClient", isClient);
        model.addAttribute("isLogin", isClient);

        return "profile/photo";
    }

    /**
     * SNSページ
     * @param profileCode
     * @param model
     * @return
     */
    @RequestMapping(value = "{profileCode}/sns", method = RequestMethod.GET)
    public String profileSns(@PathVariable String profileCode,HttpServletRequest request, Model model) {

        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {

            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (dto == null) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // request analysis server
            boolean hasError = false;
            boolean hasTwitter = false;
            boolean hasInstagram = false;
            boolean hasInstagramNegaposi = false;
            boolean hasInstagramGenderRatio = false;
            boolean hasTwitterNegaposi = false;
            boolean hasTwitterGenderRatio = false;
            try {

                // get talent summary
                TalentSummary talentSummary = webAnalyticsHelper.getTalentSummaryByUserId(dto.getUserId());
                model.addAttribute("talentSummary", talentSummary);

                // TODO Instagramのネガポジ・男女比の取得ができたか

                // TODO Twitterのネガポジ・男女比の取得ができたか

                // Twitter
                if (Objects.nonNull(talentSummary.getTwitter_id()) && !talentSummary.getTwitter_id().equals("")) {
                    hasTwitter = true;
                }

                // Instagram
                if (talentSummary.getInstagram_id() != null && !talentSummary.getInstagram_id().equals("")) {
                    hasInstagram = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
                hasError = true;
            }
            model.addAttribute("hasError", hasError);

            // グラフ用ラベル
            List<String> dayLabel = snsGraphHelper.getDayLabel();
            List<String> weekLabel = snsGraphHelper.getWeeklyLabel();
            List<String> monthLabel = snsGraphHelper.getMonthlyLabel();
            model.addAttribute("dayLabel", dayLabel.toArray());
            model.addAttribute("weekLabel", weekLabel.toArray());
            model.addAttribute("monthLabel", monthLabel.toArray());

            model.addAttribute("role", isClient);
            model.addAttribute("isClient", isClient);
            model.addAttribute("isLogin", isClient);

            model.addAttribute("hasTwitter", hasTwitter);
            model.addAttribute("hasInstagram", hasInstagram);
            model.addAttribute("hasInstagramNegaposi", hasInstagramNegaposi);
            model.addAttribute("hasInstagramGenderRatio", hasInstagramGenderRatio);
            model.addAttribute("hasTwitterNegaposi", hasTwitterNegaposi);
            model.addAttribute("hasTwitterGenderRatio", hasTwitterGenderRatio);

            return "profile/sns";
        }else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (dto == null) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // request analysis server
            boolean hasError = false;
            boolean hasTwitter = false;
            boolean hasInstagram = false;
            boolean hasInstagramNegaposi = false;
            boolean hasInstagramGenderRatio = false;
            boolean hasTwitterNegaposi = false;
            boolean hasTwitterGenderRatio = false;
            try {

                // get talent summary
                TalentSummary talentSummary = webAnalyticsHelper.getTalentSummaryByUserId(dto.getUserId());
                model.addAttribute("talentSummary", talentSummary);

                // TODO Instagramのネガポジ・男女比の取得ができたか

                // TODO Twitterのネガポジ・男女比の取得ができたか

                // Twitter
                if (Objects.nonNull(talentSummary.getTwitter_id()) && !talentSummary.getTwitter_id().equals("")) {
                    hasTwitter = true;
                }

                // Instagram
                if (talentSummary.getInstagram_id() != null && !talentSummary.getInstagram_id().equals("")) {
                    hasInstagram = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
                hasError = true;
            }
            model.addAttribute("hasError", hasError);

            // グラフ用ラベル
            List<String> dayLabel = snsGraphHelper.getDayLabel();
            List<String> weekLabel = snsGraphHelper.getWeeklyLabel();
            List<String> monthLabel = snsGraphHelper.getMonthlyLabel();
            model.addAttribute("dayLabel", dayLabel.toArray());
            model.addAttribute("weekLabel", weekLabel.toArray());
            model.addAttribute("monthLabel", monthLabel.toArray());

            model.addAttribute("role", isClient);
            model.addAttribute("isClient", isClient);
            model.addAttribute("isLogin", isClient);

            model.addAttribute("hasTwitter", hasTwitter);
            model.addAttribute("hasInstagram", hasInstagram);
            model.addAttribute("hasInstagramNegaposi", hasInstagramNegaposi);
            model.addAttribute("hasInstagramGenderRatio", hasInstagramGenderRatio);
            model.addAttribute("hasTwitterNegaposi", hasTwitterNegaposi);
            model.addAttribute("hasTwitterGenderRatio", hasTwitterGenderRatio);
            
            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }
            return "profile/sns";
        } else {
            // 限定情報なのでログイン画面へリダイレクト
            return "redirect:/client/login-form";
        }
    }

    /**
     * 限定情報ページ
     * @param profileCode
     * @param model
     * @return
     */
    @RequestMapping(value = "{profileCode}/limited", method = RequestMethod.GET)
    public String profileLimited(@PathVariable String profileCode,HttpServletRequest request, Model model) {

        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {

            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (dto == null) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for offers(evaluation)
            model = generateDisplayOffers(model, dto, (byte)1, (byte)10);

            // for tags
            List<GenretagDto> negativeTags = new ArrayList<>();
            if (dto.getGenretags().size() > 0) {
                for (GenretagDto genre : dto.getGenretags()) {
                    if (genre.getNegativeFlag() != null && genre.getNegativeFlag() == 1) {
                        negativeTags.add(genre);
                    }
                }
            }
            model.addAttribute("negativeTags", negativeTags);
            model.addAttribute("negativeTagSize", negativeTags.size());

        }else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            model.addAttribute("client", client);

            // modelを取得
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (dto == null) {
                return "error";
            }
            model.addAttribute("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            model.addAttribute("extendWebsiteTop", splitList[0]);
            model.addAttribute("extendWebsiteBottom", splitList[1]);

            model.addAttribute("imageSmall", getSmallImageUrl(dto));

            // 共通
            model = generateDisplayValues(model, dto);

            // for SEO
            model = generateDisplayValuesForSeo(model, dto);

            // for Image
            model = generateDisplayValuesForImages(model, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            model.addAttribute("isLikeModel", isLikeModel);

            // for offers(evaluation)
            model = generateDisplayOffers(model, dto, (byte)1, (byte)10);

            // for tags
            List<GenretagDto> negativeTags = new ArrayList<>();
            if (dto.getGenretags().size() > 0) {
                for (GenretagDto genre : dto.getGenretags()) {
                    if (genre.getNegativeFlag() != null && genre.getNegativeFlag() == 1) {
                        negativeTags.add(genre);
                    }
                }
            }
            model.addAttribute("negativeTags", negativeTags);
            model.addAttribute("negativeTagSize", negativeTags.size());
            
            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                model.addAttribute("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){
                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            model.addAttribute("isAllianceCast", true);
                        }
                    }                   
                }
            }

        } else {
            // 限定情報なのでログイン画面へリダイレクト
            return "redirect:/client/login-form";
        }

        model.addAttribute("role", isClient);
        model.addAttribute("isClient", isClient);
        model.addAttribute("isLogin", isClient);

        return "profile/limited";
    }


    /**
     * 共通のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @return
     */
    private Model generateDisplayValues(Model model, PublicModelInterface dto) {

        // 現在の都道府県ラベル
        model.addAttribute("currentPrefectureLabel", getPrefectureById(dto.getCurrentPrefecturesId()));

        // 出身都道府県ラベル
        model.addAttribute("prefectureLabel", getPrefectureById(dto.getPrefectureId()));

        // 性別ラベル
        model.addAttribute("genderLabel", getGenderLabel(dto.getGender()));

        // 年齢
        model.addAttribute("age", getAge(dto.getBirthdate()));

        // ジャンル（ / でつなげた文字列）
        model.addAttribute("genre", getGenreLabel(dto.getCastGenreIdList()));

        return model;
    }

    /**
     * SEO用のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @return
     */
    private Model generateDisplayValuesForSeo(Model model, PublicModelInterface dto) {

        // 現住所
        Map<String, Byte> prefectures = Constants.Model.PREFECTURES;
        Set<Map.Entry<String, Byte>> prefectureSet = prefectures.entrySet();
        Map.Entry<String, Byte> prefecture = (new ArrayList<Map.Entry<String, Byte>>(prefectureSet)).get(dto.getCurrentPrefecturesId());
        //model.addAttribute("prefectures", prefectures);

        // for SEO
        model.addAttribute("title", makeTitle(dto.getName()));
        model.addAttribute("description", makeDescription(dto.getName(), dto.getCatchCopy(), dto.getMyAppeal()));
        model.addAttribute("keywords", makeKeywords(dto.getExperience(), prefecture.getKey()));
        model.addAttribute("isNoIndex", makeGoogleNoIndex(dto.getMyAppeal()));
        // HBLab - 20210223 add new image to SEO
        model.addAttribute("image", dto.getBmsImageHash1());

        return model;
    }

    /**
     * 画像用のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @return
     */
    private Model generateDisplayValuesForImages(Model model, PublicModelInterface dto) {

        if (StringUtils.isEmpty(dto.getBmsImageHash1())) {
            model.addAttribute("image", "");
        } else if (dto.getBmsImageHash1().indexOf("uploaded") != -1) {
            model.addAttribute("image", "https://cloudcasting.jp" + dto.getBmsImageHash1());
        } else {
            model.addAttribute("image", dto.getBmsImageHash1());
        }
        Map<String, String> sliderImages = new HashMap<String, String>(){
            {
                put("sliderImage1",dto.getBmsImageHash1());
                put("sliderImage2",dto.getImage2());
                put("sliderImage3",dto.getImage3());
                put("sliderImage4",dto.getImage4());
            }
        };
        model.addAttribute("sliderImages", sliderImages);

        return model;
    }

    /**
     * 評価用のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @param evaluation
     * @param limit
     * @return
     */
    private Model generateDisplayOffers(Model model, PublicModelInterface dto, byte evaluation, byte limit) {

        // 評価を取得

        // 指名
        List<OfferProfile> offers = databaseService.getOfferAtProfile(dto.getUserId(), evaluation, limit);

        // 募集
        List<OfferProfile> jobs = databaseService.getSubscriberAtProfile(dto.getUserId(), evaluation, limit);

        // List結合
        offers.addAll(jobs);

        // ソート
        Collections.sort(
                offers,
                new Comparator<OfferProfile>() {
                    @Override
                    public int compare(OfferProfile obj1, OfferProfile obj2) {
                        return (int)(obj2.getId() - obj1.getId());
                    }
                }
        );

        model.addAttribute("offers", offers);
        model.addAttribute("offerSize", offers.size());

        return model;
    }

    /**
     * スキル用のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @param limit
     * @return
     */
    private Model generateDisplaySkills(Model model, PublicModelInterface dto, byte limit) {

        // スキルを取得
        List<SkillDto> skills = databaseService.findByProfileCodeActive(dto.getProfileCode());
        model.addAttribute("skills", skills);
        model.addAttribute("skillSize", skills.size());

        // スキルジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        model.addAttribute("skillGenre", skillGenreList);

        return model;
    }

    /**
     * Youtube用のテンプレート変数を生成
     *
     * @param model
     * @param dto
     * @return
     */
    private Model generateDisplayYoutube(Model model, PublicModelInterface dto) {

        String youtubeId = null;

        if (dto.getYoutubeUrl() != null) {

            Pattern p = Pattern.compile("https?://youtu.be/(.*?)$");
            Matcher m = p.matcher(dto.getYoutubeUrl());
            if (m.find()) {
                youtubeId = m.group(1);
            } else {
                p = Pattern.compile("https?://.*\\?v=(.*?)$");
                m = p.matcher(dto.getYoutubeUrl());
                if (m.find()) {
                    youtubeId = m.group(1);
                }
            }
        }

        return model.addAttribute("youtubeId", youtubeId);
    }


    /**
     * SEO用にタイトル生成
     *
     * @param name
     * @return
     */
    private String makeTitle(String name) {

        String title = name + "さん | モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING";
        return title;
    }

    /**
     * SEO用にdescription生成
     * @param name
     * @param catchCopy
     * @param myAppeal
     * @return
     */
    private String makeDescription(String name, String catchCopy, String myAppeal) {

        String description = null;
        if (name != null) {
            description = name + "さんへの出演オファー受付中 | ";
        }

        if (description != null && catchCopy != null) {
            description += catchCopy;
        }

        if (description != null && myAppeal != null) {
            description += myAppeal;
        }

        return description;
    }

    /**
     * SEO用にキーワード生成
     *
     * @param experience
     * @param currentPrefecture
     * @return
     */
    private String makeKeywords(String experience, String currentPrefecture) {

        String keywords = null;
        if (keywords == null && experience != null) {
            keywords = experience;
        }

        if (keywords != null && currentPrefecture != null) {
            keywords += "," + currentPrefecture;
        }

        return keywords;
    }

    /**
     * SEO用にNoIndex制御
     */
    private boolean makeGoogleNoIndex(String myAppeal) {

        boolean result = false;
        if (myAppeal == null || (myAppeal !=null && myAppeal.length() == 0)) {
            result = true;
        }

        return result;
    }

    /**
     * 指定都道府県IDから都道府県名を取得
     *
     * @param prefectureId
     * @return
     */
    private String getPrefectureById(Byte prefectureId) {

        String prefectureLabel = null;

        if (Objects.isNull(prefectureId)) {
            prefectureLabel = "---";
        } else {

            if (prefectureId == 0) {
                // 未設定とする
                prefectureLabel = "---";
            } else if (prefectureId == 99) {
                prefectureLabel = "海外";
            } else {
                Map<String, Byte> prefectures = Constants.Model.PREFECTURES;
                for (Map.Entry<String, Byte> entry : prefectures.entrySet()) {
                    if (entry.getValue() == prefectureId) {
                        prefectureLabel = entry.getKey();
                        break;
                    }
                }
            }
        }

        return prefectureLabel;
    }

    /**
     * 性別ラベル
     *
     * @param gender
     * @return
     */
    private String getGenderLabel(String gender) {

        String label = "---";

        if (gender != null) {
            if (gender.equals("male")) {
                label = "男性";
            } else if (gender.equals("female")) {
                label = "女性";
            } else if (gender.equals("extra")) {
                label = "その他";
            }
        }

        return label;
    }


    /**
     * 誕生日から年齢を返却
     *
     * @param birthdate
     * @return
     */
    private Integer getAge(Date birthdate) {
        if (birthdate == null) {
            return null;
        } else {
            LocalDate today = LocalDate.now();
            return Period.between(LocalDate.parse(birthdate.toString()), today).getYears();
        }
    }

    /**
     * ジャンルを文字列化
     *
     * @param castGenres
     * @return
     */
    private String getGenreLabel(List<Long> castGenres) {

        if (castGenres == null) {
            return "---";
        } else {
            List<String> tmpList = new ArrayList<String>();

            Map<Long, String> genres = Constants.Genre.GENRES;

            // DBに保持されてるジャンルデータを走査
            for (Long genreId : castGenres) {
                if (genres.containsKey(genreId)) {
                    tmpList.add(genres.get(genreId));
                }
            }

            String label = String.join(" / ", tmpList);

            return label;
        }
    }

    /**
     * お気に入りに入ってるかどうか
     *
     * @param clientId
     * @param modelId
     * @return
     */
    private boolean isLikeModel(final long clientId, final long modelId) {

        boolean isLikeModel = false;

        List<ModelLike> likeModels = databaseService.getLikesByClientIdAndModelId(clientId, modelId);
        if (likeModels != null && likeModels.size() > 0) {
            for (ModelLike likeModel : likeModels) {
                if (likeModel != null && likeModel.getStatus() == 1) {
                    isLikeModel = true;
                }
            }
        }

        return isLikeModel;
    }

    private Map<String,String> getSmallImageUrl(PublicModelProfileDto dto){
        Map<String, String> imageSmall = new HashMap<>();
        imageSmall.put("bmsImageHash1",changeImagePathUtil.setUrlIcon(dto.getBmsImageHash1()));
        imageSmall.put("image2",changeImagePathUtil.setUrlIcon(dto.getImage2()));
        imageSmall.put("image3",changeImagePathUtil.setUrlIcon(dto.getImage3()));
        imageSmall.put("image4",changeImagePathUtil.setUrlIcon(dto.getImage4()));
        return imageSmall;
    }

    private Map<String,String> getSmallImageUrl(PublicModelLimitProfileDto dto){
        Map<String, String> imageSmall = new HashMap<>();
        imageSmall.put("bmsImageHash1",changeImagePathUtil.setUrlIcon(dto.getBmsImageHash1()));
        imageSmall.put("image2",changeImagePathUtil.setUrlIcon(dto.getImage2()));
        imageSmall.put("image3",changeImagePathUtil.setUrlIcon(dto.getImage3()));
        imageSmall.put("image4",changeImagePathUtil.setUrlIcon(dto.getImage4()));
        return imageSmall;
    }
}
