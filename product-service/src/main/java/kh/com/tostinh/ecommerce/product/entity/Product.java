package kh.com.tostinh.ecommerce.product.entity;

import java.time.Instant;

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
@Table(name = "products",
    indexes = {
        @Index(name = "idx_products_1", columnList = "status, id")
    },
    check = {
        @CheckConstraint(name = "ck_products_1", constraint = "status IN ('draft','active','archived')")
    }
)
@Getter
@Setter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "slug", nullable = false, unique = true, columnDefinition = "text")
    private String slug;

    @Column(name = "name_en", nullable = false, columnDefinition = "text")
    private String nameEn;

    @Column(name = "name_kh", nullable = false, columnDefinition = "text")
    private String nameKh;

    @Column(name = "description_en", nullable = false, columnDefinition = "text")
    private String descriptionEn;

    @Column(name = "description_kh", nullable = false, columnDefinition = "text")
    private String descriptionKh;

    // References pricing data in tax_classes.id.
    @Column(name = "tax_class_id", nullable = false)
    private Long taxClassId;

    @ColumnDefault("'draft'")
    @Column(name = "status", nullable = false, columnDefinition = "text")
    private String status = "draft";

    @ColumnDefault("now()")
    @CreationTimestamp(source = SourceType.DB)
    @Setter(AccessLevel.NONE)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
