package jp.cloudcasting.bijin.v2.model.enums;

import jp.cloudcasting.bijin.v2.util.EnumUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * bank_account.account_type column
 */
@RequiredArgsConstructor
@Getter
public enum BankAccountType {
    // 普通
    NORMAL(1),

    // 当座
    TEMP(2);

    private final byte value;

    BankAccountType(Integer v) {
        this.value = v.byteValue();
    }

    public static BankAccountType getEnum(Byte value) {
        return EnumUtils.getEnum(value, BankAccountType.class, BankAccountType::getValue);
    }
}
