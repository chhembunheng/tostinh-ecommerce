package kh.com.tostinh.ecommerce.inventory.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "warehouses",
    check = {
        @CheckConstraint(name = "ck_warehouses_1", constraint = "country = 'KH'")
    }
)
@Getter
@Setter
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "code", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String code;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    @NotBlank
    private String name;

    @Column(name = "line1", nullable = false, columnDefinition = "text")
    @NotBlank
    private String line1;

    @Column(name = "city", nullable = false, columnDefinition = "text")
    @NotBlank
    private String city;

    @Column(name = "region", columnDefinition = "text")
    private String region;

    @Column(name = "country", nullable = false, length = 2, columnDefinition = "varchar(2)")
    @Pattern(regexp = "KH")
    private String country = "KH";

    @Column(name = "timezone", nullable = false, columnDefinition = "text")
    @NotBlank
    private String timezone = "Asia/Phnom_Penh";

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    @NotNull
    private Boolean active = true;
}
