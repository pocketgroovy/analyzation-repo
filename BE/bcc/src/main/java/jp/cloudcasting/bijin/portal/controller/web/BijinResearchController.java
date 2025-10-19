package jp.cloudcasting.bijin.portal.controller.web;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

import org.springframework.http.HttpMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestTemplate;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.research.*;
import jp.cloudcasting.bijin.portal.helper.CastHelper;
import jp.cloudcasting.bijin.portal.helper.JsonObjectHelper;
import jp.cloudcasting.bijin.portal.helper.WebAnalyticsHelper;

/**
 * 特集画面 コントローラ
 */
@Controller
@RequestMapping("research")
@Transactional(readOnly = true)
public class BijinResearchController extends UserTypeController {

    @Autowired
    JsonObjectHelper jsonObjectHelper;

    @Autowired
    WebAnalyticsHelper webAnalyticsHelper;

    public BijinResearchController() {
        super("research");
    }

    @RequestMapping(value = "/{uuid}", method = RequestMethod.GET)
    public String researchTalentPage(@PathVariable String uuid, Model model) {

        // check client
        boolean isClient = false;
        final String userRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().toString();
        if (userRole.matches(".*" + Constants.User.Role.CLIENT + ".*")) {
            isClient = true;
        }

        // get talent summary
        TalentSummary talentSummary = webAnalyticsHelper.getTalentSummaryByUUId(uuid);
        model.addAttribute("talentSummary", talentSummary);

        // extract TalntID from talent summary
        String talentId = String.valueOf(talentSummary.getTalent_id());

        // get wikipedia
        boolean hasWikipedia = false;
        boolean hasWikipediaPv = false;
        try {
            Wikipedia wikipedia = webAnalyticsHelper.getWikipediaByTalentId(talentId);
            if (Objects.nonNull(wikipedia)) {

                // check wikipedia
                if (Objects.nonNull(wikipedia.getBody()) && wikipedia.getBody() != "") {
                    hasWikipedia = true;
                }

                // check wikipedia PV
                if (wikipedia.getPage_view() > 0) {
                    hasWikipediaPv = true;
                }
                model.addAttribute("wikipedia", wikipedia);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        model.addAttribute("hasWikipedia", hasWikipedia);
        model.addAttribute("hasWikipediaPv", hasWikipediaPv);

        // get yahoo
        boolean hasYahoo = false;
        try {
            List<Yahoo> yahoo = webAnalyticsHelper.getYahoosByTalentId(talentId);
            if (Objects.nonNull(yahoo)) {
                hasYahoo = true;
                model.addAttribute("yahoo", yahoo);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        model.addAttribute("hasYahoo", hasYahoo);

        // Instagramのネガポジ・男女比の取得ができたか
        boolean hasInstagramNegaposi = false;
        boolean hasInstagramGenderRatio = false;
        model.addAttribute("hasInstagramNegaposi", hasInstagramNegaposi);
        model.addAttribute("hasInstagramGenderRatio", hasInstagramGenderRatio);

        // Twitterのネガポジ・男女比の取得ができたか
        boolean hasTwitterNegaposi = false;
        boolean hasTwitterGenderRatio = false;
        model.addAttribute("hasTwitterNegaposi", hasTwitterNegaposi);
        model.addAttribute("hasTwitterGenderRatio", hasTwitterGenderRatio);

        if (isClient) {

            // check Error
            boolean hasError = false;

            // Twitter
            boolean hasTwitter = false;
            try {
                if (talentSummary.getTwitter_id() != null && !talentSummary.getTwitter_id().equals("")) {
                    hasTwitter = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
                hasError = true;
            }

            // Twitterフラグ
            model.addAttribute("hasTwitter", hasTwitter);

            // Instagram
            boolean hasInstagram = false;
            try {
                if (talentSummary.getInstagram_id() != null && !talentSummary.getInstagram_id().equals("")) {
                    hasInstagram = true;
                }

            } catch (Exception e) {
                hasError = true;
            }

            // Instagramフラグ
            model.addAttribute("hasInstagram", hasInstagram);

            // エラー有無判断
            model.addAttribute("hasError", hasError);
        }

        // background-image
        Random rand = new Random();
        int randomInt = rand.nextInt(6);
        model.addAttribute("bgImageIndex", randomInt + 2);

        // auth
        model.addAttribute("isClient", isClient);

        return "research/talent";
    }
}