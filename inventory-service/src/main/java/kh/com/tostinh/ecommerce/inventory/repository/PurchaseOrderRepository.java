package kh.com.tostinh.ecommerce.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.PurchaseOrder;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
}
