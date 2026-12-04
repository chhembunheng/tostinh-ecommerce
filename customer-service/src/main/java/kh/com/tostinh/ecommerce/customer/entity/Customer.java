package kh.com.tostinh.ecommerce.customer.entity;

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

    @Column(name = "email", nullable = false, columnDefinition = "text")
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false, columnDefinition = "text")
    private String passwordHash;

    @Column(name = "display_name", nullable = false, columnDefinition = "text")
    private String displayName;

    @ColumnDefault("'en'")
    @Column(name = "locale", nullable = false, columnDefinition = "text")
    private String locale = "en";

    @ColumnDefault("'active'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private String status = "active";

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
