package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.common.Constants.WikiConstants;
import org.apache.commons.lang3.StringUtils;

public class UrlUtil {
    public static boolean validJapanWikiUrl(String url) {
        return !StringUtils.isBlank(url) && url.length() > WikiConstants.JAPAN_WIKI_DEFAULT_LINK.length() && url.regionMatches(0, WikiConstants.JAPAN_WIKI_DEFAULT_LINK, 0, WikiConstants.JAPAN_WIKI_DEFAULT_LINK.length());
    }

    public static boolean validTwitterUrl(String url) {
        return !StringUtils.isBlank(url) && url.length() > WikiConstants.TWITTER_DEFAULT_PAGE.length() && url.regionMatches(0, WikiConstants.TWITTER_DEFAULT_PAGE, 0, WikiConstants.TWITTER_DEFAULT_PAGE.length());
    }

    public static boolean validYoutubeUrl(String url) {
        return !StringUtils.isBlank(url) && url.length() > WikiConstants.YOUTUBE_DEFAULT_CHANNEL_LINK.length() && url.regionMatches(0, WikiConstants.YOUTUBE_DEFAULT_CHANNEL_LINK, 0, WikiConstants.YOUTUBE_DEFAULT_CHANNEL_LINK.length());
    }

    public static boolean validInstaUrl(String url) {
        return !StringUtils.isBlank(url) && url.length() > WikiConstants.INSTAGRAM_DEFAULT_PAGE.length() && url.regionMatches(0, WikiConstants.INSTAGRAM_DEFAULT_PAGE, 0, WikiConstants.INSTAGRAM_DEFAULT_PAGE.length());
    }
}
