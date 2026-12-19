package dev.java.hexagonal_architecture.product.application.service;

import dev.java.hexagonal_architecture.product.domain.model.ProductModel;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageQueryCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageResultCommand;
import dev.java.hexagonal_architecture.product.ports.outbound.ProductRepositoryPort;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class FindAllUseCaseTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @InjectMocks
    private FindAllProductsUseCaseImpl findAllProductsUseCase;

    @Test
    @DisplayName("Deve retornar uma página de produtos com sucesso")
    void shouldReturnPagedProductsSuccessfully() {

        PageQueryCommand query = new PageQueryCommand(0, 10, "id", true);

        ProductModel productModel = ProductModel.createNew(
                "Teclado",
                "Teclado mecânico",
                new BigDecimal("250.00"),
                20
        );

        PageResultCommand<ProductModel> productPage = new PageResultCommand<>(List.of(productModel), query.page(), query.size(), 1, 1);

        Mockito.when(productRepositoryPort.findAll(query)).thenReturn(productPage);

        PageResultCommand<ProductModel> result = findAllProductsUseCase.execute(query);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.totalElements());
        Assertions.assertEquals("teclado", result.content().getFirst().getName().value());

        Mockito.verify(productRepositoryPort, Mockito.times(1)).findAll(query);

    }

}
