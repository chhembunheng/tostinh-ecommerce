package kh.com.tostinh.ecommerce.product.entity;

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
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "skus",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_skus_1", columnNames = {"product_id", "option_signature"})
    },
    indexes = {
        @Index(name = "idx_skus_1", columnList = "(product_id)", unique = true, options = "WHERE is_default"),
        @Index(name = "idx_skus_2", columnList = "product_id, active")
    }
)
@Getter
@Setter
public class Sku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "sku_code", nullable = false, unique = true, columnDefinition = "text")
    private String skuCode;

    @Column(name = "barcode", unique = true, columnDefinition = "text")
    private String barcode;

    @ColumnDefault("''")
    @Column(name = "option_signature", nullable = false, columnDefinition = "text")
    private String optionSignature = "";

    @ColumnDefault("false")
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private Product product;
}
