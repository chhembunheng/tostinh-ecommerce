package kh.com.tostinh.ecommerce.payment.entity;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;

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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SourceType;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "provider_events",
    uniqueConstraints = {
        // Hibernate uses this order for the primary key and omits the duplicate constraint.
        @UniqueConstraint(name = "uq_provider_events_key_order", columnNames = {"provider", "event_key"})
    },
    indexes = {
        @Index(name = "idx_provider_events_1", columnList = "received_at", options = "WHERE processed_at IS NULL")
    }
)
@Getter
@Setter
public class ProviderEvent {

    @EmbeddedId
    private Key id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "received_at", nullable = false, updatable = false)
    @NotNull
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Embeddable
    public record Key(
        @Column(name = "provider", nullable = false, columnDefinition = "text")
        String provider,
        @Column(name = "event_key", nullable = false, columnDefinition = "text")
        String eventKey
    ) implements Serializable {
    }
}
