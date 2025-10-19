package jp.cloudcasting.bijin.portal.service;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import java.util.Map;


/**
 * Featureマッピング表
 */
@Component
@PropertySource("classpath:featureprops.properties")
@ConfigurationProperties(prefix="feature")
@Data
public class FeatureSettings {

    private Map<String, String> idm;

    public Map<String, String> getIdm() {
        return idm;
    }

    public void setFeatureMap(Map<String, String> idm) {
        this.idm = idm;
    }
}
