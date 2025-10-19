package jp.cloudcasting.bijin.v2.model.query;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springdoc.api.annotations.ParameterObject;

@Data
@ParameterObject
public class GetTaxQuery {

    @NotBlank
    @Length(min = 13, max = 13)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String taxCode;
}
