package com.cosmocats.marketplace.web.security;

import com.cosmocats.marketplace.application.category.CategoryService;
import com.cosmocats.marketplace.application.cosmocat.CosmoCatService;
import com.cosmocats.marketplace.application.order.OrderService;
import com.cosmocats.marketplace.application.product.ProductService;
import com.cosmocats.marketplace.application.report.ReportService;
import com.cosmocats.marketplace.support.AbstractPostgresTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import static com.cosmocats.marketplace.support.TestData.UNKNOWN_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class MethodSecurityIT extends AbstractPostgresTest {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ReportService reportService;
    @Autowired
    private CosmoCatService cosmoCatService;

    @Test
    void anonymousCallIsRejected() {
        assertThatThrownBy(() -> categoryService.findAll())
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanReadCatalog() {
        assertThat(categoryService.findAll()).isNotEmpty();
        assertThat(productService.findAll(0, 1)).isNotNull();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotChangeCatalog() {
        assertThatThrownBy(() -> categoryService.create("Forbidden Space"))
                .isInstanceOf(AuthorizationDeniedException.class);
        assertThatThrownBy(() -> productService.delete(UNKNOWN_ID))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotManageOrders() {
        assertThatThrownBy(() -> orderService.findAll(0, 10))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanGetCosmoCatsWhenFeatureIsEnabled() {
        assertThat(cosmoCatService.getCosmoCats()).isNotEmpty();
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void serviceCannotGetCosmoCats() {
        assertThatThrownBy(() -> cosmoCatService.getCosmoCats())
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanManageOrders() {
        assertThat(orderService.findAll(0, 10)).isNotNull();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotReadReports() {
        assertThatThrownBy(() -> reportService.topSellingProducts(5))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "SERVICE")
    void serviceCanReadReportsButNotCatalog() {
        assertThat(reportService.topSellingProducts(5)).isNotNull();
        assertThatThrownBy(() -> productService.findAll(0, 1))
                .isInstanceOf(AuthorizationDeniedException.class);
    }
}
