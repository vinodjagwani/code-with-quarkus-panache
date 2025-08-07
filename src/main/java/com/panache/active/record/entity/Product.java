package com.panache.active.record.entity;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gt;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.lte;
import static com.mongodb.client.model.Filters.regex;

import io.quarkus.mongodb.panache.PanacheMongoEntity;
import io.quarkus.mongodb.panache.common.MongoEntity;
import java.util.List;

@MongoEntity(collection = "products")
public class Product extends PanacheMongoEntity {

    public String name;

    public String description;

    public Double price;

    public Integer stockQuantity;

    public List<String> categories;

    public static List<Product> findAllProducts() {
        return listAll();
    }

    public static Product findProductById(String id) {
        return findById(id);
    }

    public static List<Product> findByCategory(String category) {
        return find(eq("categories", category)).list();
    }

    public static List<Product> findExpensiveProducts(Double minPrice) {
        return find(gt("price", minPrice)).list();
    }

    public static List<Product> findProductsInStock() {
        return find(gt("stockQuantity", 0)).list();
    }

    public static List<Product> findProductsInPriceRange(Double minPrice, Double maxPrice) {
        return find(and(
                gte("price", minPrice),
                lte("price", maxPrice)
        )).list();
    }

    public static List<Product> findProductsByName(String name) {
        return find(regex("name", name, "i")).list(); // Case-insensitive search
    }

    public static void updateProductPrice(String id, Double newPrice) {
        update("price", newPrice).where("id", id);
    }

    public static void incrementStock(String id, Integer quantity) {
        update("stockQuantity = stockQuantity + ?1 where id = ?2", quantity, id);
    }

    public static boolean deleteProduct(String id) {
        return deleteById(id);
    }

    public static long deleteOutOfStockProducts() {
        return delete(eq("stockQuantity", 0));
    }

    public static long countAllProducts() {
        return count();
    }

    public static long countProductsInCategory(String category) {
        return count("categories", category);
    }
}