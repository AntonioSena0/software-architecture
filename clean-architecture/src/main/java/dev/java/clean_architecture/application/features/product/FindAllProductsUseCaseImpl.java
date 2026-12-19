package dev.java.clean_architecture.application.features.product;

import dev.java.clean_architecture.application.command.PageQueryCommand;
import dev.java.clean_architecture.application.command.PageResultCommand;
import dev.java.clean_architecture.application.interfaces.ProductRepositoryPort;
import dev.java.clean_architecture.domain.entity.ProductModel;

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
