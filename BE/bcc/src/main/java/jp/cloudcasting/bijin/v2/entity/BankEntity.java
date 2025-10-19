package jp.cloudcasting.bijin.v2.entity;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Table(name = "bank", schema = "bijincloudcasting")
@Entity
public class BankEntity {

    @Id
    @Column(name = "code")
    private String code;

    @Column(name = "name")
    private String name;

    @Column(name = "half_width_kana")
    private String halfWidthKana;

    @Column(name = "full_width_kana")
    private String fullWidthKana;

    @Column(name = "hiragana")
    private String hiragana;

    @Column(name = "business_type_code")
    private String businessTypeCode;

    @Column(name = "business_type")
    private String businessType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
