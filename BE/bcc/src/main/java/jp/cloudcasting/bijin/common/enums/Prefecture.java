package jp.cloudcasting.bijin.common.enums;

public enum Prefecture {
    HOKKAIDO((byte) 1, "北海道"),
    AOMORI((byte) 2, "青森県"),
    IWATE((byte) 3, "岩手県"),
    MIYAGI((byte) 4, "宮城県"),
    AKITA((byte) 5, "秋田県"),
    YAMAGATA((byte) 6, "山形県"),
    FUKUSHIMA((byte) 7, "福島県"),
    IBARAKI((byte) 8, "茨城県"),
    TOCHIGI((byte) 9, "栃木県"),
    GUNMA((byte) 10, "群馬県"),
    SAITAMA((byte) 11, "埼玉県"),
    CHIBA((byte) 12, "千葉県"),
    TOKYO((byte) 13, "東京都"),
    KANAGAWA((byte) 14, "神奈川県"),
    NIIGATA((byte) 15, "新潟県"),
    TOYAMA((byte) 16, "富山県"),
    ISHIKAWA((byte) 17, "石川県"),
    FUKUI((byte) 18, "福井県"),
    YAMANASHI((byte) 19, "山梨県"),
    NAGANO((byte) 20, "長野県"),
    GIFU((byte) 21, "岐阜県"),
    SHIZUOKA((byte) 22, "静岡県"),
    AICHI((byte) 23, "愛知県"),
    MIE((byte) 24, "三重県"),
    SHIGA((byte) 25, "滋賀県"),
    KYOTO((byte) 26, "京都府"),
    OSAKA((byte) 27, "大阪府"),
    HYOGO((byte) 28, "兵庫県"),
    NARA((byte) 29, "奈良県"),
    WAKAYAMA((byte) 30, "和歌山県"),
    TOTTORI((byte) 31, "鳥取県"),
    SHIMANE((byte) 32, "島根県"),
    OKAYAMA((byte) 33, "岡山県"),
    HIROSHIMA((byte) 34, "広島県"),
    YAMAGUCHI((byte) 35, "山口県"),
    TOKUSHIMA((byte) 36, "徳島県"),
    KAGAWA((byte) 37, "香川県"),
    EHIME((byte) 38, "愛媛県"),
    KOCHI((byte) 39, "高知県"),
    FUKUOKA((byte) 40, "福岡県"),
    SAGA((byte) 41, "佐賀県"),
    NAGASAKI((byte) 42, "長崎県"),
    KUMAMOTO((byte) 43, "熊本県"),
    OITA((byte) 44, "大分県"),
    MIYAZAKI((byte) 45, "宮崎県"),
    KAGOSHIMA((byte) 46, "鹿児島県"),
    OKINAWA((byte) 47, "沖縄県"),
    OVERSEAS((byte) 99, "海外");

    private final byte id;
    private final String text;

    Prefecture(byte id, String text) {
        this.id = id;
        this.text = text;
    }

    /**
     * Get Prefecture text
     *
     * @param prefectureId Prefecture number
     * @return value of Prefecture text
     */
    public static String getText(Byte prefectureId) {
        if (prefectureId != null) {
            for (Prefecture prefecture : values()) {
                if (prefecture.id == prefectureId) {
                    return prefecture.text;
                }
            }
        }
        return "";
    }

    /**
     * Get Prefecture ID
     *
     * @param prefectureText Prefecture text
     * @return value of Prefecture id
     */
    public static Byte getId(String prefectureText) {
        for (Prefecture prefecture : values()) {
            if (prefecture.text.equalsIgnoreCase(prefectureText)) {
                return prefecture.id;
            }
        }
        return null;
    }

    public static boolean validPrefectureId(Byte prefectureId) {
        if (prefectureId == null || prefectureId < 1)
            return false;
        else {
            for (Prefecture prefecture : values()) {
                if (prefecture.id == prefectureId) {
                    return true;
                }
            }
        }
        return false;
    }
}
