package dev.java.clean_architecture.application.interfaces;

import dev.java.clean_architecture.application.command.PageQueryCommand;
import dev.java.clean_architecture.application.command.PageResultCommand;
import dev.java.clean_architecture.domain.entity.ProductModel;
import dev.java.clean_architecture.domain.valueobject.ProductId;

import java.util.Optional;

public interface ProductRepositoryPort {

    PageResultCommand<ProductModel> findAll(PageQueryCommand query);
    Optional<ProductModel> findById(ProductId id);
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, ProductId id);
    ProductModel save(ProductModel productModel);

}
