package jp.cloudcasting.bijin.portal.model.sns.post.insight.request;

import jp.cloudcasting.bijin.common.exception.BCCException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationSnsPostInsightForm {

    @NotNull
    private Long reportId;

    @NotNull
    private Long jobId;

    @NotNull
    private Long modelId;

    private List<MultipartFile> imageInsightList;

    private List<String> isUpdate;
}
