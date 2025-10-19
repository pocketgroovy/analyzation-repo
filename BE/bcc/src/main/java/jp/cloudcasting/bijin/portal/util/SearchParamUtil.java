package jp.cloudcasting.bijin.portal.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class SearchParamUtil {
    public static String getClientId(final String target){

        String result = null;
        String of_check = "CC";
        String regex = "[1-9](.+$)";

        if(target != null){
            // 「CC」から開始する文字列か
            if (target.startsWith(of_check)){
                Pattern pattern = Pattern.compile(regex);
                Matcher matcher = pattern.matcher(target);
                if (matcher.find()){
                    //前方から0以外の数値を確認したら行末まで取得
                    result = matcher.group(0);
                }
            } else {
                try {
                    //そのまま数値化できるか
                    Integer.parseInt(target);
                    result = target;
                } catch (NumberFormatException nfex) {
                    //BigIntObfuscatorで文字列化されているか確認
                    result = BigIntObfuscator.listDeobfuscate(target).toString();
                }
            }
        }
        return result;
    }
}
