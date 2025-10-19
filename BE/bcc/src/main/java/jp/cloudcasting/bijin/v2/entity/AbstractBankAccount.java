package jp.cloudcasting.bijin.v2.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import javax.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

@MappedSuperclass
@Getter
@Setter
public class AbstractBankAccount {

    @Column(name = "encryption_key", nullable = false, length = 50)
    private String encryptionKey;

    @Column(name = "bank_name", nullable = false, length = 30)
    private String bankName;

    @Column(name = "branch_name", nullable = false, length = 30)
    private String branchName;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(name = "account_holder_name", nullable = false)
    private String accountHolderName;

    @Column(name = "account_holder_name_kana", nullable = false)
    private String accountHolderNameKana;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "account_type")
    private Byte accountType;

    @Column(name = "account_name_type")
    private Byte accountNameType;

    @Column(name = "bank_code")
    private String bankCode;

    @Column(name = "branch_code")
    private String branchCode;

    @Column(name = "tax_code")
    private String taxCode;

    @Column(name = "business_code")
    private String businessCode;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @UpdateTimestamp
    @Column(name = "register_datetime", nullable = false)
    private LocalDateTime registerDatetime;
}
