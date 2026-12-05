package kh.com.tostinh.ecommerce.pricing.entity;

import java.time.Instant;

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
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "promotions",
    check = {
        @CheckConstraint(name = "ck_promotions_1", constraint =
            "kind IN ('fixed','percent') AND value > 0 AND (kind <> 'percent' OR value <= 10000)"),
        @CheckConstraint(name = "ck_promotions_2", constraint =
            "min_subtotal_minor >= 0 AND (max_uses IS NULL OR max_uses > 0) AND (ends_at IS NULL OR ends_at "
                + "> starts_at)")
    }
)
@Getter
@Setter
public class Promotion {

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

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
    @Pattern(regexp = "USD|KHR")
    private String currency;

    @Column(name = "kind", nullable = false, columnDefinition = "text")
    @NotBlank
    private String kind;

    @Column(name = "value", nullable = false)
    @NotNull
    private Long value;

    @ColumnDefault("0")
    @Column(name = "min_subtotal_minor", nullable = false)
    @NotNull
    private Long minSubtotalMinor = 0L;

    @Column(name = "max_uses")
    private Integer maxUses;

    @Column(name = "starts_at", nullable = false)
    @NotNull
    private Instant startsAt;

    @Column(name = "ends_at")
    private Instant endsAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Currency currencyRecord;
}
