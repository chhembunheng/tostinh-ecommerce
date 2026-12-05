package kh.com.tostinh.ecommerce.pricing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.TaxClass;

public interface TaxClassRepository extends JpaRepository<TaxClass, Long> {
}
