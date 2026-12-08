package catalog;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ProductService service = new ProductService();
        CsvStorage storage = new CsvStorage(Path.of("products.csv"));

        try {
            List<String> errors = storage.load(service);
            errors.forEach(System.out::println);
            System.out.println("Жүктелген тауар саны: " + service.listAll().size());
        } catch (IOException e) {
            System.out.println("Файлды оқу қатесі: " + e.getMessage());
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                printMenu();
                if (!scanner.hasNextLine()) {
                    break;
                }
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> addProduct(scanner, service);
                        case "2" -> findProduct(scanner, service);
                        case "3" -> printProducts(service.listAll());
                        case "4" -> printProducts(service.sortByPrice());
                        case "5" -> printProducts(service.sortByName());
                        case "6" -> printProducts(service.availableProducts());
                        case "7" -> System.out.println("Жалпы құн: " + service.totalValue() + " тг");
                        case "8" -> System.out.println(service.countByCategory());
                        case "9" -> {
                            storage.save(service);
                            System.out.println("products.csv файлына сақталды.");
                        }
                        case "0" -> {
                            System.out.println("Бағдарлама аяқталды.");
                            return;
                        }
                        default -> System.out.println("Мәзірден дұрыс нөмір таңдаңыз.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Қате: баға мен қалдық сан болуы керек.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Қате: " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("Файлды сақтау қатесі: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== ТАУАРЛАР КАТАЛОГІ ===");
        System.out.println("1. Тауар қосу");
        System.out.println("2. Код бойынша іздеу");
        System.out.println("3. Барлық тауарлар");
        System.out.println("4. Баға бойынша (кему)");
        System.out.println("5. Атау бойынша (өсу)");
        System.out.println("6. Қоймадағы тауарлар (баға бойынша өсу)");
        System.out.println("7. Қалдықтардың жалпы құны");
        System.out.println("8. Санаттар бойынша тауар саны");
        System.out.println("9. Файлға сақтау");
        System.out.println("0. Шығу (сақтау үшін алдымен 9 таңдаңыз)");
        System.out.print("Таңдау: ");
    }

    private static void addProduct(Scanner scanner, ProductService service) {
        String code = read(scanner, "Код: ");
        String name = read(scanner, "Атау: ");
        String category = read(scanner, "Санат: ");
        double price = Double.parseDouble(read(scanner, "Баға: "));
        int stock = Integer.parseInt(read(scanner, "Қалдық: "));

        service.addProduct(new Product(code, name, category, price, stock));
        System.out.println("Тауар қосылды.");
    }

    private static void findProduct(Scanner scanner, ProductService service) {
        Product product = service.findByCode(read(scanner, "Код: "));
        System.out.println(product == null ? "Тауар табылмады." : product);
    }

    private static String read(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalArgumentException("Енгізу тоқтатылды.");
        }
        return scanner.nextLine().trim();
    }

    private static void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("Тізім бос.");
            return;
        }

        System.out.println("Код | Атау | Санат | Баға | Қалдық");
        for (Product product : products) {
            System.out.println(product);
        }
    }
}
