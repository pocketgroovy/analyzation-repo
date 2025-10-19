package jp.cloudcasting.bijin.portal.controller.api;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

import com.google.common.collect.ImmutableMap;
import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.service.Line.LineNotify;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.Constants.Common.AccountType;
import jp.cloudcasting.bijin.portal.dto.*;
import jp.cloudcasting.bijin.portal.dto.research.*;
import jp.cloudcasting.bijin.portal.dto.model.UpdateFeeDto;
import jp.cloudcasting.bijin.portal.dto.research.Twitter;
import jp.cloudcasting.bijin.portal.dto.research.TwitterGraph;
import jp.cloudcasting.bijin.portal.exception.InvalidRequestException;
import jp.cloudcasting.bijin.portal.form.*;
import jp.cloudcasting.bijin.portal.helper.WebAnalyticsHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.service.MailMessageService;
import jp.cloudcasting.bijin.portal.service.MailerService;
import jp.cloudcasting.bijin.portal.thread.MailThread;
import jp.cloudcasting.bijin.portal.thread.OfferMailThread;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;

import static jp.cloudcasting.bijin.portal.Constants.User.Role;

/**
 * クライアント REST API コントローラ
 */
@RestController
@RequestMapping("research/api")
@Secured({Role.CLIENT})
@Transactional(readOnly = true)
public class BijinResearchRestController {

    private static int ENGAGEMENT_AVERAGE_NUM = 5;

    private String host = "http://35.187.204.44/";

    @Autowired
    WebAnalyticsHelper webAnalyticsHelper;

    /**
     * twitter daily
     *
     * @param talentId
     */
    @RequestMapping(value = "/twitter_daily/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchTwitterDaily(@PathVariable String talentId) {

        List<Twitter> twitterFollowerDailyObjects = webAnalyticsHelper.getTwitterFollowerListDailyById(talentId);

        // フォロワー数のリスト生成
        // Maxは、目盛りの文字列で必要
        ArrayList<Integer> twitterFollowerDaily = new ArrayList<Integer>();
        int dailyTwitterMax = 0;
        for (Twitter t : twitterFollowerDailyObjects) {
            if (Objects.nonNull(t)) {
                twitterFollowerDaily.add(t.getFollower_count());
            }

            // Maxを更新
            if (t.getFollower_count() > dailyTwitterMax) {
                dailyTwitterMax = t.getFollower_count();
            }
        }

        // フォロワー数の変化率を計算
        int twitterFollowerDailyRatio = 0;
        if (twitterFollowerDaily.size() > 1) {
            int twitterFollowerDailyYesterday = twitterFollowerDaily.get(twitterFollowerDaily.size() - 2);
            if (twitterFollowerDailyYesterday != 0) {
                int twitterFollowerDailyToday = twitterFollowerDaily.get(twitterFollowerDaily.size() - 1);
                twitterFollowerDailyRatio = 100 * twitterFollowerDailyToday / twitterFollowerDailyYesterday;
            }
        }

        // エンゲージメントリストの取得
        List<TwitterEngagement> twitterEngagementDailyObjects = webAnalyticsHelper.getTwitterEngagementListDailyById(talentId);

        // エンゲージメント率のリスト生成
        ArrayList<Double> twitterEngagementDaily = new ArrayList<Double>();
        for (TwitterEngagement t : twitterEngagementDailyObjects) {
            twitterEngagementDaily.add(t.getEngagement_ratio());
        }

        // エンゲージメント率のリストから表示エンゲージメント率を計算
        double twitterEngagementDailyCurrent = 0;
        if (twitterEngagementDaily.size() > ENGAGEMENT_AVERAGE_NUM) {

            double engage = 0;

            // 後ろ（最新）から取得
            int i = 1;
            int counted = 1;
            while (counted <= ENGAGEMENT_AVERAGE_NUM) {
                int index = twitterEngagementDaily.size() - i;
                i++;
                if (index < 0) {
                    break;
                }
                if (twitterEngagementDaily.get(index) > 0) {
                    engage += twitterEngagementDaily.get(index);
                    counted++;
                }
            }
            twitterEngagementDailyCurrent = engage / ENGAGEMENT_AVERAGE_NUM;

        } else {

            // どこから取ろうが一緒

            //twitterEngagementDailyCurrent = twitterEngagementDaily.get(twitterEngagementDaily.size() - 1);
            double engage = 0;
            int limit = 5;
            int count = 0;
            for (double twitterEngagementDailyTmp : twitterEngagementDaily) {
                if (count < limit && twitterEngagementDailyTmp > 0) {
                    engage += twitterEngagementDailyTmp;
                    count++;
                } else {
                    break;
                }
            }
            twitterEngagementDailyCurrent = engage / (count + 1);
        }

        // エンゲージメント率の変化率を生成
        int twitterEngagementDailyRatio = 0;
        if (twitterEngagementDaily.size() > 1) {
            double twitterEngagementLastDay = twitterEngagementDaily.get(twitterEngagementDaily.size() - 2);
            if (twitterEngagementLastDay != 0) {
                double twitterEngagemenThisDay = twitterEngagementDaily.get(twitterEngagementDaily.size() - 1);
                twitterEngagementDailyRatio = (int) (twitterEngagemenThisDay / twitterEngagementLastDay * 100);
            }
        }

        // 左軸出力
        int step = 4;
        int unitBase = 4;
        int digit = dailyTwitterMax / step;
        int length = String.valueOf(digit).length();
        dailyTwitterMax = (int) Math.pow(10, length) * unitBase;
        step = dailyTwitterMax / step;

        // 日ラベル
        List<String> dayLabel = new ArrayList<>();
        Calendar calendar = GregorianCalendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, 0);
        int lastDayOfThisMonth = calendar.get(Calendar.DATE);
        IntStream.rangeClosed(1, lastDayOfThisMonth).forEach(d -> {
            dayLabel.add(d + "日");
        });

        // 表示オブジェクト生成
        Graph graph = new Graph();
        graph.setFollowerList(twitterFollowerDaily);
        graph.setFollowerRatio(twitterFollowerDailyRatio);
        graph.setEngagementList(twitterEngagementDaily);
        graph.setEngagementRatio(twitterEngagementDailyRatio);
        graph.setCurrentEngagement(twitterEngagementDailyCurrent);
        graph.setMax(dailyTwitterMax);
        graph.setStep(step);
        graph.setLabel(dayLabel);

        return graph;
    }

    /**
     * twitter weekly
     *
     * @param talentId
     */
    @RequestMapping(value = "/twitter_weekly/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchTwitterWeekly(@PathVariable String talentId) {

        List<Twitter> twitterFollowerWeeklyObjects = webAnalyticsHelper.getTwitterFollowerListWeeklyById(talentId);

        ArrayList<Integer> twitterFollowerWeekly = new ArrayList<Integer>();
        int max = 0;
        for (Twitter t : twitterFollowerWeeklyObjects) {
            if (Objects.nonNull(t)) {
                twitterFollowerWeekly.add(t.getFollower_count());
            }

            // Maxを更新
            if (t.getFollower_count() > max) {
                max = t.getFollower_count();
            }
        }

        int twitterFollowerWeeklyRatio = 0;
        if (twitterFollowerWeekly.size() > 0) {
            int lastWeek = twitterFollowerWeekly.get(twitterFollowerWeekly.size() - 2);
            if (lastWeek != 0) {
                int thisWeek = twitterFollowerWeekly.get(twitterFollowerWeekly.size() - 1);
                twitterFollowerWeeklyRatio = 100 * thisWeek / lastWeek;
            }
        }

        List<TwitterEngagement> twitterEngagementWeeklyObjects = webAnalyticsHelper.getTwitterEngagementListWeeklyById(talentId);

        ArrayList<Double> twitterEngagementWeekly = new ArrayList<Double>();
        for (TwitterEngagement t : twitterEngagementWeeklyObjects) {
            if (t != null) {
                //twitterEngagementWeekly.add(t.getEngagement_ratio() * 100);
                twitterEngagementWeekly.add(t.getEngagement_ratio());
            }
        }

        int twitterEngagementWeeklyRatio = 0;
        if (twitterEngagementWeekly.size() > 1) {
            double twitterEngagementLastWeek = twitterEngagementWeekly.get(twitterEngagementWeekly.size() - 2);
            if (twitterEngagementLastWeek != 0) {
                double twitterEngagemenThisWeek = twitterEngagementWeekly.get(twitterEngagementWeekly.size() - 1);
                twitterEngagementWeeklyRatio = (int) (twitterEngagemenThisWeek / twitterEngagementLastWeek * 100);
            }
        }

        // 最新のエンゲージメント値
        double twitterEngagementWeeklyCurrent = 0;
        if (twitterEngagementWeekly.size() > 0) {
            twitterEngagementWeeklyCurrent = twitterEngagementWeekly.get(twitterEngagementWeekly.size() - 1);
        }

        // 左軸出力
        int step = 4;
        int unitBase = 4;
        int digit = max / step;
        int length = String.valueOf(digit).length();
        max = (int) Math.pow(10, length) * unitBase;
        step = max / step;

        // 週ラベル
        List<String> weekLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 5).forEach(w -> {
            weekLabel.add(w + "週");
        });

        Graph graph = new Graph();
        graph.setFollowerList(twitterFollowerWeekly);
        graph.setFollowerRatio(twitterFollowerWeeklyRatio);
        graph.setEngagementList(twitterEngagementWeekly);
        graph.setEngagementRatio(twitterEngagementWeeklyRatio);
        graph.setCurrentEngagement(twitterEngagementWeeklyCurrent);
        graph.setMax(max);
        graph.setStep(step);
        graph.setLabel(weekLabel);

        return graph;
    }

    /**
     * twitter monthly
     *
     * @param talentId
     */
    @RequestMapping(value = "/twitter_monthly/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchTwitterMonthly(@PathVariable String talentId) {

        List<Twitter> twitterFollowerMonthlyObjects = webAnalyticsHelper.getTwitterFollowerListMonthlyById(talentId);

        ArrayList<Integer> twitterFollowerMonthly = new ArrayList<Integer>();
        int max = 0;
        for (Twitter t : twitterFollowerMonthlyObjects) {
            if (Objects.nonNull(t)) {
                twitterFollowerMonthly.add(t.getFollower_count());
            }

            // Maxを更新
            if (t.getFollower_count() > max) {
                max = t.getFollower_count();
            }
        }

        int twitterFollowerMonthlyRatio = 0;
        if (twitterFollowerMonthly.size() > 0) {
            int lastWeek = twitterFollowerMonthly.get(twitterFollowerMonthly.size() - 2);
            if (lastWeek != 0) {
                int thisWeek = twitterFollowerMonthly.get(twitterFollowerMonthly.size() - 1);
                twitterFollowerMonthlyRatio = 100 * thisWeek / lastWeek;
            }
        }

        List<TwitterEngagement> twitterEngagementMonthlyObjects = webAnalyticsHelper.getTwitterEngagementListMonthlyById(talentId);

        ArrayList<Double> twitterEngagementMonthly = new ArrayList<Double>();
        for (TwitterEngagement t : twitterEngagementMonthlyObjects) {
            if (t != null) {
                //twitterEngagementMonthly.add(t.getEngagement_ratio() * 100);
                twitterEngagementMonthly.add(t.getEngagement_ratio());
            }
        }

        int twitterEngagementMonthlyRatio = 0;
        if (twitterEngagementMonthly.size() > 1) {
            double twitterEngagementLastWeek = twitterEngagementMonthly.get(twitterEngagementMonthly.size() - 2);
            if (twitterEngagementLastWeek != 0) {
                double twitterEngagemenThisWeek = twitterEngagementMonthly.get(twitterEngagementMonthly.size() - 1);
                twitterEngagementMonthlyRatio = (int) (twitterEngagemenThisWeek / twitterEngagementLastWeek * 100);
            }
        }

        // 最新のエンゲージメント値
        double twitterEngagementMonthlyCurrent = 0;
        if (twitterEngagementMonthly.size() > 0) {
            twitterEngagementMonthlyCurrent = twitterEngagementMonthly.get(twitterEngagementMonthly.size() - 1);
        }

        // 左軸出力
        int step = 4;
        int unitBase = 4;
        int digit = max / step;
        int length = String.valueOf(digit).length();
        max = (int) Math.pow(10, length) * unitBase;
        step = max / step;

        // 月ラベル
        List<String> monthLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 12).forEach(m -> {
            monthLabel.add(m + "月");
        });

        Graph graph = new Graph();
        graph.setFollowerList(twitterFollowerMonthly);
        graph.setFollowerRatio(twitterFollowerMonthlyRatio);
        graph.setEngagementList(twitterEngagementMonthly);
        graph.setEngagementRatio(twitterEngagementMonthlyRatio);
        graph.setCurrentEngagement(twitterEngagementMonthlyCurrent);
        graph.setMax(max);
        graph.setStep(step);
        graph.setLabel(monthLabel);

        return graph;
    }

    /**
     * instagram daily
     *
     * @param talentId
     */
    @RequestMapping(value = "/instagram_daily/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchInstagramDaily(@PathVariable String talentId) {

        // daily
        List<Instagram> instagramFollowerDailyObjects = webAnalyticsHelper.getInstagramFollowerListDailyById(talentId);

        // フォロワー数のリスト生成
        // Maxは、目盛りの文字列で必要
        ArrayList<Integer> instagramFollowerDaily = new ArrayList<Integer>();
        int dailyInstagramMax = 0;
        for (Instagram i : instagramFollowerDailyObjects) {
            instagramFollowerDaily.add(i.getFollower_count());

            // 最大値取得
            if (i.getFollower_count() > dailyInstagramMax) {
                dailyInstagramMax = i.getFollower_count();
            }
        }

        // エンゲージメントの変化率を取得
        int instagramFollowerDailyRatio = 0;
        if (instagramFollowerDaily.size() > 1) {
            int instagramFollowerDailyYesterday = instagramFollowerDaily.get(instagramFollowerDaily.size() - 2);
            if (instagramFollowerDailyYesterday != 0) {
                int instagramFollowerDailyToday = instagramFollowerDaily.get(instagramFollowerDaily.size() - 1);
                instagramFollowerDailyRatio = 100 * instagramFollowerDailyToday / instagramFollowerDailyYesterday;
            }
        }

        // インスタグラムのエンゲージメント率のリストを取得
        List<InstagramEngagement> instagramEngagementDailyObjects = webAnalyticsHelper.getInstagramEngagementListDailyById(talentId);

        ArrayList<Double> instagramEngagementDaily = new ArrayList<Double>();
        for (InstagramEngagement t : instagramEngagementDailyObjects) {
            if (t != null) {
                instagramEngagementDaily.add(t.getEngagement_ratio());
            }
        }

        int instagramEngagementDailyRatio = 0;
        if (instagramEngagementDaily.size() > 1) {
            double instagramEngagementYesterday = instagramEngagementDaily.get(instagramEngagementDaily.size() - 2);
            if (instagramEngagementYesterday != 0) {
                double instagramEngagemenToday = instagramEngagementDaily.get(instagramEngagementDaily.size() - 1);
                instagramEngagementDailyRatio = (int) (instagramEngagemenToday / instagramEngagementYesterday * 100);
            }
        }

        // 最新のエンゲージメント
        double instagramEngagementDailyCurrent = 0;
        if (instagramEngagementDaily.size() > ENGAGEMENT_AVERAGE_NUM) {
            double engage = 0;
            // 後ろ（最新）から取得
            //for (int i = 1; i <= ENGAGEMENT_AVERAGE_NUM; i++) {
            int i = 1;
            int counted = 1;
            while (counted <= ENGAGEMENT_AVERAGE_NUM) {
                int index = instagramEngagementDaily.size() - i;
                i++;
                if (index < 0) {
                    break;
                }
                if (instagramEngagementDaily.get(index) > 0) {
                    engage += instagramEngagementDaily.get(index);
                    counted++;
                }
            }
            instagramEngagementDailyCurrent = engage / ENGAGEMENT_AVERAGE_NUM;
        } else {

            // n以下ならどこからとっても一緒
            //instagramEngagementDailyCurrent = instagramEngagementDaily.get(instagramEngagementDaily.size() - 1);
            double engage = 0;
            int count = 0;
            for (double instagramEngagementDailyTmp : instagramEngagementDaily) {
                if (count < ENGAGEMENT_AVERAGE_NUM && instagramEngagementDailyTmp > 0) {
                    engage += instagramEngagementDailyTmp;
                    count++;
                } else {
                    break;
                }
            }
            instagramEngagementDailyCurrent = engage / (count + 1);
        }

        int instagramStep = 4;
        int instagramUnitBase = 4;
        int instagramDigit = dailyInstagramMax / instagramStep;
        int instagramLength = String.valueOf(instagramDigit).length();
        dailyInstagramMax = (int) Math.pow(10, instagramLength) * instagramUnitBase;
        instagramStep = dailyInstagramMax / instagramStep;

        // 日ラベル
        List<String> dayLabel = new ArrayList<>();
        Calendar calendar = GregorianCalendar.getInstance();
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, 0);
        int lastDayOfThisMonth = calendar.get(Calendar.DATE);
        IntStream.rangeClosed(1, lastDayOfThisMonth).forEach(d -> {
            dayLabel.add(d + "日");
        });

        Graph graph = new Graph();
        graph.setFollowerList(instagramFollowerDaily);
        graph.setFollowerRatio(instagramFollowerDailyRatio);
        graph.setEngagementList(instagramEngagementDaily);
        graph.setEngagementRatio(instagramEngagementDailyRatio);
        graph.setCurrentEngagement(instagramEngagementDailyCurrent);
        graph.setMax(dailyInstagramMax);
        graph.setStep(instagramStep);
        graph.setLabel(dayLabel);

        return graph;
    }

    /**
     * instagram weekly
     *
     * @param talentId
     */
    @RequestMapping(value = "/instagram_weekly/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchInstagramWeekly(@PathVariable String talentId) {

        List<Instagram> instagramFollowerWeeklyObjects = webAnalyticsHelper.getInstagramFollowerListWeeklyById(talentId);

        int max = 0;
        ArrayList<Integer> instagramFollowerWeekly = new ArrayList<Integer>();
        for (Instagram t : instagramFollowerWeeklyObjects) {
            if (t != null) {
                instagramFollowerWeekly.add(t.getFollower_count());
            }

            // Maxを更新
            if (t.getFollower_count() > max) {
                max = t.getFollower_count();
            }
        }

        int instagramFollowerWeeklyRatio = 0;
        if (instagramFollowerWeekly.size() > 1) {
            int instagramFollowerWeeklyLastWeek = instagramFollowerWeekly.get(instagramFollowerWeekly.size() - 2);
            if (instagramFollowerWeeklyLastWeek != 0) {
                int instagramFollowerWeeklyThisWeek = instagramFollowerWeekly.get(instagramFollowerWeekly.size() - 1);
                instagramFollowerWeeklyRatio = 100 * instagramFollowerWeeklyThisWeek / instagramFollowerWeeklyLastWeek;
            }
        }

        // Get Instagram Engagement Weekly
        List<InstagramEngagement> instagramEngagementWeeklyObjects = webAnalyticsHelper.getInstagramEngagementListWeeklyById(talentId);

        ArrayList<Double> instagramEngagementWeekly = new ArrayList<Double>();
        for (InstagramEngagement t : instagramEngagementWeeklyObjects) {
            if (t != null) {
                instagramEngagementWeekly.add(t.getEngagement_ratio());
            }
        }

        int instagramEngagementWeeklyRatio = 0;
        if (instagramEngagementWeekly.size() > 1) {
            double instagramEngagementLastWeek = instagramEngagementWeekly.get(instagramEngagementWeekly.size() - 2);
            if (instagramEngagementLastWeek != 0) {
                double instagramEngagemenThisWeek = instagramEngagementWeekly.get(instagramEngagementWeekly.size() - 1);
                instagramEngagementWeeklyRatio = (int) (instagramEngagemenThisWeek / instagramEngagementLastWeek * 100);
            }
        }

        // 最新のエンゲージメント
        double instagramEngagementWeeklyCurrent = 0;
        if (instagramEngagementWeekly.size() > 0) {
            instagramEngagementWeeklyCurrent = instagramEngagementWeekly.get(instagramEngagementWeekly.size() - 1);
        }

        // 左軸出力
        int step = 4;
        int unitBase = 4;
        int digit = max / step;
        int length = String.valueOf(digit).length();
        max = (int) Math.pow(10, length) * unitBase;
        step = max / step;

        // 週ラベル
        List<String> weekLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 5).forEach(w -> {
            weekLabel.add(w + "週");
        });

        Graph graph = new Graph();
        graph.setFollowerList(instagramFollowerWeekly);
        graph.setFollowerRatio(instagramFollowerWeeklyRatio);
        graph.setEngagementList(instagramEngagementWeekly);
        graph.setEngagementRatio(instagramEngagementWeeklyRatio);
        graph.setCurrentEngagement(instagramEngagementWeeklyCurrent);
        graph.setMax(max);
        graph.setStep(step);
        graph.setLabel(weekLabel);

        return graph;

    }

    /**
     * instagram monthly
     *
     * @param talentId
     */
    @RequestMapping(value = "/instagram_monthly/{talentId}", method = RequestMethod.GET)
    @Transactional(readOnly = false)
    public @ResponseBody Graph fetchInstagramMonthly(@PathVariable String talentId) {

        List<Instagram> instagramFollowerMonthlyObjects = webAnalyticsHelper.getInstagramFollowerListMonthlyById(talentId);

        int max = 0;
        ArrayList<Integer> instagramFollowerMonthly = new ArrayList<Integer>();
        for (Instagram t : instagramFollowerMonthlyObjects) {
            if (t != null) {
                instagramFollowerMonthly.add(t.getFollower_count());
            }

            // Maxを更新
            if (t.getFollower_count() > max) {
                max = t.getFollower_count();
            }
        }

        int instagramFollowerMonthlyRatio = 0;
        if (instagramFollowerMonthly.size() > 1) {
            int instagramFollowerMonthlyLastWeek = instagramFollowerMonthly.get(instagramFollowerMonthly.size() - 2);
            if (instagramFollowerMonthlyLastWeek != 0) {
                int instagramFollowerMonthlyThisWeek = instagramFollowerMonthly.get(instagramFollowerMonthly.size() - 1);
                instagramFollowerMonthlyRatio = 100 * instagramFollowerMonthlyThisWeek / instagramFollowerMonthlyLastWeek;
            }
        }

        // Get Instagram Engagement Weekly
        List<InstagramEngagement> instagramEngagementMonthlyObjects = webAnalyticsHelper.getInstagramEngagementListMonthlyById(talentId);

        ArrayList<Double> instagramEngagementMonthly = new ArrayList<Double>();
        for (InstagramEngagement t : instagramEngagementMonthlyObjects) {
            if (t != null) {
                instagramEngagementMonthly.add(t.getEngagement_ratio());
            }
        }

        int instagramEngagementMonthlyRatio = 0;
        if (instagramEngagementMonthly.size() > 1) {
            double instagramEngagementLastMonth = instagramEngagementMonthly.get(instagramEngagementMonthly.size() - 2);
            if (instagramEngagementLastMonth != 0) {
                double instagramEngagemenThisMonth = instagramEngagementMonthly.get(instagramEngagementMonthly.size() - 1);
                instagramEngagementMonthlyRatio = (int) (instagramEngagemenThisMonth / instagramEngagementLastMonth * 100);
            }
        }

        // 最新のエンゲージメント
        double instagramEngagementMonthlyCurrent = 0;
        if (instagramEngagementMonthly.size() > 0) {
            instagramEngagementMonthlyCurrent = instagramEngagementMonthly.get(instagramEngagementMonthly.size() - 1);
        }

        // 左軸出力
        int step = 4;
        int unitBase = 4;
        int digit = max / step;
        int length = String.valueOf(digit).length();
        max = (int) Math.pow(10, length) * unitBase;
        step = max / step;

        // 月ラベル
        List<String> monthLabel = new ArrayList<>();
        IntStream.rangeClosed(1, 12).forEach(m -> {
            monthLabel.add(m + "月");
        });

        Graph graph = new Graph();
        graph.setFollowerList(instagramFollowerMonthly);
        graph.setFollowerRatio(instagramFollowerMonthlyRatio);
        graph.setEngagementList(instagramEngagementMonthly);
        graph.setEngagementRatio(instagramEngagementMonthlyRatio);
        graph.setCurrentEngagement(instagramEngagementMonthlyCurrent);
        graph.setMax(max);
        graph.setStep(step);
        graph.setLabel(monthLabel);

        return graph;

    }


}
