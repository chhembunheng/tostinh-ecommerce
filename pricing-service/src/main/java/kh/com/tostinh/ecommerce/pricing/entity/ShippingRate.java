package kh.com.tostinh.ecommerce.pricing.entity;

import java.io.Serializable;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "shipping_rates",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_shipping_rates_key_order", columnNames = {"method_id", "country", "currency"})
    },
    check = {
        @CheckConstraint(name = "ck_shipping_rates_1", constraint = "fee_minor >= 0 AND country ~ '^[A-Z]{2}$'")
    }
)
@Getter
@Setter
public class ShippingRate {

    @EmbeddedId
    private Key id;

    @Column(name = "fee_minor", nullable = false)
    private Long feeMinor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "method_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private ShippingMethod method;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Currency currencyRecord;

    @Embeddable
    public record Key(
        @Column(name = "method_id", nullable = false)
        Long methodId,
        @Column(name = "country", nullable = false, length = 2, columnDefinition = "char(2)")
        String country,
        @Column(name = "currency", nullable = false, length = 3, columnDefinition = "char(3)")
        String currency
    ) implements Serializable {
    }
}
