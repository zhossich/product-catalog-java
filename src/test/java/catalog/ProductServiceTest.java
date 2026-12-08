package catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void addsProduct() {
        ProductService service = new ProductService();
        Product tea = new Product("P1", "Tea", "Food", 150, 10);

        service.addProduct(tea);

        assertEquals(tea, service.findByCode("P1"));
        assertEquals(1, service.listAll().size());
    }

    @Test
    void rejectsDuplicateCode() {
        ProductService service = new ProductService();
        Product tea = new Product("P1", "Tea", "Food", 150, 10);
        service.addProduct(tea);

        assertThrows(IllegalArgumentException.class, () ->
                service.addProduct(new Product("P1", "Milk", "Food", 200, 3)));

        assertEquals(tea, service.findByCode("P1"));
        assertEquals(1, service.listAll().size());
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Tea", "Food", -1, 10));
    }

    @Test
    void rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("", "Tea", "Food", 100, 1));
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Te;a", "Food", 100, 1));
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Tea", "Fo\nod", 100, 1));
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Tea", "Food", 100, -1));
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Tea", "Food", Double.NaN, 1));
    }

    @Test
    void sortsProducts() {
        ProductService service = new ProductService();
        Product tea = new Product("P1", "Tea", "Food", 150, 10);
        Product bread = new Product("P2", "Bread", "Food", 100, 3);
        service.addProduct(bread);
        service.addProduct(tea);

        assertEquals(List.of(tea, bread), service.sortByPrice());
        assertEquals(List.of(bread, tea), service.sortByName());
    }

    @Test
    void calculatesStatistics() {
        ProductService service = new ProductService();
        Product tea = new Product("P1", "Tea", "Food", 150, 10);
        Product bread = new Product("P2", "Bread", "Food", 100, 3);
        Product pen = new Product("P3", "Pen", "Stationery", 50, 0);
        service.addProduct(tea);
        service.addProduct(pen);
        service.addProduct(bread);

        assertEquals(List.of(bread, tea), service.availableProducts());
        assertEquals(1800.0, service.totalValue(), 0.001);
        assertEquals(Map.of("Food", 2L, "Stationery", 1L), service.countByCategory());
    }

    @Test
    void savesAndLoadsProducts() throws IOException {
        CsvStorage storage = new CsvStorage(tempDir.resolve("products.csv"));
        ProductService original = new ProductService();
        original.addProduct(new Product("P1", "Шай", "Тағам", 150, 10));
        storage.save(original);

        ProductService restored = new ProductService();
        assertTrue(storage.load(restored).isEmpty());
        assertEquals(1, restored.listAll().size());
        Product p = restored.findByCode("P1");
        assertEquals("Шай", p.getName());
        assertEquals("Тағам", p.getCategory());
        assertEquals(150.0, p.getPrice(), 0.001);
        assertEquals(10, p.getStock());
    }

    @Test
    void reportsBadCsvLine() throws IOException {
        Path file = tempDir.resolve("products.csv");
        Files.writeString(file, "P1;Tea;Food;150;10\nP2;Bad;Food;abc;5\nP3;Pen;Stationery;50;4",
                StandardCharsets.UTF_8);

        ProductService service = new ProductService();
        List<String> errors = new CsvStorage(file).load(service);

        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("2-жол:"));
        assertEquals(2, service.listAll().size());
        assertNull(service.findByCode("P2"));
    }
}
