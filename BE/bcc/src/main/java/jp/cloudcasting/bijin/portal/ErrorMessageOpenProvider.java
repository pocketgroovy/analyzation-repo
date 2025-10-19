package jp.cloudcasting.bijin.portal;


import java.util.HashMap;
import java.util.Map;

public class ErrorMessageOpenProvider {
    public static final Map<Integer, String> MESSAGE =
            new HashMap<Integer, String>() {
                {
                    put(1, "このメールアドレスはすでに別のアカウントで使用されています");
                    put(2, "このアカウントはクラウドキャスティングと連携していません");
            };
    };

}
