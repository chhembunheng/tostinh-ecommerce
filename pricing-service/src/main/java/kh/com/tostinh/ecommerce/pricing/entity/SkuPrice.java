package kh.com.tostinh.ecommerce.pricing.entity;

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
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnTransformer;

@Entity
@Table(name = "sku_prices",
    check = {
        @CheckConstraint(name = "ck_sku_prices_1", constraint = "amount_minor >= 0"),
        @CheckConstraint(name = "ck_sku_prices_2", constraint =
            "NOT isempty(valid_during) AND NOT lower_inf(valid_during) AND isfinite(lower(valid_during)) AND "
                + "lower_inc(valid_during) AND NOT upper_inc(valid_during)")
    }
)
@Getter
@Setter
public class SkuPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // References product data in skus.id.
    @Column(name = "sku_id", nullable = false)
    @NotNull
    @Positive
    private Long skuId;

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
    @Pattern(regexp = "USD|KHR")
    private String currency;

    @Column(name = "amount_minor", nullable = false)
    @NotNull
    private Long amountMinor;

    @ColumnTransformer(read = "cast(valid_during as text)", write = "cast(? as tstzrange)")
    @Column(name = "valid_during", nullable = false, columnDefinition = "tstzrange")
    @NotBlank
    private String validDuring;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Currency currencyRecord;
}
