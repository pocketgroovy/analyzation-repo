package jp.cloudcasting.bijin.portal.controller.api;

import jp.cloudcasting.bijin.common.dto.BaseResponseDto;
import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.common.entity.AllianceCustomCommon;
import jp.cloudcasting.bijin.common.entity.User;
import jp.cloudcasting.bijin.common.entity.UserForLogin;
import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.common.repository.AllianceCustomCommonRepository;
import jp.cloudcasting.bijin.common.repository.AllianceRepository;
import jp.cloudcasting.bijin.common.repository.UserRepository;
import jp.cloudcasting.bijin.common.response.Ok;
import jp.cloudcasting.bijin.common.response.Permission;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AuthUserDto;
import jp.cloudcasting.bijin.portal.dto.BijinUserDetails;
import jp.cloudcasting.bijin.portal.helper.BijinUserDetailsHelper;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

import static jp.cloudcasting.bijin.portal.helper.BijinUserDetailsHelper.ACTIVE_USER;

@RestController
@RequestMapping("login/api")
public class LoginController {
    private final CsrfTokenRepository csrfTokenRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    DatabaseService databaseService;

    @Autowired
    AllianceRepository allianceRepository;

    @Autowired
    AllianceCustomCommonRepository allianceCustomCommonRepository;

    @Autowired
    Ok ok;

    @Autowired
    Permission permission;

    public LoginController(CsrfTokenRepository csrfTokenRepository) {
        this.csrfTokenRepository = csrfTokenRepository;
    }

    @Autowired
    BijinUserDetailsHelper bijinUserDetailsHelper;

    @GetMapping("/csrf-token")
    public ResponseEntity<String> getCsrfToken(HttpServletRequest request) {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return ResponseEntity.ok(csrfToken.getToken());
    }

    @PostMapping("/client")
    public ResponseEntity<BaseResponseDto> loginClient(@RequestPart("email") String email,
                                                       @RequestPart("password") String password,
                                                       @RequestPart("csrf") String csrfToken,
                                                       HttpServletRequest request){
        Map<String, Object> result = new HashMap<>();
        Optional<UserForLogin> user = userRepository.mailCheckForLogin(email , (byte) 1);
        final String subdomain = request.getParameter("subdomain");

        if(StringUtils.isNotBlank(subdomain)){
            throw new BCCException("Requested user not have a specified domain.");
        }

        CsrfToken csrfTokenRequest = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        String csrfTokenCheck = csrfTokenRequest.getToken();

        if(user.isPresent()
                && user.get().getUserStatus() == ACTIVE_USER
                && passwordEncoder.matches(password, user.get().getPassword())
                && csrfToken.equals(csrfTokenCheck)){
            BijinUserDetails details = new BijinUserDetails(user.get());
            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority(Constants.User.Role.USER));
            authorities.add(new SimpleGrantedAuthority(Constants.User.Role.CLIENT));
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(details, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            result.put("loginSuccess", true);
        } else {
            result.put("loginSuccess", false);
        }
        result.put("beforeLoginUrl", request.getSession().getAttribute("beforeLoginUrl"));
        return ok.response(result);
    }

    @PostMapping("/alliance")
    public ResponseEntity<BaseResponseDto> loginAlliance(@RequestPart("email") String email,
                                                       @RequestPart("password") String password,
                                                       @RequestPart("csrf") String csrfToken,
                                                       @RequestPart("subdomain") String subdomain,
                                                       HttpServletRequest request){

        Map<String, Object> result = new HashMap<>();
        CsrfToken csrfTokenRequest = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        String csrfTokenCheck = csrfTokenRequest.getToken();

        Optional<Alliance> alliance = allianceRepository.findActiveAllianceBySubdomain(subdomain);
        if (alliance.isPresent()) {
            Optional<UserForLogin> user = userRepository.mailCheckForLogin(email, Constants.Common.AccountType.CLIENT_ACCOUNT_ID, alliance.get().getId());
            if (user.isPresent()
                    && user.get().getUserStatus() == ACTIVE_USER
                    && passwordEncoder.matches(password, user.get().getPassword())
                    && csrfToken.equals(csrfTokenCheck)) {
                AllianceCustomCommon allianceCustomCommon = allianceCustomCommonRepository.findById(alliance.get().getId()).orElse(null);
                final AuthUserDto dto = new AuthUserDto(user.get(), subdomain, allianceCustomCommon);
                List<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority(Constants.User.Role.USER));
                authorities.add(new SimpleGrantedAuthority(Constants.User.Role.ALLIANCE));
                BijinUserDetails details = new BijinUserDetails(email, password, dto);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(details, password, authorities);
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                result.put("loginSuccess", true);
            } else {
                result.put("loginSuccess", false);
            }
        } else {
            throw new BCCException("Requested user not have a specified domain.");
        }
        result.put("beforeLoginUrl", request.getSession().getAttribute("beforeLoginUrl"));
        return ok.response(result);
    }
}
