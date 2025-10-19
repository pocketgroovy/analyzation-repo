package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
import jp.cloudcasting.bijin.common.repository.AgencyRepository;
import jp.cloudcasting.bijin.common.repository.UserRepository;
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

@Component
public class EnterpriseAgentAuthenticationProvider implements AuthenticationProvider {

    @Autowired
    UserRepository userRepository;

    @Autowired
    AgencyRepository agencyRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        final String email = authentication.getName();
        final String password = authentication.getCredentials().toString();
        HttpServletRequest request  = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        if("/enterprise/login".equals(request.getRequestURI().toString())){
            Optional<Agency> agent = agencyRepository.mailCheck(email);
            if (agent.isPresent() && passwordEncoder.matches(password,agent.get().getPassword())) {
                Optional<UserForLogin> user = userRepository.findByAgencyUser(agent.get().getUserId());
                
                final AuthUserDto dto = new AuthUserDto(agent.get(), user.get());
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                authorities.add(new SimpleGrantedAuthority("ROLE_AGENT"));
                BijinUserDetails details = new BijinUserDetails(email, password, dto);
                return new UsernamePasswordAuthenticationToken(details, password, authorities);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
