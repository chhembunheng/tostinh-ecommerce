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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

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
            "kind IN ('shipping','billing') AND country = 'KH'")
    }
)
@Getter
@Setter
public class OrderAddress {

    @Column(name = "area_code", nullable = false, updatable = false, length = 8)
    @NotBlank
    private String areaCode;

    @Column(name = "area_path_kh", nullable = false, updatable = false, columnDefinition = "text")
    @NotBlank
    private String areaPathKh;

    @Column(name = "area_path_en", nullable = false, updatable = false, columnDefinition = "text")
    @NotBlank
    private String areaPathEn;

    @Column(name = "landmark", updatable = false, columnDefinition = "text")
    private String landmark;

    @EmbeddedId
    private Key id;

    @Column(name = "recipient", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String recipient;

    @Column(name = "phone", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String phone;

    @Column(name = "line1", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String line1;

    @Column(name = "line2", columnDefinition = "text", updatable = false)
    private String line2;

    @Column(name = "city", nullable = false, columnDefinition = "text", updatable = false)
    @NotBlank
    private String city;

    @Column(name = "region", columnDefinition = "text", updatable = false)
    private String region;

    @Column(name = "postal_code", columnDefinition = "text", updatable = false)
    private String postalCode;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "varchar(2)", updatable = false)
    @Pattern(regexp = "KH")
    private String country = "KH";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Order order;

    @Embeddable
    public record Key(
        @Column(name = "order_id", nullable = false, updatable = false)
        Long orderId,
        @Column(name = "kind", nullable = false, columnDefinition = "text", updatable = false)
        String kind
    ) implements Serializable {
    }
}
