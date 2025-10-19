package jp.cloudcasting.bijin.v2.model.enums;

import jp.cloudcasting.bijin.v2.util.EnumUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum OrderType {
    REMUNERATION(0),

    INCREASE(1);

    private final byte value;

    OrderType(Integer value) {
        this.value = value.byteValue();
    }

    public static OrderType getEnum(Byte value) {
        return EnumUtils.getEnum(value, OrderType.class, OrderType::getValue);
    }
}
