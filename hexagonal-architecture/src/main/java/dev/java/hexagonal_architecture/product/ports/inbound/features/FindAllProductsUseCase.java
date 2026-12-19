package dev.java.hexagonal_architecture.product.ports.inbound.features;

import dev.java.hexagonal_architecture.product.domain.model.ProductModel;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageQueryCommand;
import dev.java.hexagonal_architecture.product.ports.inbound.command.PageResultCommand;

public interface FindAllProductsUseCase {

    PageResultCommand<ProductModel> execute(PageQueryCommand query);

}
