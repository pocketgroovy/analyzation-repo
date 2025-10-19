package jp.cloudcasting.bijin.common.service;

import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service for the AuthenticationCommon class
 */
@Service
public class AuthenticationCommon {
    /**
     * update auth
     * @param authModelDto
     */
    public void setAuthentication(AuthModelDto authModelDto){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        BijinUserDetails userDetails = new BijinUserDetails(authModelDto.getEmail(), "", authModelDto);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, authentication.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }
}
