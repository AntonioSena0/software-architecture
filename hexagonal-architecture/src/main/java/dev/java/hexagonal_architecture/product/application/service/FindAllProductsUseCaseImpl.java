package dev.java.hexagonal_architecture.product.application.service;

import dev.java.hexagonal_architecture.product.ports.inbound.command.PageQueryCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageResultCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.features.FindAllProductsUseCase;
import dev.java.hexagonal_architecture.product.domain.model.ProductModel;
import dev.java.hexagonal_architecture.product.ports.outbound.ProductRepositoryPort;

public class FindAllProductsUseCaseImpl implements FindAllProductsUseCase{

    private final ProductRepositoryPort productRepositoryPort;

    public FindAllProductsUseCaseImpl(ProductRepositoryPort productRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
    }

    @Override
    public PageResultCommand<ProductModel> execute(PageQueryCommand query) {
        return productRepositoryPort.findAll(query);
    }

}
