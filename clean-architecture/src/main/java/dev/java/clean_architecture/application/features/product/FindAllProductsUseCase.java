package dev.java.clean_architecture.application.features.product;

import dev.java.clean_architecture.application.command.PageQueryCommand;
import dev.java.clean_architecture.application.command.PageResultCommand;
import dev.java.clean_architecture.domain.entity.ProductModel;

public interface FindAllProductsUseCase {

    PageResultCommand<ProductModel> execute(PageQueryCommand query);

}
