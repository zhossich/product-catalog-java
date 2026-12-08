package catalog;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductService {
    private final Map<String, Product> byCode = new LinkedHashMap<>();

    public void addProduct(Product product) {
        if (byCode.containsKey(product.getCode())) {
            throw new IllegalArgumentException("Бұл код бұрын тіркелген: " + product.getCode());
        }
        byCode.put(product.getCode(), product);
    }

    public Product findByCode(String code) {
        return byCode.get(code);
    }

    public List<Product> listAll() {
        return new ArrayList<>(byCode.values());
    }

    public List<Product> sortByPrice() {
        List<Product> products = listAll();
        products.sort(Comparator.comparingDouble(Product::getPrice).reversed()
                .thenComparing(Product::getName));
        return products;
    }

    public List<Product> sortByName() {
        List<Product> products = listAll();
        products.sort(Comparator.comparing(Product::getName));
        return products;
    }

    public List<Product> availableProducts() {
        return listAll().stream()
                .filter(p -> p.getStock() > 0)
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .toList();
    }

    public double totalValue() {
        return listAll().stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    public Map<String, Long> countByCategory() {
        return listAll().stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));
    }
}
