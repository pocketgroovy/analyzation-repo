package jp.cloudcasting.bijin.v2.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import jp.cloudcasting.bijin.common.exception.BCCBadRequestException;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountNameType;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountType;
import jp.cloudcasting.bijin.v2.util.StringUtils;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class SaveBankAccountCommand {

    @Schema(description = "MH-0004")
    @NotNull
    private BankAccountNameType accountNameType;

    @Schema(description = "MH-0004-2")
    @Length(max = 13)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String businessCode;

    @NotBlank
    private String bankCode;

    @NotBlank
    private String branchCode;

    private String branchName;

    @Schema(description = "MH-0012")
    @NotNull
    private BankAccountType accountType;

    @NotBlank
    @Length(max = 50)
    private String accountHolderName;

    @NotBlank
    @Length(max = 50)
    private String accountHolderNameKana;

    @Schema(description = "MH-0015")
    @Length(max = 500)
    private String remarks;

    @NotBlank
    @Length(max = 7)
    @Pattern(regexp = Constants.Input.REGEXP_NUMERIC)
    private String accountNumber;

    public void validateCommandForCast() {
        if (StringUtils.validateMachineDependentCharacterCCI(accountHolderName)) {
            throw new BCCBadRequestException("Value contain machine dependent character");
        }

        if (StringUtils.validateMachineDependentCharacterCCI(accountHolderNameKana)) {
            throw new BCCBadRequestException("Value contain machine dependent character");
        }
    }
}
