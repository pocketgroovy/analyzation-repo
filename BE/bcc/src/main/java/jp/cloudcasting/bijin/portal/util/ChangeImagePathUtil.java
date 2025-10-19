package jp.cloudcasting.bijin.portal.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class ChangeImagePathUtil {


    public String setUrlIcon(String url) {
        if (StringUtils.isNotEmpty(url) && StringUtils.isNotBlank(url)) {
            String[] arrUrl = url.split("/");
            String urlToIcon = "";
            for (int i = 0; i < arrUrl.length; i++) {
                if (i == arrUrl.length - 1) {
                    urlToIcon += "smallImage/" + arrUrl[i];
                } else {
                    urlToIcon += arrUrl[i] + '/';
                }
            }
            return urlToIcon;
        }
        return url;
    }
}
