package kh.com.tostinh.ecommerce.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}
