package jp.cloudcasting.bijin.v2.model.command;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class SaveTaxCodeCommand {

    @NotBlank
    @Length(max = 13)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String taxCode;
}
