package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.crypto.Crypto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * モデル支払い情報用 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class BankAccountDto {
    private String profileCode;
    private String identification1;
    private String identification2;
    private String identification3;
    private String identification4;
    private String key;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String zip;
    private byte currentPrefecturesId;
    private String address1;
    private String address2;
    private String accountHolderName;
    private String accountHolderNameKana;
    private String accountNumber;
    private String bankName;
    private String branchName;
    private String mynumber;
    private String remarks;

    private Long version;


    public BankAccountDto(Model model) {

        this(
                model.getProfileCode(),
                model.getBankAccount() != null ? model.getBankAccount().getIdentification1() : "",
                model.getBankAccount() != null ? model.getBankAccount().getIdentification2() : "",
                model.getBankAccount() != null ? model.getBankAccount().getIdentification3() : "",
                model.getBankAccount() != null ? model.getBankAccount().getIdentification4() : "",
                model.getBankAccount() != null ? model.getBankAccount().getEncryptionKey() : "",
                model.getLastName(),
                model.getFirstName(),
                model.getLastNameKana(),
                model.getFirstNameKana(),
                model.getZip(),
                model.getCurrentPrefecturesId(),
                model.getAddress1(),
                model.getAddress2() != null ? model.getAddress2() : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountHolderName(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountHolderNameKana(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountNumber(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? model.getBankAccount().getBankName() : "",
                model.getBankAccount() != null ? model.getBankAccount().getBranchName() : "",
                model.getMynumber() != null ? Crypto.decrypt(model.getMynumber(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getRemarks(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? model.getBankAccount().getVersion() : 0
        );
    }
}
