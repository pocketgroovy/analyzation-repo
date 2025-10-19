package jp.cloudcasting.bijin.portal.controller.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jp.cloudcasting.bijin.common.entity.GoogleSearchCast;
import jp.cloudcasting.bijin.common.entity.SimulatorResult;
import jp.cloudcasting.bijin.common.entity.WikiCastInformation;
import jp.cloudcasting.bijin.common.enums.simulator.ContractRequire;
import jp.cloudcasting.bijin.common.enums.simulator.DescriptionType;
import jp.cloudcasting.bijin.common.enums.simulator.SecondaryPost;
import jp.cloudcasting.bijin.common.enums.simulator.SnsUse;
import jp.cloudcasting.bijin.common.repository.SimulatorResultRepository;
import jp.cloudcasting.bijin.portal.CalculatorConstains;
import jp.cloudcasting.bijin.portal.dto.WikiCastUpdateDto;
import jp.cloudcasting.bijin.portal.dto.calculator.sns.SnsInfoCalculator;
import jp.cloudcasting.bijin.portal.exception.JsoupHttpStatusException;
import jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money.OfferAtEvent;
import jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money.OfferUseImage;
import jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money.OfferWithInstagramOrTwitter;
import jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money.OfferWithYoutube;
import jp.cloudcasting.bijin.portal.model.calculator.object.CastRank;
import jp.cloudcasting.bijin.portal.model.calculator.request.OfferAtEventRequest;
import jp.cloudcasting.bijin.portal.model.calculator.request.OfferUseImageRequest;
import jp.cloudcasting.bijin.portal.model.calculator.request.OfferWithInstagramOrTwitterRequest;
import jp.cloudcasting.bijin.portal.model.calculator.request.OfferWithYoutubeRequest;
import jp.cloudcasting.bijin.portal.model.calculator.response.*;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.calculator.WikiCastInformationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.HttpStatusException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import jp.cloudcasting.bijin.portal.Constants.User.Role;


@RestController
@RequestMapping("calculator/api")
@Transactional(readOnly = true)
@Slf4j
public class BijinCalcuatorRestController {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
    }

    private final String WIKI_DOMAIN = "ja.wikipedia.org";

    private final String NO_WIKI_LINK = "99";

    @Autowired
    WikiCastInformationService wikiCastInformationService;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    SimulatorResultRepository simulatorResultRepository;

    @GetMapping("/is-login")
    public boolean isLoginCalculatorPage(HttpServletRequest request) {

        boolean isLogin = request.isUserInRole(Role.ADMIN) || request.isUserInRole(Role.MANAGE_ADMIN) || request.isUserInRole(Role.SUPER_ADMIN);

        return isLogin;
    }

    /**
     * get the cast's wiki link. Use in 1st and 2nd screen
     *
     * @param castName name of cast
     * @return DataOfCalculationKeywordDto
     * @throws Exception
     */
    @Transactional(readOnly = false)
    @PostMapping(value = "/wiki/search")
    public CalculatorKeywordResponse getSearchModelsPage(
            @RequestParam String castName,
            @RequestParam boolean isGroup
    ) throws Exception {
        CalculatorKeywordResponse data = null;
        String profileCodeMatchesKeyword = databaseService.getProfileCodeByCastName(castName);
        GoogleSearchCast castSearchedForAWeek = wikiCastInformationService.getCastSearchedForAWeek(castName);
        if (Objects.nonNull(castName)) {
            if (Objects.isNull(castSearchedForAWeek)) {
                String response = wikiCastInformationService.getJsonSearchData(castName);
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response);
                JsonNode items = root.path("items");
                String wikiLink = "";
                for (int i = 0; i < items.size(); i++) {
                    if (WIKI_DOMAIN.equals(items.get(i).get("displayLink").asText())) {
                        wikiLink = items.get(i).get("link").asText();
                        break;
                    }
                }
                JsonNode info = root.path("searchInformation").get("totalResults");

                String wikiLinkSearched = StringUtils.isBlank(wikiLink)
                        ? NO_WIKI_LINK
                        : URLDecoder.decode(wikiLink, StandardCharsets.UTF_8.name());

                GoogleSearchCast googleSearchCast = new GoogleSearchCast(castName, wikiLinkSearched, info.asLong(), isGroup);
                googleSearchCast = wikiCastInformationService.saveGoogleDataSearch(googleSearchCast);

                data = new CalculatorKeywordResponse(googleSearchCast.getId(), googleSearchCast.getSearchKey(), googleSearchCast.getWikiLink(), profileCodeMatchesKeyword);
            } else {
                data = new CalculatorKeywordResponse(castSearchedForAWeek.getId(), castSearchedForAWeek.getSearchKey(), castSearchedForAWeek.getWikiLink(), profileCodeMatchesKeyword);
            }
        }

        return data;
    }

    /**
     * If the wiki link is displayed correctly then accept. Use in 3rd screen
     *
     * @param googleSearchCastId
     * @return
     */
    @Transactional(readOnly = false)
    @PostMapping(value = "/wiki/accept")
    public WikiConfirmResponse acceptWikiUrl(@RequestParam("googleSearchCastId") Long googleSearchCastId,
                                             @RequestParam("wikiUrl") String wikiUrl,
                                             @RequestParam(value = "profileCode", required = false) String profileCode) throws Exception {

        try {
            // check cast searched in a week
             return wikiCastInformationService.acceptWikiUrl(googleSearchCastId, profileCode, wikiUrl);
        } catch (HttpStatusException e) {
            throw new JsoupHttpStatusException("Jsoup can't connect wiki link");
        } catch (Exception ex) {
            throw new Exception("Something is wrong");
        }

    }

    /**
     * Get genre score list
     *
     * @return
     */
    @GetMapping(value = "/genre-score/list")
    public Map<String, Object> getGenreScoreList() {
        Map<String, Object> result = new HashMap<>();
        result.put("genreScoreList", wikiCastInformationService.getGenreScoreList());
        return result;
    }

    /**
     * If the information displayed is not correct, it will be updated again. Use in 6th screen
     *
     * @param wikiCastUpdate
     */
    @Transactional(readOnly = false)
    @PostMapping(value = "/wiki/cast-update")
    public WikiConfirmResponse updateWikiCast(@RequestBody WikiCastUpdateDto wikiCastUpdate) throws Exception {
        String searchKey = wikiCastInformationService.getSearchKeyByWikiId(wikiCastUpdate.getId());
        WikiConfirmResponse response = new WikiConfirmResponse(wikiCastInformationService.saveWikiCastUpdate(wikiCastUpdate), searchKey);
        return response;
    }

    /**
     * get the wiki link of the cast you just searched
     *
     * @param id
     * @param searchKey
     * @return
     */
    @GetMapping(value = "/wiki/getlink")
    public Map<String, Object> getWikiLink(@RequestParam("id") Long id) {
        Map<String, Object> result = new HashMap<>();
        String wikiUrl = wikiCastInformationService.getWikiLink(id);
        result.put("wikiUrl", wikiUrl);
        return result;
    }

    /**
     * calculate the rank for cast
     *
     * @param ggId
     * @param wkId
     * @return
     */
    @GetMapping(value = "/cast/rank")
    public CalculatorRankResponse calculatorRank(@RequestParam("ggId") Long ggId, @RequestParam("wkId") Long wkId) {

        CalculatorRankResponse response;

        boolean existsYoutube = false;
        boolean existsTwitter = false;
        boolean existsInstagram = false;
        boolean existsTiktok = false;
        boolean existsYoutubeAvgPlayCount = false;
        Double youtubeAvgPlayCount = null;

        String profileCode = wikiCastInformationService.getProfileCodeByWikiId(wkId);
        if (!StringUtils.isBlank(profileCode)) {
            SnsInfoCalculator snsInfo = wikiCastInformationService.getSnsCalculatorSnsByWikiIdAndProfileCode(wkId, profileCode);
            if (Objects.nonNull(snsInfo)) {
                if (Objects.nonNull(snsInfo.getInstagramFollower()) && snsInfo.getInstagramFollower() != 0) {
                    existsInstagram = true;
                }

                if (Objects.nonNull(snsInfo.getYoutubeFollower()) && snsInfo.getYoutubeFollower() != 0) {
                    existsYoutube = true;
                }

                if (Objects.nonNull(snsInfo.getTwitterFollower()) && snsInfo.getTwitterFollower() != 0) {
                    existsTwitter = true;
                }

                if (Objects.nonNull(snsInfo.getTiktokFollower()) && snsInfo.getTiktokFollower() != 0) {
                    existsTiktok = true;
                }

                if (Objects.nonNull(snsInfo.getYoutubeAvgPlayCount())) {
                    existsYoutubeAvgPlayCount = true;
                    youtubeAvgPlayCount = snsInfo.getYoutubeAvgPlayCount();
                }
            }
            profileCode = profileCode.trim();
        } else {
            Optional<WikiCastInformation> wikiCastInformation = wikiCastInformationService.findWikiCastById(wkId);
            if (wikiCastInformation.isPresent()) {
                if (Objects.nonNull(wikiCastInformation.get().getInstaFollow()) && wikiCastInformation.get().getInstaFollow() != 0) {
                    existsInstagram = true;
                }

                if (Objects.nonNull(wikiCastInformation.get().getYoutubeFollow()) && wikiCastInformation.get().getYoutubeFollow() != 0) {
                    existsYoutube = true;
                }

                if (Objects.nonNull(wikiCastInformation.get().getTwitterFollow()) && wikiCastInformation.get().getTwitterFollow() != 0) {
                    existsTwitter = true;
                }

                if (Objects.nonNull(wikiCastInformation.get().getTiktokFollow()) && wikiCastInformation.get().getTiktokFollow() != 0) {
                    existsTiktok = true;
                }
            }
            profileCode = null;
        }
        response = new CalculatorRankResponse(ggId, wkId, profileCode, existsYoutube, existsTwitter, existsInstagram, existsTiktok, existsYoutubeAvgPlayCount, youtubeAvgPlayCount);
        return response;
    }

    @GetMapping("/remuneration/offer-event")
    @Transactional(readOnly = false)
    public OfferAtEventResponse calculatorRemunerationOfferAtEvent(
            @Valid OfferAtEventRequest request) {

        String rankName = wikiCastInformationService.getCastRank(request.getGgId(), request.getWkId());
        CastRank castRank = wikiCastInformationService.getCastRankByRankName(rankName);

        int estimatedSalaryBelow = castRank.getEstimatedSalaryBelow();
        int estimatedSalaryAbove = castRank.getEstimatedSalaryAbove();
        int travelExpenseFactor = castRank.getTravelExpense();
        double constraintTimeFactor = wikiCastInformationService.getConstraintTime(request.getConstraintTimeId()).getValue();
        int amountOfTravelExpense = request.getPlaceOfEventId() == 2
                ? (int) wikiCastInformationService.getAmountOfTravel(request.getAmountOfTravelId()).getValue()
                : 0;
        double mediaAttractionFactor = wikiCastInformationService.getMediaAttraction(request.getMediaAttractionId()).getValue();
        boolean isUseImage = wikiCastInformationService.getOptionUseImagePromoteEvent(request.getOptionUseImageId()).isChoose();
        double useImageToPromoteEventFactor = isUseImage ? castRank.getUseImageToPromoteEvent() : 0;

        OfferAtEvent offer = new OfferAtEvent(estimatedSalaryBelow, estimatedSalaryAbove, constraintTimeFactor,
                travelExpenseFactor, amountOfTravelExpense, mediaAttractionFactor, useImageToPromoteEventFactor);

        Integer salaryBelow = offer.calculateRemunerationBelow().intValue();
        Integer salaryAbove = offer.calculateRemunerationAbove().intValue();
        String constraintTimeName = wikiCastInformationService.getConstraintTime(request.getConstraintTimeId()).getName();
        String mediaAttractionName = wikiCastInformationService.getMediaAttraction(request.getMediaAttractionId()).getName();
        String useImageToPromoteEventName = wikiCastInformationService.getOptionUseImagePromoteEvent(request.getOptionUseImageId()).getName();

        OfferAtEventResponse response = new OfferAtEventResponse(salaryBelow, salaryAbove, constraintTimeName,
                travelExpenseFactor, mediaAttractionName, useImageToPromoteEventName);

        SimulatorResult simulatorResult = new SimulatorResult();
        WikiCastInformation wikiCastInformation = wikiCastInformationService.findWikiCastById(request.getWkId()).get();
        simulatorResult.setWikiCastInformationId(wikiCastInformation.getId());
        simulatorResult.setJobDescriptionType(DescriptionType.OFFER_EVENT.getNumberDescriptionType());
        simulatorResult.setConstraintTimeId(request.getConstraintTimeId());
        simulatorResult.setPlaceOfEventId(request.getPlaceOfEventId());
        simulatorResult.setMediaAttractionId(request.getMediaAttractionId());
        simulatorResult.setOptionUseImageId(request.getOptionUseImageId());
        simulatorResult.setSalaryMin(salaryBelow);
        simulatorResult.setSalaryMax(salaryAbove);
        simulatorResult.setRank(rankName);
        simulatorResultRepository.save(simulatorResult);
        return response;
    }

    @GetMapping("/remuneration/offer-image")
    @Transactional(readOnly = false)
    public OfferUseImageResponse calculatorRemunerationOfferUseImage(
            @Valid OfferUseImageRequest request) {

        String rankName = wikiCastInformationService.getCastRank(request.getGgId(), request.getWkId());
        CastRank castRank = wikiCastInformationService.getCastRankByRankName(rankName);

        int estimatedSalaryBelow = castRank.getEstimatedSalaryBelow();
        int estimatedSalaryAbove = castRank.getEstimatedSalaryAbove();
        double constraintTimeUseImageFactor = wikiCastInformationService.getConstraintTimeUseImage(request.getConstraintTimeUseImageId()).getValue();
        double monopolisticCompetitionFactor = wikiCastInformationService.getMonopolisticCompetition(request.getMonopolisticCompetitionId()).getValue();
        double scopeOfUseFactor = wikiCastInformationService.getScopeOfUse(request.getScopeOfUseId()).getValue();
        double operatingTimeFactor = wikiCastInformationService.getOperatingTime(request.getOperatingTimeId()).getValue();

        OfferUseImage offer = new OfferUseImage(estimatedSalaryBelow, estimatedSalaryAbove, constraintTimeUseImageFactor,
                monopolisticCompetitionFactor, scopeOfUseFactor, operatingTimeFactor);

        Integer salaryBelow = offer.calculateRemunerationBelow().intValue();
        Integer salaryAbove = offer.calculateRemunerationAbove().intValue();
        String constraintTimeUseImageName = wikiCastInformationService.getConstraintTimeUseImage(request.getConstraintTimeUseImageId()).getName();
        String operatingTimeName = wikiCastInformationService.getOperatingTime(request.getOperatingTimeId()).getName();
        String scopeOfUseName = wikiCastInformationService.getScopeOfUse(request.getScopeOfUseId()).getName();
        String monopolisticCompetitionName = wikiCastInformationService.getMonopolisticCompetition(request.getMonopolisticCompetitionId()).getName();

        OfferUseImageResponse response = new OfferUseImageResponse(salaryBelow, salaryAbove, constraintTimeUseImageName,
                request.getOperatingTimeId(), operatingTimeName, scopeOfUseName, monopolisticCompetitionName);

        SimulatorResult simulatorResult = new SimulatorResult();

        WikiCastInformation wikiCastInformation = wikiCastInformationService.findWikiCastById(request.getWkId()).get();

        simulatorResult.setWikiCastInformationId(wikiCastInformation.getId());
        simulatorResult.setJobDescriptionType(DescriptionType.OFFER_IMAGE.getNumberDescriptionType());
        simulatorResult.setConstraintTimeUseImageId(request.getConstraintTimeUseImageId());
        simulatorResult.setOperatingTimeId(request.getOperatingTimeId());
        simulatorResult.setScopeOfUseId(request.getScopeOfUseId());

        if (!operatingTimeName.isEmpty()) {
            simulatorResult.setContractRequires(ContractRequire.getRankNumber(operatingTimeName));
        }

        simulatorResult.setMonopolisticCompetitionId(request.getMonopolisticCompetitionId());
        simulatorResult.setSalaryMin(salaryBelow);
        simulatorResult.setSalaryMax(salaryAbove);
        simulatorResult.setRank(rankName);
        simulatorResultRepository.save(simulatorResult);
        return response;
    }

    @GetMapping("/remuneration/offer-with-instagram-or-twitter")
    @Transactional(readOnly = false)
    public OfferPromoteSnsResponse calculatorRemunerationOfferWithInstagramOrTwitter(
            @Valid OfferWithInstagramOrTwitterRequest request) {

        String rankName = wikiCastInformationService.getCastRank(request.getGgId(), request.getWkId());
        CastRank castRank = wikiCastInformationService.getCastRankByRankName(rankName);

        double latestEgFactor = 0;
        long followerSns = 0;
        double followerFactor = castRank.getFollower();
        double snsOperationFactor = wikiCastInformationService.getSnsOperation(request.getSnsOperationId()).getValue();
        double secondaryUseSnsFactor = request.getSecondaryUseSnsId() == 0 ? 0 : wikiCastInformationService.getSecondaryUseSns(request.getSecondaryUseSnsId()).getValue();
        double numberOfPostsOnSnsFactor = wikiCastInformationService.getNumberOfPostsOnSns(request.getNumberOfPostsOnSnsId()).getValue();

        if (StringUtils.isBlank(request.getProfileCode())) {
            Optional<WikiCastInformation> wikiCastInformation = wikiCastInformationService.findWikiCastById(request.getWkId());

            if (wikiCastInformation.isPresent()) {
                if (request.isExistsInstagram()) {
                    followerSns = wikiCastInformation.get().getInstaFollow();
                } else if (request.isExistsTwitter()) {
                    followerSns = wikiCastInformation.get().getTwitterFollow();
                } else if (request.isExistsTiktok()) {
                    followerSns = wikiCastInformation.get().getTiktokFollow();
                }

                latestEgFactor = 1.0;
            }
        } else {
            SnsInfoCalculator snsInfo = wikiCastInformationService.getSnsCalculatorSnsByWikiIdAndProfileCode(request.getWkId(), request.getProfileCode());

            if (request.isExistsInstagram()) {
                followerSns = snsInfo.getInstagramFollower();
            } else if (request.isExistsTwitter()) {
                followerSns = snsInfo.getTwitterFollower();
            } else if (request.isExistsTiktok()) {
                followerSns = snsInfo.getTiktokFollower();
            }

            if (request.isExistsInstagram()) {
                latestEgFactor = wikiCastInformationService.getEgRate(snsInfo.getInstagramEngRate());
            } else if (request.isExistsTwitter()) {
                latestEgFactor = wikiCastInformationService.getEgRate(snsInfo.getTwitterEngRate());
            } else if (request.isExistsTiktok()) {
                latestEgFactor = wikiCastInformationService.getEgRate(snsInfo.getTiktokEngRate());
            }
        }

        OfferWithInstagramOrTwitter offer = new OfferWithInstagramOrTwitter(followerSns, followerFactor, latestEgFactor,
                snsOperationFactor, secondaryUseSnsFactor, numberOfPostsOnSnsFactor);

        Integer salaryBelow = offer.calculateRemunerationBelow().intValue();
        Integer salaryAbove = offer.calculateRemunerationAbove().intValue();
        String snsOperationName = wikiCastInformationService.getSnsOperation(request.getSnsOperationId()).getName();
        String secondaryUseSnsName = request.getSecondaryUseSnsId() == 0 ? null : wikiCastInformationService.getSecondaryUseSns(request.getSecondaryUseSnsId()).getName();
        String numberOfPostsOnSnsName = wikiCastInformationService.getNumberOfPostsOnSns(request.getNumberOfPostsOnSnsId()).getName();


        OfferPromoteSnsResponse response = new OfferPromoteSnsResponse(salaryBelow, salaryAbove, snsOperationName,
                numberOfPostsOnSnsName, request.getSecondaryUseSnsId(), secondaryUseSnsName);

        SimulatorResult simulatorResult = new SimulatorResult();

        WikiCastInformation wikiCastInformation = wikiCastInformationService.findWikiCastById(request.getWkId()).get();
        simulatorResult.setWikiCastInformationId(wikiCastInformation.getId());
        simulatorResult.setJobDescriptionType(DescriptionType.SNS.getNumberDescriptionType());

        if (request.isExistsInstagram()) {
            simulatorResult.setMediaPost(SnsUse.INSTAGRAM.getNumberSnsUse());
        } else if (request.isExistsTwitter()) {
            simulatorResult.setMediaPost(SnsUse.Twitter.getNumberSnsUse());
        } else if (request.isExistsTiktok()) {
            simulatorResult.setMediaPost(SnsUse.TIKTOK.getNumberSnsUse());
        }

        simulatorResult.setSnsOperationId(request.getSnsOperationId());
        simulatorResult.setNumberOfPostsOnSnsId(request.getNumberOfPostsOnSnsId());
        if (request.getSecondaryUseSnsId() == 0) {
            simulatorResult.setSecondaryUseSnsId(SecondaryPost.NOT_USE_SECONDARY_POST.getStatusNumber());
        } else {
            simulatorResult.setSecondaryUseSnsId(SecondaryPost.USE_SECONDARY_POST.getStatusNumber());
        }
        simulatorResult.setUseSecondaryPost(request.getSecondaryUseSnsId());
        simulatorResult.setSalaryMin(salaryBelow);
        simulatorResult.setSalaryMax(salaryAbove);
        simulatorResult.setRank(rankName);
        simulatorResultRepository.save(simulatorResult);

        return response;
    }

    @GetMapping("/remuneration/offer-with-youtube")
    @Transactional(readOnly = false)
    public OfferPromoteSnsResponse calculatorRemunerationOfferWithYoutube(
            @Valid OfferWithYoutubeRequest request) {

        String rankName = wikiCastInformationService.getCastRank(request.getGgId(), request.getWkId());
        CastRank castRank = wikiCastInformationService.getCastRankByRankName(rankName);
        Optional<WikiCastInformation> wikiCastInformation = wikiCastInformationService.findWikiCastById(request.getWkId());

        double followerRankFactor = castRank.getFollower();
        double snsOperationFactor = wikiCastInformationService.getSnsOperation(request.getSnsOperationId()).getValue();
        double secondaryUseSnsFactor = request.getSecondaryUseSnsId() == 0 ? 0 : wikiCastInformationService.getSecondaryUseSns(request.getSecondaryUseSnsId()).getValue();
        double numberOfPostsOnSnsFactor = wikiCastInformationService.getNumberOfPostsOnSns(request.getNumberOfPostsOnSnsId()).getValue();
        double youtubeAvgPlayCount;
        long followerSns = 0;

        if (wikiCastInformation.isPresent()) {
            followerSns = wikiCastInformation.get().getYoutubeFollow();
        }

        if (StringUtils.isBlank(request.getProfileCode())) {
            youtubeAvgPlayCount = request.getYoutubeAvgPlayCountInput();
        } else {
            SnsInfoCalculator snsInfo = wikiCastInformationService.getSnsCalculatorSnsByWikiIdAndProfileCode(request.getWkId(), request.getProfileCode());
            youtubeAvgPlayCount = Objects.isNull(request.getYoutubeAvgPlayCountInput()) ? snsInfo.getYoutubeAvgPlayCount() : request.getYoutubeAvgPlayCountInput();
        }

        OfferWithYoutube offer = new OfferWithYoutube(youtubeAvgPlayCount, followerSns, followerRankFactor, snsOperationFactor,
                secondaryUseSnsFactor, numberOfPostsOnSnsFactor);

        Integer salaryBelow = offer.calculateRemunerationBelow().intValue();
        Integer salaryAbove = offer.calculateRemunerationAbove().intValue();
        String snsOperationName = wikiCastInformationService.getSnsOperation(request.getSnsOperationId()).getName();
        String secondaryUseSnsName = request.getSecondaryUseSnsId() == 0 ? null : wikiCastInformationService.getSecondaryUseSns(request.getSecondaryUseSnsId()).getName();
        String numberOfPostsOnSnsName = wikiCastInformationService.getNumberOfPostsOnSns(request.getNumberOfPostsOnSnsId()).getName();


        OfferPromoteSnsResponse response = new OfferPromoteSnsResponse(salaryBelow, salaryAbove, snsOperationName,
                numberOfPostsOnSnsName, request.getSecondaryUseSnsId(), secondaryUseSnsName);

        //Save simulation on youtobe
        SimulatorResult simulatorResult = new SimulatorResult();
        simulatorResult.setWikiCastInformationId(wikiCastInformation.get().getId());
        simulatorResult.setJobDescriptionType(DescriptionType.SNS.getNumberDescriptionType());
        simulatorResult.setMediaPost(SnsUse.YOUTUBE.getNumberSnsUse());
        simulatorResult.setSnsOperationId(request.getSnsOperationId());
        simulatorResult.setNumberOfPostsOnSnsId(request.getNumberOfPostsOnSnsId());
        simulatorResult.setSecondaryUseSnsId(request.getSecondaryUseSnsId());

        if (request.getSecondaryUseSnsId() == 0) {
            simulatorResult.setSecondaryUseSnsId(SecondaryPost.NOT_USE_SECONDARY_POST.getStatusNumber());
        } else  {
            simulatorResult.setSecondaryUseSnsId(SecondaryPost.USE_SECONDARY_POST.getStatusNumber());
        }
        simulatorResult.setUseSecondaryPost(request.getSecondaryUseSnsId());
        simulatorResult.setViewYoutube(request.getYoutubeAvgPlayCountInput());
        simulatorResult.setSalaryMin(salaryBelow);
        simulatorResult.setSalaryMax(salaryAbove);
        simulatorResult.setRank(rankName);
        simulatorResultRepository.save(simulatorResult);

        return response;
    }

    @GetMapping("/constain/constraint-time")
    public List<CalculatorComponentsResponse> getConstraintTime() {
        return CalculatorConstains.CONSTRAINT_TIME_LIST
                .stream()
                .map(constraintTime -> new CalculatorComponentsResponse(constraintTime.getId(), constraintTime.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/media-attraction")
    public List<CalculatorComponentsResponse> getMediaAttraction() {
        return CalculatorConstains.MEDIA_ATTRACTION_LIST
                .stream()
                .map(mediaAttraction -> new CalculatorComponentsResponse(mediaAttraction.getId(), mediaAttraction.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/constraint-time-use-image")
    public List<CalculatorComponentsResponse> getConstraintTimeUseImage() {
        return CalculatorConstains.CONSTRAINT_TIME_USE_IMAGE_LIST
                .stream()
                .map(constraintTimeUseImage -> new CalculatorComponentsResponse(constraintTimeUseImage.getId(), constraintTimeUseImage.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/monopolistic-competition")
    public List<CalculatorComponentsResponse> getMonopolisticCompetition() {
        return CalculatorConstains.MONOPOLIST_COMPETITION_LIST
                .stream()
                .map(monopolisticCompetition -> new CalculatorComponentsResponse(monopolisticCompetition.getId(), monopolisticCompetition.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/scope-of-use")
    public List<CalculatorComponentsResponse> getScopeOfUse() {
        return CalculatorConstains.SCOPE_OF_USE_LIST
                .stream()
                .map(scopeOfUse -> new CalculatorComponentsResponse(scopeOfUse.getId(), scopeOfUse.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/operating-time")
    public List<CalculatorComponentsResponse> getOperatingTime() {
        return CalculatorConstains.OPERATING_TIME_LIST
                .stream()
                .map(operatingTime -> new CalculatorComponentsResponse(operatingTime.getId(), operatingTime.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/sns-operation")
    public List<CalculatorComponentsResponse> getSnsOperation() {
        return CalculatorConstains.SNS_OPERATION_LIST
                .stream()
                .map(snsOperation -> new CalculatorComponentsResponse(snsOperation.getId(), snsOperation.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/number-of-posts-on-sns")
    public List<CalculatorComponentsResponse> getNumberOfPostsOnSns() {
        return CalculatorConstains.NUMBER_OF_POSTS_ON_SNS_LIST
                .stream()
                .map(number -> new CalculatorComponentsResponse(number.getId(), number.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/secondary-use-sns")
    public List<CalculatorComponentsResponse> getSecondaryUseSns() {
        return CalculatorConstains.SECONDARY_USE_SNS_LIST
                .stream()
                .map(secondaryUseSns -> new CalculatorComponentsResponse(secondaryUseSns.getId(), secondaryUseSns.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/option-use-image-promote-event")
    public List<CalculatorComponentsResponse> getChooseUseImagePromoteEvent() {
        return CalculatorConstains.OPTION_USE_IMAGE_PROMOTE_EVENT_LIST
                .stream()
                .map(option -> new CalculatorComponentsResponse(option.getId(), option.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constain/amount-of-travel-list")
    public List<CalculatorComponentsResponse> getAmountOfTravelList() {
        return CalculatorConstains.AMOUNT_OF_TRAVEL_LIST
                .stream()
                .map(option -> new CalculatorComponentsResponse(option.getId(), option.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/constant/place-of-event")
    public List<CalculatorComponentsResponse> getPlaceOfEvent() {
        return CalculatorConstains.PLACE_OF_EVENT_LIST
                .stream()
                .map(option -> new CalculatorComponentsResponse(option.getId(), option.getName()))
                .collect(Collectors.toList());
    }
}
