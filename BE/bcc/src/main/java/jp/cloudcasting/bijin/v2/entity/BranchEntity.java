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
@Table(name = "branch", schema = "bijincloudcasting")
@Entity
public class BranchEntity {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "bank_code")
    private String bankCode;

    @Column(name = "branch_code")
    private String branchCode;

    @Column(name = "name")
    private String name;

    @Column(name = "half_width_kana")
    private String halfWidthKana;

    @Column(name = "full_width_kana")
    private String fullWidthKana;

    @Column(name = "hiragana")
    private String hiragana;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
