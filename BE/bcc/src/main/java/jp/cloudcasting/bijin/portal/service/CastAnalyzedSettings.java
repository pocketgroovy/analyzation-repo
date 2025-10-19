package jp.cloudcasting.bijin.portal.service;

import java.util.List;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;
import lombok.Data;

/**
 * Sitemap config
 *
 */
@Component
@ConfigurationProperties(prefix="castanalyzed")
@Data
public class CastAnalyzedSettings {
    private List<Map<String, String>> notifyTo;
}
