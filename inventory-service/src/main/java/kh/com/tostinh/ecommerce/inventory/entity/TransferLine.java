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
@Table(name = "transfer_lines",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_transfer_lines_1", columnNames = {"transfer_id", "sku_id"})
    },
    check = {
        @CheckConstraint(name = "ck_transfer_lines_1", constraint = "quantity > 0")
    }
)
@Getter
@Setter
public class TransferLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "transfer_id", nullable = false)
    @NotNull
    @Positive
    private Long transferId;

    // References product data in skus.id.
    @Column(name = "sku_id", nullable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "quantity", nullable = false)
    @NotNull
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transfer_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private StockTransfer transfer;
}
