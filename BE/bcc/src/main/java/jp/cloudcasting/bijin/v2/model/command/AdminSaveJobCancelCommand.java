package jp.cloudcasting.bijin.v2.model.command;

import lombok.*;
import org.hibernate.validator.constraints.Length;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminSaveJobCancelCommand extends SaveJobCancelCommand {

    @Length(max = 500)
    private String remarks;

    private Long amount;

    private Integer rate;
}
