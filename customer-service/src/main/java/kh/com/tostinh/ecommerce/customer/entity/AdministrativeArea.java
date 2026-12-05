package kh.com.tostinh.ecommerce.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "administrative_areas", uniqueConstraints = {@UniqueConstraint(columnNames = {"code"})}, indexes = {@Index(name = "idx_administrative_areas_0", columnList = "parent_id, level")})
public class AdministrativeArea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @NotBlank
    @Size(max = 8)
    @Column(name = "code", nullable = false, length = 8)
    @Pattern(regexp = "[0-9]{2}([0-9]{2}){0,3}")
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "parent_id", nullable = true)
    private AdministrativeArea parent;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "level", nullable = false, length = 100)
    private Level level = Level.PROVINCE;

    @NotBlank
    @Size(max = 255)
    @Column(name = "name_kh", nullable = false, length = 255)
    private String nameKh;

    @NotBlank
    @Size(max = 255)
    @Column(name = "name_en", nullable = false, length = 255)
    private String nameEn;

    @NotNull
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    public enum Level { PROVINCE, DISTRICT, COMMUNE, VILLAGE }
}
