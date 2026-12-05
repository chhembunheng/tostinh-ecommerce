package kh.com.tostinh.ecommerce.inventory.entity;

import java.time.Instant;
import java.time.LocalDate;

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
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "purchase_orders",
    indexes = {
        @Index(name = "idx_purchase_orders_1", columnList = "supplier_id, created_at")
    },
    check = {
        @CheckConstraint(name = "ck_purchase_orders_1", constraint =
            "status IN ('draft','ordered','partial','received','cancelled')")
    }
)
@Getter
@Setter
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "po_number", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String poNumber;

    @Column(name = "supplier_id", nullable = false)
    @NotNull
    @Positive
    private Long supplierId;

    @Column(name = "warehouse_id", nullable = false)
    @NotNull
    @Positive
    private Long warehouseId;

    // References pricing data in currencies.code.
    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
    @Pattern(regexp = "USD|KHR")
    private String currency;

    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expected_on")
    private LocalDate expectedOn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Warehouse warehouse;
}
