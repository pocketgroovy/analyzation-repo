package jp.cloudcasting.bijin.portal.service;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.*;

import java.util.Map;

@Slf4j
public class OwnHealthAggregator implements HealthAggregator {

    private final HealthAggregator defaultHealth;

    @Autowired
    MailerService mailerService;

    public OwnHealthAggregator(HealthAggregator defaultHealth) {
        this.defaultHealth = defaultHealth;
    }

    @SneakyThrows
    @Override
    public Health aggregate(Map<String, Health> healths) {
        Health result = this.defaultHealth.aggregate(healths);
        if (result.getStatus().getCode().equals("DOWN")) {
            mailerService.sendMail("bijin_hbl@cloudcasting.jp",
                    "Health Check DOWN", result.toString()
            );
            log.info(result.toString());
        }
        return result;
    }
}