package kh.com.tostinh.ecommerce.inventory.entity;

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
@Table(name = "stock_transfers",
    indexes = {
        @Index(name = "idx_stock_transfers_1", columnList = "destination_id, status")
    },
    check = {
        @CheckConstraint(name = "ck_stock_transfers_1", constraint = "source_id <> destination_id"),
        @CheckConstraint(name = "ck_stock_transfers_2", constraint =
            "status IN ('draft','in_transit','received','cancelled')")
    }
)
@Getter
@Setter
public class StockTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "transfer_no", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String transferNo;

    @Column(name = "source_id", nullable = false)
    @NotNull
    @Positive
    private Long sourceId;

    @Column(name = "destination_id", nullable = false)
    @NotNull
    @Positive
    private Long destinationId;

    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Warehouse source;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Warehouse destination;
}
