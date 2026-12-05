package kh.com.tostinh.ecommerce.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.PurchaseLine;

public interface PurchaseLineRepository extends JpaRepository<PurchaseLine, Long> {
}
