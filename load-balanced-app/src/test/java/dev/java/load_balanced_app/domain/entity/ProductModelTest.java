package dev.java.load_balanced_app.domain.entity;

import dev.java.load_balanced_app.domain.enums.ProductStatus;
import dev.java.load_balanced_app.domain.exception.BusinessRuleException;
import dev.java.load_balanced_app.domain.valueobject.Name;
import dev.java.load_balanced_app.domain.valueobject.Price;
import dev.java.load_balanced_app.domain.valueobject.ProductId;
import dev.java.load_balanced_app.domain.valueobject.Stock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductModelTest {

    private static final LocalDateTime OLD_DATE = LocalDateTime.of(2020, 1, 1, 0, 0);

    private ProductModel newProduct(int stock) {
        return ProductModel.createNew("Monitor", "Monitor 24 polegadas", new BigDecimal("900.00"), stock);
    }

    private ProductModel productWithOldUpdatedAt(ProductStatus status, int stock) {
        return new ProductModel(
                new ProductId(1L),
                new Name("Monitor"),
                "Monitor 24 polegadas",
                new Price(new BigDecimal("900.00")),
                new Stock(stock),
                status,
                OLD_DATE,
                OLD_DATE
        );
    }

    @Nested
    @DisplayName("createNew")
    class CreateNew {

        @Test
        @DisplayName("Deve criar ACTIVE quando há estoque")
        void shouldBeActiveWhenStockIsPositive() {
            ProductModel product = newProduct(5);

            assertEquals(ProductStatus.ACTIVE, product.getStatus());
            assertNull(product.getId());
        }

        @Test
        @DisplayName("Deve criar INACTIVE quando o estoque é zero")
        void shouldBeInactiveWhenStockIsZero() {
            ProductModel product = newProduct(0);

            assertEquals(ProductStatus.INACTIVE, product.getStatus());
        }

        @Test
        @DisplayName("Deve usar descrição padrão quando ela é nula")
        void shouldUseDefaultDescriptionWhenNull() {
            ProductModel product = ProductModel.createNew("Monitor", null, new BigDecimal("900.00"), 5);

            assertEquals("Não possui descrição", product.getDescription());
        }

        @Test
        @DisplayName("Deve usar descrição padrão quando ela é vazia")
        void shouldUseDefaultDescriptionWhenEmpty() {
            ProductModel product = ProductModel.createNew("Monitor", "", new BigDecimal("900.00"), 5);

            assertEquals("Não possui descrição", product.getDescription());
        }
    }

    @Nested
    @DisplayName("archive")
    class Archive {

        @Test
        @DisplayName("Deve arquivar um produto ativo")
        void shouldArchiveActiveProduct() {
            ProductModel product = newProduct(5);

            product.archive();

            assertEquals(ProductStatus.ARCHIVED, product.getStatus());
        }

        @Test
        @DisplayName("Deve arquivar também um produto inativo")
        void shouldArchiveInactiveProduct() {
            ProductModel product = newProduct(0);

            product.archive();

            assertEquals(ProductStatus.ARCHIVED, product.getStatus());
        }

        @Test
        @DisplayName("Não deve arquivar duas vezes")
        void shouldNotArchiveTwice() {
            ProductModel product = newProduct(5);
            product.archive();

            BusinessRuleException exception = assertThrows(BusinessRuleException.class, product::archive);

            assertEquals("O produto já está arquivado", exception.getMessage());
        }

        @Test
        @DisplayName("Deve atualizar o updatedAt")
        void shouldUpdateUpdatedAt() {
            ProductModel product = productWithOldUpdatedAt(ProductStatus.ACTIVE, 5);

            product.archive();

            assertTrue(product.getUpdatedAt().isAfter(OLD_DATE));
        }
    }

    @Nested
    @DisplayName("desarchive")
    class Desarchive {

        @Test
        @DisplayName("Deve virar ACTIVE quando há estoque")
        void shouldBecomeActiveWhenStockIsPositive() {
            ProductModel product = newProduct(5);
            product.archive();

            product.desarchive();

            assertEquals(ProductStatus.ACTIVE, product.getStatus());
        }

        @Test
        @DisplayName("Deve virar INACTIVE quando o estoque é zero")
        void shouldBecomeInactiveWhenStockIsZero() {
            ProductModel product = newProduct(0);
            product.archive();

            product.desarchive();

            assertEquals(ProductStatus.INACTIVE, product.getStatus());
        }

        @Test
        @DisplayName("Não deve desarquivar um produto ACTIVE")
        void shouldNotDesarchiveActiveProduct() {
            ProductModel product = newProduct(5);

            BusinessRuleException exception = assertThrows(BusinessRuleException.class, product::desarchive);

            assertEquals("O produto já está desarquivado", exception.getMessage());
        }

        @Test
        @DisplayName("Não deve desarquivar um produto INACTIVE")
        void shouldNotDesarchiveInactiveProduct() {
            ProductModel product = newProduct(0);

            assertThrows(BusinessRuleException.class, product::desarchive);
        }

        @Test
        @DisplayName("Deve atualizar o updatedAt")
        void shouldUpdateUpdatedAt() {
            ProductModel product = productWithOldUpdatedAt(ProductStatus.ARCHIVED, 5);

            product.desarchive();

            assertTrue(product.getUpdatedAt().isAfter(OLD_DATE));
        }
    }

    @Nested
    @DisplayName("updateDetails")
    class UpdateDetails {

        @Test
        @DisplayName("Deve atualizar os campos")
        void shouldUpdateFields() {
            ProductModel product = newProduct(5);
            Name name = new Name("Teclado");
            Price price = new Price(new BigDecimal("250.00"));
            Stock stock = new Stock(20);

            product.updateDetails(name, "Teclado mecânico", price, stock);

            assertSame(name, product.getName());
            assertEquals("Teclado mecânico", product.getDescription());
            assertSame(price, product.getPrice());
            assertSame(stock, product.getStock());
        }

        @Test
        @DisplayName("Deve virar INACTIVE quando o novo estoque é zero")
        void shouldBecomeInactiveWhenNewStockIsZero() {
            ProductModel product = newProduct(5);

            product.updateDetails(product.getName(), "desc", product.getPrice(), new Stock(0));

            assertEquals(ProductStatus.INACTIVE, product.getStatus());
        }

        @Test
        @DisplayName("Deve voltar a ACTIVE quando o novo estoque é positivo")
        void shouldBecomeActiveWhenNewStockIsPositive() {
            ProductModel product = newProduct(0);

            product.updateDetails(product.getName(), "desc", product.getPrice(), new Stock(10));

            assertEquals(ProductStatus.ACTIVE, product.getStatus());
        }

        @Test
        @DisplayName("Deve usar descrição padrão quando a nova descrição é vazia")
        void shouldUseDefaultDescriptionWhenBlank() {
            ProductModel product = newProduct(5);

            product.updateDetails(product.getName(), "", product.getPrice(), product.getStock());

            assertEquals("Não possui descrição", product.getDescription());
        }

        @Test
        @DisplayName("Deve atualizar o updatedAt")
        void shouldUpdateUpdatedAt() {
            ProductModel product = productWithOldUpdatedAt(ProductStatus.ACTIVE, 5);

            product.updateDetails(product.getName(), "desc", product.getPrice(), product.getStock());

            assertTrue(product.getUpdatedAt().isAfter(OLD_DATE));
        }

        @Test
        @DisplayName("Não deve editar um produto arquivado")
        void shouldNotUpdateArchivedProduct() {
            ProductModel product = newProduct(5);
            product.archive();

            BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                    product.updateDetails(new Name("Teclado"), "desc", new Price(new BigDecimal("250.00")), new Stock(20)));

            assertEquals("Esse produto está arquivado", exception.getMessage());
        }

        @Test
        @DisplayName("Não deve alterar nenhum campo quando o produto está arquivado")
        void shouldKeepFieldsUnchangedWhenArchived() {
            ProductModel product = newProduct(5);
            Name originalName = product.getName();
            Price originalPrice = product.getPrice();
            Stock originalStock = product.getStock();
            product.archive();

            assertThrows(BusinessRuleException.class, () ->
                    product.updateDetails(new Name("Teclado"), "outra", new Price(new BigDecimal("1.00")), new Stock(99)));

            assertSame(originalName, product.getName());
            assertSame(originalPrice, product.getPrice());
            assertSame(originalStock, product.getStock());
            assertEquals(ProductStatus.ARCHIVED, product.getStatus());
        }
    }

    @Nested
    @DisplayName("ensureEditable")
    class EnsureEditable {

        @Test
        @DisplayName("Não deve lançar exceção para produto ACTIVE")
        void shouldPassForActiveProduct() {
            newProduct(5).ensureEditable();
        }

        @Test
        @DisplayName("Não deve lançar exceção para produto INACTIVE")
        void shouldPassForInactiveProduct() {
            newProduct(0).ensureEditable();
        }

        @Test
        @DisplayName("Deve lançar exceção para produto ARCHIVED")
        void shouldFailForArchivedProduct() {
            ProductModel product = newProduct(5);
            product.archive();

            assertThrows(BusinessRuleException.class, product::ensureEditable);
        }
    }
}