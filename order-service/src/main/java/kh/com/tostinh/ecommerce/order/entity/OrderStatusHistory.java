package kh.com.tostinh.ecommerce.order.entity;

import java.time.Instant;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "order_status_history",
    indexes = {
        @Index(name = "idx_order_status_history_1", columnList = "order_id, occurred_at, id")
    },
    check = {
        @CheckConstraint(name = "ck_order_status_history_1", constraint =
            "to_status IN ('placed','confirmed','completed','cancelled')")
    }
)
@Getter
@Setter
public class OrderStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "from_status", columnDefinition = "text")
    private String fromStatus;

    @Column(name = "to_status", nullable = false, columnDefinition = "text")
    private String toStatus;

    // References auth data in staff_users.id.
    @Column(name = "actor_id")
    private Long actorId;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Order order;
}
