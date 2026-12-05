package kh.com.tostinh.ecommerce.order.entity;

import java.time.Instant;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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
@Table(name = "coupon_redemptions",
    indexes = {
        @Index(name = "idx_coupon_redemptions_1", columnList = "promotion_id", options = "WHERE reversed_at IS NULL")
    },
    check = {
        @CheckConstraint(name = "ck_coupon_redemptions_1", constraint =
            "amount_minor >= 0 AND (reversed_at IS NULL OR reversed_at >= redeemed_at)")
    }
)
@Getter
@Setter
public class CouponRedemption {

    @Id
    @Column(name = "order_id", nullable = false)
    @NotNull
    @Positive
    private Long orderId;

    // References pricing data in promotions.id.
    @Column(name = "promotion_id", nullable = false)
    @NotNull
    @Positive
    private Long promotionId;

    @Column(name = "code_snapshot", nullable = false, columnDefinition = "text")
    @NotBlank
    private String codeSnapshot;

    @Column(name = "amount_minor", nullable = false)
    @NotNull
    private Long amountMinor;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "redeemed_at", nullable = false, updatable = false)
    @NotNull
    private Instant redeemedAt;

    @Column(name = "reversed_at")
    private Instant reversedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Order order;
}
