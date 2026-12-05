package kh.com.tostinh.ecommerce.payment.entity;

import java.time.Instant;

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
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "payment_operations",
    indexes = {
        @Index(name = "idx_payment_operations_1", columnList = "payment_id, kind, state")
    },
    check = {
        @CheckConstraint(name = "ck_payment_operations_1", constraint =
            "kind IN ('authorize','capture','void') AND state IN ('pending','succeeded','failed') AND "
                + "amount_minor > 0")
    }
)
@Getter
@Setter
public class PaymentOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "payment_id", nullable = false)
    @NotNull
    @Positive
    private Long paymentId;

    @Column(name = "kind", nullable = false, columnDefinition = "text")
    @NotBlank
    private String kind;

    @Column(name = "state", nullable = false, columnDefinition = "text")
    @NotBlank
    private String state;

    @Column(name = "operation_key", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String operationKey;

    @Column(name = "external_ref", columnDefinition = "text")
    private String externalRef;

    @Column(name = "amount_minor", nullable = false)
    @NotNull
    private Long amountMinor;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "occurred_at", nullable = false, updatable = false)
    @NotNull
    private Instant occurredAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private PaymentAttempt payment;
}
