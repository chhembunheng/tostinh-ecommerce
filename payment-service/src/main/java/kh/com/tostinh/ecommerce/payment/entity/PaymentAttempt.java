package kh.com.tostinh.ecommerce.payment.entity;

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
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "payment_attempts",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_payment_attempts_1", columnNames = {"provider", "provider_ref"})
    },
    indexes = {
        @Index(name = "idx_payment_attempts_1", columnList = "order_id, created_at")
    },
    check = {
        @CheckConstraint(name = "ck_payment_attempts_1", constraint =
            "amount_minor > 0 AND status IN ('pending','authorized','captured','failed','voided')")
    }
)
@Getter
@Setter
public class PaymentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    // References order data in orders.id.
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "request_key", nullable = false, unique = true)
    private UUID requestKey;

    @Column(name = "provider", nullable = false, columnDefinition = "text")
    private String provider;

    @Column(name = "provider_ref", columnDefinition = "text")
    private String providerRef;

    @Column(name = "amount_minor", nullable = false)
    private Long amountMinor;

    @Column(name = "status", nullable = false, columnDefinition = "text")
    private String status;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
