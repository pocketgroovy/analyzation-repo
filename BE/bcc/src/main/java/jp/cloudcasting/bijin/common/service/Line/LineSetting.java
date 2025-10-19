package jp.cloudcasting.bijin.common.service.Line;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix="line-settings")
@Data
public class LineSetting {

    private String notifyendpoint;
    private String codeendpoint;
    private String tokenendpoint;
    private String clientid;
    private String clientsecret;
    private String redirecturi;
    private String enterpriseredirecturi;
    private String revokeandpoint;
    private String statusandpoint;
}
