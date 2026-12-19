package dev.java.hexagonal_architecture.product.domain.model;

import dev.java.hexagonal_architecture.product.domain.enums.ProductStatus;
import dev.java.hexagonal_architecture.product.domain.exception.BusinessRuleException;
import dev.java.hexagonal_architecture.product.domain.valueobject.Name;
import dev.java.hexagonal_architecture.product.domain.valueobject.Price;
import dev.java.hexagonal_architecture.product.domain.valueobject.ProductId;
import dev.java.hexagonal_architecture.product.domain.valueobject.Stock;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductModel {

    private ProductId id;
    private Name name;
    private String description;
    private Price price;
    private Stock stock;
    private ProductStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductModel(ProductId id, Name name, String description, Price price, Stock stock, ProductStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description =  normalizeDescription(description);
        this.price = price;
        this.stock = stock;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ProductModel createNew(String name, String description, BigDecimal price, Integer stock) {

        Stock stockObj = new Stock(stock);

        return new ProductModel(
                null,
                new Name(name),
                description,
                new Price(price),
                stockObj,
                statusFor(stockObj),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

    }

    public void ensureEditable() {
        if (status == ProductStatus.ARCHIVED) {
            throw new BusinessRuleException("Esse produto está arquivado");
        }
    }

    public void updateDetails(Name name, String description, Price price, Stock stock) {

        ensureEditable();

        this.name = name;
        this.description = normalizeDescription(description);
        this.price = price;
        this.stock = stock;
        this.status = statusFor(stock);
        this.updatedAt = LocalDateTime.now();

    }

    public void archive(){
        if (this.getStatus() == ProductStatus.ARCHIVED) {
            throw new BusinessRuleException("O produto já está arquivado");
        }
        this.status = ProductStatus.ARCHIVED;
        this.updatedAt = LocalDateTime.now();
    }

    public void desarchive(){
        if (this.getStatus() == ProductStatus.ACTIVE || this.getStatus() == ProductStatus.INACTIVE) {
            throw new BusinessRuleException("O produto já está desarquivado");
        }
        this.status = statusFor(this.stock);
        this.updatedAt = LocalDateTime.now();
    }


    public ProductId getId() {
        return id;
    }

    public Name getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Price getPrice() {
        return price;
    }

    public Stock getStock() {
        return stock;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private static ProductStatus statusFor(Stock stock) {
        if(stock.value() <= 0){
            return ProductStatus.INACTIVE;
        } else {
            return ProductStatus.ACTIVE;
        }
    }

    private static String normalizeDescription(String description) {
        return (description == null || description.isBlank()) ? "Não possui descrição" : description;
    }

}
