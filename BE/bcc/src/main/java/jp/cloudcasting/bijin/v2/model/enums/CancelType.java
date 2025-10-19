package jp.cloudcasting.bijin.v2.model.enums;

import jp.cloudcasting.bijin.v2.util.EnumUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CancelType {
    // 普通
    CAST(0, "キャスト都合"),

    // 当座
    CLIENT(1, "クライアント都合");

    private final byte value;
    private final String name;

    CancelType(Integer v, String name) {
        this.value = v.byteValue();
        this.name = name;
    }

    public static CancelType getEnum(Byte value) {
        return EnumUtils.getEnum(value, CancelType.class, CancelType::getValue);
    }
}
