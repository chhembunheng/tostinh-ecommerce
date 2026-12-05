package kh.com.tostinh.ecommerce.cart.entity;

import java.io.Serializable;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cart_items",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_cart_items_key_order", columnNames = {"cart_id", "sku_id"})
    },
    check = {
        @CheckConstraint(name = "ck_cart_items_1", constraint = "quantity > 0")
    }
)
@Getter
@Setter
public class CartItem {

    @EmbeddedId
    private Key id;

    @Column(name = "quantity", nullable = false)
    @NotNull
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Cart cart;

    @Embeddable
    public record Key(
        @Column(name = "cart_id", nullable = false)
        Long cartId,
        // References product data in skus.id.
        @Column(name = "sku_id", nullable = false)
        Long skuId
    ) implements Serializable {
    }
}
