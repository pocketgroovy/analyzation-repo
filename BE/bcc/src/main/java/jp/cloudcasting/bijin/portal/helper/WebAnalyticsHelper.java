package jp.cloudcasting.bijin.portal.helper;

import java.util.List;

import jp.cloudcasting.bijin.portal.dto.research.*;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;


@Component
public class WebAnalyticsHelper {

    public static final String host = "http://35.187.204.44";
    public static final long offsetUserId = 5000000;

    /**
     * CloudCastingのuser.idからTalentを取得する
     *
     * @param userId
     * @return
     */
    public Talent getTalentByUserId(long userId) {
        String talentId = this.toTalentIdFromUserId(userId);
        return requestTalentByTalentId(talentId);
    }

    /**
     * get summary of talent by User ID.
     *
     * @param userId
     * @return
     */
    public TalentSummary getTalentSummaryByUserId(long userId) {
        String talentId = this.toTalentIdFromUserId(userId);
        return requestTalentSummaryByTalentId(talentId);
    }

    public Talent postTalent(Talent talent) {

        String uri = WebAnalyticsHelper.host + "/api/talent/";

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Talent> entity = restTemplate.postForEntity(uri, talent, Talent.class);
        //ResponseEntity<Talent> entity = restTemplate.postForEntity(uri, talent, String.class);

        return entity.getBody();
    }

    /**
     * UUIDからTalentSummaryを取得する
     *
     * @param uuId
     * @return
     */
    public TalentSummary getTalentSummaryByUUId(String uuId) {
        return requestTalentSummaryByUUId(uuId);
    }

    /**
     * TalentIDからWikipediaを取得する
     *
     * @param talentId
     * @return
     */
    public Wikipedia getWikipediaByTalentId(String talentId) {
        return this.requestWikipediaByTalentId(talentId);
    }

    /**
     * TalentIDからYahooのリストを取得する
     *
     * @param talentId
     * @return
     */
    public List<Yahoo> getYahoosByTalentId(String talentId) {
        return this.requestYahooByTalentId(talentId);
    }

    public Twitter getLatestTwitterByTalentId(String talentId) {
        return this.requestLatestTwitterByTalentId(talentId);
    }

    /**
     * TalentIDからTwitterのDailyサマリーを取得する
     *
     * @param talentId
     * @return
     */
    public List<TwitterDailySummary> getTwitterDailySummaryById(String talentId) {
        return this.requestTwitterDailySummary(talentId);
    }

    /**
     * twitter follower daily by talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Twitter> getTwitterFollowerListDailyById(String talentId) {
        return this.requestTwitterFollowerDaily(talentId);
    }

    /**
     * twitter follower weekly by talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Twitter> getTwitterFollowerListWeeklyById(String talentId) {
        return this.requestTwitterFollowerWeekly(talentId);
    }

    /**
     * twitter follower monthly by talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Twitter> getTwitterFollowerListMonthlyById(String talentId) {
        return this.requestTwitterFollowerMonthly(talentId);
    }

    /**
     * get a list of engagement of twitter daily by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<TwitterEngagement> getTwitterEngagementListDailyById(String talentId) {
        return this.requestTwitterEngagementListDaily(talentId);
    }

    public List<TwitterEngagement> getTwitterEngagementListWeeklyById(String talentId) {
        return this.requestTwitterEngagementListWeekly(talentId);
    }

    public List<TwitterEngagement> getTwitterEngagementListMonthlyById(String talentId) {
        return this.requestTwitterEngagementListMonthly(talentId);
    }

    /**
     * get summary of instagram daily by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<InstagramSummary> getInstagramDailySummaryById(String talentId) {
        return this.requestInstagramDailySummary(talentId);
    }

    /**
     * get a list of follower of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> getInstagramFollowerListDailyById(String talentId) {
        return this.requestInstagramFollowerListDaily(talentId);
    }

    /**
     * get a list of follower of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> getInstagramFollowerListWeeklyById(String talentId) {
        return this.requestInstagramFollowerListWeekly(talentId);
    }

    /**
     * get a list of follower of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> getInstagramFollowerListMonthlyById(String talentId) {
        return this.requestInstagramFollowerListMonthly(talentId);
    }

    /**
     * get a list of engagement of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> getInstagramEngagementListDailyById(String talentId) {
        return this.requestInstagramEngagementListDaily(talentId);
    }

    /**
     * get a list of engagement of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> getInstagramEngagementListWeeklyById(String talentId) {
        return this.requestInstagramEngagementListWeekly(talentId);
    }

    /**
     * get a list of engagement of instagram by Talent ID.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> getInstagramEngagementListMonthlyById(String talentId) {
        return this.requestInstagramEngagementListMonthly(talentId);
    }

    /**
     * Talentを取得するため、APIサーバーに問い合わせ
     *
     * @param talentId
     * @return
     */
    public Talent requestTalentByTalentId(String talentId) {

        String talentApiUrl = WebAnalyticsHelper.host + "/api/talent/" + talentId;

        RestTemplate talentRt = new RestTemplate();
        ResponseEntity<Talent> talentResponse = talentRt.exchange(talentApiUrl, HttpMethod.GET, null, Talent.class);
        Talent talent = talentResponse.getBody();

        return talent;
    }

    /**
     * TalentIdによってTalentSummaryをリクエスト
     *
     * @param talentId 分析サーバーTalent ID
     * @return
     */
    public TalentSummary requestTalentSummaryByTalentId(String talentId) {

        String talentSummaryApiUrl = WebAnalyticsHelper.host + "/api/talent/summary/id/" + talentId;

        RestTemplate talentSummaryRt = new RestTemplate();
        ResponseEntity<TalentSummary> talentSummaryResponse = talentSummaryRt.exchange(talentSummaryApiUrl, HttpMethod.GET, null, TalentSummary.class);
        TalentSummary talentSummary = talentSummaryResponse.getBody();

        return talentSummary;
    }

    /**
     * UUIDによってTalentSummaryをリクエスト
     *
     * @param uuid
     * @return
     */
    public TalentSummary requestTalentSummaryByUUId(String uuid) {

        String talentSummaryApiUrl = WebAnalyticsHelper.host + "/api/talent/summary/" + uuid;

        RestTemplate talentSummaryRt = new RestTemplate();
        ResponseEntity<TalentSummary> talentSummaryResponse = talentSummaryRt.exchange(talentSummaryApiUrl, HttpMethod.GET, null, TalentSummary.class);
        TalentSummary talentSummary = talentSummaryResponse.getBody();

        return talentSummary;
    }

    /**
     * TalentIDによってWikipediaをリクエスト
     *
     * @param talentId
     * @return
     */
    public Wikipedia requestWikipediaByTalentId(String talentId) {

        String wikipediaApiUrl = WebAnalyticsHelper.host + "/api/wikipedia/latest/" + talentId;

        RestTemplate wikipediaRt = new RestTemplate();
        ResponseEntity<Wikipedia> wikipediaResponse = wikipediaRt.exchange(wikipediaApiUrl, HttpMethod.GET, null, Wikipedia.class);
        Wikipedia wikipedia = wikipediaResponse.getBody();

        return wikipedia;
    }

    /**
     * TalentIDによってYahooをリクエスト
     *
     * @param talentId
     * @return
     */
    public List<Yahoo> requestYahooByTalentId(String talentId) {

        String yahooApiUrl = WebAnalyticsHelper.host + "/api/yahoos/by/" + talentId + "?limit=3";

        RestTemplate yahooRt = new RestTemplate();
        ResponseEntity<List<Yahoo>> yahooResponse = yahooRt.exchange(yahooApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<Yahoo>>() {
        });
        List<Yahoo> yahoo = yahooResponse.getBody();

        return yahoo;
    }

    /**
     * TalentIDによって「最新の」Twitterをリクエスト
     *
     * @param talentId
     * @return
     */
    public Twitter requestLatestTwitterByTalentId(String talentId) {

        String twitterApiUrl = WebAnalyticsHelper.host + "/api/twitter/latest/" + talentId;

        RestTemplate twitterRt = new RestTemplate();
        ResponseEntity<Twitter> twitterResponse = twitterRt.exchange(twitterApiUrl, HttpMethod.GET, null, Twitter.class);
        Twitter twitter = twitterResponse.getBody();

        return twitter;
    }

    /**
     * TalentIDによってDailyのTwitter Summaryをリクエスト
     *
     * @param talentId
     * @return
     */
    public List<TwitterDailySummary> requestTwitterDailySummary(String talentId) {

        String url = this.host + "/api/twitters/summary/daily/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<TwitterDailySummary>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<TwitterDailySummary>>() {
        });
        List<TwitterDailySummary> objects = res.getBody();

        return objects;
    }

    /**
     * twitter follower daily by talent ID.
     *
     * @param talentId
     * @return
     */
    public List<Twitter> requestTwitterFollowerDaily(String talentId) {

        String url = this.host + "/api/twitters/daily/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Twitter>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Twitter>>() {
        });
        List<Twitter> objects = res.getBody();

        return objects;
    }

    public List<Twitter> requestTwitterFollowerWeekly(String talentId) {

        String url = this.host + "/api/twitters/weekly/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Twitter>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Twitter>>() {});
        List<Twitter> objects = res.getBody();

        return objects;
    }


    public List<Twitter> requestTwitterFollowerMonthly(String talentId) {

        String url = this.host + "/api/twitters/monthly/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Twitter>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Twitter>>() {});
        List<Twitter> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of engagement of twitter.
     *
     * @param talentId
     * @return
     */
    public List<TwitterEngagement> requestTwitterEngagementListDaily(String talentId) {

        String twitterEngagementDailyApiUrl = this.host + "/api/twitters/daily_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<TwitterEngagement>> res = rt.exchange(twitterEngagementDailyApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<TwitterEngagement>>() {
        });
        List<TwitterEngagement> objects = res.getBody();

        return  objects;
    }

    public List<TwitterEngagement> requestTwitterEngagementListWeekly(String talentId) {

        String twitterEngagementDailyApiUrl = this.host + "/api/twitters/weekly_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<TwitterEngagement>> res = rt.exchange(twitterEngagementDailyApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<TwitterEngagement>>() {
        });
        List<TwitterEngagement> objects = res.getBody();

        return  objects;
    }

    public List<TwitterEngagement> requestTwitterEngagementListMonthly(String talentId) {

        String twitterEngagementDailyApiUrl = this.host + "/api/twitters/monthly_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<TwitterEngagement>> res = rt.exchange(twitterEngagementDailyApiUrl, HttpMethod.GET, null, new ParameterizedTypeReference<List<TwitterEngagement>>() {
        });
        List<TwitterEngagement> objects = res.getBody();

        return  objects;
    }


    public List<InstagramSummary> requestInstagramDailySummary(String talentId) {

        String url = this.host + "/api/instagrams/summary/daily/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<InstagramSummary>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<InstagramSummary>>() {
        });
        List<InstagramSummary> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of follower of twitter daily.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> requestInstagramFollowerListDaily(String talentId) {

        String url = this.host + "/api/instagrams/daily/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Instagram>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Instagram>>() {
        });
        List<Instagram> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of follower of twitter weekly.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> requestInstagramFollowerListWeekly(String talentId) {

        String url = this.host + "/api/instagrams/weekly/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Instagram>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Instagram>>() {
        });
        List<Instagram> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of follower of twitter monthly.
     *
     * @param talentId
     * @return
     */
    public List<Instagram> requestInstagramFollowerListMonthly(String talentId) {

        String url = this.host + "/api/instagrams/monthly/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<Instagram>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<Instagram>>() {
        });
        List<Instagram> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of engagement of instagram daily.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> requestInstagramEngagementListDaily(String talentId) {

        String url = this.host + "/api/instagrams/daily_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<InstagramEngagement>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<InstagramEngagement>>() {
        });
        List<InstagramEngagement> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of engagement of instagram weekly.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> requestInstagramEngagementListWeekly(String talentId) {

        String url = this.host + "/api/instagrams/weekly_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<InstagramEngagement>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<InstagramEngagement>>() {
        });
        List<InstagramEngagement> objects = res.getBody();

        return objects;
    }

    /**
     * request to get a list of engagement of instagram monthly.
     *
     * @param talentId
     * @return
     */
    public List<InstagramEngagement> requestInstagramEngagementListMonthly(String talentId) {

        String url = this.host + "/api/instagrams/monthly_engagement/" + talentId;

        RestTemplate rt = new RestTemplate();
        ResponseEntity<List<InstagramEngagement>> res = rt.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<InstagramEngagement>>() {
        });
        List<InstagramEngagement> objects = res.getBody();

        return objects;
    }

    /**
     * CloudCastingのuser.idから、API用にTalentIdを生成する
     *
     * @param userId
     * @return
     */
    private String toTalentIdFromUserId(long userId) {
        long id = userId + WebAnalyticsHelper.offsetUserId;
        String talentId = String.valueOf(id);
        return talentId;
    }
}
