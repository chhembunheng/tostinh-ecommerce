package kh.com.tostinh.ecommerce.order.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.order.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByCheckoutKey(java.util.UUID checkoutKey);
    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);
    Page<Order> findByCustomerIdOrderByPlacedAtDesc(Long customerId, Pageable pageable);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from Order record where record.id = :id")
    Optional<Order> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
