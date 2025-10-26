package org.example.domain.port;

import org.example.domain.model.Product;
import io.smallrye.mutiny.Uni;

public interface StockNotifierPort {
    Uni<Void> notifyLowStock(Product product);
}
