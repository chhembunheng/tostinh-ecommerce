package kh.com.tostinh.ecommerce.inventory;

import java.util.HashMap;
import java.util.Map;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

/** Generates reviewable PostgreSQL DDL without connecting to any database. */
public class GenerateSchema {
    public static void main(String[] args) throws Exception {
        Map<String, Object> settings = new HashMap<>();
        settings.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        settings.put("hibernate.boot.allow_jdbc_metadata_access", false);
        settings.put("jakarta.persistence.schema-generation.database.action", "none");
        settings.put("jakarta.persistence.schema-generation.scripts.action", "create");
        settings.put("jakarta.persistence.schema-generation.scripts.create-target", args[0]);
        settings.put("hibernate.format_sql", true);
        settings.put("hibernate.hbm2ddl.halt_on_error", true);
        var registry = new StandardServiceRegistryBuilder().applySettings(settings).build();
        try {
            var sources = new MetadataSources(registry);
            sources.addAnnotatedClass(kh.com.tostinh.ecommerce.common.persistence.outbox.OutboxEvent.class);
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.PurchaseLine"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.PurchaseOrder"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.StockLevel"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.StockMovement"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.StockReservation"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.StockTransfer"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.Supplier"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.TransferLine"));
            sources.addAnnotatedClass(Class.forName("kh.com.tostinh.ecommerce.inventory.entity.Warehouse"));
            try (var factory = sources.buildMetadata().buildSessionFactory()) {
                // Only scripts.action=create is enabled; database.action=none.
            }
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }
}
