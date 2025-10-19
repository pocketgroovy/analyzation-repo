package jp.cloudcasting.bijin.common.service.instagram;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix="instagram-settings")
@Data
public class InstagramSetting {
    private String apiid;

    /** apisecret */
    private String apisecret;

    /** host */
    private String host;

    /** callback */
    private String callback;
}
