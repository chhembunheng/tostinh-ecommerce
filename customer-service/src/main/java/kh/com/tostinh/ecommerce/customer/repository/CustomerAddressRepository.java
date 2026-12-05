package kh.com.tostinh.ecommerce.customer.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.customer.entity.CustomerAddress;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
    Page<CustomerAddress> findByCustomerId(Long customerId, Pageable pageable);
    Optional<CustomerAddress> findByIdAndCustomerId(Long id, Long customerId);
}
