package jp.cloudcasting.bijin.v2.model.dto;

import java.sql.Timestamp;
import java.util.*;
import jp.cloudcasting.bijin.portal.Constants.CHARACTERS;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import jp.cloudcasting.bijin.portal.util.ZenkakuKatakanaToHankakuKatakanaUtil;
import jp.cloudcasting.bijin.v2.util.CryptoTool;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

@Data
@AllArgsConstructor
@ToString
public class BankAccountCsvDto {

    public static final String REGISTER_NUMBER = "登録番号";

    public static final List<List<Object>> HEADERS = Collections.unmodifiableList(
        Arrays.asList(
            Collections.unmodifiableList(
                Arrays.asList(
                    "CDBC001",
                    "CDBC002",
                    "CDBC003",
                    "CDBC004",
                    "CDBC006",
                    "CDBC217",
                    "CDBC270",
                    "CDBC271",
                    "CDBC007",
                    "CDBC011",
                    "CDBC008",
                    "CDBC009",
                    "CDBC109",
                    "CDBC053",
                    "CDBC054",
                    "CDBC055",
                    "CDBC181",
                    "CDBC182",
                    "CDBC183",
                    "CDBC065",
                    "CDBC069",
                    "bank",
                    "CDBC070",
                    "branch",
                    "CDBC074",
                    "CDBC071",
                    "CDBC072",
                    "CDBC073",
                    "CDBC012",
                    "CDBC040",
                    "CDBC110",
                    "CDBC162",
                    ""
                )
            ),
            Collections.unmodifiableList(
                Arrays.asList(
                    "ﾌﾟﾛﾌｨｰﾙｺｰﾄﾞ",
                    "ﾌﾘｶﾞﾅ/ﾆｯｸﾈｰﾑﾌﾘｶﾞﾅ",
                    "本名/ニックネーム",
                    "本名",
                    "本名ﾌﾘｶﾞﾅ",
                    "CC登録日",
                    "登録区分",
                    "登録番号",
                    "郵便番号",
                    "法人番号",
                    "住所",
                    "住所_建物名",
                    "ﾌﾟﾛﾌｨｰﾙｺｰﾄﾞ",
                    "PROD区分",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "ｷｬｽﾄ固定値",
                    "口座名義区分",
                    "銀行番号",
                    "銀行名",
                    "支店番号",
                    "支店名",
                    "口座種別",
                    "口座番号",
                    "口座名義",
                    "名義ﾌﾘｶﾞﾅ",
                    "本名/ニックネーム",
                    "本名/ニックネーム",
                    "【備考】口座名義が本人と異なる理由",
                    "所属",
                    "最終ログイン日時"
                )
            )
        )
    );

    private String name;
    private String kana;
    private String profileCode;
    private String accountNumber;
    private String accountHolderName;
    private String accountHolderNameKana;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String zip;
    private String currentPrefecture;
    private String address1;
    private String address2;
    private Timestamp registerDatetime;
    private Timestamp lastLogin;
    private String remarks;
    private Long organizerId;
    private String taxCode;
    private String businessCode;
    private Byte accountType;
    private String bankCode;
    private String branchCode;
    private String kanaProd;
    private String encryptionKey;
    private Byte accountNameType;
    private String bankName;
    private String branchName;

    public BankAccountCsvDto(
        String name,
        String kana,
        String profileCode,
        String accountNumber,
        String accountHolderName,
        String accountHolderNameKana,
        String lastName,
        String firstName,
        String lastNameKana,
        String firstNameKana,
        String zip,
        Byte currentPrefecturesId,
        String address1,
        String address2,
        Date created,
        String encryptionKey,
        Date lastLogin,
        String remarks,
        Long organizerId,
        String businessCode,
        Byte accountType,
        String bankCode,
        String branchCode,
        String taxCode,
        String kanaProd,
        Byte accountNameType,
        String bankName,
        String branchName
    ) {
        CryptoTool bankAccountCrypto = null;
        if (encryptionKey != null) {
            bankAccountCrypto = CryptoTool.of(encryptionKey);
        }
        this.name = name;
        this.kana = kana;
        this.profileCode = profileCode;
        this.accountNumber = bankAccountCrypto != null ? bankAccountCrypto.decrypt(accountNumber) : "";
        this.accountHolderName = bankAccountCrypto != null ? bankAccountCrypto.decrypt(accountHolderName) : "";
        this.accountHolderNameKana = bankAccountCrypto != null ? bankAccountCrypto.decrypt(accountHolderNameKana) : "";
        this.lastName = lastName;
        this.firstName = firstName;
        this.lastNameKana = lastNameKana;
        this.firstNameKana = firstNameKana;
        this.zip = zip;
        this.currentPrefecture = PrefectureHandler.getPrefectureName(currentPrefecturesId);
        this.address1 = address1;
        this.address2 = address2;
        this.registerDatetime = Objects.isNull(created) ? null : new Timestamp(created.getTime());
        this.encryptionKey = encryptionKey;
        this.lastLogin = Objects.isNull(lastLogin) ? null : new Timestamp(lastLogin.getTime());
        this.remarks = bankAccountCrypto != null ? bankAccountCrypto.decrypt(remarks) : "";
        this.organizerId = organizerId;
        this.businessCode = bankAccountCrypto != null ? bankAccountCrypto.decrypt(businessCode) : "";
        this.accountType = accountType;
        this.bankCode = bankCode;
        this.branchCode = branchCode;
        this.taxCode = bankAccountCrypto != null ? bankAccountCrypto.decrypt(taxCode) : "";
        this.kanaProd = kanaProd;
        this.accountNameType = accountNameType;
        this.bankName = bankName;
        this.branchName = branchName;
    }

    public List<Object> toRow() {
        List<Object> row = new ArrayList<>();
        row.add(formatStr(profileCode));
        row.add(
            Objects.isNull(organizerId)
                ? ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakanaAndHalfwidth(
                    lastNameKana + firstNameKana
                ) +
                "/" +
                ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakanaAndHalfwidth(kana)
                : ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakanaAndHalfwidth(
                    formatStr(lastNameKana)
                ) +
                ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakanaAndHalfwidth(
                    formatStr(firstNameKana)
                ) +
                "/" +
                ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakanaAndHalfwidth(formatStr(kanaProd)) +
                "/" +
                formatStr(remarks)
        );
        row.add(
            Objects.isNull(organizerId)
                ? formatStr(lastName) + formatStr(firstName) + "/" + formatStr(name)
                : " ■【PROD】" +
                formatStr(accountHolderName) +
                CHARACTERS.SPACE +
                formatStr(lastName) +
                formatStr(firstName) +
                CHARACTERS.FORWARD_SLASH +
                formatStr(name)
        );
        row.add(
            Objects.isNull(organizerId) ? formatStr(lastName) + formatStr(firstName) : formatStr(accountHolderName)
        );
        row.add(
            Objects.isNull(organizerId)
                ? ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(lastNameKana + firstNameKana)
                : ""
        );
        row.add(ConvertDateFormatUtil.toDayFormat(registerDatetime));
        row.add(StringUtils.isBlank(taxCode) ? "1" : "0");
        row.add(
            Objects.isNull(organizerId)
                ? (!StringUtils.isBlank(taxCode) ? REGISTER_NUMBER + CHARACTERS.SPACE + formatStr(taxCode) : "")
                : (!StringUtils.isBlank(taxCode) ? REGISTER_NUMBER + CHARACTERS.SPACE + formatStr(taxCode) : "")
        );
        row.add(Objects.isNull(organizerId) ? zip : "");
        row.add(StringUtils.isBlank(businessCode) ? "" : "法人番号" + businessCode);
        row.add(Objects.isNull(organizerId) ? formatStr(currentPrefecture) + formatStr(address1) : "");
        row.add(Objects.isNull(organizerId) ? formatStr(address2) : "");
        row.add(formatStr(profileCode));
        row.add(Objects.isNull(organizerId) ? "2002" : "2001");
        row.add("1006");
        row.add("1001");
        row.add("1006");
        row.add("1");
        row.add("99");
        row.add(Objects.isNull(accountNameType) ? "" : accountNameType);
        row.add(formatStr(bankCode));
        row.add(formatStr(bankName));
        row.add(formatStr(branchCode));
        row.add(formatStr(branchName));
        row.add(Objects.isNull(accountType) ? "" : accountType);
        row.add(formatStr(accountNumber));
        row.add(formatStr(accountHolderName));
        row.add(ZenkakuKatakanaToHankakuKatakanaUtil.zenkakuKatakanaToHankakuKatakana(accountHolderNameKana));
        row.add(
            Objects.isNull(organizerId)
                ? formatStr(lastName) + formatStr(firstName) + "/" + formatStr(name)
                : "■【PROD】" +
                accountHolderName +
                CHARACTERS.SPACE +
                formatStr(lastName) +
                formatStr(firstName) +
                CHARACTERS.FORWARD_SLASH +
                formatStr(name)
        );
        row.add(
            Objects.isNull(organizerId)
                ? formatStr(lastName) + formatStr(firstName) + "/" + formatStr(name)
                : "■【PROD】" +
                accountHolderName +
                CHARACTERS.SPACE +
                formatStr(lastName) +
                formatStr(firstName) +
                CHARACTERS.FORWARD_SLASH +
                formatStr(name)
        );
        row.add(formatStr(remarks));
        row.add(Objects.isNull(organizerId) ? "" : createLinkCastBankAccount(remarks));
        row.add(ConvertDateFormatUtil.toDateFormat(lastLogin));
        return row;
    }

    private static String createLinkCastBankAccount(String str) {
        if (str != null && !str.equals("")) {
            if (str.length() >= 9) {
                return str.substring(0, 4) + str.substring(9);
            } else if (str.length() >= 4) {
                return str.substring(0, 4);
            } else {
                return str;
            }
        }
        return "";
    }

    private static String formatStr(String str) {
        return StringUtils.isBlank(str) ? "" : str;
    }
}
