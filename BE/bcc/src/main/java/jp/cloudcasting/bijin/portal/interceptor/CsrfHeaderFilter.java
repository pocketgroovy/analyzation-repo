package jp.cloudcasting.bijin.portal.interceptor;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

/**
 * クッキーにトークンを設定する.
 * @see <a href="http://spring.io/guides/tutorials/spring-security-and-angular-js/">spring-security-and-angular-js</a>
 */
public class CsrfHeaderFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());

        ArrayList<String> uriList = new ArrayList<>();
        uriList.add("/admin/");
        uriList.add("/client/");
        uriList.add("/subscriber/");
        uriList.add("/enterprise/");
        uriList.add("/cast/");


        if  (!request.getRequestURI().contains("/api")) {
            for (String uri: uriList) {
                if(request.getRequestURI().contains(uri)) {
                    if (Objects.nonNull(request.getQueryString())) {
                        String pathName = request.getRequestURI() + "?" + request.getQueryString();
                        request.getSession().setAttribute("beforeLoginUrl", pathName);
                    } else {
                        request.getSession().setAttribute("beforeLoginUrl", request.getRequestURI());
                    }

                }
            }
        }

        if (csrf != null) {
            Cookie cookie = WebUtils.getCookie(request, "XSRF-TOKEN");
            String token = csrf.getToken();
            if (cookie==null || token!=null && !token.equals(cookie.getValue())) {
                cookie = new Cookie("XSRF-TOKEN", token);
                cookie.setPath("/");
                response.addCookie(cookie);
            }
        }
        filterChain.doFilter(request, response);
    }
}
