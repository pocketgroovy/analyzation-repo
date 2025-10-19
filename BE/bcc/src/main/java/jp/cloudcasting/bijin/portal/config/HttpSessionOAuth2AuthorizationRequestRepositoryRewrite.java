package jp.cloudcasting.bijin.portal.config;

import java.lang.reflect.Field;
import java.util.Random;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jp.cloudcasting.bijin.portal.Constants;
import lombok.SneakyThrows;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.util.Assert;

public class HttpSessionOAuth2AuthorizationRequestRepositoryRewrite implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
        private static final String DEFAULT_AUTHORIZATION_REQUEST_ATTR_NAME =
                org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository.class.getName() +  ".AUTHORIZATION_REQUEST";
        private final String sessionAttributeName = DEFAULT_AUTHORIZATION_REQUEST_ATTR_NAME;

        @Override
        public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
            Assert.notNull(request, "request cannot be null");
            HttpSession session = request.getSession(false);
            if (session != null) {
                return (OAuth2AuthorizationRequest) session.getAttribute(this.sessionAttributeName);
            }
            return null;
        }

        @SneakyThrows
        @Override
        public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest, HttpServletRequest request,
                                             HttpServletResponse response) {
            Assert.notNull(request, "request cannot be null");
            Assert.notNull(response, "response cannot be null");
            if (authorizationRequest == null) {
                this.removeAuthorizationRequest(request);
                return;
            }
            long generatedLong = new Random().nextLong();
            String authorizationUri = authorizationRequest.getAuthorizationUri() + "?" + Constants.OpenProvider.NONCE + "=" + generatedLong;
            Field field = FieldUtils.getDeclaredField(OAuth2AuthorizationRequest.class, "authorizationUri", true);
            FieldUtils.writeField(field, authorizationRequest, authorizationUri);
            request.getSession().setAttribute(this.sessionAttributeName, authorizationRequest);
            request.getSession().setAttribute(Constants.OpenProvider.NONCE + authorizationRequest.getClientId(), generatedLong);
        }

        @Override
        public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request) {
            Assert.notNull(request, "request cannot be null");
            OAuth2AuthorizationRequest authorizationRequest = this.loadAuthorizationRequest(request);
            if (authorizationRequest != null) {
                request.getSession().removeAttribute(this.sessionAttributeName);
            }
            return authorizationRequest;
        }
    }
