package dev.java.load_balanced_app.infrastructure.persistence.decorator;

import dev.java.load_balanced_app.application.command.PageQueryCommand;
import dev.java.load_balanced_app.application.command.PageResultCommand;
import dev.java.load_balanced_app.application.interfaces.ProductRepositoryPort;
import dev.java.load_balanced_app.domain.entity.ProductModel;
import dev.java.load_balanced_app.domain.valueobject.ProductId;
import dev.java.load_balanced_app.infrastructure.persistence.adapter.ProductRepositoryAdapter;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Primary
@AllArgsConstructor
public class ProductRepositoryCacheDecorator implements ProductRepositoryPort {

    private final ProductRepositoryAdapter adapter;

    @Override
    public PageResultCommand<ProductModel> findAll(PageQueryCommand query) {
        return adapter.findAll(query);
    }

    @Override
    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public Optional<ProductModel> findById(ProductId id) {
        return adapter.findById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return adapter.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, ProductId id) {
        return adapter.existsByNameAndIdNot(name, id);
    }

    @Override
    @CachePut(value = "products", key = "#result.id")
    public ProductModel save(ProductModel productModel) {
        return adapter.save(productModel);
    }

}
