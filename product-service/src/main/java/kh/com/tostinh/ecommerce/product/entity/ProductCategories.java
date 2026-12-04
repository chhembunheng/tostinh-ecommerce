package kh.com.tostinh.ecommerce.product.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "product_categories",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_product_categories_key_order", columnNames = {"product_id", "category_id"})
    },
    indexes = {
        @Index(name = "idx_product_categories_1", columnList = "category_id, product_id")
    }
)
@Getter
@Setter
public class ProductCategories {

    @EmbeddedId
    private Key id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Category category;

    @Embeddable
    public record Key(
        @Column(name = "product_id", nullable = false)
        Long productId,
        @Column(name = "category_id", nullable = false)
        Long categoryId
    ) implements Serializable {
    }
}
