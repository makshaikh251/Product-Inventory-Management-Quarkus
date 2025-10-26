package org.example.domain.policy;

import org.example.domain.model.Product;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DefaultLowStockPolicy implements LowStockPolicy {

    @ConfigProperty(name = "inventory.low-stock.threshold", defaultValue = "5")
    int threshold;

    @Override
    public boolean isLowStock(Product product) {
        return product != null && product.getStock() <= threshold;
    }
}
