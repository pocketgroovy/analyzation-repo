package jp.cloudcasting.bijin.v2.model.command;

import javax.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class AdminEditJobCancelCommand {

    @NotNull
    private Long id;

    @NotNull
    private Byte type;

    @Length(max = 500)
    private String remarks;

    private Long amount;

    private Integer rate;

    @Length(max = 500)
    private String reason;
}
