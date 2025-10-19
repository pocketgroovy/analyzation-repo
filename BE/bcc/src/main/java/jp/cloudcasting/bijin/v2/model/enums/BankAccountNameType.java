package jp.cloudcasting.bijin.v2.model.enums;

import jp.cloudcasting.bijin.v2.util.EnumUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * bank_account.account_name_type column
 */
@RequiredArgsConstructor
@Getter
public enum BankAccountNameType {
    // 個人名義
    PERSONAL(1),

    // 法人名義
    LEGAL(0);

    private final byte value;

    BankAccountNameType(Integer v) {
        this.value = v.byteValue();
    }

    public static BankAccountNameType getEnum(Byte value) {
        if (value == null) {
            return null;
        }
        return EnumUtils.getEnum(value, BankAccountNameType.class, BankAccountNameType::getValue);
    }
}
