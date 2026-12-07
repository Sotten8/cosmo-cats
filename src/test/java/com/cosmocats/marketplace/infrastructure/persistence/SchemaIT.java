package com.cosmocats.marketplace.infrastructure.persistence;

import com.cosmocats.marketplace.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SchemaIT extends AbstractPostgresTest {

    @Autowired
    private JdbcTemplate jdbc;

    private String uniqueConstraintColumns(String constraintName) {
        return jdbc.queryForObject(
                "select tc.table_name || '(' || string_agg(kcu.column_name, ', ' order by kcu.ordinal_position) || ')' "
                        + "from information_schema.table_constraints tc "
                        + "join information_schema.key_column_usage kcu "
                        + "on kcu.constraint_name = tc.constraint_name and kcu.table_schema = tc.table_schema "
                        + "where tc.table_schema = 'public' and tc.constraint_type = 'UNIQUE' "
                        + "and tc.constraint_name = ? group by tc.table_name",
                String.class, constraintName);
    }

    private String indexDefinition(String indexName) {
        return jdbc.queryForObject(
                "select indexdef from pg_indexes where schemaname = 'public' and indexname = ?",
                String.class, indexName);
    }

    @Test
    void categoryPublicIdIsUnique() {
        assertThat(uniqueConstraintColumns("uq_category_public_id")).isEqualTo("category(public_id)");
    }

    @Test
    void productPublicIdIsUnique() {
        assertThat(uniqueConstraintColumns("uq_product_public_id")).isEqualTo("product(public_id)");
    }

    @Test
    void orderNumberIsUnique() {
        assertThat(uniqueConstraintColumns("uq_orders_order_number")).isEqualTo("orders(order_number)");
    }

    @Test
    void productAppearsOnceInOrder() {
        assertThat(uniqueConstraintColumns("uq_order_item_order_product"))
                .isEqualTo("order_item(order_id, product_id)");
    }

    @Test
    void categoryNameIsUniqueIgnoringCase() {
        assertThat(indexDefinition("uq_category_name"))
                .startsWith("CREATE UNIQUE INDEX")
                .contains("ON public.category", "lower((name)::text)");
    }

    @Test
    void productNameIsUniqueInsideCategoryIgnoringCase() {
        assertThat(indexDefinition("uq_product_name_per_category"))
                .startsWith("CREATE UNIQUE INDEX")
                .contains("ON public.product", "category_id, lower((product_name)::text)");
    }

    @Test
    void productNameIsIndexed() {
        assertThat(indexDefinition("idx_product_product_name"))
                .startsWith("CREATE INDEX")
                .contains("ON public.product", "(product_name)");
    }

    @Test
    void idSequencesExist() {
        List<String> sequences = jdbc.queryForList(
                "select sequencename from pg_sequences where schemaname = 'public'", String.class);

        assertThat(sequences).contains("category_id_seq", "product_id_seq", "orders_id_seq", "order_item_id_seq");
    }

    @Test
    void sequencesIncrementByFiftyLikeHibernateAllocationSize() {
        Integer wrong = jdbc.queryForObject(
                "select count(*) from pg_sequences where schemaname = 'public' and increment_by <> 50",
                Integer.class);

        assertThat(wrong).isZero();
    }

    @Test
    void indexesExist() {
        List<String> indexes = jdbc.queryForList(
                "select indexname from pg_indexes where schemaname = 'public'", String.class);

        assertThat(indexes).contains("idx_product_product_name", "idx_product_category_id",
                "idx_order_item_order_id", "idx_order_item_product_id", "idx_orders_status",
                "uq_product_name_per_category", "uq_category_name", "uq_orders_order_number");
    }

    @Test
    void demoCategoriesAreSeededWithFixedPublicIds() {
        List<String> names = jdbc.queryForList(
                "select name from category where public_id in "
                        + "('11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', "
                        + "'33333333-3333-3333-3333-333333333333') order by name", String.class);

        assertThat(names).containsExactly("Food and drinks", "Toys", "Treats");
    }
}
