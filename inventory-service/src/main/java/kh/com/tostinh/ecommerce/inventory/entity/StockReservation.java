package kh.com.tostinh.ecommerce.inventory.entity;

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
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

/** Validate that the SKU matches the associated order line when allocating stock. */
@Entity
@Table(name = "stock_reservations",
    indexes = {
        @Index(name = "idx_stock_reservations_1", columnList = "order_line_id"),
        @Index(
            name = "idx_stock_reservations_2",
            columnList = "expires_at",
            options = "WHERE expires_at IS NOT NULL AND shipped_qty + released_qty < quantity"
        )
    },
    check = {
        @CheckConstraint(name = "ck_stock_reservations_1", constraint =
            "quantity > 0 AND shipped_qty >= 0 AND released_qty >= 0 AND shipped_qty + released_qty <= "
                + "quantity")
    }
)
@Getter
@Setter
public class StockReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // References order data in order_lines.id.
    @Column(name = "order_line_id", nullable = false)
    @NotNull
    @Positive
    private Long orderLineId;

    @Column(name = "warehouse_id", nullable = false)
    @NotNull
    @Positive
    private Long warehouseId;

    @Column(name = "sku_id", nullable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "quantity", nullable = false)
    @NotNull
    private Integer quantity;

    @ColumnDefault("0")
    @Column(name = "shipped_qty", nullable = false)
    @NotNull
    private Integer shippedQty = 0;

    @ColumnDefault("0")
    @Column(name = "released_qty", nullable = false)
    @NotNull
    private Integer releasedQty = 0;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouse_id", insertable = false, updatable = false),
        @JoinColumn(name = "sku_id", referencedColumnName = "sku_id", insertable = false, updatable = false)
    })
    @Setter(AccessLevel.NONE)
    private StockLevel stockLevel;
}
