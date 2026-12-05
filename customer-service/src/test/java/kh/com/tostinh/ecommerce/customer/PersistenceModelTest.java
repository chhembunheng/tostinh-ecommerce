package kh.com.tostinh.ecommerce.customer;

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
        assertThat(repositories).hasSize(3);
        for (JpaRepository<?, ?> repository : repositories) {
            assertThat(repository.findAll(PageRequest.of(0, 5)).getContent()).isEmpty();
        }
    }

    @Test
    void jpaAssociationsStayWithinThisService() {
        for (var entity : entityManager.getMetamodel().getEntities()) {
            for (var attribute : entity.getAttributes()) {
                if (attribute.isAssociation()) {
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.customer.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.customer.repository.AdministrativeAreaRepository areas;
    @Autowired kh.com.tostinh.ecommerce.customer.repository.CustomerRepository customers;
    @Autowired kh.com.tostinh.ecommerce.customer.repository.CustomerAddressRepository addresses;

    private Long createAddress() {
        var area = new kh.com.tostinh.ecommerce.customer.entity.AdministrativeArea();
        area.setCode("12"); area.setNameKh("ភ្នំពេញ"); area.setNameEn("Phnom Penh");
        areas.saveAndFlush(area);
        var customer = new kh.com.tostinh.ecommerce.customer.entity.Customer();
        customer.setAuthUserId(100L); customer.setPhone("+85512345678"); customer.setDisplayName("Shopper");
        customers.saveAndFlush(customer);
        var address = new kh.com.tostinh.ecommerce.customer.entity.CustomerAddress();
        address.setCustomerId(customer.getId()); address.setAreaId(area.getId());
        address.setRecipient("Shopper"); address.setPhone("+85512345678");
        address.setLine1("House 1, Street 1"); address.setCity("Phnom Penh");
        return addresses.saveAndFlush(address).getId();
    }

    @Test
    void persistsLocalAreaRelationshipAndKhmerNames() {
        Long id = createAddress();
        entityManager.clear();
        assertThat(addresses.findById(id)).get().extracting(a -> a.getArea().getNameKh()).isEqualTo("ភ្នំពេញ");
        assertThat(jdbc.queryForObject("select count(*) from information_schema.columns where table_name='customers' and column_name='password_hash'", Long.class)).isZero();
    }

    @Test
    void rejectsDeliveryOutsideCambodia() {
        Long id = createAddress();
        assertThatThrownBy(() -> jdbc.update("update customer_addresses set country='TH' where id=?", id))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void rejectsIncompleteMapCoordinates() {
        Long id = createAddress();
        assertThatThrownBy(() -> jdbc.update("update customer_addresses set latitude=11.5, longitude=NULL where id=?", id))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
