package com.cosmocats.marketplace.application.product;

import com.cosmocats.marketplace.domain.common.PageResult;
import com.cosmocats.marketplace.domain.exception.CategoryNotFoundException;
import com.cosmocats.marketplace.domain.exception.DuplicateProductNameException;
import com.cosmocats.marketplace.domain.exception.ProductNotFoundException;
import com.cosmocats.marketplace.domain.model.Product;
import com.cosmocats.marketplace.domain.repository.CategoryRepository;
import com.cosmocats.marketplace.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.cosmocats.marketplace.support.TestData.FOOD;
import static com.cosmocats.marketplace.support.TestData.TOYS;
import static com.cosmocats.marketplace.support.TestData.UNKNOWN_ID;
import static com.cosmocats.marketplace.support.TestData.gcr;
import static com.cosmocats.marketplace.support.TestData.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-02-01T12:00:00Z");

    @Mock
    private ProductRepository products;
    @Mock
    private CategoryRepository categories;

    private ProductServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProductServiceImpl(products, categories, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static CreateProductCommand createCommand() {
        return new CreateProductCommand("Star-Dust Yarn Ball", "A ball of yarn that floats.", gcr("19.99"),
                10, TOYS, "seller@cosmo-cats.market");
    }

    private static UpdateProductCommand updateCommand() {
        return new UpdateProductCommand("Cosmic Milk", "new description", gcr("7.50"),
                99, FOOD, "new@cosmo-cats.market");
    }

    @Test
    void findAllDelegatesToRepository() {
        PageResult<Product> page = new PageResult<>(List.of(product()), 1, 5, 6);
        when(products.findAll(1, 5)).thenReturn(page);

        assertThat(service.findAll(1, 5)).isSameAs(page);
    }

    @Test
    void findByIdReturnsProduct() {
        Product existing = product();
        when(products.findById(existing.id())).thenReturn(Optional.of(existing));

        assertThat(service.findById(existing.id())).isEqualTo(existing);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        UUID id = UNKNOWN_ID;
        when(products.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void createSavesProductWithGeneratedIdAndCreationTime() {
        CreateProductCommand command = createCommand();
        when(categories.existsById(TOYS)).thenReturn(true);
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.create(command);

        ArgumentCaptor<Product> saved = ArgumentCaptor.forClass(Product.class);
        verify(products).save(saved.capture());
        assertThat(saved.getValue()).isEqualTo(result);
        assertThat(result.id()).isNotNull();
        assertThat(result.createdAt()).isEqualTo(NOW);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());
        assertThat(result.price()).isEqualTo(command.price());
        assertThat(result.stock()).isEqualTo(command.stock());
        assertThat(result.categoryId()).isEqualTo(TOYS);
        assertThat(result.sellerEmail()).isEqualTo(command.sellerEmail());
    }

    @Test
    void createGeneratesDifferentIdsForEachProduct() {
        when(categories.existsById(TOYS)).thenReturn(true);
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product first = service.create(createCommand());
        Product second = service.create(createCommand());

        assertThat(first.id()).isNotEqualTo(second.id());
    }

    @Test
    void createFailsWhenCategoryDoesNotExist() {
        when(categories.existsById(TOYS)).thenReturn(false);

        assertThatThrownBy(() -> service.create(createCommand()))
                .isInstanceOf(CategoryNotFoundException.class)
                .hasMessageContaining(TOYS.toString());
        verify(products, never()).save(any());
    }

    @Test
    void createPropagatesDuplicateNameFromRepository() {
        when(categories.existsById(TOYS)).thenReturn(true);
        when(products.save(any(Product.class))).thenThrow(new DuplicateProductNameException("Star-Dust Yarn Ball"));

        assertThatThrownBy(() -> service.create(createCommand()))
                .isInstanceOf(DuplicateProductNameException.class)
                .hasMessageContaining("Star-Dust Yarn Ball");
    }

    @Test
    void updateKeepsIdAndCreatedAtButReplacesOtherFields() {
        Product existing = product();
        when(products.findById(existing.id())).thenReturn(Optional.of(existing));
        when(categories.existsById(FOOD)).thenReturn(true);
        when(products.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.update(existing.id(), updateCommand());

        ArgumentCaptor<Product> saved = ArgumentCaptor.forClass(Product.class);
        verify(products).save(saved.capture());
        assertThat(saved.getValue()).isEqualTo(result);
        assertThat(result.id()).isEqualTo(existing.id());
        assertThat(result.createdAt()).isEqualTo(existing.createdAt());
        assertThat(result.name()).isEqualTo("Cosmic Milk");
        assertThat(result.description()).isEqualTo("new description");
        assertThat(result.price()).isEqualTo(gcr("7.50"));
        assertThat(result.stock()).isEqualTo(99);
        assertThat(result.categoryId()).isEqualTo(FOOD);
        assertThat(result.sellerEmail()).isEqualTo("new@cosmo-cats.market");
    }

    @Test
    void updateFailsWhenProductIsMissing() {
        UUID id = UNKNOWN_ID;
        when(products.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, updateCommand()))
                .isInstanceOf(ProductNotFoundException.class);
        verify(products, never()).save(any());
    }

    @Test
    void updateFailsWhenCategoryDoesNotExist() {
        Product existing = product();
        when(products.findById(existing.id())).thenReturn(Optional.of(existing));
        when(categories.existsById(FOOD)).thenReturn(false);

        assertThatThrownBy(() -> service.update(existing.id(), updateCommand()))
                .isInstanceOf(CategoryNotFoundException.class);
        verify(products, never()).save(any());
    }

    @Test
    void updatePropagatesDuplicateNameFromRepository() {
        Product existing = product();
        when(products.findById(existing.id())).thenReturn(Optional.of(existing));
        when(categories.existsById(FOOD)).thenReturn(true);
        when(products.save(any(Product.class))).thenThrow(new DuplicateProductNameException("Cosmic Milk"));

        assertThatThrownBy(() -> service.update(existing.id(), updateCommand()))
                .isInstanceOf(DuplicateProductNameException.class);
    }

    @Test
    void deleteRemovesExistingProduct() {
        UUID id = UNKNOWN_ID;
        when(products.deleteById(id)).thenReturn(true);

        service.delete(id);

        verify(products).deleteById(id);
    }

    @Test
    void deleteFailsWhenProductIsMissing() {
        UUID id = UNKNOWN_ID;
        when(products.deleteById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ProductNotFoundException.class);
    }
}
