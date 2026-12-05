package kh.com.tostinh.ecommerce.pricing.entity;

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

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "shipping_zone_areas")
public class ShippingZoneArea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "zone_id", nullable = false)
    @NotNull
    @Positive
    private Long zoneId;

    // Remote customer-service AdministrativeArea.code; no cross-service foreign key.
    @Column(name = "area_code", nullable = false, unique = true, length = 8)
    @Pattern(regexp = "[0-9]{2}([0-9]{2}){0,3}")
    @NotBlank
    private String areaCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id", insertable = false, updatable = false)
    @lombok.Setter(lombok.AccessLevel.NONE)
    private ShippingZone zone;
}
