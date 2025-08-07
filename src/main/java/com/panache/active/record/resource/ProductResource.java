package com.panache.active.record.resource;

import com.panache.active.record.entity.Product;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {


    @GET
    public Response getAllProducts(
            @QueryParam("page") @DefaultValue("0") final int page,
            @QueryParam("size") @DefaultValue("20") final int size) {
        final List<Product> products = Product.findAll().page(page, size).list();
        return Response.ok(products).build();
    }

    @GET
    @Path("/{id}")
    public Response getProductById(@PathParam("id") final String id) {
        final Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(product).build();
    }

    @POST
    public Response createProduct(final Product product) {
        product.persist();
        return Response.created(URI.create("/api/products/" + product.id))
                .entity(product)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response updateProduct(@PathParam("id") final String id, final Product updatedProduct) {
        final Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        product.name = updatedProduct.name;
        product.description = updatedProduct.description;
        product.price = updatedProduct.price;
        product.stockQuantity = updatedProduct.stockQuantity;
        product.categories = updatedProduct.categories;
        product.update();

        return Response.ok(product).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") final String id) {
        final boolean deleted = Product.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    @GET
    @Path("/category/{category}")
    public Response getProductsByCategory(@PathParam("category") final String category) {
        final List<Product> products = Product.findByCategory(category);
        return Response.ok(products).build();
    }

    @GET
    @Path("/expensive")
    public Response getExpensiveProducts(
            @QueryParam("minPrice") @DefaultValue("500") final Double minPrice) {
        final List<Product> products = Product.findExpensiveProducts(minPrice);
        return Response.ok(products).build();
    }

    @GET
    @Path("/in-stock")
    public Response getProductsInStock() {
        final List<Product> products = Product.findAllProducts();
        return Response.ok(products).build();
    }

    @PUT
    @Path("/{id}/stock")
    public Response updateStock(
            @PathParam("id") final String id,
            @QueryParam("action") @DefaultValue("add") final String action,
            @QueryParam("quantity") @DefaultValue("1") final Integer quantity) {
        final Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        switch (action.toLowerCase()) {
            case "add":
                product.stockQuantity += quantity;
                break;
            case "subtract":
                product.stockQuantity = Math.max(0, product.stockQuantity - quantity);
                break;
            case "set":
                product.stockQuantity = quantity;
                break;
            default:
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Invalid action. Use 'add', 'subtract' or 'set'")
                        .build();
        }
        product.update();
        return Response.ok(product).build();
    }
}