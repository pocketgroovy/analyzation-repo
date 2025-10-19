package jp.cloudcasting.bijin.v2.entity;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "settlement_cancel_item")
@Getter
@Setter
public class SettlementCancelItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "job_cancel_id", nullable = false)
    private Long jobCancelId;

    @Column(name = "payment_type")
    private Byte paymentType;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;
}
