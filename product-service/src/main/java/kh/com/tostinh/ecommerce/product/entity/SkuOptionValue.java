package kh.com.tostinh.ecommerce.product.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sku_option_values",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_sku_option_values_key_order", columnNames = {"sku_id", "option_type_id"})
    },
    indexes = {
        @Index(name = "idx_sku_option_values_1", columnList = "option_type_id, option_value_id")
    }
)
@Getter
@Setter
public class SkuOptionValue {

    @EmbeddedId
    private Key id;

    @Column(name = "option_value_id", nullable = false)
    @NotNull
    @Positive
    private Long optionValueId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sku_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Sku sku;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "option_type_id", referencedColumnName = "option_type_id", insertable = false, updatable = false),
        @JoinColumn(name = "option_value_id", referencedColumnName = "id", insertable = false, updatable = false)
    })
    @Setter(AccessLevel.NONE)
    private OptionValue optionValues;

    @Embeddable
    public record Key(
        @Column(name = "sku_id", nullable = false)
        Long skuId,
        @Column(name = "option_type_id", nullable = false)
        Long optionTypeId
    ) implements Serializable {
    }
}
