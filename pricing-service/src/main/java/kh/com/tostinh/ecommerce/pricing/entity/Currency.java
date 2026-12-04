package kh.com.tostinh.ecommerce.pricing.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "currencies",
    check = {
        @CheckConstraint(name = "ck_currencies_1", constraint = "code ~ '^[A-Z]{3}$' AND minor_digits BETWEEN 0 AND 4")
    }
)
@Getter
@Setter
public class Currency {

    @Id
    @Column(name = "code", nullable = false, length = 3, columnDefinition = "char(3)")
    private String code;

    @Column(name = "minor_digits", nullable = false)
    private Short minorDigits;
}
