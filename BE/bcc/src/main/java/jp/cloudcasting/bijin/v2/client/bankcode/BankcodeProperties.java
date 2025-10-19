package jp.cloudcasting.bijin.v2.client.bankcode;

import java.net.URI;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bankcode")
@Data
public class BankcodeProperties {

    @NotNull
    private URI baseUri;

    @NotBlank
    private String apiKey;
}
