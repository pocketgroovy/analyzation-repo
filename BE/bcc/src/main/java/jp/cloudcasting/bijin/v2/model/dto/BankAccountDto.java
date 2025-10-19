package jp.cloudcasting.bijin.v2.model.dto;

import jp.cloudcasting.bijin.v2.model.enums.BankAccountNameType;
import jp.cloudcasting.bijin.v2.model.enums.BankAccountType;
import lombok.Data;

@Data
public class BankAccountDto {

    private BankAccountType accountType;
    private BankAccountNameType accountNameType;
    private String accountNumber;
    private String bankCode;
    private String bankName;
    private String branchCode;
    private String branchName;
    private String accountHolderName;
    private String accountHolderNameKana;
    private String remarks;
    private String taxCode;
    private String businessCode;
}
