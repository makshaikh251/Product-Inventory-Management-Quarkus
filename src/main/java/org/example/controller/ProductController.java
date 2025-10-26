package org.example.controller;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.domain.model.Product;
import org.example.domain.service.ProductService;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductController {

    @Inject
    private ProductService productService;

    @POST
    public Uni<Response> create(@Valid Product p) {
        return productService.create(p)
                .onItem().transform(created -> Response.status(Response.Status.CREATED).entity(created).build());
    }

    @GET
    public Multi<Product> listAll() {
        return productService.listAll();
    }

    @GET
    @Path("{id}")
    public Uni<Product> get(@PathParam("id") String id) {
        return productService.findById(id);
    }

    @PUT
    @Path("{id}")
    public Uni<Product> update(@PathParam("id") String id, @Valid Product p) {
        return productService.update(id, p);
    }

    @DELETE
    @Path("{id}")
    public Uni<Response> delete(@PathParam("id") String id) {
        return productService.delete(id).onItem().transform(v -> Response.noContent().build());
    }
}

