package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.AllianceGenreTagListRepository;
import jp.cloudcasting.bijin.common.repository.AllianceGenreTagRepository;
import jp.cloudcasting.bijin.common.repository.AllianceProfileLimitedRepository;
import jp.cloudcasting.bijin.common.repository.AllianceRepository;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.profile.sns.CastSnsDto;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.helper.SnsGraphHelper;
import jp.cloudcasting.bijin.portal.helper.WebAnalyticsHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.profile.sns.CastSnsProfileService;
import jp.cloudcasting.bijin.portal.util.ChangeImagePathUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("profile/api")
@Transactional(readOnly = true)
public class BijinProfileRestController {

    @Autowired
    DatabaseService databaseService;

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
    AllianceProfileLimitedRepository allianceProfileLimitedRepository;

    @Autowired
    ChangeImagePathUtil changeImagePathUtil;

    @Autowired
    CastSnsProfileService castSnsProfileService;

    @Autowired
    Ok ok;
    
    @GetMapping("/sns")
    public ResponseEntity<BaseResponseDto> getCastSnsInformation(@RequestParam String profileCode) {
        CastSnsDto castSnsDto = castSnsProfileService.getCastSnsInformation(profileCode);
        return ok.response(castSnsDto);
    }

    @GetMapping("{profileCode}")
    @Transactional(readOnly = false)
    public Map<String, Object> inputProfilePage(@PathVariable String profileCode,
                                                HttpServletRequest request,
                                                @RequestParam(value="isAlert", required=false)
                                                        Boolean isEnableForLikeAlert) {

        String url_redirect = "";

        boolean isClient = false;
        Map<String, Object> responseData = new HashMap<>();

        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();

        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
            isClient = true;
            responseData.put("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            responseData.put("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                responseData.put("error", true);
                return responseData;
            }
            responseData.put("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            responseData.put("extendWebsiteTop", splitList[0]);
            responseData.put("extendWebsiteBottom", splitList[1]);

            responseData.put("imageSmall", getSmallImageUrl(dto));

            // 共通
            responseData = generateDisplayValues(responseData, dto);

            // for SEO
            responseData = generateDisplayValuesForSeo(responseData, dto);

            // for Image
            responseData = generateDisplayValuesForImages(responseData, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            responseData.put("isLikeModel", isLikeModel);

            // for offers(evaluation)
            responseData = generateDisplayOffers(responseData, dto, (byte)4, (byte)3);

            // for skills
            responseData = generateDisplaySkills(responseData, dto, (byte)2);

            // for youtube
            responseData = generateDisplayYoutube(responseData, dto);

        } else if (userRole.matches(".*" + Constants.User.Role.ALLIANCE + ".*")) {
            isClient = true;
            responseData.put("role", isClient);

            // user取得
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetails principal = (UserDetails) auth.getPrincipal();
            Optional<User> user = databaseService.mailcheck(principal.getUsername());

            // client取得
            ClientSimpleDto client = new ClientSimpleDto(databaseService.getClientSimple(user.get().getId()));
            responseData.put("client", client);

            // modelを取得。model.is_open_profileが0の場合、表示しないのですぐリターン
            PublicModelProfileDto dto = databaseService.getModelByProfileCode(profileCode);
            if (Objects.isNull(dto)) {
                responseData.put("error", true);
                return responseData;
            }
            responseData.put("model", dto);

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(dto.getUserId());
            List[] splitList = splitList(extendWebsites);
            responseData.put("extendWebsiteTop", splitList[0]);
            responseData.put("extendWebsiteBottom", splitList[1]);

            responseData.put("imageSmall", getSmallImageUrl(dto));

            // 共通
            responseData = generateDisplayValues(responseData, dto);

            // for SEO
            responseData = generateDisplayValuesForSeo(responseData, dto);

            // for Image
            responseData = generateDisplayValuesForImages(responseData, dto);

            // for favorite
            boolean isLikeModel = isLikeModel(client.getId(), dto.getUserId());
            responseData.put("isLikeModel", isLikeModel);

            // for offers(evaluation)
            responseData = generateDisplayOffers(responseData, dto, (byte)4, (byte)3);

            // for skills
            responseData = generateDisplaySkills(responseData, dto, (byte)2);

            // for youtube
            responseData = generateDisplayYoutube(responseData, dto);

            // アライアンスのドメイン名取得
            final String subdomain = request.getHeader("X-ALLIANCE");

            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                responseData.put("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){

                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =dto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            responseData.put("isAllianceCast", true);
                        }
                    }
                    Optional<AllianceProfileLimited> allianceProfileLimited = allianceProfileLimitedRepository.findById(alliance.get().getId());
                    if (allianceProfileLimited.isPresent()) {
                        responseData.put("allianceProfile", allianceProfileLimited.get());
                    } else {
                        responseData.put("allianceProfile", null);
                    }
                }
            }

        } else {

            // modelを取得
            PublicModelLimitProfileDto limitDto = databaseService.getLimitModelByProfileCode(profileCode);
            if (Objects.isNull(limitDto)) {
                responseData.put("error", true);
                return responseData;
            } else if (limitDto.getIsOpenProfile() == 0)  {
                responseData.put("role", isClient);
                responseData.put("unavailable", true);
            }

            List<ExtendWebsite> extendWebsites = databaseService.getExtendWebsites(limitDto.getUserId());
            List[] splitList = splitList(extendWebsites);
            responseData.put("extendWebsiteTop", splitList[0]);
            responseData.put("extendWebsiteBottom", splitList[1]);
            responseData.put("model", limitDto);

            responseData.put("imageSmall", getSmallImageUrl(limitDto));

            // 共通
            responseData = generateDisplayValues(responseData, limitDto);

            // for SEO
            responseData = generateDisplayValuesForSeo(responseData, limitDto);

            // for Imagea
            responseData = generateDisplayValuesForImages(responseData, limitDto);

            // for offers(evaluation)
            responseData = generateDisplayOffers(responseData, limitDto, (byte)4, (byte)3);

            // for skills
            responseData = generateDisplaySkills(responseData, limitDto, (byte)2);

            // for youtube
            responseData = generateDisplayYoutube(responseData, limitDto);

            // アライアンスのチェック
            final String subdomain = request.getHeader("X-ALLIANCE");
            // キャストにアライアンス関連タグが設定されているかチェック
            if(StringUtils.isNotEmpty(subdomain)){
                responseData.put("isAlliance", true);
                //アライアンス関連タグ取得
                Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
                if(alliance.isPresent()){

                    Integer showCastOpenProfileFlg = databaseService.getShowCastOpenProfileFlagBySubdomain(subdomain);

                    if (showCastOpenProfileFlg == 1) {
                        responseData.put("unavailable", false);
                    }

                    List<Long> genreList = allianceGenreTagRepository.getGenreTagListByAllianceId(alliance.get().getId());
                    if(genreList.size() > 0){
                        List<Long> userList = allianceGenreTagListRepository.findUserIdByTagId(genreList);
                        long modelId =limitDto.getUserId();
                        if(userList.indexOf(modelId) != -1){
                            responseData.put("isAllianceCast", true);
                        }
                    }
                    Optional<AllianceProfileLimited> allianceProfileLimited = allianceProfileLimitedRepository.findById(alliance.get().getId());
                    if (allianceProfileLimited.isPresent()) {
                        responseData.put("allianceProfile", allianceProfileLimited.get());
                    } else {
                        responseData.put("allianceProfile", null);
                    }
                }
            }
        }

        responseData.put("role", isClient);
        responseData.put("isClient", isClient);
        responseData.put("isLogin", isClient);
        responseData.put("isEnableForLikeAlert",isEnableForLikeAlert);

        return responseData;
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

    private Map<String, Object> generateDisplayValues(Map<String, Object> responseData, PublicModelInterface dto) {

        // 現在の都道府県ラベル
        responseData.put("currentPrefectureLabel", getPrefectureById(dto.getCurrentPrefecturesId()));

        // 出身都道府県ラベル
        responseData.put("prefectureLabel", getPrefectureById(dto.getPrefectureId()));

        // 性別ラベル
        responseData.put("genderLabel", getGenderLabel(dto.getGender()));

        // 年齢
        responseData.put("age", getAge(dto.getBirthdate()));

        // ジャンル（ / でつなげた文字列）
        responseData.put("genre", getGenreLabel(dto.getCastGenreIdList()));

        return responseData;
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

    private Map<String, Object> generateDisplayValuesForSeo(Map<String, Object> responseData, PublicModelInterface dto) {

        // 現住所
        Map<String, Byte> prefectures = Constants.Model.PREFECTURES;
        Set<Map.Entry<String, Byte>> prefectureSet = prefectures.entrySet();
        Map.Entry<String, Byte> prefecture = (new ArrayList<Map.Entry<String, Byte>>(prefectureSet)).get(dto.getCurrentPrefecturesId());

        // for SEO
        responseData.put("title", makeTitle(dto.getName()));
        responseData.put("description", makeDescription(dto.getName(), dto.getCatchCopy(), dto.getMyAppeal()));
        responseData.put("keywords", makeKeywords(dto.getExperience(), prefecture.getKey()));
        responseData.put("isNoIndex", makeGoogleNoIndex(dto.getMyAppeal()));
        // HBLab - 20210223 add new image to SEO
        responseData.put("image", dto.getBmsImageHash1());

        return responseData;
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

    private Map<String, Object> generateDisplayValuesForImages(Map<String, Object> responseData, PublicModelInterface dto) {

        if (StringUtils.isEmpty(dto.getBmsImageHash1())) {
            responseData.put("image", "");
        } else if (dto.getBmsImageHash1().indexOf("uploaded") != -1) {
            responseData.put("image", "https://cloudcasting.jp" + dto.getBmsImageHash1());
        } else {
            responseData.put("image", dto.getBmsImageHash1());
        }
        Map<String, String> sliderImages = new HashMap<String, String>(){
            {
                put("sliderImage1",dto.getBmsImageHash1());
                put("sliderImage2",dto.getImage2());
                put("sliderImage3",dto.getImage3());
                put("sliderImage4",dto.getImage4());
            }
        };
        responseData.put("sliderImages", sliderImages);

        return responseData;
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

    private Map<String, Object> generateDisplayOffers(Map<String, Object> responseData, PublicModelInterface dto, byte evaluation, byte limit) {

        // 評価を取得

        // 指名
        List<OfferProfile> offers = databaseService.getOfferAtProfile(dto.getUserId(), evaluation, limit);

        List<OfferProfile> offersLimited = databaseService.getOfferAtProfile(dto.getUserId(), (byte)1, (byte)10);

        List<OfferProfile> jobsLimited = databaseService.getSubscriberAtProfile(dto.getUserId(), (byte)1, (byte)10);

        offersLimited.addAll(jobsLimited);

        Collections.sort(
                offersLimited,
                new Comparator<OfferProfile>() {
                    @Override
                    public int compare(OfferProfile obj1, OfferProfile obj2) {
                        return (int)(obj2.getId() - obj1.getId());
                    }
                }
        );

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

        responseData.put("offersLimited", offersLimited);
        responseData.put("offers", offers);
        responseData.put("offerSize", offers.size());

        return responseData;
    }

    private Map<String, Object> generateDisplaySkills(Map<String, Object> responseData, PublicModelInterface dto, byte limit) {

        // スキルを取得
        List<SkillDto> skills = databaseService.findByProfileCodeActive(dto.getProfileCode());
        responseData.put("skills", skills);
        responseData.put("skillSize", skills.size());

        // スキルジャンルマスタを取得
        List<SkillGenreDto> skillGenreList = databaseService.getSkillGenreDtoList();
        responseData.put("skillGenre", skillGenreList);

        return responseData;
    }

    private Map<String, Object> generateDisplayYoutube(Map<String, Object> responseData, PublicModelInterface dto) {

        String youtubeId = null;

        if (dto.getYoutubeUrl() != null) {
            Pattern p = Pattern.compile(Constants.RegexConstants.YOUTUBE_ID_PATTERN);
            Matcher m = p.matcher(dto.getYoutubeUrl());
            if (m.find()) {
                youtubeId = m.group();
            }
        }

        responseData.put("youtubeId", youtubeId);

        return responseData;
    }
}
