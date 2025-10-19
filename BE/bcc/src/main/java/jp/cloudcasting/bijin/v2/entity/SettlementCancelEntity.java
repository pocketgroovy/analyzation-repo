package jp.cloudcasting.bijin.v2.entity;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "settlement_cancel")
@Getter
@Setter
public class SettlementCancelEntity {

    @Id
    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "remain_invoice_amount", nullable = false)
    private Long remainInvoiceAmount;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
