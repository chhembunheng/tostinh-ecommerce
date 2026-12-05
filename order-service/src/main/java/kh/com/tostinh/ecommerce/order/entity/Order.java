package kh.com.tostinh.ecommerce.order.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "orders",
    indexes = {
        @Index(name = "idx_orders_1", columnList = "customer_id, placed_at DESC"),
        @Index(name = "idx_orders_2", columnList = "status, placed_at")
    },
    check = {
        @CheckConstraint(name = "ck_orders_1", constraint =
            "locale IN ('en','km') AND status IN ('placed','confirmed','completed','cancelled')"),
        @CheckConstraint(name = "ck_orders_2", constraint =
            "subtotal_minor >= 0 AND discount_minor BETWEEN 0 AND subtotal_minor AND tax_minor >= 0 AND "
                + "shipping_minor >= 0"),
        @CheckConstraint(name = "ck_orders_3", constraint =
            "total_minor = subtotal_minor - discount_minor + tax_minor + shipping_minor")
    }
)
@Getter
@Setter
public class Order {
    @NotBlank
    @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
    @Column(name = "contact_phone", nullable = false, updatable = false, length = 16)
    private String contactPhone;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "order_number", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String orderNumber;

    @Column(name = "checkout_key", nullable = false, unique = true)
    @NotNull
    private UUID checkoutKey;

    // References cart data in carts.id.
    @Column(name = "cart_id", nullable = false, unique = true)
    @NotNull
    @Positive
    private Long cartId;

    // References customer data in customers.id.
    @Column(name = "customer_id")
    @Positive
    private Long customerId;

    @Column(name = "contact_email", columnDefinition = "text")
    private String contactEmail;

    @Column(name = "locale", nullable = false, columnDefinition = "text")
    @NotBlank
    private String locale;

    // References pricing data in currencies.code.
    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
    @Pattern(regexp = "USD|KHR")
    private String currency;

    // References pricing data in shipping_methods.id.
    @Column(name = "shipping_method_id", nullable = false)
    @NotNull
    @Positive
    private Long shippingMethodId;

    @Column(name = "shipping_label", nullable = false, columnDefinition = "text")
    @NotBlank
    private String shippingLabel;

    @ColumnDefault("'placed'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status = "placed";

    @Column(name = "subtotal_minor", nullable = false)
    @NotNull
    private Long subtotalMinor;

    @Column(name = "discount_minor", nullable = false)
    @NotNull
    private Long discountMinor;

    @Column(name = "tax_minor", nullable = false)
    @NotNull
    private Long taxMinor;

    @Column(name = "shipping_minor", nullable = false)
    @NotNull
    private Long shippingMinor;

    @Column(name = "total_minor", nullable = false)
    @NotNull
    private Long totalMinor;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "placed_at", nullable = false, updatable = false)
    private Instant placedAt;
}
