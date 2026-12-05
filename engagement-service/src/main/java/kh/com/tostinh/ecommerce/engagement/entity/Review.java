package kh.com.tostinh.ecommerce.engagement.entity;

import java.time.Instant;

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
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "reviews",
    indexes = {
        @Index(name = "idx_reviews_1", columnList = "state, created_at")
    },
    check = {
        @CheckConstraint(name = "ck_reviews_1", constraint =
            "rating BETWEEN 1 AND 5 AND state IN ('pending','published','rejected')")
    }
)
@Getter
@Setter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    // References order data in order_lines.id.
    @Column(name = "order_line_id", nullable = false, unique = true)
    @NotNull
    @Positive
    private Long orderLineId;

    @Column(name = "rating", nullable = false)
    private Short rating;

    @Column(name = "body", columnDefinition = "text")
    private String body;

    @ColumnDefault("'pending'")
    @Column(name = "state", nullable = false, columnDefinition = "text")
    @NotBlank
    private String state = "pending";

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
