package kh.com.tostinh.ecommerce.pricing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "shipping_zones")
public class ShippingZone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, unique = true, length = 40)
    @NotBlank
    private String code;

    @Column(name = "name_kh", nullable = false, columnDefinition = "text")
    @NotBlank
    private String nameKh;

    @Column(name = "name_en", nullable = false, columnDefinition = "text")
    @NotBlank
    private String nameEn;

    @Column(nullable = false)
    @NotNull
    private Boolean active = false;
}
