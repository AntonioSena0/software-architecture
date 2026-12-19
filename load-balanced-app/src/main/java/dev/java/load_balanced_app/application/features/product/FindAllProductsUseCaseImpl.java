package dev.java.load_balanced_app.application.features.product;

import dev.java.load_balanced_app.application.command.PageQueryCommand;
import dev.java.load_balanced_app.application.command.PageResultCommand;
import dev.java.load_balanced_app.application.interfaces.ProductRepositoryPort;
import dev.java.load_balanced_app.domain.entity.ProductModel;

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
