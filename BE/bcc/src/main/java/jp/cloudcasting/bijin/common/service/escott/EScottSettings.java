package jp.cloudcasting.bijin.common.service.escott;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * e-SCOTT 設定値
 */
@Component
@ConfigurationProperties(prefix="e-scott-settings")
@Data
class EScottSettings {

    /** url */
    private String onlineUrl;

    /** マーチャントId */
    private String merchantId;

    /** マーチャントパスワード */
    private String merchantPassword;

    /** 備考 */
    private String remarks;
    
    /** token取得用APIのURL */
    private String apiUrl;

    /** トークン認証コード */
    private String tokenCode;

}
