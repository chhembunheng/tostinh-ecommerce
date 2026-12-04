package kh.com.tostinh.ecommerce.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "option_values",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_option_values_1", columnNames = {"option_type_id", "code"}),
        @UniqueConstraint(name = "uq_option_values_2", columnNames = {"option_type_id", "id"})
    }
)
@Getter
@Setter
public class OptionValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "option_type_id", nullable = false)
    private Long optionTypeId;

    @Column(name = "code", nullable = false, columnDefinition = "text")
    private String code;

    @Column(name = "name_en", nullable = false, columnDefinition = "text")
    private String nameEn;

    @Column(name = "name_kh", nullable = false, columnDefinition = "text")
    private String nameKh;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_type_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private OptionType optionType;
}
