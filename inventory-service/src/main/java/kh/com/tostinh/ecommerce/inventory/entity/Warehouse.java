package kh.com.tostinh.ecommerce.inventory.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "warehouses",
    check = {
        @CheckConstraint(name = "ck_warehouses_1", constraint = "country ~ '^[A-Z]{2}$'")
    }
)
@Getter
@Setter
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "line1", nullable = false, columnDefinition = "text")
    private String line1;

    @Column(name = "city", nullable = false, columnDefinition = "text")
    private String city;

    @Column(name = "region", columnDefinition = "text")
    private String region;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "char(2)")
    private String country;

    @Column(name = "timezone", nullable = false, columnDefinition = "text")
    private String timezone;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
