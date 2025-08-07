## Build code-with-quarks-panache

```shell script
./mvnw quarkus:dev
./mvnw compile
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## APIs

```
# Create product
curl -X POST -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":999.99,"stockQuantity":10,"categories":["Electronics"]}' \
  http://localhost:8080/api/products

# Get paginated list
curl "http://localhost:8080/api/products?page=0&size=5"

# Update stock
curl -X PUT "http://localhost:8080/api/products/123/stock?action=add&quantity=5"

# Get by category
curl "http://localhost:8080/api/products/category/Electronics"
```