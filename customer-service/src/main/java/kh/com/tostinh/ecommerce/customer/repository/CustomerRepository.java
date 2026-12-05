package kh.com.tostinh.ecommerce.customer.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.customer.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByAuthUserId(Long authUserId);
}
