package kh.com.tostinh.ecommerce.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

/** Local reference projection supplied by pricing-service, never a shared database table. */
@Entity
@Getter
@Setter
@Table(name = "tax_class_references")
public class TaxClassReference {
    @Id
    @NotNull
    @Positive
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String code;
}
