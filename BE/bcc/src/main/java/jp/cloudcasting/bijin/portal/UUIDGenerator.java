package jp.cloudcasting.bijin.portal;

import java.util.UUID;

public class UUIDGenerator {
    private UUIDGenerator() {}
    public static UUID generate() {
        // ランダムなUUIDの生成
        return UUID.randomUUID();
    }
}
