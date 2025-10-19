package jp.cloudcasting.bijin.v2.model.command;

import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import jp.cloudcasting.bijin.v2.model.enums.CancelType;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class SaveJobCancelCommand {

    private Long id;

    @NotBlank
    private String jobToken;

    private Long jobId;

    private Long clientId;

    private List<Long> modelIds;

    @NotNull
    private List<String> profilesCode;

    private CancelType cancelType;

    @Length(max = 500)
    private String reason;
}
