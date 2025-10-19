package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.repository.ModelRepository;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.portal.dto.AuthModelDto;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import jp.cloudcasting.bijin.portal.service.DatabaseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ModelAuthenticationProvider implements AuthenticationProvider {

	@Autowired
	UserRepository userRepository;

	@Autowired
	MessagePasswordEncoderConfig messagePasswordEncoderConfig;
	
	@Autowired
	ModelRepository modelRepository;
	
	@Autowired
    DatabaseService databaseService;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		final String email = authentication.getName();
		final String password = authentication.getCredentials().toString();
		HttpServletRequest request  = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

		if("/cast/login".equals(request.getRequestURI().toString()) || "/op/withlab/login".equals(request.getRequestURI()) || "/op/cocreco/login".equals(request.getRequestURI())){
			Optional<Model> model = modelRepository.findLoginModel(email);
			if (model.isPresent() && model.get().getUser().getPassword().equals(messagePasswordEncoderConfig.encodePassword(password,model.get().getSalt()))) {
				Client client = null;
				if(model.get().getAgencyCode() != null){
					client = databaseService.getOrganizerByCode(model.get().getAgencyCode()).orElse(null);
				}
				final AuthModelDto dto = new AuthModelDto(model.get(), client);
				List<GrantedAuthority> authorities = new ArrayList<>();
				authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
				authorities.add(new SimpleGrantedAuthority("ROLE_MODEL"));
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
