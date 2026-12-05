package kh.com.tostinh.ecommerce.auth.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.auth.entity.StaffUser;

public interface StaffUserRepository extends JpaRepository<StaffUser, Long> {
    Optional<StaffUser> findBySubjectKey(String subjectKey);
}
