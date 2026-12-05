package kh.com.tostinh.ecommerce.cart.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.cart.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Page<Cart> findByCustomerIdAndStatus(Long customerId, String status, Pageable pageable);
    Optional<Cart> findByGuestTokenHash(String guestTokenHash);

    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from Cart record where record.id = :id")
    Optional<Cart> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
