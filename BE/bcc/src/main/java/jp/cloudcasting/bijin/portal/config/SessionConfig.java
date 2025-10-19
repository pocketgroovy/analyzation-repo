package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.common.repository.SafeDeserializationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.session.SessionRepository;
import org.springframework.session.data.redis.RedisOperationsSessionRepository;
import org.springframework.session.data.redis.config.ConfigureRedisAction;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

@EnableRedisHttpSession
@Profile("product")
@Configuration
public class SessionConfig {

//    @Primary
//    @Bean
//    public SessionRepository sessionRepository(RedisTemplate<Object, Object> sessionRedisTemplate) {
//        RedisOperationsSessionRepository sessionRepository = new RedisOperationsSessionRepository(sessionRedisTemplate);
//        // to prevent issues when upgrading spring-security versions (incompatible SecurityContext serialization)
//        //  wrap the sessionRepository again
//        return new SafeDeserializationRepository(sessionRepository, sessionRedisTemplate);
//    }

    @Bean
    public ConfigureRedisAction configureRedisAction() {
        return ConfigureRedisAction.NO_OP;
    }
}