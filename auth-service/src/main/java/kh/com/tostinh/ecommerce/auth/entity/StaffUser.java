package kh.com.tostinh.ecommerce.auth.entity;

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

    @Column(name = "subject_key", nullable = false, unique = true, columnDefinition = "text")
    private String subjectKey;

    @Column(name = "role_code", nullable = false, columnDefinition = "text")
    private String roleCode;

    @ColumnDefault("true")
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
