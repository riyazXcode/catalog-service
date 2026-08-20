package com.shopwave.catalog;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory catalog store.
 *
 * Deliberately not backed by a database: Module 7 introduces PostgreSQL via
 * order-service, so catalog-service stays stateless and is therefore the right
 * service to scale horizontally in Module 12.
 */
@Repository
public class ProductRepository {

    private final Map<String, Product> products = new ConcurrentHashMap<>();

    public ProductRepository() {
        seed(new Product("SW-1001", "Wireless Mouse", "accessories",
                new BigDecimal("24.99"), 142, "Ergonomic 2.4GHz wireless mouse with silent clicks"));
        seed(new Product("SW-1002", "Mechanical Keyboard", "accessories",
                new BigDecimal("89.00"), 58, "Hot-swappable 87-key board with brown switches"));
        seed(new Product("SW-2002", "USB-C Hub", "accessories",
                new BigDecimal("39.50"), 203, "7-in-1 hub with HDMI, ethernet and 100W passthrough"));
        seed(new Product("SW-3001", "27\" 4K Monitor", "displays",
                new BigDecimal("329.00"), 24, "27-inch IPS 4K display, 99% sRGB, height adjustable"));
        seed(new Product("SW-3002", "Ultrawide Monitor", "displays",
                new BigDecimal("549.00"), 11, "34-inch 3440x1440 curved ultrawide, 144Hz"));
        seed(new Product("SW-4001", "Noise Cancelling Headphones", "audio",
                new BigDecimal("199.99"), 76, "Over-ear ANC headphones, 30-hour battery"));
        seed(new Product("SW-4002", "Desk Microphone", "audio",
                new BigDecimal("119.00"), 0, "Cardioid USB condenser mic with shock mount"));
        seed(new Product("SW-5001", "Laptop Stand", "furniture",
                new BigDecimal("45.00"), 310, "Aluminium adjustable stand, fits up to 16-inch"));
        seed(new Product("SW-5002", "Standing Desk Converter", "furniture",
                new BigDecimal("219.00"), 17, "Gas-spring sit-stand riser, 35-inch wide"));
        seed(new Product("SW-6001", "1TB NVMe SSD", "storage",
                new BigDecimal("94.50"), 88, "PCIe Gen4 NVMe drive, 7000MB/s read"));
    }

    private void seed(Product p) {
        products.put(p.sku(), p);
    }

    public List<Product> findAll() {
        return products.values().stream()
                .sorted(Comparator.comparing(Product::sku))
                .collect(Collectors.toList());
    }

    public Optional<Product> findBySku(String sku) {
        return Optional.ofNullable(products.get(sku));
    }

    public List<Product> findByCategory(String category) {
        String target = category.toLowerCase(Locale.ROOT);
        return products.values().stream()
                .filter(p -> p.category().equalsIgnoreCase(target))
                .sorted(Comparator.comparing(Product::sku))
                .collect(Collectors.toList());
    }

    public List<Product> search(String term) {
        String q = term.toLowerCase(Locale.ROOT);
        return products.values().stream()
                .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(q)
                        || p.description().toLowerCase(Locale.ROOT).contains(q)
                        || p.sku().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(Product::sku))
                .collect(Collectors.toList());
    }

    public List<String> categories() {
        List<String> cats = new ArrayList<>(products.values().stream()
                .map(Product::category)
                .distinct()
                .sorted()
                .toList());
        return cats;
    }

    public int count() {
        return products.size();
    }
}
