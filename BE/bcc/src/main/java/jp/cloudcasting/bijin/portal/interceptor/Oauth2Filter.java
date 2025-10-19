package jp.cloudcasting.bijin.portal.interceptor;

import com.google.gson.Gson;
import com.nimbusds.jwt.SignedJWT;
import jp.cloudcasting.bijin.portal.Constants;
import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

public class Oauth2Filter extends OncePerRequestFilter {
    private static final String AUTHORIZATION_REQUEST_NOT_FOUND_ERROR_CODE = "authorization_request_not_found";
    private static final String CLIENT_REGISTRATION_NOT_FOUND_ERROR_CODE = "client_registration_not_found";
    private ClientRegistrationRepository clientRegistrationRepository;
    private static final String REDIRECT_URL = "/oidc/oauth/callback/.*";

    private OAuth2AuthorizedClientService authorizedClientService;
    private AuthorizationRequestRepository<OAuth2AuthorizationRequest> authorizationRequestRepository =
            new HttpSessionOAuth2AuthorizationRequestRepository();

    private AuthenticationManager authenticationManager;

    private AuthenticationDetailsSource authenticationDetailsSource;

    public Oauth2Filter(ClientRegistrationRepository clientRegistrationRepository, OAuth2AuthorizedClientService authorizedClientService, AuthenticationManager authenticationManager, AuthenticationDetailsSource authenticationDetailsSource) {
        this.clientRegistrationRepository = clientRegistrationRepository;
        this.authorizedClientService = authorizedClientService;
        this.authenticationManager = authenticationManager;
        this.authenticationDetailsSource = authenticationDetailsSource;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        try {
            String url = request.getRequestURI();
            SecurityContext sc = SecurityContextHolder.getContext();
            if (url.matches(REDIRECT_URL) && !isLoginOP(sc.getAuthentication())) {
                OAuth2AuthorizationRequest authorizationRequest = this.authorizationRequestRepository.loadAuthorizationRequest(request);
                if (authorizationRequest == null) {
                    OAuth2Error oauth2Error = new OAuth2Error(AUTHORIZATION_REQUEST_NOT_FOUND_ERROR_CODE);
                    throw new OAuth2AuthenticationException(oauth2Error, oauth2Error.toString());
                }
                this.authorizationRequestRepository.removeAuthorizationRequest(request);

                String registrationId = (String) authorizationRequest.getAdditionalParameters().get(OAuth2ParameterNames.REGISTRATION_ID);
                ClientRegistration clientRegistration = this.clientRegistrationRepository.findByRegistrationId(registrationId);
                if (clientRegistration == null) {
                    OAuth2Error oauth2Error = new OAuth2Error(CLIENT_REGISTRATION_NOT_FOUND_ERROR_CODE,
                            "Client Registration not found with Id: " + registrationId, null);
                    throw new OAuth2AuthenticationException(oauth2Error, oauth2Error.toString());
                }

                JSONObject objToken = restTemplatePostReturnJSONObject(clientRegistration.getProviderDetails().getTokenUri()
                        , getEntityTokenEnpoint(clientRegistration.getClientId()
                                , clientRegistration.getClientSecret()
                                , authorizationRequest.getRedirectUri()
                                , request.getParameter(OAuth2ParameterNames.CODE)));

                SignedJWT decodedJWT;
                decodedJWT = SignedJWT.parse(objToken.getString("id_token"));
                String nonceResponce = decodedJWT.getJWTClaimsSet().getClaim(Constants.OpenProvider.NONCE).toString();
                String accessTokenStr = objToken.getString("access_token");

                String nonceSession = request.getSession().getAttribute(Constants.OpenProvider.NONCE + clientRegistration.getClientId()).toString();
                request.getSession().removeAttribute(Constants.OpenProvider.NONCE + clientRegistration.getClientId());

                if (!nonceSession.equals(nonceResponce)) {
                    throw new Exception();
                }

                JSONObject objectTokenResult = restTemplatePostReturnJSONObject(clientRegistration.getProviderDetails().getUserInfoEndpoint().getUri(),
                        getEntityUserEnpoint(accessTokenStr));

                Set<GrantedAuthority> authorities = new HashSet<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_MODEL"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                HashMap<String, Object> result = new Gson().fromJson(objectTokenResult.toString(), HashMap.class);

                OAuth2User oAuth2User = new DefaultOAuth2User(authorities, result, "sub");
                LocalDateTime dateTime = LocalDateTime.now();
                Instant issuedAt = dateTime.atZone(ZoneId.of("Asia/Tokyo")).toInstant();
                LocalDateTime dateTimeExpires = dateTime.plusMinutes(Integer.parseInt(objToken.get("expires_in").toString()));
                Instant expiresAt = dateTimeExpires.atZone(ZoneId.of("Asia/Tokyo")).toInstant();
                OAuth2AccessToken accessToken = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, objToken.get("access_token").toString(), issuedAt, expiresAt);

                OAuth2AuthenticationToken oauth2Authentication = new OAuth2AuthenticationToken(
                        oAuth2User,
                        authorities,
                        clientRegistration.getRegistrationId());

                OAuth2AuthorizedClient authorizedClient = new OAuth2AuthorizedClient(
                        clientRegistration,
                        oauth2Authentication.getName(),
                        accessToken);
                this.authorizedClientService.saveAuthorizedClient(authorizedClient, oauth2Authentication);
                sc.setAuthentication(oauth2Authentication);
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_TEMPORARY_REDIRECT);
            response.setHeader("Location", request.getContextPath() + "/oidc/error/connect");
        }
        filterChain.doFilter(request, response);
    }

    private JSONObject restTemplatePostReturnJSONObject(String url, HttpEntity<?> entity) {
        RestTemplate restTemplate = new RestTemplate();
        HttpEntity<String> responseApi = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        return new JSONObject(responseApi.getBody());
    }

    private HttpEntity<?> getEntityTokenEnpoint(String clientId, String clientSecret, String redirectUri, String code) {
        String author = Base64.getEncoder().encodeToString((
                clientId + ":" + clientSecret).getBytes());
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + author);

        MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
        map.add("grant_type", "authorization_code");
        map.add("redirect_uri", redirectUri);
        map.add("code", code);
        return new HttpEntity<>(map, headers);
    }

    private HttpEntity<?> getEntityUserEnpoint(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);

        MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
        return new HttpEntity<>(map, headers);
    }

    public static Map<String, String> getQueryMap(String url) {
        String[] urlParams = url.split("\\?");
        String[] params = urlParams[1].split("&");
        Map<String, String> map = new HashMap<String, String>();

        for (String param : params) {
            String name = param.split("=")[0];
            String value = param.split("=")[1];
            map.put(name, value);
        }
        return map;
    }

    private boolean isLoginOP(Authentication authentication) {
        return (authentication != null && (authentication.getClass().isAssignableFrom(OAuth2AuthenticationToken.class) || authentication.getClass().isAssignableFrom(AnonymousAuthenticationToken.class)));
    }
}
