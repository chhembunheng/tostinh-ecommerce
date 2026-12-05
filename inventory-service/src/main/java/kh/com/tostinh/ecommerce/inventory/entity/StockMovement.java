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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "stock_movements",
    indexes = {
        @Index(name = "idx_stock_movements_1", columnList = "warehouse_id, sku_id, occurred_at, id")
    },
    check = {
        @CheckConstraint(name = "ck_stock_movements_1", constraint =
            "kind IN "
                + "('opening','adjust','reserve','release','ship','purchase','transfer_out','transfer_in','restock')"),
        @CheckConstraint(name = "ck_stock_movements_2", constraint = "on_hand_delta <> 0 OR reserved_delta <> 0"),
        @CheckConstraint(name = "ck_stock_movements_3", constraint =
            "CASE WHEN kind IN ('opening','adjust') THEN num_nonnulls(reservation_id, shipment_line_id, "
                + "purchase_line_id, transfer_line_id, return_line_id) = 0 ELSE num_nonnulls(reservation_id, "
                + "shipment_line_id, purchase_line_id, transfer_line_id, return_line_id) = 1 END"),
        @CheckConstraint(name = "ck_stock_movements_4", constraint = """
            CASE kind
                WHEN 'opening' THEN on_hand_delta > 0 AND reserved_delta = 0
                    AND actor_id IS NOT NULL AND reason IS NOT NULL AND btrim(reason) <> ''
                WHEN 'adjust' THEN on_hand_delta <> 0 AND reserved_delta = 0
                    AND actor_id IS NOT NULL AND reason IS NOT NULL AND btrim(reason) <> ''
                WHEN 'reserve' THEN on_hand_delta = 0 AND reserved_delta > 0 AND reservation_id IS NOT NULL
                WHEN 'release' THEN on_hand_delta = 0 AND reserved_delta < 0 AND reservation_id IS NOT NULL
                WHEN 'ship' THEN on_hand_delta < 0 AND reserved_delta = on_hand_delta AND shipment_line_id IS NOT NULL
                WHEN 'purchase' THEN on_hand_delta > 0 AND reserved_delta = 0 AND purchase_line_id IS NOT NULL
                WHEN 'transfer_out' THEN on_hand_delta < 0 AND reserved_delta = 0 AND transfer_line_id IS NOT NULL
                WHEN 'transfer_in' THEN on_hand_delta > 0 AND reserved_delta = 0 AND transfer_line_id IS NOT NULL
                WHEN 'restock' THEN on_hand_delta > 0 AND reserved_delta = 0 AND return_line_id IS NOT NULL
                ELSE false
            END
            """)
    }
)
@Getter
@Setter
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "operation_key", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String operationKey;

    @Column(name = "warehouse_id", nullable = false)
    @NotNull
    @Positive
    private Long warehouseId;

    @Column(name = "sku_id", nullable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "kind", nullable = false, columnDefinition = "text")
    @NotBlank
    private String kind;

    @Column(name = "on_hand_delta", nullable = false)
    @NotNull
    private Integer onHandDelta;

    @Column(name = "reserved_delta", nullable = false)
    @NotNull
    private Integer reservedDelta;

    @Column(name = "reservation_id")
    @Positive
    private Long reservationId;

    // References fulfillment data in shipment_lines.id.
    @Column(name = "shipment_line_id")
    @Positive
    private Long shipmentLineId;

    @Column(name = "purchase_line_id")
    @Positive
    private Long purchaseLineId;

    @Column(name = "transfer_line_id")
    @Positive
    private Long transferLineId;

    // References fulfillment data in return_lines.id.
    @Column(name = "return_line_id")
    @Positive
    private Long returnLineId;

    // References auth data in staff_users.id.
    @Column(name = "actor_id")
    @Positive
    private Long actorId;

    @Column(name = "reason", columnDefinition = "text")
    private String reason;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "occurred_at", nullable = false, updatable = false)
    @NotNull
    private Instant occurredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private StockReservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_line_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private PurchaseLine purchaseLine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_line_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private TransferLine transferLine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "warehouse_id", referencedColumnName = "warehouse_id", insertable = false, updatable = false),
        @JoinColumn(name = "sku_id", referencedColumnName = "sku_id", insertable = false, updatable = false)
    })
    @Setter(AccessLevel.NONE)
    private StockLevel stockLevel;
}
