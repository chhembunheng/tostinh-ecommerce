package kh.com.tostinh.ecommerce.inventory.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "purchase_lines",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_purchase_lines_1", columnNames = {"purchase_order_id", "sku_id"})
    },
    check = {
        @CheckConstraint(name = "ck_purchase_lines_1", constraint = "ordered_qty > 0 AND unit_cost_minor >= 0")
    }
)
@Getter
@Setter
public class PurchaseLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "purchase_order_id", nullable = false)
    @NotNull
    @Positive
    private Long purchaseOrderId;

    // References product data in skus.id.
    @Column(name = "sku_id", nullable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "ordered_qty", nullable = false)
    @NotNull
    private Integer orderedQty;

    @Column(name = "unit_cost_minor", nullable = false)
    @NotNull
    private Long unitCostMinor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private PurchaseOrder purchaseOrder;
}
