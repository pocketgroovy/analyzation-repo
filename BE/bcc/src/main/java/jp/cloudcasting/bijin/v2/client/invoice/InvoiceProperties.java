package jp.cloudcasting.bijin.v2.client.invoice;

import java.net.URI;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "invoice")
@Data
public class InvoiceProperties {

    @NotNull
    private URI baseUri;

    @NotBlank
    private String applicationId;
}
