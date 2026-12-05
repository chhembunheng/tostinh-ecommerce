package kh.com.tostinh.ecommerce.customer.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.customer.entity.AdministrativeArea;

public interface AdministrativeAreaRepository extends JpaRepository<AdministrativeArea, Long> {
    Optional<AdministrativeArea> findByCode(String code);
    Page<AdministrativeArea> findByParentIdAndActiveTrue(Long parentId, Pageable pageable);
}
