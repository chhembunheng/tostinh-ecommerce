package kh.com.tostinh.ecommerce.pricing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.Currency;

public interface CurrencyRepository extends JpaRepository<Currency, String> {
}
