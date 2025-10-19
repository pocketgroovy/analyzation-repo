package jp.cloudcasting.bijin.portal.service;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Aws 設定値
 */
@Component
@ConfigurationProperties(prefix="amazon-aws")
@Data
class AwsSettings {

    /** アクセスキー */
    private String accessKey;

    /** シークレットキー */
    private String secretKey;
}
