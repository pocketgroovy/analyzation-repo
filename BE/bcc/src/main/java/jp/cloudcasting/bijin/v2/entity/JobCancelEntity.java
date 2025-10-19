package jp.cloudcasting.bijin.v2.entity;

import static javax.persistence.GenerationType.IDENTITY;

import java.time.LocalDateTime;
import javax.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Getter
@Setter
@Table(name = "job_cancel", schema = "bijincloudcasting")
@Entity
public class JobCancelEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "model_id")
    private Long modelId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "type")
    private Byte type;

    @Column(name = "rate")
    private Integer rate;

    @Column(name = "amount")
    private Long amount;

    @Column(name = "reason")
    private String reason;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "status")
    private Byte status = 0;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "order_type")
    private Byte orderType;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
