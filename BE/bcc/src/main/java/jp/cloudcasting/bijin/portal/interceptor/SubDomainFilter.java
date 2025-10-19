package jp.cloudcasting.bijin.portal.interceptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.GenericFilterBean;
import org.springframework.web.util.WebUtils;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import jp.cloudcasting.bijin.portal.interceptor.SubDomainHttpServletRequestWrapper;
import jp.cloudcasting.bijin.portal.util.SubDomainConfig;

@Component
public class SubDomainFilter extends GenericFilterBean {

    @Autowired
    SubDomainConfig subDomainConfig;

    @Override
    protected void initFilterBean() throws ServletException {
        // 初期化処理を行う。このメソッドはアプリケーション起動時に呼び出される。
    }

    @Override
    public void destroy() {
        // アプリケーション終了時に行う処理を実装する
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain)
            throws IOException, ServletException {

        // サブドメインラッパーを実体化
        SubDomainHttpServletRequestWrapper httpRequest = new SubDomainHttpServletRequestWrapper(
                (HttpServletRequest) request);

        // サブドメインを取得
        String subDomain = getSubDomain((HttpServletRequest) request);

        // apiサブドメインの取得に成功したらフィルターを実行して終了
        if (subDomain != null) {
            httpRequest.addHeader("X-SUBDOMAIN", "alliance");
            httpRequest.addHeader("X-ALLIANCE", subDomain);
        } else {
            // サブドメインのアクセスではない時、他のヘッダー
            httpRequest.addHeader("X-SUBDOMAIN", "");
        }

        filterChain.doFilter(httpRequest, response);
    }

    /**
     * ヘッダー判定部 apiとしてのアクセスかを判定する
     * 
     * @param httpRequest
     * @return
     */
    private String getSubDomain(HttpServletRequest httpRequest) {

        for (String subDomain : subDomainConfig.getSubDomain()) {
            if (subDomainConfig.isLocal()) {
                if (httpRequest.getHeader("host").matches(subDomain + "\\." + ".*")) {
                    return subDomain;
                }
            } else {
                // ステージング・本番用
                if (httpRequest.getHeader("X-HOST").matches(subDomain + "\\." + ".*")) {
                    return subDomain;
                }
            }
        }
        return null;
    }
}