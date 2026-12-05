package kh.com.tostinh.ecommerce.pricing;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PersistenceModelTest {
    @Autowired jakarta.persistence.EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;
    @Autowired List<JpaRepository<?, ?>> repositories;

    @Test
    void flywayMigratesAndHibernateValidatesServiceOwnedSchema() {
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where success", Long.class)).isPositive();
        assertThat(repositories).hasSize(9);
        for (JpaRepository<?, ?> repository : repositories) {
            assertThat(repository.findAll(PageRequest.of(0, 5)).getContent()).isEmpty();
        }
    }

    @Test
    void jpaAssociationsStayWithinThisService() {
        for (var entity : entityManager.getMetamodel().getEntities()) {
            for (var attribute : entity.getAttributes()) {
                if (attribute.isAssociation()) {
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.pricing.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.pricing.repository.ShippingRateRepository rates;

    private void createCurrency() {
        jdbc.update("insert into currencies(code,minor_digits) values ('USD',2)");
    }

    @Test
    void shippingRateUsesLocalZoneInsteadOfCountryAsItsKey() {
        createCurrency();
        Long zone = jdbc.queryForObject("insert into shipping_zones(code,name_kh,name_en,active,version) values ('PP','ភ្នំពេញ','Phnom Penh',true,0) returning id", Long.class);
        Long method = jdbc.queryForObject("insert into shipping_methods(code,label,active,version) values ('delivery','Delivery',true,0) returning id", Long.class);
        var rate = new kh.com.tostinh.ecommerce.pricing.entity.ShippingRate();
        rate.setId(new kh.com.tostinh.ecommerce.pricing.entity.ShippingRate.Key(method,zone,"USD"));
        rate.setFeeMinor(200L); rates.saveAndFlush(rate);
        assertThat(rates.findById_ZoneId(zone, PageRequest.of(0,10))).hasSize(1);
    }

    @Test
    void overlappingPricesForTheSameSkuAndCurrencyAreRejected() {
        createCurrency();
        jdbc.update("insert into sku_prices(sku_id,currency,amount_minor,valid_during,version) values (1,'USD',100,'[2026-01-01,2027-01-01)'::tstzrange,0)");
        assertThatThrownBy(() -> jdbc.update("insert into sku_prices(sku_id,currency,amount_minor,valid_during,version) values (1,'USD',200,'[2026-06-01,2027-01-01)'::tstzrange,0)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void onlyConfiguredLocalCurrenciesAreAccepted() {
        assertThatThrownBy(() -> jdbc.update("insert into currencies(code,minor_digits) values ('EUR',2)"))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Autowired kh.com.tostinh.ecommerce.pricing.repository.SkuPriceRepository prices;

    @Test
    void effectivePriceLookupRespectsCurrencyAndExclusiveRangeEnd() {
        createCurrency();
        jdbc.update("insert into sku_prices(sku_id,currency,amount_minor,valid_during,version) values (1,'USD',100,'[2026-01-01,2027-01-01)'::tstzrange,0)");
        assertThat(prices.findEffectivePrice(1L,"USD",java.time.Instant.parse("2026-06-01T00:00:00Z"))).get()
            .extracting(kh.com.tostinh.ecommerce.pricing.entity.SkuPrice::getAmountMinor).isEqualTo(100L);
        assertThat(prices.findEffectivePrice(1L,"KHR",java.time.Instant.parse("2026-06-01T00:00:00Z"))).isEmpty();
        assertThat(prices.findEffectivePrice(1L,"USD",java.time.Instant.parse("2027-01-01T00:00:00Z"))).isEmpty();
    }
}
