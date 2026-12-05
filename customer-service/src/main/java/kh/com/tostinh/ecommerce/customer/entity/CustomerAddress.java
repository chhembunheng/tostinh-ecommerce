package kh.com.tostinh.ecommerce.customer.entity;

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
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customer_addresses",
    indexes = {
        @Index(name = "idx_customer_addresses_1", columnList = "customer_id")
    },
    check = {
        @CheckConstraint(name = "ck_customer_addresses_1", constraint = "country = 'KH'")
    }
)
@Getter
@Setter
public class CustomerAddress {

    @NotNull
    @Column(name = "area_id", nullable = false)
    @Positive
    private Long areaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private AdministrativeArea area;

    @Column(name = "landmark", columnDefinition = "text")
    private String landmark;

    @DecimalMin("-90")
    @DecimalMax("90")
    @Column(name = "latitude", precision = 10, scale = 7)
    private java.math.BigDecimal latitude;

    @DecimalMin("-180")
    @DecimalMax("180")
    @Column(name = "longitude", precision = 10, scale = 7)
    private java.math.BigDecimal longitude;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "customer_id", nullable = false)
    @NotNull
    @Positive
    private Long customerId;

    @Column(name = "label", columnDefinition = "text")
    private String label;

    @Column(name = "recipient", nullable = false, columnDefinition = "text")
    @NotBlank
    private String recipient;

    @Column(name = "phone", nullable = false, columnDefinition = "text")
    @NotBlank
    private String phone;

    @Column(name = "line1", nullable = false, columnDefinition = "text")
    @NotBlank
    private String line1;

    @Column(name = "line2", columnDefinition = "text")
    private String line2;

    @Column(name = "city", nullable = false, columnDefinition = "text")
    @NotBlank
    private String city;

    @Column(name = "region", columnDefinition = "text")
    private String region;

    @Column(name = "postal_code", columnDefinition = "text")
    private String postalCode;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "varchar(2)")
    @Pattern(regexp = "KH")
    private String country = "KH";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Customer customer;
}
