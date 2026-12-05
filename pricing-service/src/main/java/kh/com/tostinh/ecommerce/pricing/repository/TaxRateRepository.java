package kh.com.tostinh.ecommerce.pricing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.TaxRate;

public interface TaxRateRepository extends JpaRepository<TaxRate, Long> {
}
