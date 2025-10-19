package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.util.PrefectureHandler;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

/**
 * @deprecated Please use {@link jp.cloudcasting.bijin.v2.model.dto.BankAccountCsvDto}
 */
@Deprecated
@Data
@AllArgsConstructor
@ToString
public class BankAccountCsvDto {
    private String name;
    private String kana;
    private String profileCode;
    private String bankName;
    private String branchName;
    private String accountNumber;
    private String accountHolderName;
    private String accountHolderNameKana;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private String zip;
    private String currentPrefecture;
    private String address1;
    private String address2;
    private Timestamp registerDatetime;
    private Timestamp lastLogin;
    private String remarks;
    private Long organizerId;



    public BankAccountCsvDto(Model model) {

        this(
                model.getUser().getName(),
                model.getUser().getKana(),
                model.getProfileCode(),
                model.getBankAccount() != null ? model.getBankAccount().getBankName() : "",
                model.getBankAccount() != null ? model.getBankAccount().getBranchName() : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountNumber(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountHolderName(),model.getBankAccount().getEncryptionKey()) : "",
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getAccountHolderNameKana(),model.getBankAccount().getEncryptionKey()) : "",
                model.getLastName(),
                model.getFirstName(),
                model.getLastNameKana(),
                model.getFirstNameKana(),
                model.getZip(),
                PrefectureHandler.getPrefectureName(model.getCurrentPrefecturesId()),
                model.getAddress1() != null ? model.getAddress1() : "",
                model.getAddress2() != null ? model.getAddress2() : "",
                model.getUser().getCreated(),
                model.getUser().getLastLogin(),
                model.getBankAccount() != null ? Crypto.decrypt(model.getBankAccount().getRemarks(),model.getBankAccount().getEncryptionKey()) : "",
                model.getOrganizerId()
        );
    }
}