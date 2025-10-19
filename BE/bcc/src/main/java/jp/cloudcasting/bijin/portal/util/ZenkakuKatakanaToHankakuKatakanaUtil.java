package jp.cloudcasting.bijin.portal.util;


import org.apache.commons.lang3.StringUtils;

public class ZenkakuKatakanaToHankakuKatakanaUtil {
    private static final char[] ZENKAKU_KATAKANA = { 'ァ', 'ア', 'ィ', 'イ', 'ゥ',
            'ウ', 'ェ', 'エ', 'ォ', 'オ', 'カ', 'ガ', 'キ', 'ギ', 'ク', 'グ', 'ケ', 'ゲ',
            'コ', 'ゴ', 'サ', 'ザ', 'シ', 'ジ', 'ス', 'ズ', 'セ', 'ゼ', 'ソ', 'ゾ', 'タ',
            'ダ', 'チ', 'ヂ', 'ッ', 'ツ', 'ヅ', 'テ', 'デ', 'ト', 'ド', 'ナ', 'ニ', 'ヌ',
            'ネ', 'ノ', 'ハ', 'バ', 'パ', 'ヒ', 'ビ', 'ピ', 'フ', 'ブ', 'プ', 'ヘ', 'ベ',
            'ペ', 'ホ', 'ボ', 'ポ', 'マ', 'ミ', 'ム', 'メ', 'モ', 'ャ', 'ヤ', 'ュ', 'ユ',
            'ョ', 'ヨ', 'ラ', 'リ', 'ル', 'レ', 'ロ', 'ヮ', 'ワ', 'ヰ', 'ヱ', 'ヲ', 'ン',
            'ヴ', 'ヵ', 'ヶ' };

    private static final String[] HANKAKU_KATAKANA = { "ｧ", "ｱ", "ｨ", "ｲ", "ｩ",
            "ｳ", "ｪ", "ｴ", "ｫ", "ｵ", "ｶ", "ｶﾞ", "ｷ", "ｷﾞ", "ｸ", "ｸﾞ", "ｹ",
            "ｹﾞ", "ｺ", "ｺﾞ", "ｻ", "ｻﾞ", "ｼ", "ｼﾞ", "ｽ", "ｽﾞ", "ｾ", "ｾﾞ", "ｿ",
            "ｿﾞ", "ﾀ", "ﾀﾞ", "ﾁ", "ﾁﾞ", "ｯ", "ﾂ", "ﾂﾞ", "ﾃ", "ﾃﾞ", "ﾄ", "ﾄﾞ",
            "ﾅ", "ﾆ", "ﾇ", "ﾈ", "ﾉ", "ﾊ", "ﾊﾞ", "ﾊﾟ", "ﾋ", "ﾋﾞ", "ﾋﾟ", "ﾌ",
            "ﾌﾞ", "ﾌﾟ", "ﾍ", "ﾍﾞ", "ﾍﾟ", "ﾎ", "ﾎﾞ", "ﾎﾟ", "ﾏ", "ﾐ", "ﾑ", "ﾒ",
            "ﾓ", "ｬ", "ﾔ", "ｭ", "ﾕ", "ｮ", "ﾖ", "ﾗ", "ﾘ", "ﾙ", "ﾚ", "ﾛ", "ﾜ",
            "ﾜ", "ｲ", "ｴ", "ｦ", "ﾝ", "ｳﾞ", "ｶ", "ｹ" };

    private static final char ZENKAKU_KATAKANA_FIRST_CHAR = ZENKAKU_KATAKANA[0];

    private static final char ZENKAKU_KATAKANA_LAST_CHAR = ZENKAKU_KATAKANA[ZENKAKU_KATAKANA.length - 1];

    private static final char[] FULLWIDTH_CHARACTERS = {'ー'};

    private static final String[] HALFWIDTH_CHARACTERS = {"-"};

    private static final char FULLWIDTH_CHARACTER_FIRST_CHAR = FULLWIDTH_CHARACTERS[0];

    private static final char FULLWIDTH_CHARACTER_LAST_CHAR = FULLWIDTH_CHARACTERS[FULLWIDTH_CHARACTERS.length - 1];

    public static String zenkakuKatakanaToHankakuKatakana(char c) {
        if (c >= ZENKAKU_KATAKANA_FIRST_CHAR && c <= ZENKAKU_KATAKANA_LAST_CHAR) {
            return HANKAKU_KATAKANA[c - ZENKAKU_KATAKANA_FIRST_CHAR];
        } else {
            return String.valueOf(c);
        }
    }

    public static String zenkakuKatakanaToHankakuKatakana(String s) {

        if(s == null){
            return "";
        }else{
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < s.length(); i++) {
                char originalChar = s.charAt(i);
                String convertedChar = zenkakuKatakanaToHankakuKatakana(originalChar);
                sb.append(convertedChar);
            }
            return sb.toString();
        }
    }

    public static String zenkakuKatakanaToHankakuKatakanaAndHalfwidth(String s) {

        if (StringUtils.isBlank(s)) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < s.length(); i++) {
            char originalChar = s.charAt(i);
            if (isCharInArray(originalChar, FULLWIDTH_CHARACTERS)) {
                sb.append(zenkakuKatakanaToHankakuKatakanaAndHalfwidth(originalChar));
            } else {
                String convertedChar = zenkakuKatakanaToHankakuKatakana(originalChar);
                sb.append(convertedChar);
            }
        }
        return sb.toString();
    }

    public static String zenkakuKatakanaToHankakuKatakanaAndHalfwidth(char c) {
        if (c >= FULLWIDTH_CHARACTER_FIRST_CHAR && c <= FULLWIDTH_CHARACTER_LAST_CHAR) {
            return HALFWIDTH_CHARACTERS[c - FULLWIDTH_CHARACTER_FIRST_CHAR];
        } else {
            return String.valueOf(c);
        }
    }

    public static boolean isCharInArray(char target, char[] array) {
        for (char c : array) {
            if (c == target) {
                return true;
            }
        }
        return false;
    }
}
