package kh.com.tostinh.ecommerce.product.entity;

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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

/** The immediate parent cannot be this category. Category writes must also reject ancestor cycles. */
@Entity
@Table(name = "categories",
    indexes = {
        @Index(name = "idx_categories_1", columnList = "parent_id, sort_order")
    },
    check = {
        @CheckConstraint(name = "ck_categories_1", constraint = "parent_id IS DISTINCT FROM id")
    }
)
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "parent_id")
    @Positive
    private Long parentId;

    @Column(name = "slug", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String slug;

    @Column(name = "name_en", nullable = false, columnDefinition = "text")
    @NotBlank
    private String nameEn;

    @Column(name = "name_kh", nullable = false, columnDefinition = "text")
    @NotBlank
    private String nameKh;

    @ColumnDefault("0")
    @Column(name = "sort_order", nullable = false)
    @NotNull
    private Integer sortOrder = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Category parent;
}
