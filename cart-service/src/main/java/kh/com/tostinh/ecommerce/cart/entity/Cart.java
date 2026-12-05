package kh.com.tostinh.ecommerce.cart.entity;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "carts",
    indexes = {
        @Index(
            name = "idx_carts_1",
            columnList = "(customer_id), (currency)",
            unique = true,
            options = "WHERE status = 'open' AND customer_id IS NOT NULL"
        ),
        @Index(name = "idx_carts_2", columnList = "expires_at", options = "WHERE status = 'open'")
    },
    check = {
        @CheckConstraint(name = "ck_carts_1", constraint = "num_nonnulls(customer_id, guest_token_hash) = 1"),
        @CheckConstraint(name = "ck_carts_2", constraint =
            "status IN ('open','converted','abandoned') AND expires_at > created_at")
    }
)
@Getter
@Setter
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // References customer data in customers.id.
    @Column(name = "customer_id")
    @Positive
    private Long customerId;

    @JsonIgnore
    @Column(name = "guest_token_hash", unique = true, columnDefinition = "text")
    private String guestTokenHash;

    // References pricing data in currencies.code.
    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "varchar(3)")
    @Pattern(regexp = "USD|KHR")
    private String currency;

    @ColumnDefault("'open'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status = "open";

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    @NotNull
    private Instant expiresAt;
}
