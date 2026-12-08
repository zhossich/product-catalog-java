package catalog;

public class Product {
    private final String code;
    private final String name;
    private final String category;
    private final double price;
    private final int stock;

    public Product(String code, String name, String category, double price, int stock) {
        this.code = checkText(code, "Код");
        this.name = checkText(name, "Атау");
        this.category = checkText(category, "Санат");

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Баға жарамды және теріс емес сан болуы керек.");
        }

        if (stock < 0) {
            throw new IllegalArgumentException("Қалдық теріс болмауы керек.");
        }

        this.price = price;
        this.stock = stock;
    }

    private static String checkText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " бос болмауы керек.");
        }

        if (value.contains(";") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(field + " ішінде ; немесе жаңа жол болмауы керек.");
        }

        return value.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    @Override
    public String toString() {
        return code + " | " + name + " | " + category + " | " + price + " | " + stock;
    }
}
