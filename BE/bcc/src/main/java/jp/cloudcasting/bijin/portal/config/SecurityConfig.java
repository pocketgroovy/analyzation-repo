package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.portal.helper.BijinUserDetailsHelper;
import jp.cloudcasting.bijin.portal.interceptor.CsrfHeaderFilter;
import jp.cloudcasting.bijin.portal.interceptor.Oauth2Filter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.GlobalAuthenticationConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.thymeleaf.extras.springsecurity5.dialect.SpringSecurityDialect;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * セキュリティ設定
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
    {
        repository.setHeaderName("X-XSRF-TOKEN");
    }

    @Bean
    MessagePasswordEncoderConfig messagePasswordEncoderConfig(){
        return new MessagePasswordEncoderConfig("SHA-1");
    }
    private static void configureRequestMatchers(HttpSecurity http, String directory) throws Exception {
        http
                .requestMatchers()
                .antMatchers("/feature/**")
                .antMatchers("/oidc/error/connect")
                .antMatchers("/" + directory + "/**");
    }

    private static void configureAuthorizeRequests(HttpSecurity http, String directory, String role) throws Exception {
        http
                .authorizeRequests()
                .antMatchers("csrf/api/csrf-token").permitAll()
                .antMatchers("/feature/**").permitAll()
                .antMatchers("/oidc/error/connect").permitAll()
                .antMatchers("/castlist/**").permitAll()
                .antMatchers("/profile/**").permitAll()
                .antMatchers("/oidc/**").permitAll()
                .antMatchers("/calculator/api/**").permitAll()
                .antMatchers("/subscriber/**").permitAll()
                .antMatchers("/cast/").permitAll()
                .antMatchers("/" + directory + "/login-form").permitAll()
                .antMatchers("/cast").permitAll()
                .antMatchers("/cast/support/**").permitAll()
                .antMatchers("/cast/support").permitAll()
                .antMatchers("/" + directory + "/public/**").permitAll()
                .antMatchers("/" + directory + "/terms/**").permitAll()
                .antMatchers("/login/api/csrf-token").permitAll()
                .antMatchers("/cast/login-form").permitAll()
                .antMatchers("/cast/withlab/login-form").permitAll()
                .antMatchers("/cast/cocreco/login-form").permitAll()
                .antMatchers("/client/login-form").permitAll()
                .antMatchers("/client/home/**").permitAll()
                .antMatchers("/client/advertisement").permitAll()
                .antMatchers("/client/media").permitAll()
                .antMatchers("/client/lecture").permitAll()
                .antMatchers("/client/event").permitAll()
                .antMatchers("/client/sns-marketing").permitAll()
                .antMatchers("/client/youtuber").permitAll()
                .antMatchers("/client/audition").permitAll()
                .antMatchers("/client/gather-people").permitAll()
                .antMatchers("/client/api/home/**").permitAll()
                .antMatchers("/client/api/client/castgenreList").permitAll()
                .antMatchers("/" + directory + "/**").hasRole(role)
                .antMatchers("/client/**").hasAnyRole("CLIENT", "ALLIANCE")
                .antMatchers("/admin/**").hasAnyRole("ADMIN","SUPER_ADMIN")
                .antMatchers("/admin/**").hasAnyRole("ADMIN","MANAGE_ADMIN")
                .antMatchers("/organizer/**").hasAnyRole("ORGANIZER", "AGENT")
                .antMatchers("/enterprise/**").hasAnyRole("ORGANIZER", "AGENT");
    }

    private static void configureFormLogin(HttpSecurity http, String directory, String beforeLoginUrl, String afterLoginUrl) throws Exception {
        http
                .formLogin()
                .loginPage("/" + directory + beforeLoginUrl)
                .loginProcessingUrl("/" + directory + "/login")
                .failureUrl("/" + directory + "/login-form?error")
                .defaultSuccessUrl("/" + directory + afterLoginUrl, false)
                .usernameParameter("email")
                .passwordParameter("password");
    }


    private static void configureLogout(HttpSecurity http, String directory, String beforeLoginUrl) throws Exception {
        http
                .logout()
                .logoutRequestMatcher(new AntPathRequestMatcher("/" + directory + "/logout**"))
                .logoutSuccessUrl("/" + directory + beforeLoginUrl);
    }

    private static void configureExceptionHandling(HttpSecurity http, String directory, String beforeLoginUrl) throws Exception {
        http
                .exceptionHandling().accessDeniedPage("/" + directory + beforeLoginUrl);
    }

    private static void configureCsrf(HttpSecurity http) throws Exception {
        http
                .addFilterAfter(new CsrfHeaderFilter(), CsrfFilter.class)
                .csrf().csrfTokenRepository(SecurityConfig.repository);
    }

    // Main configuration function
    private static void configureHttpForUserType(final HttpSecurity http, final String directory, final String afterLoginUrl, final String role, final String beforeLoginUrl) throws Exception {
        configureRequestMatchers(http, directory);
        configureAuthorizeRequests(http, directory, role);
        configureCsrf(http);
        configureFormLogin(http, directory, beforeLoginUrl, afterLoginUrl);
        configureLogout(http, directory, beforeLoginUrl);
        configureExceptionHandling(http, directory, beforeLoginUrl);
    }


    @Order(1)
    @Configuration
    public static class AdminConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "admin", "/top", "ADMIN","/login-form"); }
    }

    @Order(2)
    @Configuration
    public static class ClientConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "cast", "/top", "MODEL","/login-form"); }
    }

    @Order(3)
    @Configuration
    public static class ModelConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "client", "/top", "CLIENT","/login-form"); }
    }

    @Order(4)
    @Configuration
    public static class AgentConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "organizer", "/top", "AGENT","/login-form"); }
    }

    @Order(5)
    @Configuration
    public static class OrganizerConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "organizer", "/top", "ORGANIZER","/login-form"); }
    }

    @Order(6)
    @Configuration
    public static class SuperAdminConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "admin", "/top", "SUPER_ADMIN","/login-form"); }
    }

    @Order(7)
    @Configuration
    public static class EnterpriseAgentConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "enterprise", "/home", "ORGANIZER","/login-form"); }
    }

    @Order(8)
    @Configuration
    public static class EnterpriseProductionConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "enterprise", "/home", "ORGANIZER","/login-form"); }
    }

    @Order(9)
    @Configuration
    public static class ModelOpenProviderWithLabConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "op/cocreco", "/id-connect/384", "MODEL","/login-form"); }
    }

    @Order(10)
    @Configuration
    public static class ModelOpenProviderCocrecoConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Override
        protected void configure(HttpSecurity http) throws Exception { SecurityConfig.configureHttpForUserType(http, "op/withlab", "/id-connect/171", "MODEL","/login-form"); }
    }

    @Order(11)
    @Configuration
    public static class BaseConfigurationAdapter extends WebSecurityConfigurerAdapter {
        @Bean
        public SpringSecurityDialect springSecurityDialect() {
            return new SpringSecurityDialect();
        }

        @Override
        public void configure(WebSecurity web) throws Exception {
            web.ignoring().antMatchers(
                    "/webjars/**", "/fonts/**", "/css/**", "/js/**", "/images/**",
                    "/swagger-ui/**", "/swagger/**");
        }

        @Autowired
        ClientRegistrationRepository clientRegistrationRepository;

        @Autowired
        OAuth2AuthorizedClientService authorizedClientService;

        @Bean(name = BeanIds.AUTHENTICATION_MANAGER)
        @Override
        public AuthenticationManager authenticationManagerBean() throws Exception {
            return super.authenticationManagerBean();
        }

        @Bean
        public AuthenticationDetailsSource authenticationDetailsSource(){
            return new WebAuthenticationDetailsSource();
        }

        @Bean
        public AuthorizationRequestRepository<OAuth2AuthorizationRequest> authorizationRequestRepository() {
            HttpSessionOAuth2AuthorizationRequestRepositoryRewrite request = new HttpSessionOAuth2AuthorizationRequestRepositoryRewrite();
            return request;
        }

        @Override
        protected void configure(HttpSecurity http) throws Exception {
            http
                    .csrf()
                    .ignoringAntMatchers("/home/search")
//                       .disable()
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .and()
                    .oauth2Login()
                    .authorizationEndpoint()
                    .authorizationRequestRepository(authorizationRequestRepository())
                    .and()
                    .and()
                    .addFilterAfter(new CsrfHeaderFilter(), CsrfFilter.class)
                    .addFilterAfter(new Oauth2Filter(clientRegistrationRepository, authorizedClientService, authenticationManagerBean(), authenticationDetailsSource()), OAuth2LoginAuthenticationFilter.class)

            ;
        }

        @Configuration
        static class AuthenticationConfiguration extends GlobalAuthenticationConfigurerAdapter {
            @Autowired
            BijinUserDetailsHelper userHelper;

            @Autowired
            ModelAuthenticationProvider modelAuthProvider;

            @Autowired
            AgentAuthenticationProvider agentAuthProvider;

            @Autowired
            EnterpriseAgentAuthenticationProvider enterpriseAgentAuthenticationProvider;

            @Autowired
            SuperAdminAuthenticationProvider superAdminAuthenticationProvider;

            @Autowired
            AllianceAuthenticationProvider allianceAuthenticationProvider;

            @Autowired
            PasswordEncoder passwordEncoder;

            @Override
            public void init(AuthenticationManagerBuilder auth) throws Exception {
                auth.authenticationProvider(superAdminAuthenticationProvider);
                auth.authenticationProvider(modelAuthProvider);
                auth.authenticationProvider(agentAuthProvider);
                auth.authenticationProvider(enterpriseAgentAuthenticationProvider);
                auth.authenticationProvider(allianceAuthenticationProvider);
                auth.userDetailsService(userHelper).passwordEncoder(passwordEncoder);
            }
        }
    }
}
