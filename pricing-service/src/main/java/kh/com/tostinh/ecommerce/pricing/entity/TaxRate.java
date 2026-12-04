package kh.com.tostinh.ecommerce.pricing.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.ColumnTransformer;

@Entity
@Table(name = "tax_rates",
    check = {
        @CheckConstraint(name = "ck_tax_rates_1", constraint = "rate_bps BETWEEN 0 AND 10000 AND country ~ '^[A-Z]{2}$'"),
        @CheckConstraint(name = "ck_tax_rates_2", constraint =
            "NOT isempty(valid_during) AND NOT lower_inf(valid_during) AND isfinite(lower(valid_during)) AND "
                + "lower_inc(valid_during) AND NOT upper_inc(valid_during)")
    }
)
@Getter
@Setter
public class TaxRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "tax_class_id", nullable = false)
    private Long taxClassId;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "char(2)")
    private String country;

    @ColumnDefault("''")
    @Column(name = "region_code", nullable = false, columnDefinition = "text")
    private String regionCode = "";

    @Column(name = "rate_bps", nullable = false)
    private Integer rateBps;

    @ColumnTransformer(read = "cast(valid_during as text)", write = "cast(? as tstzrange)")
    @Column(name = "valid_during", nullable = false, columnDefinition = "tstzrange")
    private String validDuring;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tax_class_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private TaxClass taxClass;
}
