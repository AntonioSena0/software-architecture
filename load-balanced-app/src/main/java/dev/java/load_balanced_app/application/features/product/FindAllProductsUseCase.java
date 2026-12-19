package dev.java.load_balanced_app.application.features.product;

import dev.java.load_balanced_app.application.command.PageQueryCommand;
import dev.java.load_balanced_app.application.command.PageResultCommand;
import dev.java.load_balanced_app.domain.entity.ProductModel;

public interface FindAllProductsUseCase {

    PageResultCommand<ProductModel> execute(PageQueryCommand query);

}
