package jp.cloudcasting.bijin.portal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.SecureRandom;

@Configuration
public class PasswordConfig {

    @Bean
    PasswordEncoder passwordEncoder() {

        int strength = 10;
        SecureRandom random = new SecureRandom();
        byte salt[] = new byte[24];
        random.nextBytes(salt);

        return new BCryptPasswordEncoder(strength,random);
    }

    @Bean
    MessageDigestPasswordEncoder messageDigestPasswordEncoder(){
        return new MessageDigestPasswordEncoder("SHA-1");
    }
}
