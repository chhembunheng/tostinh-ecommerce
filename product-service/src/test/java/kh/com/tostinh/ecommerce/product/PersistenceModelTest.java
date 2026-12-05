package kh.com.tostinh.ecommerce.product;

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
                    assertThat(attribute.getJavaType().getPackageName()).startsWith("kh.com.tostinh.ecommerce.product.entity");
                }
            }
        }
    }

    @Autowired kh.com.tostinh.ecommerce.product.repository.ProductRepository products;
    @Autowired kh.com.tostinh.ecommerce.product.repository.SkuRepository skus;
    @Autowired kh.com.tostinh.ecommerce.product.repository.TaxClassRepository taxClasses;

    private Long createProduct() {
        var product = new kh.com.tostinh.ecommerce.product.entity.Product();
        product.setSlug("local-product"); product.setNameKh("ផលិតផល"); product.setNameEn("Product");
        product.setDescriptionKh("សេចក្តីពិពណ៌នា"); product.setDescriptionEn("Description"); product.setTaxClassId(10L);
        return products.saveAndFlush(product).getId();
    }

    @Test
    void catalogPreservesExistingDraftAndSkuRepositoryContracts() {
        Long productId = createProduct();
        var sku = new kh.com.tostinh.ecommerce.product.entity.Sku();
        sku.setProductId(productId); sku.setSkuCode("LOCAL-1"); sku.setIsDefault(true);
        skus.saveAndFlush(sku);
        assertThat(products.findAllByStatus("draft", PageRequest.of(0, 10))).hasSize(1);
        assertThat(skus.existsByProductIdAndIsDefaultTrueAndActiveTrue(productId)).isTrue();
    }

    @Test
    void rejectsDuplicateDefaultSkuAndVariant() {
        Long productId = createProduct();
        jdbc.update("insert into skus(product_id,sku_code,is_default,option_signature,active,version) values (?,'A',true,'',true,0)", productId);
        assertThatThrownBy(() -> jdbc.update("insert into skus(product_id,sku_code,is_default,option_signature,active,version) values (?,'B',true,'other',true,0)", productId))
            .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void taxValidationUsesOnlyProductOwnedReferenceData() {
        var reference = new kh.com.tostinh.ecommerce.product.entity.TaxClassReference();
        reference.setId(10L); reference.setCode("standard"); taxClasses.saveAndFlush(reference);
        assertThat(taxClasses.existsById(10L)).isTrue();
        assertThat(jdbc.queryForObject("select count(*) from information_schema.tables where table_schema='public' and table_name='tax_classes'", Long.class)).isZero();
    }
}
