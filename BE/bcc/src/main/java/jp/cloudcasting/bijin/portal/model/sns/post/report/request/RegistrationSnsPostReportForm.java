package jp.cloudcasting.bijin.portal.model.sns.post.report.request;

import jp.cloudcasting.bijin.common.exception.BCCException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationSnsPostReportForm {

    @NotNull
    private Long snsPostReportId;

    @URL
    private String postUrl;

    private MultipartFile imageReport;

    public void validateForm() {

        if (Objects.isNull(this.postUrl) &&
                Objects.isNull(this.imageReport)) {
            throw new BCCException("Form not have information");
        }

        if (Objects.nonNull(this.postUrl) && Objects.nonNull(this.imageReport)) {
            throw new BCCException("Post URL and Image cannot both have values");
        }
    }
}
