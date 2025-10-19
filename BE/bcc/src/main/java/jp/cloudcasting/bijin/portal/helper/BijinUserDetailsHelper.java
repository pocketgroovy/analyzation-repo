package jp.cloudcasting.bijin.portal.helper;

import jp.cloudcasting.bijin.common.entity.UserForLogin;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import jp.cloudcasting.bijin.portal.service.DatabaseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

@Component
public class BijinUserDetailsHelper implements UserDetailsService {
	public static final byte ACTIVE_USER = (byte) 1;
	private static final Map<String, Byte> USER_TYPE_ID_FROM_LOGIN_URL_MAP = createUserTypeIdFromLoginURLMap();
	private static Map<String, Byte> createUserTypeIdFromLoginURLMap() {
		Map<String, Byte> map = new HashMap<String, Byte>();
		map.put("/admin/login", (byte)0);
		map.put("/client/login", (byte)1);
		map.put("/organizer/login", (byte)3);
		map.put("/enterprise/login", (byte)3);
		return Collections.unmodifiableMap(map);
	}	
	
	@Autowired
	UserRepository userRepository;	
	
	@Autowired
	DatabaseService databaseService;
    
	@Override
	public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
		HttpServletRequest request  = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		
		Byte typeId = USER_TYPE_ID_FROM_LOGIN_URL_MAP.get(request.getRequestURI().toString());
		
		Optional<UserForLogin> user = userRepository.mailCheckForLogin(userName, typeId);

		final String subdomain = request.getParameter("subdomain");

		if (user.isPresent() && user.get().getUserStatus() == ACTIVE_USER) {
			if (user.get().getTypeId() == 1 && StringUtils.isNotEmpty(subdomain)) {
				throw new UsernameNotFoundException("Requested user not have a specified domain.");
			} else if(user.get().getTypeId() == 0){
				Integer adminRole = 0;
				return new BijinUserDetails(user.get(), adminRole);
			} else {
				return new BijinUserDetails(user.get());
			}
		}

		throw new UsernameNotFoundException("Requested user not found.");
	}

}
