package jp.cloudcasting.bijin.v2.client.cci;

import java.time.LocalDateTime;
import java.util.Date;
import javax.validation.constraints.NotBlank;
import jp.cloudcasting.bijin.v2.util.DateTimeUtils;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cci")
@Data
public class CciProperties {

    @NotBlank
    private String startTime;

    public boolean isStartCCInvoice(Date date) {
        if (date == null) {
            return false;
        }
        return isStartCCInvoice(DateTimeUtils.toLocalDateTime(date));
    }

    public boolean isStartCCInvoice(LocalDateTime date) {
        if (date == null) {
            return false;
        }
        return !date.isBefore(LocalDateTime.parse(startTime));
    }
}
