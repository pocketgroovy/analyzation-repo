package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.portal.context.Context;
import jp.cloudcasting.bijin.portal.context.RequestContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.http.HttpServletRequest;

@Configuration
public class ContextConfig {
    @Bean
    public Context context(HttpServletRequest request) {
        return new RequestContext(request);
    }
}