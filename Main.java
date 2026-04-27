import models.Artisan;
import models.Customer;
import models.Product;
import services.MarketplaceService;

import java.util.Scanner;


public class Main {

    static MarketplaceService marketplace = new MarketplaceService();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadSampleData(); // Pre-load demo data

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Digital Marketplace for Artisans   ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> registerFlow();
                case "2" -> loginFlow();
                case "3" -> {
                    System.out.println("Thank you for visiting! Goodbye.");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }



    static void registerFlow() {
        System.out.println("\n--- Register ---");
        System.out.println("1. Register as Customer");
        System.out.println("2. Register as Artisan");
        System.out.print("Choose: ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter full name: ");
        String name = scanner.nextLine().trim();

        if (type.equals("1")) {
            boolean ok = marketplace.registerCustomer(username, password, name);
            System.out.println(ok ? "Customer registered successfully!" : "Username already taken.");
        } else if (type.equals("2")) {
            System.out.print("Enter your craft/specialty: ");
            String craft = scanner.nextLine().trim();
            boolean ok = marketplace.registerArtisan(username, password, name, craft);
            System.out.println(ok ? "Artisan registered successfully!" : "Username already taken.");
        } else {
            System.out.println("Invalid selection.");
        }
    }



    static void loginFlow() {
        System.out.println("\n--- Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Object user = marketplace.login(username, password);

        if (user == null) {
            System.out.println("Invalid credentials. Please try again.");
        } else if (user instanceof Artisan artisan) {
            System.out.println("\nWelcome, Artisan " + artisan.getName() + "!");
            artisanMenu(artisan);
        } else if (user instanceof Customer customer) {
            System.out.println("\nWelcome, " + customer.getName() + "!");
            customerMenu(customer);
        }
    }



    static void artisanMenu(Artisan artisan) {
        boolean active = true;
        while (active) {
            System.out.println("\n===== ARTISAN DASHBOARD =====");
            System.out.println("1. Add Product");
            System.out.println("2. View My Products");
            System.out.println("3. View My Orders");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addProductFlow(artisan);
                case "2" -> marketplace.viewArtisanProducts(artisan);
                case "3" -> marketplace.viewArtisanOrders(artisan);
                case "4" -> {
                    System.out.println("Logged out.");
                    active = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    static void addProductFlow(Artisan artisan) {
        System.out.println("\n--- Add New Product ---");
        System.out.print("Product name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Price (e.g. 499.99): ");
        double price;
        try {
            price = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid price entered.");
            return;
        }
        System.out.print("Stock quantity: ");
        int stock;
        try {
            stock = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity entered.");
            return;
        }
        marketplace.addProduct(artisan, name, desc, price, stock);
        System.out.println("Product added successfully!");
    }



    static void customerMenu(Customer customer) {
        boolean active = true;
        while (active) {
            System.out.println("\n===== CUSTOMER DASHBOARD =====");
            System.out.println("1. Browse All Products");
            System.out.println("2. View My Cart");
            System.out.println("3. Place Order");
            System.out.println("4. View My Orders");
            System.out.println("5. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> browseAndAddToCart(customer);
                case "2" -> marketplace.viewCart(customer);
                case "3" -> placeOrderFlow(customer);
                case "4" -> marketplace.viewCustomerOrders(customer);
                case "5" -> {
                    System.out.println("Logged out.");
                    active = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    static void browseAndAddToCart(Customer customer) {
        marketplace.browseProducts();
        System.out.print("\nEnter Product ID to add to cart (or 0 to cancel): ");
        String input = scanner.nextLine().trim();
        try {
            int productId = Integer.parseInt(input);
            if (productId == 0) return;

            System.out.print("Quantity: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());
            boolean added = marketplace.addToCart(customer, productId, qty);
            System.out.println(added ? "Added to cart!" : "Product not found or insufficient stock.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    static void placeOrderFlow(Customer customer) {
        marketplace.viewCart(customer);
        if (customer.getCart().isEmpty()) {
            System.out.println("Your cart is empty. Add items first.");
            return;
        }
        System.out.print("Confirm order? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes")) {
            boolean placed = marketplace.placeOrder(customer);
            System.out.println(placed ? "Order placed successfully! 🎉" : "Failed to place order.");
        } else {
            System.out.println("Order cancelled.");
        }
    }




    static void loadSampleData() {
        // Sample artisans
        marketplace.registerArtisan("priya123", "pass1", "Priya Sharma", "Pottery");
        marketplace.registerArtisan("rajan_art", "pass2", "Rajan Mehra", "Handwoven Textiles");
        marketplace.registerArtisan("fatima_crafts", "pass3", "Fatima Noor", "Jewelry");

        // Sample products by Priya
        Artisan priya = (Artisan) marketplace.login("priya123", "pass1");
        marketplace.addProduct(priya, "Clay Vase",        "Hand-thrown terracotta vase",       850.00, 10);
        marketplace.addProduct(priya, "Ceramic Bowl Set", "Set of 4 glazed ceramic bowls",    1200.00, 5);

        // Sample products by Rajan
        Artisan rajan = (Artisan) marketplace.login("rajan_art", "pass2");
        marketplace.addProduct(rajan, "Silk Stole",      "Pure silk hand-woven stole",         950.00, 8);
        marketplace.addProduct(rajan, "Cotton Kurta",    "Block-printed cotton kurta",          650.00, 15);

        // Sample products by Fatima
        Artisan fatima = (Artisan) marketplace.login("fatima_crafts", "pass3");
        marketplace.addProduct(fatima, "Silver Earrings", "Handcrafted silver jhumkas",         700.00, 20);
        marketplace.addProduct(fatima, "Bead Necklace",   "Colorful beaded layered necklace",   450.00, 12);

        // Sample customer
        marketplace.registerCustomer("customer1", "cpass", "Arjun Kapoor");

        System.out.println("✔ Sample data loaded.");
        System.out.println("  Demo logins → Artisan: priya123/pass1 | Customer: customer1/cpass\n");
    }
}
