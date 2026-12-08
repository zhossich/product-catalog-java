package catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {
    private final Path path;

    public CsvStorage(Path path) {
        this.path = path;
    }

    public void save(ProductService service) throws IOException {
        List<String> lines = new ArrayList<>();

        for (Product p : service.listAll()) {
            lines.add(p.getCode() + ";" + p.getName() + ";" + p.getCategory()
                    + ";" + p.getPrice() + ";" + p.getStock());
        }

        Files.write(path, lines, StandardCharsets.UTF_8);
    }

    public List<String> load(ProductService service) throws IOException {
        List<String> errors = new ArrayList<>();

        if (Files.notExists(path)) {
            return errors;
        }

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

        for (int i = 0; i < lines.size(); i++) {
            try {
                String[] parts = lines.get(i).split(";", -1);
                if (parts.length != 5) {
                    throw new IllegalArgumentException("5 өріс болуы керек.");
                }

                Product product = new Product(parts[0], parts[1], parts[2],
                        Double.parseDouble(parts[3]), Integer.parseInt(parts[4]));
                service.addProduct(product);
            } catch (IllegalArgumentException e) {
                errors.add((i + 1) + "-жол: " + e.getMessage());
            }
        }

        return errors;
    }
}
