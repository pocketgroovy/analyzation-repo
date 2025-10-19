package jp.cloudcasting.bijin.v2.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "organizer_bank_account")
@Getter
@Setter
public class OrganizerBankAccountEntity extends AbstractBankAccount {

    @Id
    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    @Column(name = "agency_code", length = 4)
    private String agencyCode;
}
