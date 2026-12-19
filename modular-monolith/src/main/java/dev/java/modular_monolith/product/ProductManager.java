package dev.java.modular_monolith.product;

import java.math.BigDecimal;

public interface ProductManager {

    Integer getStock(Long id);
    BigDecimal getProductPrice(Long id);
    void checkArchived(Long id);
    boolean reserveStock(Long id, Integer quantity);

}
