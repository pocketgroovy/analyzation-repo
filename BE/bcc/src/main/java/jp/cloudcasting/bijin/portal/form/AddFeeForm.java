package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@ToString
public class AddFeeForm {

    @NotEmpty
    private long id;

    private byte increaseType;

    @NotEmpty
    private Integer addFee;

    @NotEmpty
    private String increaseCondition;

    @NotEmpty
    private int jobType;

    private long jobId;

    private long modelId;
}
