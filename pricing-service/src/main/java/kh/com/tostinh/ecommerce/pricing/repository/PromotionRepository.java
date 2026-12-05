package kh.com.tostinh.ecommerce.pricing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.Promotion;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
}
