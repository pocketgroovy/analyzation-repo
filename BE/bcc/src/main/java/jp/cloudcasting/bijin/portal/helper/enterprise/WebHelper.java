package jp.cloudcasting.bijin.portal.helper.enterprise;

import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class WebHelper {

    private static String BASE_URL = "https://cloudcasting.jp";
    private static String URL_TO_REGISTER_CAST = "/cast/public/register/agency?code=";
    private static String URL_TO_REGISTER_CLIENT = "/client/public/register/agency?code=";

    public String makeBaseUrl(HttpServletRequest request) {

        String schema = request.getScheme();
        String name = request.getServerName();
        int port = request.getServerPort();

        String url = schema + "://" + name;
        if (port != 80 && port != 443) {
            url += ":" + (new Integer(port).toString());
        }

        return url;
    }

    public String makeUrlToRegisterCast(HttpServletRequest request, String agencyCode) {
        String urlToRegisterCast = BASE_URL + URL_TO_REGISTER_CAST + agencyCode;
        return urlToRegisterCast;
    }

    public String makeUrlToRegisterClient(HttpServletRequest request, String agencyCode) {
        String urlToRegisterClient = BASE_URL + URL_TO_REGISTER_CLIENT + agencyCode;
        return urlToRegisterClient;
    }

}
