package kh.com.tostinh.ecommerce.payment.entity;

import java.time.Instant;
import java.util.UUID;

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

/** The capture reference must identify a successful payment capture. */
@Entity
@Table(name = "refunds",
    indexes = {
        @Index(name = "idx_refunds_1", columnList = "capture_id, state"),
        @Index(name = "idx_refunds_2", columnList = "return_id", options = "WHERE return_id IS NOT NULL")
    },
    check = {
        @CheckConstraint(name = "ck_refunds_1", constraint =
            "amount_minor > 0 AND state IN ('pending','succeeded','failed')")
    }
)
@Getter
@Setter
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "capture_id", nullable = false)
    @NotNull
    @Positive
    private Long captureId;

    // References fulfillment data in returns.id.
    @Column(name = "return_id")
    @Positive
    private Long returnId;

    @Column(name = "request_key", nullable = false, unique = true)
    @NotNull
    private UUID requestKey;

    @Column(name = "provider_ref", columnDefinition = "text")
    private String providerRef;

    @Column(name = "amount_minor", nullable = false)
    @NotNull
    private Long amountMinor;

    @Column(name = "state", nullable = false, columnDefinition = "text")
    @NotBlank
    private String state;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    @NotBlank
    private String reason;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "capture_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private PaymentOperation capture;
}
