package kh.com.tostinh.ecommerce.auth.entity;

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

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "staff_users",
    check = {
        @CheckConstraint(name = "ck_staff_users_1", constraint =
            "role_code IN ('admin','catalog','warehouse','support','finance')")
    }
)
@Getter
@Setter
public class StaffUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "subject_key", nullable = false, unique = true, columnDefinition = "text")
    @NotBlank
    private String subjectKey;

    @Column(name = "role_code", nullable = false, columnDefinition = "text")
    @NotBlank
    private String roleCode;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    @NotNull
    private Boolean active = true;
}
