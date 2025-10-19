package jp.cloudcasting.bijin.v2.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "bank_account")
@Getter
@Setter
public class BankAccountEntity extends AbstractBankAccount {

    @Id
    @Column(name = "model_id", unique = true, nullable = false)
    private Long id;

    @Column(name = "profile_code", nullable = false, length = 50)
    private String profileCode;
}
