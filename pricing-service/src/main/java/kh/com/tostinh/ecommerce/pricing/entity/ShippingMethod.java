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

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "shipping_methods")
@Getter
@Setter
public class ShippingMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "code", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String code;

    @Column(name = "label", nullable = false, columnDefinition = "text")
    @NotBlank
    private String label;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    @NotNull
    private Boolean active = true;
}
