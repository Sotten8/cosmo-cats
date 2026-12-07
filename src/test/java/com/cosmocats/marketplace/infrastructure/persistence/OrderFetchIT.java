package com.cosmocats.marketplace.infrastructure.persistence;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.model.Category;
import com.cosmocats.marketplace.domain.model.Order;
import com.cosmocats.marketplace.domain.model.OrderItem;
import com.cosmocats.marketplace.domain.model.OrderStatus;
import com.cosmocats.marketplace.domain.model.Product;
import com.cosmocats.marketplace.support.AbstractPostgresTest;
import com.cosmocats.marketplace.support.DbTestData;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaCategoryRepository.class, JpaProductRepository.class, JpaOrderRepository.class})
class OrderFetchIT extends AbstractPostgresTest {

    private static final Instant CREATED_AT = Instant.parse("2026-03-01T10:00:00Z");
    private static final int ORDERS = 3;

    @Autowired
    private JpaCategoryRepository categories;
    @Autowired
    private JpaProductRepository products;
    @Autowired
    private JpaOrderRepository orders;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbc;

    private Statistics statistics;

    @BeforeEach
    void createOrdersWithDistinctProducts() {
        jdbc.update("delete from order_item");
        jdbc.update("delete from orders");
        Category category = DbTestData.category(categories, "Fetch");
        for (int i = 0; i < ORDERS; i++) {
            Product first = DbTestData.product(products, category.id(), "Fetch A" + i, "1.00", 10);
            Product second = DbTestData.product(products, category.id(), "Fetch B" + i, "2.00", 10);
            orders.save(new Order(new UUID(0, i + 1), null,
                    List.of(item(first), item(second)), OrderStatus.PAID, CREATED_AT));
        }
        entityManager.flush();
        entityManager.clear();
        statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    private static OrderItem item(Product product) {
        return new OrderItem(product.id(), product.name(), product.price(), 1);
    }

    @Test
    void listingOrdersLoadsItemsAndTheirProductsInBatches() {
        PageResult<Order> page = orders.findAll(0, 10);

        assertThat(page.items()).hasSize(ORDERS).allSatisfy(order -> assertThat(order.items()).hasSize(2));
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(3);
    }
}
