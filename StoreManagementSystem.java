import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Product {
    private String productId;
    private String name;
    private String category;
    private double price;
    private int quantity;

    public Product(String productId, String name, String category, double price, int quantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductId() { 
        return productId; 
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
    public int getQuantity() { 
        return quantity; 
    }

    public void setName(String name) { 
        this.name = name; 
    }
    public void setCategory(String category) { 
        this.category = category; 
    }
    public void setPrice(double price) { 
        this.price = price; 
    }
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
    }

    public String toFileString() {
        return productId + "," + name + "," + category + "," + price + "," + quantity;
    }
}

class SaleItem {
    private String saleItemId;
    private String productId;
    private String name;
    private double price;
    private int quantity;

    public SaleItem(String saleItemId, Product product, int quantity) {
        this.saleItemId = saleItemId;
        this.productId = product.getProductId();
        this.name = product.getName();
        this.price = product.getPrice();
        this.quantity = quantity;
    }

    public String toFileString() {
        return saleItemId + "," + productId + "," + name + "," + price + "," + quantity;
    }

    public String getName() { 
        return name; 
    }
    public double getPrice() { 
        return price; 
    }
    public int getQuantity() { 
        return quantity; 
    }
}

class Sale {
    private String saleId;
    private ArrayList<SaleItem> items;
    private double totalAmount;
    private LocalDateTime dateTime;

    public Sale(String saleId) {
        this.saleId = saleId;
        this.items = new ArrayList<>();
        this.totalAmount = 0;
        this.dateTime = LocalDateTime.now();
    }

    public void addItem(SaleItem item) {
        items.add(item);
        totalAmount += item.getPrice() * item.getQuantity();
    }

    public ArrayList<SaleItem> getItems() { 
        return items; 
    }
    public double getTotalAmount() { 
        return totalAmount; 
    }
    public LocalDateTime getDateTime() { 
        return dateTime; 
    }
    public String getSaleId() { 
        return saleId; 
    }

    public String toFileString() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return saleId + "|" + dateTime.format(dtf) + "|" + totalAmount;
    }

    public void printReceipt() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        System.out.println("\n========== STORE RECEIPT ==========");
        System.out.println("Sale ID: " + saleId);
        System.out.println("Date & Time: " + dateTime.format(dtf));
        System.out.println("-----------------------------------");
        System.out.println("Item \tQty \tPrice");

        for (SaleItem item : items) {
            System.out.println(item.getName() + "\t" + item.getQuantity() + "\t" +
                    (item.getPrice() * item.getQuantity()));
        }

        System.out.println("-----------------------------------");
        System.out.println("Total Amount: " + totalAmount + " FCFA");
        System.out.println("Thank you for shopping in our store!");
        System.out.println("===================================\n");
    }
}

class Inventory {
    private ArrayList<Product> products = new ArrayList<>();

    public void loadProducts() {
        File file = new File("products.txt");
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                products.add(new Product(
                        d[0], d[1], d[2],
                        Double.parseDouble(d[3]),
                        Integer.parseInt(d[4])
                ));
            }

        } catch (Exception e) {
            System.out.println("Error loading products.");
        }
    }

    public void saveProducts() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("products.txt"))) {
            for (Product p : products) {
                pw.println(p.toFileString());
            }
        } catch (Exception e) {
            System.out.println("Error saving products.");
        }
    }

    public void addProduct(Product p) {
        products.add(p);
        saveProducts();
    }

    public void removeProduct(String id) {
        products.removeIf(p -> p.getProductId().equals(id));
        saveProducts();
    }

    public ArrayList<Product> getProducts() { 
        return products; 
    }

    public Product searchById(String id) {
        for (Product p : products)
            if (p.getProductId().equals(id)) return p;
        return null;
    }

    public Product searchByName(String name) {
        for (Product p : products)
            if (p.getName().equalsIgnoreCase(name)) return p;
        return null;
    }

    public void displayAllProducts() {
        System.out.println("\n======== ALL PRODUCTS ========");
        System.out.println("ID\tName\tCategory\tPrice\tQty");
        for (Product p : products)
            System.out.println(p.getProductId() + "\t" + p.getName() + "\t" +
                    p.getCategory() + "\t" + p.getPrice() + "\t" + p.getQuantity());
    }

    public void lowStockReport() {
        System.out.println("\n======= LOW STOCK (<5) =======");
        for (Product p : products)
            if (p.getQuantity() < 5)
                System.out.println(p.getName() + " - Only " + p.getQuantity() + " left!");
    }
}

public class StoreManagementSystem {

    private static Scanner sc = new Scanner(System.in);
    private static Inventory inventory = new Inventory();
    private static ArrayList<Sale> salesHistory = new ArrayList<>();
    private static int saleCounter = 1;
    private static int saleItemCounter = 1;

    public static void main(String[] args) {

        System.out.println("Loading products...");
        inventory.loadProducts();

        int choice;
        do {
            System.out.println("\n===== SUPERMARKET MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Product");
            System.out.println("2. Remove Product");
            System.out.println("3. Update Product");
            System.out.println("4. Search Product by ID");
            System.out.println("5. Search Product by Name");
            System.out.println("6. Display All Products");
            System.out.println("7. Make a Sale");
            System.out.println("8. Sales Report");
            System.out.println("9. Low Stock Report");
            System.out.println("10. Total Revenue");
            System.out.println("11. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addProduct();
                case 2 -> removeProduct();
                case 3 -> updateProduct();
                case 4 -> searchById();
                case 5 -> searchByName();
                case 6 -> inventory.displayAllProducts();
                case 7 -> makeSale();
                case 8 -> viewSalesReport();
                case 9 -> inventory.lowStockReport();
                case 10 -> viewTotalRevenue();
                case 11 -> System.out.println("Goodbye!");
                default -> System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 11);
    }

    private static void addProduct() {
        System.out.print("Enter Product ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Product Category: ");
        String category = sc.nextLine();
        System.out.print("Enter Product Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Product Quantity: ");
        int qty = sc.nextInt();
        sc.nextLine();

        inventory.addProduct(new Product(id, name, category, price, qty));
        System.out.println("Product added Successfully!");
    }

    private static void removeProduct() {
        System.out.print("Enter Product ID to remove: ");
        String id = sc.nextLine();
        inventory.removeProduct(id);
        System.out.println("Product removed successfully!");
    }

    private static void updateProduct() {
        System.out.print("Enter Product ID to update: ");
        String id = sc.nextLine();

        Product p = inventory.searchById(id);
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("1. Update Name");
        System.out.println("2. Update Category");
        System.out.println("3. Update Price");
        System.out.println("4. Update Quantity");
        System.out.print("Choose field: ");
        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {
            case 1 -> {
                System.out.print("Enter new name: ");
                p.setName(sc.nextLine());
            }
            case 2 -> {
                System.out.print("Enter new category: ");
                p.setCategory(sc.nextLine());
            }
            case 3 -> {
                System.out.print("Enter new price: ");
                p.setPrice(sc.nextDouble());
                sc.nextLine();
            }
            case 4 -> {
                System.out.print("Enter new quantity: ");
                p.setQuantity(sc.nextInt());
                sc.nextLine();
            }
            default -> System.out.println("Invalid option.");
        }

        inventory.saveProducts();
        System.out.println("Product updated Successfully!");
    }

    private static void searchById() {
        System.out.print("Enter Product ID: ");
        String id = sc.nextLine();
        Product p = inventory.searchById(id);

        if (p != null)
            System.out.println("FOUND: " + p.getName() + " | Price: " + p.getPrice() +
                    " | Qty: " + p.getQuantity());
        else
            System.out.println("Product Not found.");
    }

    private static void searchByName() {
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        Product p = inventory.searchByName(name);

        if (p != null)
            System.out.println("FOUND: " + p.getName() + " | Price: " + p.getPrice() +
                    " | Qty: " + p.getQuantity());
        else
            System.out.println("Product Not found.");
    }

    private static void makeSale() {
        String saleId = "S" + saleCounter++;
        Sale sale = new Sale(saleId);

        while (true) {
            System.out.print("Enter Product ID to buy or 0 to finish: ");
            String pid = sc.nextLine();

            if (pid.equals("0")) break;

            Product p = inventory.searchById(pid);
            if (p == null) {
                System.out.println("Product not found.");
                continue;
            }

            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();
            sc.nextLine();

            if (qty > p.getQuantity()) {
                System.out.println("Not enough stock.");
                continue;
            }

            p.setQuantity(p.getQuantity() - qty);
            inventory.saveProducts();

            String itemId = "SI" + saleItemCounter++;
            SaleItem item = new SaleItem(itemId, p, qty);
            sale.addItem(item);

            System.out.println("Item added Successfully.");
        }

        salesHistory.add(sale);
        saveSaleToFile(sale);
        sale.printReceipt();
    }

    private static void saveSaleToFile(Sale sale) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("sales.txt", true))) {
            pw.println("SALE|" + sale.toFileString());
            for (SaleItem si : sale.getItems())
                pw.println("ITEM|" + si.toFileString());
            pw.println("END");
        } catch (Exception e) {
            System.out.println("Error saving sale.");
        }
    }

    private static void viewSalesReport() {
        System.out.println("\n=========== SALES REPORT ===========");
        for (Sale s : salesHistory) {
            System.out.println("\nSale ID: " + s.getSaleId());
            for (SaleItem item : s.getItems()) {
                System.out.println("- " + item.getName() + " | Qty: " + item.getQuantity());
            }
            System.out.println("Total: " + s.getTotalAmount() + " FCFA");
        }
    }

    private static void viewTotalRevenue() {
        double total = 0;
        for (Sale s : salesHistory)
            total += s.getTotalAmount();
        System.out.println("\nTOTAL REVENUE: " + total + " FCFA");
    }
}
