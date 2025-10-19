package jp.cloudcasting.bijin.common.service.twitter;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Created by k-kato on 2017/03/15.
 */
@Component
@ConfigurationProperties(prefix="twitter-settings")
@Data
class TwitterSetting {
    /** apikey */
    private String apikey;

    /** apisecret */
    private String apisecret;

    /** host */
    private String host;

    /** callback */
    private String callback;
}
