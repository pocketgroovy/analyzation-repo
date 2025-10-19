package jp.cloudcasting.bijin.portal.service.calculator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jp.cloudcasting.bijin.common.Constants.WikiConstants;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.GenreScores;
import jp.cloudcasting.bijin.common.entity.GoogleSearchCast;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.WikiCastInformation;
import jp.cloudcasting.bijin.common.repository.*;
import jp.cloudcasting.bijin.common.repository.calculator.score.CastScoresRepository;
import jp.cloudcasting.bijin.common.repository.calculator.sns.SnsInfoRepository;
import jp.cloudcasting.bijin.portal.CalculatorConstains;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoCalculator;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoModel;
import jp.cloudcasting.bijin.portal.dto.WikiCastUpdateDto;
import jp.cloudcasting.bijin.portal.exception.JsoupHttpStatusException;
import jp.cloudcasting.bijin.portal.model.calculator.object.*;
import jp.cloudcasting.bijin.portal.model.calculator.response.WikiConfirmResponse;
import jp.cloudcasting.bijin.portal.util.ParseUtil;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.joda.time.Years;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.internal.StringUtil;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static jp.cloudcasting.bijin.common.Constants.WikiConstants.*;

@Service
public class WikiCastInformationService {

    private final Logger LOGGER = LoggerFactory.getLogger(WikiCastInformationService.class);

    @Value("${google.search.api.key}")
    private String apiKey;

    @Value("${google.search.engine.id}")
    private String engineId;

    @Autowired
    HttpSession httpSession;

    private final String CUSTOM_NAME = "@";
    private final String HREF = "href";
    private final int CHILDNODE = 1;
    private final int PARENTNODE = 0;
    private final int SIZE_ELEMENT_EMPTY = 0;
    private final String NO_WIKI_LINK = "99";
    private final String INSTA_LINK_REGEX = "[a-zA-Z0-9\\._-]*/$";
    private final String TWITTER_AND_YOUTUBE_REGEX = "[a-zA-Z0-9\\._-]*";
    private final String TIKTOK_REGEX = "@[\\w.-]+";
    private static final String OTHER_GENRE_TEXT = "その他";

    @Autowired
    GoogleSearchCastRepository googleSearchCastRepository;

    @Autowired
    WikiCastInformationRepository wikiCastInformationRepository;

    @Autowired
    GenreScoresRepository genreScoresRepository;

    @Autowired
    CastScoresRepository castScoresRepository;

    @Autowired
    SnsInfoRepository snsInfoRepository;

    @Autowired
    ModelRepository modelRepository;

    /**
     * Get json search data from google api
     *
     * @param param
     * @return
     * @throws Exception
     */
    public String getJsonSearchData(String param) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> params = new HashMap<>();
        params.put("key", apiKey);
        params.put("cx", engineId);
        params.put("q", param);
        ResponseEntity<String> response = restTemplate.getForEntity("https://www.googleapis.com/customsearch/v1?lr=lang_ja&key={key}&cx={cx}&q=\"{q}\"", String.class, params);
        if (response.getStatusCode() != HttpStatus.OK) {
            LOGGER.error("can't get json data from google api");
            LOGGER.info("key" + apiKey);
            LOGGER.info("cx" + engineId);
            LOGGER.info("q" + param);
            throw new Exception(response.getBody());
        }
        return response.getBody();
    }

    /**
     * Save google data search
     *
     * @param googleSearchCast
     * @return
     */
    public GoogleSearchCast saveGoogleDataSearch(GoogleSearchCast googleSearchCast) {
        return googleSearchCastRepository.save(googleSearchCast);
    }

    /**
     * get wiki link from searched id and search keyword
     *
     * @param id
     * @param searchKey
     * @return
     */
    public String getWikiLink(long id) {
        return googleSearchCastRepository.getWikiLink(id);
    }

    /**
     * get GoogleSearchCast object from searched id and search keyword
     *
     * @param id
     * @return
     */
    public GoogleSearchCast getGoogleDataSearchById(Long id) {
        return googleSearchCastRepository.getGoogleSearchCastById(id);
    }

    /**
     * get wiki data of cast from cast name
     *
     * @param nameCast
     * @return
     * @throws Exception
     */
    public WikiCastInformation getDataWiki(String nameCast, Long ggId) throws Exception {
        String youtube = "";
        String instagram = "";
        String twitter = "";
        String tiktok = "";
        String birthDateStr = "";

        Document docWikiDefault = Jsoup.connect(MessageFormat.format(WikiConstants.WIKI_DEFAULT_LINK, nameCast)).get();
        Document docWikiInfo = Jsoup.connect(MessageFormat.format(WikiConstants.WIKI_INFO_LINK, nameCast)).get();

        Elements youtubeElements = docWikiDefault.select("ul>li>a.external[href~=(^https://www.youtube.com)]");
        Elements instagramElements = docWikiDefault.select("ul>li>a.external[href~=(^https://www.instagram.com)]");
        Elements twitterElements = docWikiDefault.select("ul>li>a.external[href~=(^https://twitter.com)]");
        Elements tiktokElements = docWikiDefault.select("ul>li>a.external[href~=(^https://www.tiktok.com)]");

        Elements pageLengthElements = docWikiInfo.select("#mw-pageinfo-length >td");
        Elements viewMonthCountElements = docWikiInfo.select("#mw-pvi-month-count > td");
        Elements pageInfoEditElements = docWikiInfo.select("#mw-pageinfo-edits >td");
        Elements genreElements = docWikiInfo.select("td:contains(中央の説明)");
        Elements birthDateElements = docWikiDefault.select("th:contains(生年月日),th:contains(生誕),th:contains(出生日),th:contains(誕生日)").parents();

        if (youtubeElements.size() > SIZE_ELEMENT_EMPTY) {
            for (int i = 0; i < youtubeElements.size(); i++) {
                String youtubeDraft = youtubeElements.get(i).attributes().get(HREF).replace(YOUTUBE_DEFAULT_CHANNEL_LINK, "");
                if (Pattern.compile(TWITTER_AND_YOUTUBE_REGEX).matcher(youtubeDraft).matches()) {
                    youtube = youtubeElements.get(i).attributes().get(HREF);
                    break;
                }
            }
        }

        if (instagramElements.size() > SIZE_ELEMENT_EMPTY) {
            for (int i = 0; i < instagramElements.size(); i++) {
                String instagramDraft = instagramElements.get(i).attributes().get(HREF).replace(INSTAGRAM_DEFAULT_PAGE, "");
                if (Pattern.compile(INSTA_LINK_REGEX).matcher(instagramDraft).matches()) {
                    instagram = instagramElements.get(i).attributes().get(HREF);
                    break;
                }
            }
        }

        if (twitterElements.size() > SIZE_ELEMENT_EMPTY) {
            for (int i = 0; i < twitterElements.size(); i++) {
                String twitterDraft = twitterElements.get(i).attributes().get(HREF).replace(TWITTER_DEFAULT_PAGE, "");
                if (Pattern.compile(TWITTER_AND_YOUTUBE_REGEX).matcher(twitterDraft).matches()) {
                    twitter = twitterElements.get(i).attributes().get(HREF);
                    break;
                }
            }
        }

        if (tiktokElements.size() > SIZE_ELEMENT_EMPTY) {
            for (int i = 0; i < tiktokElements.size(); i++) {
                String tiktokDraft = tiktokElements.get(i).attributes().get(HREF).replace(TIKTOK_DEFAULT_PAGE, "");
                if (Pattern.compile(TIKTOK_REGEX).matcher(tiktokDraft).matches()) {
                    tiktok = tiktokElements.get(i).attributes().get(HREF);
                    break;
                }
            }
        }

        String pageLengthStr = pageLengthElements.size() > SIZE_ELEMENT_EMPTY ? pageLengthElements.get(CHILDNODE).text() : null;
        String viewMonthCountStr = viewMonthCountElements.size() > SIZE_ELEMENT_EMPTY ? viewMonthCountElements.get(CHILDNODE).text() : null;
        String genre = genreElements.size() > SIZE_ELEMENT_EMPTY ? genreElements.parents().get(PARENTNODE).child(CHILDNODE).text() : null;
        String pageInfoEditStr = pageInfoEditElements.size() > SIZE_ELEMENT_EMPTY ? pageInfoEditElements.get(CHILDNODE).text() : null;
        birthDateStr = birthDateElements.size() > SIZE_ELEMENT_EMPTY ? birthDateElements.get(PARENTNODE).select("td > a").text().replace("\\s", "") : null;

        if (StringUtils.isBlank(birthDateStr)) {
            Elements birthDateElementsByLink = docWikiDefault.select("a:contains(生年月日)").parents().parents();
            birthDateStr = birthDateElementsByLink.size() > SIZE_ELEMENT_EMPTY ? birthDateElementsByLink.get(PARENTNODE).select("td").text().replace("\\s", "") : null;
        }

        Long pageLength = StringUtil.isBlank(pageLengthStr) ? null : Long.parseLong(pageLengthStr.replace(",", ""));
        Long viewMonthCount = StringUtil.isBlank(viewMonthCountStr) ? null : Long.parseLong(viewMonthCountStr.replace(",", ""));
        Long pageInfoEdit = StringUtil.isBlank(pageInfoEditStr) ? null : Long.parseLong(pageInfoEditStr.replace(",", ""));
        DateFormat df = DateFormat.getDateInstance(DateFormat.FULL, new Locale("ja"));
        Date birthDate = null;
        try {
            birthDate = df.parse(birthDateStr);
        } catch (Exception e) {

        }

        long genreId = getGenreId(genre, ggId);
        String genreText = genreScoresRepository.findGenreLabelById(genreId);

        WikiCastInformation wikiCastInformation = new WikiCastInformation(ggId, genreText,
                MessageFormat.format(WikiConstants.WIKI_DEFAULT_LINK, nameCast), pageLength, viewMonthCount, pageInfoEdit, birthDate, twitter, instagram, youtube, tiktok, new Date());
        wikiCastInformation.setGenreId(genreId);

        return wikiCastInformation;
    }

    public WikiCastInformation saveWikiCastUpdate(WikiCastUpdateDto wikiCastUpdate) throws Exception {
        WikiCastInformation wikiCast = findWikiCastById(wikiCastUpdate.getId()).get();
        String genreName = getGenreText(wikiCastUpdate.getGenreId());
        wikiCast.setBirthDate(wikiCastUpdate.getBirthDate());
        wikiCast.setGenreId(wikiCastUpdate.getGenreId());
        wikiCast.setGenre(genreName);
        wikiCast.setYoutubeFollow(wikiCastUpdate.getYoutubeFollower());
        wikiCast.setTwitterFollow(wikiCastUpdate.getTwitterFollower());
        wikiCast.setInstaFollow(wikiCastUpdate.getInstagramFollowerCount());
        wikiCast.setTiktokFollow(wikiCastUpdate.getTiktokFollower());

        boolean isStartCustom = StringUtils.isNotBlank(wikiCastUpdate.getYoutubeLabel()) && String.valueOf(wikiCastUpdate.getYoutubeLabel().trim().charAt(0)).equals(CUSTOM_NAME);
        if (StringUtils.isBlank(wikiCastUpdate.getYoutubeLabel()) ||
                (
                        isStartCustom
                                && wikiCastUpdate.getYoutubeLabel().trim().length() == 1
                )
        ) {
            wikiCast.setYoutubeLabel(null);
        } else {
            wikiCast.setYoutubeLabel(isStartCustom ? wikiCastUpdate.getYoutubeLabel() : CUSTOM_NAME + wikiCastUpdate.getYoutubeLabel());
        }

        boolean isStartCustomTiktok = StringUtils.isNotBlank(wikiCastUpdate.getTiktokLabel()) && String.valueOf(wikiCastUpdate.getTiktokLabel().trim().charAt(0)).equals(CUSTOM_NAME);
        if (StringUtils.isBlank(wikiCastUpdate.getTiktokLabel()) ||
                (
                        isStartCustomTiktok
                                && wikiCastUpdate.getTiktokLabel().trim().length() == 1
                )
        ) {
            wikiCast.setTiktokLabel(null);
        } else {
            wikiCast.setTiktokLabel(isStartCustomTiktok ? wikiCastUpdate.getTiktokLabel() : CUSTOM_NAME + wikiCastUpdate.getTiktokLabel());
        }

        wikiCast.setTwitterLabel(wikiCastUpdate.getTwitterLabel());
        wikiCast.setInstaLabel(wikiCastUpdate.getInstaLabel());
        wikiCast.setTwitterLink(StringUtils.isBlank(wikiCastUpdate.getTwitterLabel()) ? null : TWITTER_DEFAULT_PAGE + wikiCastUpdate.getTwitterLabel());
        wikiCast.setInstaLink(StringUtils.isBlank(wikiCastUpdate.getInstaLabel()) ? null : INSTAGRAM_DEFAULT_PAGE + wikiCastUpdate.getInstaLabel());
        wikiCast.setYoutubeLink(StringUtils.isBlank(wikiCast.getYoutubeLabel()) ? null : YOUTUBE_DEFAULT_PAGE + wikiCast.getYoutubeLabel());
        wikiCast.setTiktokLink(StringUtils.isBlank(wikiCast.getTiktokLabel()) ? null : TIKTOK_DEFAULT_PAGE + wikiCast.getTiktokLabel());

        return wikiCastInformationRepository.save(wikiCast);
    }

    /**
     * Check castName exist and save wiki cast from cast name
     *
     * @param castName
     * @return
     * @throws Exception
     */
    public WikiCastInformation saveWikiInfo(Long wikiCastId, String castName, Long ggId, String profileCode, String sessionId) throws Exception {

        WikiCastInformation wikiCastInformation = getDataWiki(castName, ggId);
        wikiCastInformation.setSessionId(sessionId);

        if (StringUtils.isBlank(castName)) {
            wikiCastInformation.setGgId(ggId);
            wikiCastInformation.setGenreId(13L);
            wikiCastInformation.setGenre(OTHER_GENRE_TEXT);
            wikiCastInformation.setWikiLink(NO_WIKI_LINK);
            wikiCastInformation.setPageSize(null);
            wikiCastInformation.setViewPage(null);
            wikiCastInformation.setPageEdit(null);
        }

        if (Objects.nonNull(wikiCastId)) {
            wikiCastInformation.setId(wikiCastId);
        }

        return updateSns(wikiCastInformation, StringUtils.isBlank(profileCode) ? null : profileCode);

    }

    /**
     * get genre text from genreId
     *
     * @param id genreId
     * @return
     */
    public String getGenreText(long id) {

        return genreScoresRepository.findGenreLabelById(id);
    }

    /**
     * get youtube info with chanelId from google api
     *
     * @param chanelId
     * @return
     * @throws Exception
     */
    public String getYoutubeInfo(String chanelId) throws Exception {

        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> params = new HashMap<>();
        params.put("key", apiKey);
        params.put("id", chanelId);
        ResponseEntity<String> response = restTemplate.getForEntity("https://www.googleapis.com/youtube/v3/channels?part=snippet,statistics&id={id}&key={key}", String.class, params);
        if (response.getStatusCode() != HttpStatus.OK) {
            LOGGER.error("can't get youtube info");
            LOGGER.info("key" + apiKey);
            LOGGER.info("id" + chanelId);
            throw new Exception(response.getBody());
        }
        return response.getBody();
    }

    public String getChanelIdforUSerName(String userName) throws IOException {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
        String url = "https://www.googleapis.com/youtube/v3/search?part=id&maxResults=1&type=channel&q=" + userName + "&key=" + apiKey;
        HttpEntity<String> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (response.getStatusCode() == HttpStatus.OK) {
            String jsonResponse = response.getBody();
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(jsonResponse);
            String channelId = jsonNode.path("items").get(0).path("id").path("channelId").asText();
            return StringUtils.isBlank(channelId) ? null : channelId;
        } else {
            return null;
        }
    }

    private long getGenreId(String genreText, Long ggId) {

        Boolean isGroup = googleSearchCastRepository.getIsGroup(ggId);
        Long genreId = null;
        if (isGroup) {
            genreId = genreScoresRepository.findIdByGenreTextGroup(genreText);
        } else {
            genreId = genreScoresRepository.findIdByGenreText(genreText);
        }
        if (genreId == null) {
            genreId = wikiCastInformationRepository.getGenreIdByMostUsed(genreText);
            return genreId == null ? getOtherGenreId() : genreId;
        }
        return genreId;
    }

    /**
     * get other genre id
     *
     * @return
     */
    private long getOtherGenreId() {
        return genreScoresRepository.findIdByGenreText("その他");
    }

    /**
     * calculate cast rank
     *
     * @param ggId
     * @param wkId
     * @return
     */
    public String getCastRank(Long ggId, Long wkId) {
        WikiCastInformation wikiCastInformation = wikiCastInformationRepository.findById(wkId).orElse(null);
        LocalDate birthdate = new LocalDate(wikiCastInformation.getBirthDate());
        LocalDate now = new LocalDate();
        Years age = Years.yearsBetween(birthdate, now);
        Long ageScores = castScoresRepository.getAgeScores(age.getYears());
        Long ggCountScores = castScoresRepository.getGGCountScores(ggId);
        Long wikiSizeScores = castScoresRepository.getWikiSizeScores(wkId);
        Long viewWikiScores = castScoresRepository.getViewWikiScores(wkId);
        Long pageEditScores = castScoresRepository.getPageEditScores(wkId);
        Long maxFollowScores = castScoresRepository.getMaxFollowScores(wkId);
        Long genreScores = castScoresRepository.getGenreScores(wikiCastInformation.getGenreId());

        ageScores = ageScores == null ? 0 : ageScores;
        ggCountScores = ggCountScores == null ? 0 : ggCountScores;
        wikiSizeScores = wikiSizeScores == null ? 0 : wikiSizeScores;
        viewWikiScores = viewWikiScores == null ? 0 : viewWikiScores;
        pageEditScores = pageEditScores == null ? 0 : pageEditScores;
        maxFollowScores = maxFollowScores == null ? 0 : maxFollowScores;
        genreScores = genreScores == null ? 0 : genreScores;

        String rank = castScoresRepository.getCastRank(ageScores + ggCountScores + wikiSizeScores + viewWikiScores + pageEditScores + maxFollowScores + genreScores);

        if (rank == null || StringUtil.isBlank(rank)) {
            rank = "F";
        }

        return rank;
    }

    /**
     * get genre score list
     *
     * @return
     */
    public List<GenreScores> getGenreScoreList() {
        return genreScoresRepository.findAll();
    }

    /**
     * get WikiCastInformation object from id wiki cast
     *
     * @param id
     * @return
     */
    public Optional<WikiCastInformation> findWikiCastById(Long id) {
        return wikiCastInformationRepository.findById(id);
    }

    /**
     * get the cast that was searched
     *
     * @param castName
     * @return
     */
    public GoogleSearchCast getCastSearchedForAWeek(String castName) {
        return googleSearchCastRepository.getCastSearchedForAWeek(castName);
    }

    public WikiCastInformation getWikiCastByGgId(Long ggId, String sessionId) {
        return wikiCastInformationRepository.getWikiCastByGgId(ggId, sessionId);
    }

    public String getProfileCodeByWikiId(Long wikiId) {
        return wikiCastInformationRepository.getProfileCodeByWikiId(wikiId);
    }

    public CastRank getCastRankByRankName(String rankName) {
        return castScoresRepository.getInfoByRankName(rankName);
    }

    public String getSearchKeyByWikiId(Long wkId) {
        return googleSearchCastRepository.getSearchKeyByWikiId(wkId);
    }

    public SnsInfoCalculator getSnsCalculatorSnsByWikiIdAndProfileCode(Long wikiId, String profileCode) {
        if (Objects.isNull(wikiId) && StringUtils.isBlank(profileCode)) {
            return null;
        }
        return snsInfoRepository.getSnsCalculatorSnsByWikiIdAndProfileCode(wikiId, profileCode);
    }

    public SnsOperation getSnsOperation(int id) {
        return CalculatorConstains.SNS_OPERATION_LIST.get(id - 1);
    }

    public SecondaryUseSns getSecondaryUseSns(int id) {
        return CalculatorConstains.SECONDARY_USE_SNS_LIST.get(id - 1);
    }

    public NumberOfPostsOnSns getNumberOfPostsOnSns(int id) {
        return CalculatorConstains.NUMBER_OF_POSTS_ON_SNS_LIST.get(id - 1);
    }

    public ConstraintTimeUseImage getConstraintTimeUseImage(int id) {
        return CalculatorConstains.CONSTRAINT_TIME_USE_IMAGE_LIST.get(id - 1);
    }

    public MonopolisticCompetition getMonopolisticCompetition(int id) {
        return CalculatorConstains.MONOPOLIST_COMPETITION_LIST.get(id - 1);
    }

    public ScopeOfUse getScopeOfUse(int id) {
        return CalculatorConstains.SCOPE_OF_USE_LIST.get(id - 1);
    }

    public OperatingTime getOperatingTime(int id) {
        return CalculatorConstains.OPERATING_TIME_LIST.get(id - 1);
    }

    public ConstraintTime getConstraintTime(int id) {
        return CalculatorConstains.CONSTRAINT_TIME_LIST.get(id - 1);
    }

    public AmountOfTravel getAmountOfTravel(int id) {
        return CalculatorConstains.AMOUNT_OF_TRAVEL_LIST.get(id - 1);
    }

    public MediaAttraction getMediaAttraction(int id) {
        return CalculatorConstains.MEDIA_ATTRACTION_LIST.get(id - 1);
    }

    public OptionUseImagePromoteEvent getOptionUseImagePromoteEvent(int id) {
        return CalculatorConstains.OPTION_USE_IMAGE_PROMOTE_EVENT_LIST.get(id - 1);
    }

    public double getEgRate(Double percent) {
        if (Objects.isNull(percent)) {
            return 1.0;
        } else {
            if (percent < 1) {
                return CalculatorConstains.EG_RATE_LESS_THAN_ONE_PERCENT;
            } else if (percent >= 1 && percent < 2) {
                return CalculatorConstains.EG_RATE_GREAT_THAN_OR_EQUAL_TO_ONE_PERCENT;
            } else if (percent >= 2 && percent < 3) {
                return CalculatorConstains.EG_RATE_GREAT_THAN_OR_EQUAL_TO_TWO_PERCENT;
            } else {
                return CalculatorConstains.EG_RATE_GREAT_THAN_OR_EQUAL_TO_THREE_PERCENT;
            }
        }
    }

    public WikiCastInformation updateSns(WikiCastInformation wikiCastInformation, String profileCode) throws Exception {
        String youtubeLabel = null;
        Long youtubeFollowCount = null;

        String twitterLabel = null;
        Long twitterFollowCount = null;

        String instagramLabel = null;
        Long instagramFollowCount = null;

        String tiktokLabel = null;
        Long tiktokFollowCount = null;

        if (Objects.isNull(wikiCastInformation.getId())) {

            SnsInfoModel snsInfo = StringUtils.isNotBlank(profileCode) ? snsInfoRepository.getSnsInfoByProfileCode(profileCode) : null;
            Model model = modelRepository.findByProfileCode(profileCode);

            String youtubeLink = wikiCastInformation.getYoutubeLink();

            if (!StringUtil.isBlank(wikiCastInformation.getTwitterLink())) {
                twitterLabel = wikiCastInformation.getTwitterLink().replace(TWITTER_DEFAULT_PAGE, "").replace("/", "").replace("\\", "");
            }

            if (!StringUtil.isBlank(wikiCastInformation.getTiktokLink())) {
                tiktokLabel = wikiCastInformation.getTiktokLink().replace(TIKTOK_DEFAULT_PAGE, "").replace("/", "").replace("\\", "");
            }

            if (!StringUtil.isBlank(wikiCastInformation.getInstaLink())) {
                instagramLabel = wikiCastInformation.getInstaLink().replace(INSTAGRAM_DEFAULT_PAGE, "").replace("/", "").replace("\\", "");
            }
            ObjectMapper mapper = new ObjectMapper();

            if (Objects.nonNull(snsInfo)) {
                if ((StringUtils.isNoneBlank(snsInfo.getYoutubeName()) || StringUtils.isNoneBlank(youtubeLink))
                        && (isYoutubeLink(snsInfo.getYoutubeName()) || isYoutubeLink(youtubeLink))) {

                    youtubeLink = StringUtil.isBlank(youtubeLink)
                            ? snsInfo.getYoutubeName()
                            : youtubeLink;

                    String chanelId = isYoutubeName(youtubeLink)
                            ? getChanelIdforUSerName(youtubeLink.replace(YOUTUBE_DEFAULT_PAGE, ""))
                            : youtubeLink.replace(YOUTUBE_DEFAULT_CHANNEL_LINK, "");

                    String youtubeInfo = getYoutubeInfo(chanelId);

                    JsonNode responseBody = mapper.readTree(youtubeInfo);
                    if (Objects.nonNull(responseBody.get("items"))) {
                        JsonNode channelSnippet = responseBody.get("items").get(0).get("snippet");
                        JsonNode channelStatistics = responseBody.get("items").get(0).get("statistics");
                        // Check if the customUrl property exists
                        if (channelSnippet.has("customUrl")) {
                            String customUrl = channelSnippet.get("customUrl").asText();

                            // Check the value of customUrl
                            if (!customUrl.isEmpty()) {
                                LOGGER.info("Custom URL: {}", customUrl);
                                youtubeLabel = customUrl;
                            } else {
                                LOGGER.info("No custom URL found for this channel.");
                            }
                        } else {
                            LOGGER.info("No custom URL found for this channel.");
                        }

                        // Check if the subscriberCount property exists
                        if (channelStatistics.has("subscriberCount")) {
                            String subscriberCount = channelStatistics.get("subscriberCount").asText();
                            youtubeFollowCount = channelStatistics.get("subscriberCount").asLong();
                            LOGGER.info("Subscriber Count: {}", subscriberCount);
                        } else {
                            LOGGER.info("No subscriber count information found for this channel.");
                        }
                    }
                    }


                youtubeFollowCount = Objects.isNull(youtubeFollowCount)
                        ? snsInfo.getYoutubeFollower()
                        : youtubeFollowCount;

                twitterLabel = StringUtils.isBlank(wikiCastInformation.getTwitterLink())
                        ? snsInfo.getTwitterName()
                        : twitterLabel;

                twitterFollowCount = StringUtils.isBlank(wikiCastInformation.getTwitterLink())
                        ? snsInfo.getTwitterFollower()
                        : Objects.isNull(model.getTwitterFollowerCount()) ? null : ParseUtil.toLong(model.getTwitterFollowerCount());

                tiktokFollowCount = Objects.isNull(tiktokFollowCount)
                        ? snsInfo.getTiktokFollower()
                        : tiktokFollowCount;

                tiktokLabel = Objects.isNull((tiktokLabel))
                        ? snsInfo.getTiktokName()
                        : tiktokLabel;

                if (StringUtils.isBlank(wikiCastInformation.getTwitterLink()) && !StringUtils.isBlank(snsInfo.getTwitterName())) {
                    wikiCastInformation.setTwitterLink(TWITTER_DEFAULT_PAGE + snsInfo.getTwitterName());
                }

                if (StringUtils.isBlank(wikiCastInformation.getTiktokLink()) && !StringUtils.isBlank(snsInfo.getTiktokName())) {
                    wikiCastInformation.setTiktokLink(TIKTOK_DEFAULT_PAGE + snsInfo.getTiktokName());
                }

                instagramLabel = StringUtils.isBlank(wikiCastInformation.getInstaLink())
                        ? Crypto.decrypt(snsInfo.getInstagramName())
                        : instagramLabel;

                instagramFollowCount = StringUtils.isBlank(wikiCastInformation.getInstaLink())
                        ? snsInfo.getInstagramFollower()
                        : Objects.isNull(model.getInstagramFollowerCount()) ? null : ParseUtil.toLong(model.getInstagramFollowerCount());

                if (StringUtils.isBlank(wikiCastInformation.getInstaLink()) && !StringUtils.isBlank(snsInfo.getInstagramName())) {
                    wikiCastInformation.setInstaLink(INSTAGRAM_DEFAULT_PAGE + Crypto.decrypt(snsInfo.getInstagramName()));
                }

                if (Objects.isNull(wikiCastInformation.getBirthDate())) {
                    wikiCastInformation.setBirthDate(snsInfo.getBirthdate());
                }
            } else {

                if (!StringUtil.isBlank(youtubeLink) && isYoutubeLink(youtubeLink)) {
                    String chanelId = isYoutubeName(youtubeLink)
                            ? getChanelIdforUSerName(youtubeLink.replace(YOUTUBE_DEFAULT_PAGE, ""))
                            : youtubeLink.replace(YOUTUBE_DEFAULT_CHANNEL_LINK, "");
                    String youtubeInfo = getYoutubeInfo(chanelId);
                    JsonNode responseBody = mapper.readTree(youtubeInfo);
                    if (Objects.nonNull(responseBody.get("items"))) {
                        JsonNode channelSnippet = responseBody.get("items").get(0).get("snippet");
                        JsonNode channelStatistics = responseBody.get("items").get(0).get("statistics");

                        // Check if the customUrl property exists
                        if (channelSnippet.has("customUrl")) {
                            String customUrl = channelSnippet.get("customUrl").asText();

                            // Check the value of customUrl
                            if (!customUrl.isEmpty()) {
                                LOGGER.info("Custom URL: {}", customUrl);
                                youtubeLabel = customUrl;
                            } else {
                                LOGGER.info("No custom URL found for this channel.");
                            }
                        } else {
                            LOGGER.info("No custom URL found for this channel.");
                        }

                        // Check if the subscriberCount property exists
                        if (channelStatistics.has("subscriberCount")) {
                            String subscriberCount = channelStatistics.get("subscriberCount").asText();
                            youtubeFollowCount = channelStatistics.get("subscriberCount").asLong();
                            LOGGER.info("Subscriber Count: {}", subscriberCount);
                        } else {
                            LOGGER.info("No subscriber count information found for this channel.");
                        }
                    }
                    }
            }

        } else {
            youtubeLabel = wikiCastInformation.getYoutubeLabel();
            youtubeFollowCount = wikiCastInformation.getYoutubeFollow();

            twitterLabel = wikiCastInformation.getTwitterLabel();
            twitterFollowCount = wikiCastInformation.getTwitterFollow();

            tiktokLabel = wikiCastInformation.getTiktokLabel();
            tiktokFollowCount = wikiCastInformation.getTiktokFollow();

            instagramLabel = wikiCastInformation.getInstaLabel();
            instagramFollowCount = wikiCastInformation.getInstaFollow();
        }

        wikiCastInformation.setYoutubeFollow(youtubeFollowCount);
        wikiCastInformation.setTwitterFollow(twitterFollowCount);
        wikiCastInformation.setTiktokFollow(tiktokFollowCount);
        wikiCastInformation.setInstaFollow(instagramFollowCount);

        wikiCastInformation.setYoutubeLabel(youtubeLabel);
        if(StringUtils.isBlank(youtubeLabel)){
            wikiCastInformation.setYoutubeLink(null);
        }
        wikiCastInformation.setTwitterLabel(twitterLabel);
        wikiCastInformation.setTiktokLabel(tiktokLabel);
        wikiCastInformation.setInstaLabel(instagramLabel);

        wikiCastInformation.setProfileCode(profileCode);

        return wikiCastInformationRepository.save(wikiCastInformation);
    }

    public WikiConfirmResponse acceptWikiUrl(Long googleSearchCastId, String profileCode, String wikiUrl) throws Exception {
        return  new WikiConfirmResponse( saveWikiInfo(
                null,
                wikiUrl.equals(NO_WIKI_LINK)
                        ? null
                        : wikiUrl.replace(WikiConstants.JAPAN_WIKI_DEFAULT_LINK, ""),
                googleSearchCastId, profileCode, httpSession.getId() + System.currentTimeMillis()), null);
    }

    private boolean isYoutubeName(String url){
        Pattern pattern = Pattern.compile("@(\\w+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
           return true;
        }
        return false;
    }

    private boolean isYoutubeLink(String url){
        if (url.startsWith("https://www.youtube.com/channel/") || url.startsWith("https://www.youtube.com/@")) {
            return true;
        }
        return false;
    }

}

