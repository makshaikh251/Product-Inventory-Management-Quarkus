package org.example.repositories;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.domain.model.Product;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class ProductMemoryRepository {

    private final Map<String, Product> store = new ConcurrentHashMap<>();

    public Uni<Product> save(Product p) {
        if (p.getId() == null) p.setId(UUID.randomUUID().toString());
        if (p.getCreatedAt() == null) p.setCreatedAt(Instant.now());
        store.put(p.getId(), p);
        return Uni.createFrom().item(p);
    }

    public Uni<Product> findById(String id) {
        return Uni.createFrom().item(store.get(id));
    }

    public Multi<Product> streamAll() {
        return Multi.createFrom().iterable(store.values());
    }

    public Uni<Boolean> deleteById(String id) {
        return Uni.createFrom().item(store.remove(id) != null);
    }
}
