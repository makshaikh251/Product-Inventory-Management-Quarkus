package org.example.domain.service;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.domain.model.Product;
import org.example.domain.policy.LowStockPolicy;
import org.example.domain.port.StockNotifierPort;
import org.example.repositories.ProductMemoryRepository;


import java.time.Instant;

@ApplicationScoped
public class ProductService {

    @Inject
    private ProductMemoryRepository repo;
    @Inject
    private StockNotifierPort stockNotifier;
    @Inject
    private LowStockPolicy lowStockPolicy;

    public Uni<Product> create(Product p) {
        if (p.getCreatedAt() == null) p.setCreatedAt(Instant.now());
        return repo.save(p)
                .call(saved -> maybeNotify(saved));
    }

    public Multi<Product> listAll() {
        return repo.streamAll();
    }

    public Uni<Product> findById(String id) {
        return repo.findById(id)
                .onItem().ifNull().failWith(new RuntimeException("Product not found"));
    }

    public Uni<Product> update(String id, Product update) {
        return repo.findById(id)
                .onItem().ifNull().failWith(new RuntimeException("Product not found"))
                .onItem().transformToUni(existing -> {
                    existing.setName(update.getName() != null ? update.getName() : existing.getName());
                    existing.setDescription(update.getDescription() != null ? update.getDescription() : existing.getDescription());
                    existing.setPrice(update.getPrice());
                    existing.setStock(update.getStock());
                    existing.setSupplierId(update.getSupplierId() != null ? update.getSupplierId() : existing.getSupplierId());
                    return repo.save(existing);
                })
                .call(this::maybeNotify);
    }

    public Uni<Void> delete(String id) {
        return repo.deleteById(id)
                .onItem().transform(deleted -> {
                    if (!deleted) throw new RuntimeException("Product not found");
                    return null;
                });
    }

    private Uni<Void> maybeNotify(Product p) {
        if (lowStockPolicy.isLowStock(p)) {
            return stockNotifier.notifyLowStock(p)
                    .onFailure().invoke(err -> System.err.println("Notify failed: " + err.getMessage()))
                    .replaceWithVoid();
        }
        return Uni.createFrom().voidItem();
    }
}
