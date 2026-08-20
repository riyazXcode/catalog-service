package com.shopwave.catalog;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class CatalogController {

    private final ProductRepository repository;

    @Value("${app.version:1.0.0}")
    private String appVersion;

    public CatalogController(ProductRepository repository) {
        this.repository = repository;
    }

    /**
     * Service banner. HOSTNAME is the pod name inside OpenShift, which makes
     * load balancing across replicas visible in Module 12.
     */
    @GetMapping("/")
    public Map<String, Object> info() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "catalog-service");
        body.put("version", appVersion);
        body.put("pod", System.getenv().getOrDefault("HOSTNAME", "local"));
        body.put("productCount", repository.count());
        body.put("endpoints", List.of(
                "GET /healthz",
                "GET /ready",
                "GET /api/products",
                "GET /api/products/{sku}",
                "GET /api/products?category=audio",
                "GET /api/products/search?q=monitor",
                "GET /api/categories"
        ));
        return body;
    }

    /** Liveness: process is up. Never touches downstream dependencies. */
    @GetMapping("/healthz")
    public Map<String, String> healthz() {
        return Map.of("status", "alive", "service", "catalog-service");
    }

    /** Readiness: catalog is loaded and queryable. */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> ready() {
        boolean ready = repository.count() > 0;
        Map<String, Object> body = Map.of(
                "status", ready ? "ready" : "not-ready",
                "products", repository.count()
        );
        return ready ? ResponseEntity.ok(body) : ResponseEntity.status(503).body(body);
    }

    @GetMapping("/api/products")
    public List<Product> products(@RequestParam(required = false) String category) {
        return (category == null || category.isBlank())
                ? repository.findAll()
                : repository.findByCategory(category);
    }

    @GetMapping("/api/products/search")
    public List<Product> search(@RequestParam("q") String q) {
        return repository.search(q);
    }

    @GetMapping("/api/products/{sku}")
    public ResponseEntity<?> bySku(@PathVariable String sku) {
        return repository.findBySku(sku)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Map.of("error", "no product with sku " + sku)));
    }

    @GetMapping("/api/categories")
    public Map<String, Object> categories() {
        return Map.of("categories", repository.categories());
    }
}
