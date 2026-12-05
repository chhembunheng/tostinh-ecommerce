package kh.com.tostinh.ecommerce.order.entity;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "order_lines",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_order_lines_1", columnNames = {"order_id", "line_no"})
    },
    indexes = {
        @Index(name = "idx_order_lines_1", columnList = "sku_id")
    },
    check = {
        @CheckConstraint(name = "ck_order_lines_1", constraint = "line_no > 0 AND quantity > 0 AND unit_minor >= 0"),
        @CheckConstraint(name = "ck_order_lines_2", constraint =
            "discount_minor BETWEEN 0 AND unit_minor * quantity AND tax_minor >= 0 AND tax_rate_bps BETWEEN "
                + "0 AND 10000")
    }
)
@Getter
@Setter
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "order_id", nullable = false, updatable = false)
    @NotNull
    @Positive
    private Long orderId;

    @Column(name = "line_no", nullable = false, updatable = false)
    @NotNull
    private Integer lineNo;

    // References product data in skus.id.
    @Column(name = "sku_id", nullable = false, updatable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "sku_code", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String skuCode;

    @Column(name = "display_name", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String displayName;

    @Column(name = "quantity", nullable = false, updatable = false)
    @NotNull
    private Integer quantity;

    @Column(name = "unit_minor", nullable = false, updatable = false)
    @NotNull
    private Long unitMinor;

    @ColumnDefault("0")
    @Column(name = "discount_minor", nullable = false, updatable = false)
    @NotNull
    private Long discountMinor = 0L;

    @Column(name = "tax_rate_bps", nullable = false, updatable = false)
    @NotNull
    private Integer taxRateBps;

    @Column(name = "tax_minor", nullable = false, updatable = false)
    @NotNull
    private Long taxMinor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Order order;
}
