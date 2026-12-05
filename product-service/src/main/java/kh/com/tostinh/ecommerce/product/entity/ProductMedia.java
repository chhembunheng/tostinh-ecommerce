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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/** Validate that the optional SKU belongs to the same product before saving media. */
@Entity
@Table(name = "product_media",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_product_media_1", columnNames = {"product_id", "position"})
    },
    indexes = {
        @Index(name = "idx_product_media_1", columnList = "sku_id")
    },
    check = {
        @CheckConstraint(name = "ck_product_media_1", constraint = "position >= 0")
    }
)
@Getter
@Setter
public class ProductMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "product_id", nullable = false)
    @NotNull
    @Positive
    private Long productId;

    @Column(name = "sku_id")
    @Positive
    private Long skuId;

    @Column(name = "object_key", nullable = false, columnDefinition = "text")
    @NotBlank
    private String objectKey;

    @Column(name = "alt_en", nullable = false, columnDefinition = "text")
    @NotBlank
    private String altEn;

    @Column(name = "alt_kh", nullable = false, columnDefinition = "text")
    @NotBlank
    private String altKh;

    @Column(name = "position", nullable = false)
    @NotNull
    private Integer position;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sku_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Sku sku;
}
