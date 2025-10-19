package jp.cloudcasting.bijin.common.service.facebook;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix="facebook-settings")
@Data
public class FacebookSetting {
        /** apiid */
        private String apiid;

        /** apisecret */
        private String apisecret;

        /** host */
        private String host;

        /** callback */
        private String callback;

}
