package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.entity.AdminRole;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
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
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@Component
public class SuperAdminAuthenticationProvider  implements AuthenticationProvider {
    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        final String email = authentication.getName();
        final String password = authentication.getCredentials().toString();
        HttpServletRequest request  = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        if("/admin/login".equals(request.getRequestURI().toString())){
            Optional<User> superUser = userRepository.findSuperAdmin();

            if (superUser.isPresent() && email.equals(superUser.get().getEmail()) && passwordEncoder.matches(password,superUser.get().getPassword())) {
            	System.out.println("adminRoleInteger :"+ superUser.get().getAdminRole().getAdminType());
            	final AuthUserDto dto = new AuthUserDto(new UserForLogin(superUser.get()), superUser.get().getAdminRole().getAdminType());
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                authorities.add(new SimpleGrantedAuthority("ROLE_MANAGE_ADMIN"));
                authorities.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
                BijinUserDetails details = new BijinUserDetails(email, password, dto, true);
                return new UsernamePasswordAuthenticationToken(details, password, authorities);
            } else {
            	List<User> manageUser = userRepository.findManageAdmin();
            	if (manageUser != null && manageUser.size() > 0) {
            		for (User user:manageUser) {
            			if(email.equals(user.getEmail()) && passwordEncoder.matches(password,user.getPassword())) {
            				final AuthUserDto dto = new AuthUserDto(new UserForLogin(user), user.getAdminRole().getAdminType());
                        	List<GrantedAuthority> authorities = new ArrayList<>();
                            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                            authorities.add(new SimpleGrantedAuthority("ROLE_MANAGE_ADMIN"));
                            BijinUserDetails details = new BijinUserDetails(email, password, dto,false, true);
                            return new UsernamePasswordAuthenticationToken(details, password, authorities);
            			}
            		}
            		return null;            		

            	} else {
                	return null;
                }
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
