package kh.com.tostinh.ecommerce.engagement.entity;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "wishlist_items",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_wishlist_items_key_order", columnNames = {"customer_id", "product_id"})
    },
    indexes = {
        @Index(name = "idx_wishlist_items_1", columnList = "customer_id, added_at DESC")
    }
)
@Getter
@Setter
public class WishlistItem {

    @EmbeddedId
    private Key id;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "added_at", nullable = false, updatable = false)
    @NotNull
    private Instant addedAt;

    @Embeddable
    public record Key(
        // References customer data in customers.id.
        @Column(name = "customer_id", nullable = false)
        Long customerId,
        // References product data in products.id.
        @Column(name = "product_id", nullable = false)
        Long productId
    ) implements Serializable {
    }
}
