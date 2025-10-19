package jp.cloudcasting.bijin.portal.config;

import jp.cloudcasting.bijin.portal.service.OwnHealthAggregator;
import org.springframework.boot.actuate.health.HealthAggregator;
import org.springframework.boot.actuate.health.OrderedHealthAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HealthCheckConfig {
    @Bean
    public HealthAggregator health() {
        return new OwnHealthAggregator(new OrderedHealthAggregator());
    }
}
