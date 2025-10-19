package jp.cloudcasting.bijin.v2.model.command;

import javax.validation.constraints.Pattern;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AdminSaveBankAccountCommand extends SaveBankAccountCommand {

    @Length(min = 13, max = 13)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String taxCode;

    @Length(max = 4)
    private String agencyCode;
}
