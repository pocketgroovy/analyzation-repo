package jp.cloudcasting.bijin.portal.util;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "error")
public class MessageConfig {
    private String mailsubject;
    private String outputfailed;
    private String notexist;
    private String updatefailed;
}