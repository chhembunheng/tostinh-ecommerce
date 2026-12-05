package kh.com.tostinh.ecommerce.inventory;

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
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.inventory.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.inventory.repository.StockLevelRepository levels;

    private Long createWarehouse() {
        return jdbc.queryForObject("insert into warehouses(code,name,line1,city,country,timezone,active,version) values ('MAIN','Main','Street 1','Phnom Penh','KH','Asia/Phnom_Penh',true,0) returning id", Long.class);
    }

    @Test
    void stockCanBeLockedByWarehouseAndRemoteSku() {
        Long warehouse = createWarehouse();
        jdbc.update("insert into stock_levels(warehouse_id,sku_id,on_hand,reserved,safety_stock) values (?,1,10,2,0)",warehouse);
        var key = new kh.com.tostinh.ecommerce.inventory.entity.StockLevel.Key(warehouse,1L);
        assertThat(levels.findByIdForUpdate(key)).get().extracting(v -> v.getOnHand()-v.getReserved()).isEqualTo(8);
    }

    @Test
    void stockCannotBeReservedBeyondOnHandBalance() {
        Long warehouse = createWarehouse();
        assertThatThrownBy(() -> jdbc.update("insert into stock_levels(warehouse_id,sku_id,on_hand,reserved,safety_stock) values (?,1,1,2,0)",warehouse))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void warehouseMustBeInCambodia() {
        Long warehouse = createWarehouse();
        assertThatThrownBy(() -> jdbc.update("update warehouses set country='US' where id=?",warehouse))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
}
