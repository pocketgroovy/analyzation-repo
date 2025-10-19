package jp.cloudcasting.bijin.portal.service.profile.sns;

import jp.cloudcasting.bijin.common.entity.*;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.SnsRepository;
import jp.cloudcasting.bijin.common.repository.crawling.*;
import jp.cloudcasting.bijin.portal.dto.profile.sns.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CastSnsProfileService {
    @Autowired
    CrawlingUserRepository crawlingUserRepository;

    @Autowired
    CrawlingInstagramPostRepository crawlingInstagramPostRepository;

    @Autowired
    CrawlingInstagramCalculateRepository crawlingInstagramCalculateRepository;

    @Autowired
    CrawlingYoutubePostRepository crawlingYoutubePostRepository;

    @Autowired
    CrawlingYoutubeCalculateRepository crawlingYoutubeCalculateRepository;

    @Autowired
    CrawlingTwitterPostRepository crawlingTwitterPostRepository;

    @Autowired
    CrawlingTwitterCalculateRepository crawlingTwitterCalculateRepository;

    @Autowired
    CrawlingTikTokPostRepository crawlingTikTokPostRepository;

    @Autowired
    CrawlingTiktokCalculateRepository crawlingTiktokCalculateRepository;

    @Autowired
    SnsRepository snsRepository;

    @Autowired
    ModelRepository modelRepository;

    public CastSnsDto getCastSnsInformation(String profileCode) {

        CastSnsDto castSnsDto = new CastSnsDto();
        Model model = modelRepository.findByProfileCode(profileCode);
        if (Objects.isNull(model)) {
            return castSnsDto;
        }
        Optional<CrawlingUser> crawlingUser = crawlingUserRepository.findTheLastCrawlingUser(profileCode);
        Sns sns = snsRepository.findSnsByProfileCode(profileCode);

        boolean isChangeInstagramAccount = false;
        boolean isChangeYoutubeAccount = false;
        boolean isChangeTwitterAccount = false;
        boolean isChangeTiktokAccount = false;

        if (Objects.nonNull(model.getInstagramFollowerCount()) && StringUtils.isNotBlank(model.getInstagramAccount())) {
            castSnsDto.setIsRegistedInstagram(true);
        }
//        if (Objects.nonNull(model.getTwitterFollowerCount())) {
//            castSnsDto.setIsRegistedTwitter(true);
//        }

        if (Objects.nonNull(sns)) {
            castSnsDto.setIsDisplaySns(true);
            String instaAccount = model.getInstagramAccount();
            String youtubeUrl = sns.getYoutubeId();
            String twitterAccount = sns.getTwitterAccountName();
            String tikTokId = sns.getTiktokUserId();
            if (crawlingUser.isPresent()) {
                CrawlingUser user = crawlingUser.get();
                //Instagram
                if (StringUtils.isNotBlank(instaAccount)) {

                    castSnsDto.setIsRegistedInstagram(true);

                    if (StringUtils.isNotBlank(user.getIgIdentifyCode())
                            && instaAccount.equals(user.getIgIdentifyCode())) {
                        castSnsDto.setInstagramFollowerCount(user.getIgFollowerCount());
                        castSnsDto.setInstagramRate(sns.getInstagramEngRate());
                        setInstagramAvgLikeAndComment(castSnsDto, user.getId());
                    } else {
                        isChangeInstagramAccount = true;
                    }
                }

                //Youtube
                if (StringUtils.isNotBlank(youtubeUrl)) {

                    castSnsDto.setIsRegistedYoutube(true);

                    if (StringUtils.isNotBlank(user.getYtIdentifyCode()) && youtubeUrl.equals(user.getYtIdentifyCode())) {
                        castSnsDto.setYoutubeFollowerCount(user.getYtFollowerCount());
                        castSnsDto.setYoutubeAvgView(sns.getYoutubeAvgPlayCount());
                        setYoutubeAvgLikeAndComment(castSnsDto, user.getId());
                    } else {
                        isChangeYoutubeAccount = true;
                    }
                }

                //Twitter
                if (StringUtils.isNotBlank(twitterAccount)) {

                    castSnsDto.setIsRegistedTwitter(true);

                    if (StringUtils.isNotBlank(user.getTwIdentifyCode())
                            && twitterAccount.equals(user.getTwIdentifyCode())) {
                        castSnsDto.setTwitterFollowerCount(user.getTwFollowerCount());
                        castSnsDto.setTwitterRate(sns.getTwitterEngRate());
                        setTwitterAvgLikeAndComment(castSnsDto, user.getId());
                    } else {
                        isChangeTwitterAccount = true;
                    }
                }

                //Tiktok
                if (StringUtils.isNotBlank(tikTokId)) {

                    castSnsDto.setIsRegistedTiktok(true);

                    if (StringUtils.isNotBlank(user.getTtIdentifyCode()) && tikTokId.equals(user.getTtIdentifyCode())) {
                        castSnsDto.setTiktokFollowerCount(user.getTtFollowerCount());
                        castSnsDto.setTiktokRate(sns.getTiktokEngRate());
                        setTiktokAvgLikeAndComment(castSnsDto, user.getId());
                    } else {
                        isChangeTiktokAccount = true;
                    }
                }

                //Get the 6 closet crawling users with follower count and engrate
                List<CrawlingUser> crawlingUserList = crawlingUserRepository.findTheSixClosetCrawlingUsersByProfileCode(profileCode);

                List<CrawlingUserDto> crawlingUserDtoList = new ArrayList<>();

                for (CrawlingUser crawl : crawlingUserList) {
                    CrawlingUserDto crawlingUserDto = new CrawlingUserDto();
                    long userId = crawl.getId();

                    //IG
                    Integer igFollowerCount = crawl.getIgFollowerCount();
                    CrawlingInstagramDto instagram = new CrawlingInstagramDto();
                    if (!isChangeInstagramAccount
                            && StringUtils.isNotBlank(crawlingUser.get().getIgIdentifyCode())
                            && crawlingUser.get().getIgIdentifyCode().equals(crawl.getIgIdentifyCode())
                            && Objects.nonNull(igFollowerCount)) {
                        Double igSumLikeAndComments = crawlingInstagramPostRepository.findCrawlingInstagramPostsByCrawlId(userId);
                        double instagramAverage = (igFollowerCount != 0 && igSumLikeAndComments != null) ?  100 * (igSumLikeAndComments) / igFollowerCount : 0;
                        instagram.setEngRate(instagramAverage);
                        instagram.setFollowerCount(igFollowerCount);
                    } else {
                        isChangeInstagramAccount = true;
                    }

                    crawlingUserDto.setInstagram(instagram);


                    //Youtube
                    CrawlingYoutubeDto youtube = new CrawlingYoutubeDto();
                    if (!isChangeYoutubeAccount && StringUtils.isNotBlank(crawlingUser.get().getYtIdentifyCode()) && crawlingUser.get().getYtIdentifyCode().equals(crawl.getYtIdentifyCode())) {
                        Double igSumLikeAndComments = crawlingYoutubePostRepository.findCrawlingYoutubePostsByCrawlId(userId);
                        youtube.setAvgView(igSumLikeAndComments != null ? igSumLikeAndComments : 0);
                        youtube.setFollowerCount(crawl.getYtFollowerCount());
                    } else {
                        isChangeYoutubeAccount = true;
                    }
                    crawlingUserDto.setYoutube(youtube);

                    //Twitter
                    Integer twFollowerCount = crawl.getTwFollowerCount();
                    CrawlingTwitterDto twitter = new CrawlingTwitterDto();
                    if (!isChangeTwitterAccount
                            && StringUtils.isNotBlank(crawlingUser.get().getTwIdentifyCode())
                            && crawlingUser.get().getTwIdentifyCode().equals(crawl.getTwIdentifyCode())
                            && Objects.nonNull(twFollowerCount)) {
                        Double twitterSum = crawlingTwitterPostRepository.findCrawlingTwitterPostsByCrawlId(userId);
                        double twitterAverage = (twFollowerCount != 0 && twitterSum != null) ? 100 * ( twitterSum / twFollowerCount) : 0;
                        twitter.setEngRate(twitterAverage);
                        twitter.setFollowerCount(twFollowerCount);
                    } else {
                        isChangeTwitterAccount = true;
                    }

                    crawlingUserDto.setTwitter(twitter);

                    //Tiktok
                    CrawlingTiktokDto tiktok = new CrawlingTiktokDto();
                    Integer ttFollowerCount = crawl.getTtFollowerCount();
                    if (!isChangeTiktokAccount
                            && StringUtils.isNotBlank(crawlingUser.get().getTtIdentifyCode())
                            && crawlingUser.get().getTtIdentifyCode().equals(crawl.getTtIdentifyCode())
                            && Objects.nonNull(ttFollowerCount)) {
                        Double tiktokSum = crawlingTikTokPostRepository.findCrawlingTiktokPostsByCrawlId(userId);
                        double tiktokAverage = (ttFollowerCount != 0 && tiktokSum != null) ? 100 * ( tiktokSum / ttFollowerCount) : 0;
                        tiktok.setEngRate(tiktokAverage);
                        tiktok.setFollowerCount(ttFollowerCount);
                    } else {
                        isChangeTiktokAccount = true;
                    }
                    crawlingUserDto.setTiktok(tiktok);

                    //set createDate 
                    crawlingUserDto.setCreateDate(crawl.getCreateDate());

                    //add into crawlingUserList
                    crawlingUserDtoList.add(crawlingUserDto);
                }

                Collections.reverse(crawlingUserDtoList);
                castSnsDto.setCrawlingUserList(crawlingUserDtoList);

            } else {
                if (StringUtils.isNotBlank(youtubeUrl)) {
                    castSnsDto.setIsRegistedYoutube(true);
                    castSnsDto.setYoutubeFollowerCount(sns.getYoutubeChannelRegisteredCount());
                }

                if (StringUtils.isNotBlank(tikTokId)) {
                    castSnsDto.setIsRegistedTiktok(true);
                    castSnsDto.setTiktokFollowerCount(sns.getTiktokFollowerCount());
                }
            }

            //Calculate follower count increase/decrease rate
            setFollowerCountRate(castSnsDto, profileCode);
        } else {
            castSnsDto.setIsDisplaySns(false);
        }

        return castSnsDto;
    }

    public void setInstagramAvgLikeAndComment(CastSnsDto castSnsDto, Long crawlId) {
        CrawlingInstagramCalculate calculatedResult = crawlingInstagramCalculateRepository.findCrawlingAvgLikeComment(crawlId);
        castSnsDto.setInstagramAvgLike(Objects.nonNull(calculatedResult) ? calculatedResult.getLikeAvg(): null);
        castSnsDto.setInstagramAvgComment(Objects.nonNull(calculatedResult) ?calculatedResult.getCommentAvg(): null);
    }

    public void setYoutubeAvgLikeAndComment(CastSnsDto castSnsDto, Long crawlId) {
        CrawlingYoutubeCalculate calculatedResult = crawlingYoutubeCalculateRepository.findCrawlingAvgLikeComment(crawlId);
        castSnsDto.setYoutubeAvgLike(Objects.nonNull(calculatedResult) ? calculatedResult.getLikeAvg(): null);
        castSnsDto.setYoutubeAvgComment(Objects.nonNull(calculatedResult) ? calculatedResult.getCommentAvg(): null);
    }

    public void setTwitterAvgLikeAndComment(CastSnsDto castSnsDto, Long crawlId) {
        CrawlingTwitterCalculate calculatedResult = crawlingTwitterCalculateRepository.findCrawlingAvgLikeComment(crawlId);
        castSnsDto.setTwitterAvgLike(Objects.nonNull(calculatedResult) ? calculatedResult.getLikeAvg(): null);
        castSnsDto.setTwitterAvgComment(Objects.nonNull(calculatedResult) ? calculatedResult.getCommentAvg(): null);
    }

    public void setTiktokAvgLikeAndComment(CastSnsDto castSnsDto, Long crawlId) {
        CrawlingTikTokCalculate calculatedResult = crawlingTiktokCalculateRepository.findCrawlingAvgLikeComment(crawlId);
        castSnsDto.setTiktokAvgLike(Objects.nonNull(calculatedResult) ? calculatedResult.getLikeAvg(): null);
        castSnsDto.setTiktokAvgComment(Objects.nonNull(calculatedResult) ? calculatedResult.getCommentAvg(): null);
    }
    

    public void setFollowerCountRate(CastSnsDto castSnsDto, String profileCode) {
        //Calculate follower count increase/decrease rate
        List<CrawlingUser> crawlingUsersBeforeOneMonthList = crawlingUserRepository.findCrawlingUsersByProfileCodeBeforeOneMonth(profileCode);
        Double totalInstagramFollowerCount = null;
        Double totalYoutubeFollowerCount = null;
        Double totalTwitterFollowerCount = null;
        Double totalTiktokFollowerCount = null;
        if (crawlingUsersBeforeOneMonthList.size() > 0) {
            for (CrawlingUser element : crawlingUsersBeforeOneMonthList) {
                if (element.getIgFollowerCount() != null) {
                    if (totalInstagramFollowerCount != null ) {
                        totalInstagramFollowerCount += element.getIgFollowerCount();
                    } else {
                        totalInstagramFollowerCount = 0.0;
                        totalInstagramFollowerCount += element.getIgFollowerCount();
                    }
                }

                if (element.getYtFollowerCount() != null) {
                    if (totalYoutubeFollowerCount != null) {
                        totalYoutubeFollowerCount += element.getYtFollowerCount();
                    } else {
                        totalYoutubeFollowerCount = 0.0;
                        totalYoutubeFollowerCount += element.getYtFollowerCount();
                    }
                }

                if (element.getTwFollowerCount() != null) {
                    if (totalTwitterFollowerCount != null) {
                        totalTwitterFollowerCount += element.getTwFollowerCount();
                    } else {
                        totalTwitterFollowerCount = 0.0;
                        totalTwitterFollowerCount += element.getTwFollowerCount();
                    }
                }

                if (element.getTtFollowerCount() != null) {
                    if (totalTiktokFollowerCount != null) {
                        totalTiktokFollowerCount += element.getTtFollowerCount();
                    } else {
                        totalTiktokFollowerCount = 0.0;
                        totalTiktokFollowerCount += element.getTtFollowerCount();
                    }
                }
            }
        }
        //average follower count crawling before 1 month
        Double avgInstagramFollowerCount = null;
        Double avgYoutubeFollowerCount = null;
        Double avgTwitterFollowerCount = null;
        Double avgTiktokFollowerCount = null;

        if (totalInstagramFollowerCount != null) {
            avgInstagramFollowerCount = totalInstagramFollowerCount / crawlingUsersBeforeOneMonthList.size();
        }
        if (totalYoutubeFollowerCount != null) {
            avgYoutubeFollowerCount = totalYoutubeFollowerCount / crawlingUsersBeforeOneMonthList.size();
        }
        if (totalTwitterFollowerCount != null) {
            avgTwitterFollowerCount = totalTwitterFollowerCount / crawlingUsersBeforeOneMonthList.size();
        }
        if (totalTiktokFollowerCount != null) {
            avgTiktokFollowerCount = totalTiktokFollowerCount / crawlingUsersBeforeOneMonthList.size();
        }

        castSnsDto.setAvgInstagramFollowerCountBefore(avgInstagramFollowerCount);
        castSnsDto.setAvgYoutubeFollowerCountBefore(avgYoutubeFollowerCount);
        castSnsDto.setAvgTwitterFollowerCountBefore(avgTwitterFollowerCount);
        castSnsDto.setAvgTiktokFollowerCountBefore(avgTiktokFollowerCount);
    }
}
