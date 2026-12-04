package kh.com.tostinh.ecommerce.fulfillment.entity;

import java.time.Instant;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "returns",
    indexes = {
        @Index(name = "idx_returns_1", columnList = "order_id, requested_at")
    },
    check = {
        @CheckConstraint(name = "ck_returns_1", constraint =
            "status IN ('requested','approved','received','closed','rejected','cancelled')")
    }
)
@Getter
@Setter
public class ReturnRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "rma_number", nullable = false, unique = true, columnDefinition = "text")
    private String rmaNumber;

    // References order data in orders.id.
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    // References inventory data in warehouses.id.
    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "status", nullable = false, columnDefinition = "text")
    private String status;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;
}
