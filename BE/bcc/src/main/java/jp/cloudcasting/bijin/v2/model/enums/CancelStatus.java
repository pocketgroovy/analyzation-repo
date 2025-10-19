package jp.cloudcasting.bijin.v2.model.enums;

import jp.cloudcasting.bijin.v2.util.EnumUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum CancelStatus {
    WAIT(0),
    APPROVE(1),
    REJECT(2);

    private final byte value;

    CancelStatus(Integer v) {
        this.value = v.byteValue();
    }

    public static CancelStatus getEnum(Byte value) {
        return EnumUtils.getEnum(value, CancelStatus.class, CancelStatus::getValue);
    }
}
