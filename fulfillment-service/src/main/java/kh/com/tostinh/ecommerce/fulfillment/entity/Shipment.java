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
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "shipments",
    indexes = {
        @Index(name = "idx_shipments_1", columnList = "order_id"),
        @Index(name = "idx_shipments_2", columnList = "carrier, tracking_no", options = "WHERE tracking_no IS NOT NULL")
    },
    check = {
        @CheckConstraint(name = "ck_shipments_1", constraint = "status IN ('packed','shipped','delivered','void')"),
        @CheckConstraint(name = "ck_shipments_2", constraint =
            "delivered_at IS NULL OR (shipped_at IS NOT NULL AND delivered_at >= shipped_at)")
    }
)
@Getter
@Setter
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // References order data in orders.id.
    @Column(name = "order_id", nullable = false)
    @NotNull
    @Positive
    private Long orderId;

    // References inventory data in warehouses.id.
    @Column(name = "warehouse_id", nullable = false)
    @NotNull
    @Positive
    private Long warehouseId;

    @ColumnDefault("'packed'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status = "packed";

    @Column(name = "carrier", columnDefinition = "text")
    private String carrier;

    @Column(name = "tracking_no", columnDefinition = "text")
    private String trackingNo;

    @Column(name = "shipped_at")
    private Instant shippedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;
}
