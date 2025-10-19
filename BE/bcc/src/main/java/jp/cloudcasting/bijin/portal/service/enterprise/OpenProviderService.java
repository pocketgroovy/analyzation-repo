package jp.cloudcasting.bijin.portal.service.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import jp.cloudcasting.bijin.portal.form.CreateModelForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class OpenProviderService {
    @Autowired
    private ClientRegistrationRepository clientRegistrationRepository;

    @Value("#{${oidc.oauth.sytem-type}}")
    private HashMap<Integer, String> systemTypeMap;

    @Autowired
    HttpSession session;


    public String getOauth2AuthenticationUrl(Integer systemConnID, String funtion){
        String oauth2AuthenticationUrl = null;
        if (systemConnID != null){
            String registrationID = funtion + "-" + systemTypeMap.get(systemConnID);
            ClientRegistration clientRegistration = clientRegistrationRepository.findByRegistrationId(registrationID);
            if (clientRegistration != null){
                oauth2AuthenticationUrl = Constants.OpenProvider.PRE_AUTHORIZE_URL + registrationID;
            }
        }
        return oauth2AuthenticationUrl;
    }

    public void setAuthenticationWhenLinkOPBySession(AuthModelDto authModelDto, String uidHashed){
//        Set<GrantedAuthority> authorities = (Set<GrantedAuthority>) session.getAttribute(Constants.OpenProvider.SESSION_AUTHORITIES_NAME + uidHashed);
//        BijinUserDetails userDetails = new BijinUserDetails(authModelDto.getEmail(), "", authModelDto);
//        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
        SecurityContextHolder.getContext().setAuthentication((Authentication) session.getAttribute(Constants.OpenProvider.SESSION_AUTHORITIES_NAME + uidHashed));
    }

    public void setAuthenticationWhenLinkOP(AuthModelDto authModelDto){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        BijinUserDetails userDetails = new BijinUserDetails(authModelDto.getEmail(), "", authModelDto);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, authentication.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }
}
