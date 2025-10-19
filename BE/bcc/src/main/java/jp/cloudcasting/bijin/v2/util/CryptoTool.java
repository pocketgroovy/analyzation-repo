package jp.cloudcasting.bijin.v2.util;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class CryptoTool {

    private final String secretKey;

    public static CryptoTool init() {
        return new CryptoTool(Crypto.makesecretKey(16));
    }

    public static CryptoTool of(String secretKey) {
        Assert.isTrue(StringUtils.isNotBlank(secretKey), "secretKey can not be blank");
        return new CryptoTool(secretKey);
    }

    public String encrypt(String text) {
        return Crypto.encrypt(text, secretKey);
    }

    public String decrypt(String text) {
        return Crypto.decrypt(text, secretKey);
    }
}
