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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "shipping_rates",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_shipping_rates_key_order", columnNames = {"method_id", "zone_id", "currency"})
    },
    check = {
        @CheckConstraint(name = "ck_shipping_rates_1", constraint = "fee_minor >= 0 AND country = 'KH'")
    }
)
@Getter
@Setter
public class ShippingRate {
    @Column(name = "country", nullable = false, length = 2, columnDefinition = "varchar(2)")
    @Pattern(regexp = "KH")
    private String country = "KH";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private ShippingZone zone;

    @EmbeddedId
    private Key id;

    @Column(name = "fee_minor", nullable = false)
    @NotNull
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
        @Column(name = "zone_id", nullable = false)
        Long zoneId,
        @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
        String currency
    ) implements Serializable {
    }
}
