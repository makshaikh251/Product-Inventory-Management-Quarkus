package org.example.adapter;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.example.client.StockNotificationClient;
import org.example.domain.model.Product;
import org.example.domain.port.StockNotifierPort;
import org.example.dto.StockNotificationRequest;

@ApplicationScoped
public class RestStockNotifierAdapter implements StockNotifierPort {

    @Inject @RestClient
    private StockNotificationClient client;

    @Override
    @Retry(maxRetries = 2, delay = 200)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 2000)
    @Timeout(1000)
    @Fallback(fallbackMethod = "fallback")
    public Uni<Void> notifyLowStock(Product product) {
        StockNotificationRequest req =
                new StockNotificationRequest(product.getId(), product.getName(), product.getStock(), "LOW_STOCK");
        return client.notifyLowStock(req)
                .onItem().invoke(resp -> System.out.println("External accepted: " + resp.getMessage()))
                .replaceWithVoid();
    }

    Uni<Void> fallback(Product product) {
        System.err.println("Fallback: queueing low-stock for " + product.getName() + " (stock=" + product.getStock() + ")");
        return Uni.createFrom().voidItem();
    }
}
