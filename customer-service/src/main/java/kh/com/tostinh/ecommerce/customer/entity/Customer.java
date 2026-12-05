package kh.com.tostinh.ecommerce.customer.entity;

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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

@Entity
@Table(name = "customers",
    indexes = {
        @Index(name = "idx_customers_1", columnList = "(lower(email))", unique = true)
    },
    check = {
        @CheckConstraint(name = "ck_customers_1", constraint = "locale IN ('en','km')"),
        @CheckConstraint(name = "ck_customers_2", constraint = "status IN ('active','disabled','anonymized')")
    }
)
@Getter
@Setter
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "email", columnDefinition = "text")
    private String email;

    @NotNull
    @Positive
    @Column(name = "auth_user_id", nullable = false, unique = true)
    private Long authUserId;

    @NotBlank
    @Pattern(regexp = "\\+[1-9][0-9]{7,14}")
    @Column(name = "phone", nullable = false, length = 16)
    private String phone;

    @Column(name = "display_name", nullable = false, columnDefinition = "text")
    @NotBlank
    private String displayName;

    @ColumnDefault("'km'")
    @Column(name = "locale", nullable = false, columnDefinition = "text")
    @NotBlank
    private String locale = "km";

    @ColumnDefault("'active'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    @NotBlank
    private String status = "active";

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
