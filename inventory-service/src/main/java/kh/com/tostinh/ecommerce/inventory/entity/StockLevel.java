package kh.com.tostinh.ecommerce.inventory.entity;

import java.io.Serializable;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "stock_levels",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_stock_levels_key_order", columnNames = {"warehouse_id", "sku_id"})
    },
    indexes = {
        @Index(name = "idx_stock_levels_1", columnList = "sku_id, warehouse_id")
    },
    check = {
        @CheckConstraint(name = "ck_stock_levels_1", constraint =
            "on_hand >= 0 AND reserved BETWEEN 0 AND on_hand AND safety_stock >= 0")
    }
)
@Getter
@Setter
public class StockLevel {

    @EmbeddedId
    private Key id;

    @ColumnDefault("0")
    @Column(name = "on_hand", nullable = false)
    @NotNull
    private Integer onHand = 0;

    @ColumnDefault("0")
    @Column(name = "reserved", nullable = false)
    @NotNull
    private Integer reserved = 0;

    @ColumnDefault("0")
    @Column(name = "safety_stock", nullable = false)
    @NotNull
    private Integer safetyStock = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Warehouse warehouse;

    @Embeddable
    public record Key(
        @Column(name = "warehouse_id", nullable = false)
        Long warehouseId,
        // References product data in skus.id.
        @Column(name = "sku_id", nullable = false)
        Long skuId
    ) implements Serializable {
    }
}
