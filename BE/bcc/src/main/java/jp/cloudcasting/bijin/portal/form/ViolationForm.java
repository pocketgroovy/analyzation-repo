package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@ToString
public class ViolationForm {

    @NotEmpty
    private String violationType;

    @NotEmpty
    private String violationDetail;
}
