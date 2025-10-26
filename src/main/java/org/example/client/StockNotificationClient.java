package org.example.client;


import io.smallrye.mutiny.Uni;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.example.dto.StockNotificationRequest;
import org.example.dto.StockNotificationResponse;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/external/stock-notify")
@RegisterRestClient(configKey = "stock-notify-client")
public interface StockNotificationClient {
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Uni<StockNotificationResponse> notifyLowStock(StockNotificationRequest request);
}

