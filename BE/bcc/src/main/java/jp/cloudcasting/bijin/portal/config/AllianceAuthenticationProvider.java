package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.common.entity.AllianceCustomCommon;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.common.repository.AllianceRepository;
import jp.cloudcasting.bijin.common.repository.AllianceCustomCommonRepository;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;

import jp.cloudcasting.bijin.portal.Constants;

@Component
public class AllianceAuthenticationProvider implements AuthenticationProvider {

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceCustomCommonRepository allianceCustomCommonRepository;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        final String email = authentication.getName();
        final String password = authentication.getCredentials().toString();
        HttpServletRequest request  = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        final String subdomain = request.getParameter("subdomain");

        if(StringUtils.isNotEmpty(subdomain)){
            Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
            if(alliance.isPresent()){
                Optional<UserForLogin> user = userRepository.mailCheckForLogin(email, Constants.Common.AccountType.CLIENT_ACCOUNT_ID, alliance.get().getId());
                if(user.isPresent() && passwordEncoder.matches(password,user.get().getPassword()) && user.get().getUserStatus() == 1){
                    AllianceCustomCommon allianceCustomCommon = allianceCustomCommonRepository.findById(alliance.get().getId()).orElse(null);
                    final AuthUserDto dto = new AuthUserDto(user.get(), subdomain, allianceCustomCommon);
                    List<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_ALLIANCE"));
                    BijinUserDetails details = new BijinUserDetails(email, password, dto);
                    return new UsernamePasswordAuthenticationToken(details, password, authorities);
                }
            }
        }
        return null;

    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
