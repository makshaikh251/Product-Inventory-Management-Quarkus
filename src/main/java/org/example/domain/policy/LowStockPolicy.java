package org.example.domain.policy;

import org.example.domain.model.Product;

public interface LowStockPolicy {
    boolean isLowStock(Product product);
}
