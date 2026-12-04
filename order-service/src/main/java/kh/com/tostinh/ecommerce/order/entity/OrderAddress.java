package kh.com.tostinh.ecommerce.order.entity;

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
@Table(name = "order_addresses",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_order_addresses_key_order", columnNames = {"order_id", "kind"})
    },
    check = {
        @CheckConstraint(name = "ck_order_addresses_1", constraint =
            "kind IN ('shipping','billing') AND country ~ '^[A-Z]{2}$'")
    }
)
@Getter
@Setter
public class OrderAddress {

    @EmbeddedId
    private Key id;

    @Column(name = "recipient", nullable = false, columnDefinition = "text")
    private String recipient;

    @Column(name = "phone", nullable = false, columnDefinition = "text")
    private String phone;

    @Column(name = "line1", nullable = false, columnDefinition = "text")
    private String line1;

    @Column(name = "line2", columnDefinition = "text")
    private String line2;

    @Column(name = "city", nullable = false, columnDefinition = "text")
    private String city;

    @Column(name = "region", columnDefinition = "text")
    private String region;

    @Column(name = "postal_code", columnDefinition = "text")
    private String postalCode;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "char(2)")
    private String country;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Order order;

    @Embeddable
    public record Key(
        @Column(name = "order_id", nullable = false)
        Long orderId,
        @Column(name = "kind", nullable = false, columnDefinition = "text")
        String kind
    ) implements Serializable {
    }
}
