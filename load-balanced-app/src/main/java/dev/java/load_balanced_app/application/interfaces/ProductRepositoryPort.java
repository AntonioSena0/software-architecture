package dev.java.load_balanced_app.application.interfaces;

import dev.java.load_balanced_app.application.command.PageQueryCommand;
import dev.java.load_balanced_app.application.command.PageResultCommand;
import dev.java.load_balanced_app.domain.entity.ProductModel;
import dev.java.load_balanced_app.domain.valueobject.ProductId;

import java.util.Optional;

public interface ProductRepositoryPort {

    PageResultCommand<ProductModel> findAll(PageQueryCommand query);
    Optional<ProductModel> findById(ProductId id);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, ProductId id);
    ProductModel save(ProductModel productModel);

}
