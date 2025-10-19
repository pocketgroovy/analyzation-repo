package jp.cloudcasting.bijin.portal.util;


public class HiraGanaAndKatakanaUtil {

    private static final String ZENKAKU_KATAKANA_LINE_1 = 
        "ぁあぃいぅ" + 
        "うぇえぉお" + 
        "ァアィイゥ" + 
        "ウェエォオ" +
        "ｧｱｨｲｩ" +
        "ｳｪｴｫｵ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_2 = 
        "かがきぎく" + 
        "ぐけげこご" + 
        "カガキギク" +
        "グケゲコゴ" +
        "ｶｶﾞｷｷﾞｸ" +
        "ｸﾞｹｹﾞｺｺﾞ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_3 = 
        "さざしじす" + 
        "ずせぜそぞ" + 
        "サザシジス" +
        "ズセゼソゾ" +
        "ｻｻﾞｼｼﾞｽ" +
        "ｽﾞｾｾﾞｿｿﾞ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_4 = 
        "ただちぢっ" + 
        "つづてでと" +
        "ど" +
        "タダチヂッ" + 
        "ツヅテデト" + 
        "ド" +
        "ﾀﾀﾞﾁﾁﾞｯ" +
        "ﾂﾂﾞﾃﾃﾞﾄ" +
        "ﾄﾞ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_5 = 
        "なにぬねの" +
        "ナニヌネノ" +
        "ﾅﾆﾇﾈﾉ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_6 = 
        "はばぱひび" +
        "ぴふぶぷへ" +
        "べぺほぼぽ" +
        "ハバパヒビ" +
        "ピフブプヘ" +
        "ベペホボポ" +
        "ヴ" +
        "ﾊﾊﾞﾊﾟﾋﾋﾞ" +
        "ﾋﾟﾌﾌﾞﾌﾟﾍ" +
        "ﾍﾞﾍﾟﾎﾎﾞﾎﾟ" +
        "ｳﾞ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_7 = 
        "まみむめも" + 
        "マミムメモ" +
        "ﾏﾐﾑﾒﾓ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_8 = 
        "ゃやゅゆょ" +
        "よ" +
        "ャヤュユョ" +
        "ヨ" +
        "ｬﾔｭﾕｮ" +
        "ﾖ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_9 = 
        "らりるれろ" +
        "ラリルレロ" +
        "ﾗﾘﾙﾚﾛ"
    ;

    private static final String ZENKAKU_KATAKANA_LINE_10 = 
        "わをん" +
        "ワヲン" +
        "ﾜｦﾝ"
    ;

    public static int getLineNum(String s) {

        if(s == null || s == "") {
            return 0;
        }
        if (ZENKAKU_KATAKANA_LINE_1.contains(s)) {
            return 1;
        } else if (ZENKAKU_KATAKANA_LINE_2.contains(s)) {
            return 2;
        } else if (ZENKAKU_KATAKANA_LINE_3.contains(s)) {
            return 3;
        } else if (ZENKAKU_KATAKANA_LINE_4.contains(s)) {
            return 4;
        } else if (ZENKAKU_KATAKANA_LINE_5.contains(s)) {
            return 5;
        } else if (ZENKAKU_KATAKANA_LINE_6.contains(s)) {
            return 6;
        } else if (ZENKAKU_KATAKANA_LINE_7.contains(s)) {
            return 7;
        } else if (ZENKAKU_KATAKANA_LINE_8.contains(s)) {
            return 8;
        } else if (ZENKAKU_KATAKANA_LINE_9.contains(s)) {
            return 9;
        } else if (ZENKAKU_KATAKANA_LINE_10.contains(s)) {
            return 10;
        }
        return 0;
    }
}

