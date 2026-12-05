package kh.com.tostinh.ecommerce.order.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.order.entity.OrderAddress;

public interface OrderAddressRepository extends JpaRepository<OrderAddress, OrderAddress.Key> {
    Page<OrderAddress> findById_OrderId(Long orderId, Pageable pageable);
}
