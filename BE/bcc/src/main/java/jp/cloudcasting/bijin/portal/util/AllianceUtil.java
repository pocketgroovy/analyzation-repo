package jp.cloudcasting.bijin.portal.util;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

public class AllianceUtil {
    public static String getSubdomain(HttpServletRequest request) {
        return Objects.nonNull(request.getHeader("X-ALLIANCE")) ? request.getHeader("X-ALLIANCE") : null;
    }
}
