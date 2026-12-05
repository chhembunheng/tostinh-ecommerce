package kh.com.tostinh.ecommerce.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.inventory.entity.TransferLine;

public interface TransferLineRepository extends JpaRepository<TransferLine, Long> {
}
