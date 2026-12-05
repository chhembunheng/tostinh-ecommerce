package kh.com.tostinh.ecommerce.pricing.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import kh.com.tostinh.ecommerce.pricing.entity.SkuPrice;

public interface SkuPriceRepository extends JpaRepository<SkuPrice, Long> {
    @org.springframework.data.jpa.repository.Query(value = """
        select * from sku_prices
        where sku_id = :skuId and currency = :currency
          and valid_during @> cast(:at as timestamptz)
        """, nativeQuery = true)
    Optional<SkuPrice> findEffectivePrice(
        @org.springframework.data.repository.query.Param("skuId") Long skuId,
        @org.springframework.data.repository.query.Param("currency") String currency,
        @org.springframework.data.repository.query.Param("at") java.time.Instant at
    );


    // Must be called inside a service-local transaction.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select record from SkuPrice record where record.id = :id")
    Optional<SkuPrice> findByIdForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
