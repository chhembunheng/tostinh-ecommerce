package kh.com.tostinh.ecommerce.order;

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
        assertThat(repositories).hasSize(5);
        for (JpaRepository<?, ?> repository : repositories) {
            assertThat(repository.findAll(PageRequest.of(0, 5)).getContent()).isEmpty();
        }
    }

    @Test
    void jpaAssociationsStayWithinThisService() {
        for (var entity : entityManager.getMetamodel().getEntities()) {
            for (var attribute : entity.getAttributes()) {
                if (attribute.isAssociation()) {
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.order.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.order.repository.OrderRepository orders;
    @Autowired kh.com.tostinh.ecommerce.order.repository.OrderLineRepository lines;

    private Long createOrder() {
        return jdbc.queryForObject("insert into orders(order_number,checkout_key,cart_id,contact_phone,locale,currency,shipping_method_id,shipping_label,subtotal_minor,discount_minor,tax_minor,shipping_minor,total_minor,version) values ('KH-1',?::uuid,1,'+85512345678','km','USD',1,'Delivery',100,0,0,200,300,0) returning id",Long.class,java.util.UUID.randomUUID().toString());
    }

    @Test
    void orderCanUsePhoneContactWithoutEmail() {
        Long id = createOrder();
        assertThat(orders.findByIdForUpdate(id)).get().extracting(kh.com.tostinh.ecommerce.order.entity.Order::getContactPhone).isEqualTo("+85512345678");
    }

    @Test
    void orderHeaderTotalsMustBalance() {
        Long id = createOrder();
        assertThatThrownBy(() -> jdbc.update("update orders set total_minor=999 where id=?",id))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void purchasedNameCannotBeChangedThroughOrmUpdates() {
        Long order = createOrder();
        Long id = jdbc.queryForObject("insert into order_lines(order_id,line_no,sku_id,sku_code,display_name,quantity,unit_minor,discount_minor,tax_rate_bps,tax_minor,version) values (?,1,1,'A','Purchased name',1,100,0,0,0,0) returning id",Long.class,order);
        var line = lines.findById(id).orElseThrow(); line.setDisplayName("Changed name");
        lines.flush(); entityManager.clear();
        assertThat(lines.findById(id)).get().extracting(kh.com.tostinh.ecommerce.order.entity.OrderLine::getDisplayName).isEqualTo("Purchased name");
    }
}
