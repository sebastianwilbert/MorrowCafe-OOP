package main;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import dao.CustomerDAO;
import dao.MenuItemDAO;
import dao.OrderDAO;
import database.Database;
import model.Coffee;
import model.Customer;
import model.DiscountType;
import model.MenuItem;
import model.NonCoffee;
import model.Order;
import model.Pastry;

public class Main {
    private static final String[] CATEGORIES = {
            MenuItem.CATEGORY_COFFEE,
            MenuItem.CATEGORY_NON_COFFEE,
            MenuItem.CATEGORY_PASTRY
    };

    private final Scanner scan;
    private final Random random;
    private final MenuItemDAO menuItemDAO;
    private final CustomerDAO customerDAO;
    private final OrderDAO orderDAO;

    public Main() throws SQLException {
        this.scan = new Scanner(System.in);
        this.random = new Random();
        this.menuItemDAO = new MenuItemDAO();
        this.customerDAO = new CustomerDAO();
        this.orderDAO = new OrderDAO();

        Database.initializeTables();
        menuItemDAO.seedIfEmpty(createDefaultMenu());
    }

    public void run() {
        try {
            int option;
            do {
                printMainMenu();
                option = readInt("Choose: ");

                switch (option) {
                    case 1:
                        manageMenu();
                        break;
                    case 2:
                        manageCustomers();
                        break;
                    case 3:
                        createOrder();
                        break;
                    case 4:
                        viewOrderHistory();
                        break;
                    case 5:
                        resetProgram();
                        break;
                    case 6:
                        System.out.println("Thank you for visiting Morrow Cafe!");
                        break;
                    default:
                        System.out.println("Invalid option!");
                        break;
                }
            } while (option != 6);
        } finally {
            scan.close();
        }
    }

    private void printMainMenu() {
        System.out.println("\n===== MORROW CAFE =====");
        System.out.println("1. Manage Menu");
        System.out.println("2. Manage Customers");
        System.out.println("3. New Order");
        System.out.println("4. View Order History");
        System.out.println("5. Reset Program");
        System.out.println("6. Exit");
    }

    // ==================== MENU MANAGEMENT ====================

    private void manageMenu() {
        int option;
        do {
            System.out.println("\n===== MANAGE MENU =====");
            System.out.println("1. View Menu");
            System.out.println("2. Add Menu");
            System.out.println("3. Update Menu");
            System.out.println("4. Delete Menu");
            System.out.println("5. Search Menu");
            System.out.println("6. Sort Menu by Price");
            System.out.println("7. Back");
            option = readInt("Choose: ");

            switch (option) {
                case 1:
                    viewMenu();
                    break;
                case 2:
                    addMenu();
                    break;
                case 3:
                    updateMenu();
                    break;
                case 4:
                    deleteMenu();
                    break;
                case 5:
                    searchMenu();
                    break;
                case 6:
                    sortMenuByPrice();
                    break;
                case 7:
                    break;
                default:
                    System.out.println("Invalid option!");
                    break;
            }
        } while (option != 7);
    }

    private void viewMenu() {
        System.out.println("\n===== MENU LIST =====");
        try {
            printMenuItems(menuItemDAO.getAllMenuItems(), "Menu is currently empty.");
        } catch (SQLException e) {
            System.err.println("Failed to load menu: " + e.getMessage());
        }
    }

    private void addMenu() {
        System.out.println("\n===== ADD MENU =====");
        String menuId = readNonEmptyString("Enter Menu ID: ");

        try {
            if (menuItemDAO.findById(menuId) != null) {
                System.out.println("Menu ID already exists!");
                return;
            }

            String name = readNonEmptyString("Enter Menu Name: ");
            double price = readPositiveDouble("Enter Price: ");

            for (int i = 0; i < CATEGORIES.length; i++) {
                System.out.println((i + 1) + ". " + CATEGORIES[i]);
            }
            int categoryChoice = readIntInRange("Choose Category (1-" + CATEGORIES.length + "): ", 1, CATEGORIES.length);
            MenuItem newItem = MenuItem.create(CATEGORIES[categoryChoice - 1], menuId, name, price);

            menuItemDAO.addMenuItem(newItem);
            System.out.println("Menu added successfully!");
        } catch (SQLException e) {
            System.err.println("Failed to add menu item: " + e.getMessage());
        }
    }

    private void updateMenu() {
        System.out.println("\n===== UPDATE MENU =====");
        String menuId = readNonEmptyString("Enter Menu ID: ");

        try {
            MenuItem existing = menuItemDAO.findById(menuId);
            if (existing == null) {
                System.out.println("Menu not found!");
                return;
            }

            existing.setName(readNonEmptyString("Enter New Name: "));
            existing.setPrice(readPositiveDouble("Enter New Price: "));
            menuItemDAO.updateMenuItem(existing);
            System.out.println("Menu updated successfully!");
        } catch (SQLException e) {
            System.err.println("Failed to update menu item: " + e.getMessage());
        }
    }

    private void deleteMenu() {
        System.out.println("\n===== DELETE MENU =====");
        String menuId = readNonEmptyString("Enter Menu ID: ");

        try {
            MenuItem target = menuItemDAO.findById(menuId);
            if (target == null) {
                System.out.println("Menu not found!");
                return;
            }

            if (menuItemDAO.deleteMenuItem(target.getMenuId())) {
                System.out.println("Menu deleted successfully!");
            } else {
                System.out.println("Menu not found!");
            }
        } catch (SQLException e) {
            System.err.println("Failed to delete menu item: " + e.getMessage());
        }
    }

    private void searchMenu() {
        System.out.println("\n===== SEARCH MENU =====");
        String keyword = readNonEmptyString("Enter Menu ID or Name: ");

        try {
            printMenuItems(menuItemDAO.searchMenuItems(keyword), "Menu not found!");
        } catch (SQLException e) {
            System.err.println("Failed to search menu: " + e.getMessage());
        }
    }

    private void sortMenuByPrice() {
        System.out.println("\n===== SORT MENU BY PRICE =====");
        try {
            printMenuItems(menuItemDAO.getAllMenuItemsSortedByPrice(), "Menu is currently empty.");
        } catch (SQLException e) {
            System.err.println("Failed to sort menu: " + e.getMessage());
        }
    }

    private void printMenuItems(List<MenuItem> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (MenuItem item : items) {
            item.displayDetails();
        }
    }

    // ==================== CUSTOMER MANAGEMENT ====================

    private void manageCustomers() {
        int option;
        do {
            System.out.println("\n===== MANAGE CUSTOMERS =====");
            System.out.println("1. View Customers");
            System.out.println("2. Add Customer");
            System.out.println("3. Update Customer");
            System.out.println("4. Delete Customer");
            System.out.println("5. Search Customer");
            System.out.println("6. Back");
            option = readInt("Choose: ");

            switch (option) {
                case 1:
                    viewCustomers();
                    break;
                case 2:
                    registerCustomer();
                    break;
                case 3:
                    updateCustomer();
                    break;
                case 4:
                    deleteCustomer();
                    break;
                case 5:
                    searchCustomer();
                    break;
                case 6:
                    break;
                default:
                    System.out.println("Invalid option!");
                    break;
            }
        } while (option != 6);
    }

    private void viewCustomers() {
        System.out.println("\n===== CUSTOMER LIST =====");
        try {
            printCustomers(customerDAO.getAllCustomers(), "No registered customers yet.");
        } catch (SQLException e) {
            System.err.println("Failed to load customers: " + e.getMessage());
        }
    }

    private Customer registerCustomer() {
        System.out.println("\n===== ADD CUSTOMER =====");
        String name = readNonEmptyString("Enter Customer Name: ");
        DiscountType discount = chooseDiscountType();

        try {
            String customerId;
            if (discount.requiresCustomerId()) {
                customerId = readNonEmptyString("Enter " + discount.getDiscountName() + " ID: ");
                if (customerDAO.findById(customerId) != null) {
                    System.out.println("Customer ID already exists!");
                    return null;
                }
            } else {
                customerId = generateCustomerId();
            }

            Customer newCustomer = new Customer(name, discount.getDiscountName(), customerId);
            customerDAO.addCustomer(newCustomer);
            System.out.println("Customer added successfully! (ID: " + customerId + ")");
            return newCustomer;
        } catch (SQLException e) {
            System.err.println("Failed to add customer: " + e.getMessage());
            return null;
        }
    }

    private void updateCustomer() {
        System.out.println("\n===== UPDATE CUSTOMER =====");
        String customerId = readNonEmptyString("Enter Customer ID: ");

        try {
            Customer existing = customerDAO.findById(customerId);
            if (existing == null) {
                System.out.println("Customer not found!");
                return;
            }

            existing.setName(readNonEmptyString("Enter New Name: "));
            existing.setCustomerType(chooseDiscountType().getDiscountName());
            customerDAO.updateCustomer(existing);
            System.out.println("Customer updated successfully!");
        } catch (SQLException e) {
            System.err.println("Failed to update customer: " + e.getMessage());
        }
    }

    private void deleteCustomer() {
        System.out.println("\n===== DELETE CUSTOMER =====");
        String customerId = readNonEmptyString("Enter Customer ID: ");

        try {
            Customer target = customerDAO.findById(customerId);
            if (target == null) {
                System.out.println("Customer not found!");
                return;
            }

            if (customerDAO.deleteCustomer(target.getCustomerId())) {
                System.out.println("Customer deleted successfully!");
            } else {
                System.out.println("Customer not found!");
            }
        } catch (SQLException e) {
            System.err.println("Failed to delete customer: " + e.getMessage());
        }
    }

    private void searchCustomer() {
        System.out.println("\n===== SEARCH CUSTOMER =====");
        String keyword = readNonEmptyString("Enter Customer ID or Name: ");

        try {
            printCustomers(customerDAO.searchCustomers(keyword), "Customer not found!");
        } catch (SQLException e) {
            System.err.println("Failed to search customers: " + e.getMessage());
        }
    }

    private void printCustomers(List<Customer> customers, String emptyMessage) {
        if (customers.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Customer customer : customers) {
            customer.displayDetails();
        }
    }

    // ==================== ORDER MANAGEMENT ====================

    private void createOrder() {
        try {
            if (menuItemDAO.getAllMenuItems().isEmpty()) {
                System.out.println("Cannot create order: menu is empty.");
                return;
            }

            System.out.println("\n===== NEW ORDER =====");
            List<Customer> existingCustomers = customerDAO.getAllCustomers();
            Customer customer;

            if (existingCustomers.isEmpty()) {
                System.out.println("No existing customers found. Please register a customer.");
                customer = registerCustomer();
            } else {
                System.out.println("1. Existing Customer");
                System.out.println("2. New Customer");
                int choice = readIntInRange("Choose (1/2): ", 1, 2);

                if (choice == 1) {
                    printCustomers(existingCustomers, "No registered customers yet.");
                    String customerId = readNonEmptyString("Enter Customer ID: ");
                    customer = customerDAO.findById(customerId);
                    if (customer == null) {
                        System.out.println("Customer not found!");
                        return;
                    }
                } else {
                    customer = registerCustomer();
                }
            }

            if (customer == null) {
                return;
            }

            DiscountType discount = DiscountType.fromName(customer.getCustomerType());
            Order order = new Order(generateOrderId(), customer, discount);

            boolean addingItems = true;
            while (addingItems) {
                viewMenu();
                String menuId = readNonEmptyString("Enter Menu ID: ");
                MenuItem selectedItem = menuItemDAO.findById(menuId);

                if (selectedItem == null) {
                    System.out.println("Menu not found!");
                } else {
                    int quantity = readPositiveInt("Enter Quantity: ");
                    order.addOrderItem(selectedItem, quantity);
                    System.out.println("Added " + quantity + "x " + selectedItem.getName() + " to order.");
                }

                addingItems = readYesNo("Add another item? (y/n): ");
            }

            if (order.getOrderedItems().isEmpty()) {
                System.out.println("Order cancelled: no items added.");
                return;
            }

            orderDAO.saveOrder(order);
            System.out.println("Order created successfully!");
            order.displayReceipt();
        } catch (SQLException e) {
            System.err.println("Failed to process order: " + e.getMessage());
        }
    }

    private void viewOrderHistory() {
        System.out.println("\n===== ORDER HISTORY =====");
        try {
            List<Order> orders = orderDAO.getAllOrders();
            if (orders.isEmpty()) {
                System.out.println("No order history yet.");
                return;
            }
            for (Order order : orders) {
                order.displayReceipt();
            }
        } catch (SQLException e) {
            System.err.println("Failed to load order history: " + e.getMessage());
        }
    }

    private void resetProgram() {
        System.out.println("\n===== RESET PROGRAM =====");
        boolean confirmed = readYesNo(
                "This will clear all orders, customers, and menu changes, and restore the default menu. Continue? (y/n): "
        );
        if (!confirmed) {
            System.out.println("Reset cancelled.");
            return;
        }

        try {
            Database.resetDatabase();
            menuItemDAO.seedIfEmpty(createDefaultMenu());
            System.out.println("Program and database have been reset to the starting point!");
        } catch (SQLException e) {
            System.err.println("Failed to reset program: " + e.getMessage());
        }
    }

    // ==================== HELPERS ====================

    private DiscountType chooseDiscountType() {
        DiscountType[] discountTypes = DiscountType.values();
        for (int i = 0; i < discountTypes.length; i++) {
            DiscountType type = discountTypes[i];
            String rateLabel = type.getDiscountRate() > 0
                    ? String.format("%.0f%% Discount", type.getDiscountRate() * 100)
                    : "No Discount";
            System.out.println((i + 1) + ". " + type.getDiscountName() + " (" + rateLabel + ")");
        }
        int choice = readIntInRange("Choose Customer Type (1-" + discountTypes.length + "): ", 1, discountTypes.length);
        return discountTypes[choice - 1];
    }

    private String generateCustomerId() throws SQLException {
        String customerId;
        do {
            customerId = "CUST" + (random.nextInt(9000) + 1000);
        } while (customerDAO.findById(customerId) != null);
        return customerId;
    }

    private String generateOrderId() throws SQLException {
        String orderId;
        do {
            orderId = "MOR" + (random.nextInt(9000) + 1000);
        } while (orderDAO.existsById(orderId));
        return orderId;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scan.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scan.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Price must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scan.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scan.nextLine().trim().toLowerCase();
            if ("y".equals(line) || "yes".equals(line)) {
                return true;
            }
            if ("n".equals(line) || "no".equals(line)) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    public static void main(String[] args) {
        try {
            Main app = new Main();
            app.run();
        } catch (SQLException e) {
            System.err.println("Unable to start the cafe menu: " + e.getMessage());
        }
    }

    private static List<MenuItem> createDefaultMenu() {
        List<MenuItem> items = new ArrayList<>();
        items.add(new Coffee("C001", "Morrow Aren Latte", 26000));
        items.add(new Coffee("C002", "Spanish Latte", 30000));
        items.add(new Coffee("C003", "Americano", 20000));
        items.add(new Coffee("C004", "Caffe Latte", 26000));
        items.add(new Coffee("C005", "Cappuccino", 26000));
        items.add(new Coffee("C006", "Caramel Macchiato", 32000));
        items.add(new Coffee("C007", "Coconut Aren Latte", 30000));
        items.add(new Coffee("C008", "Brown Sugar Oat Latte", 32000));
        items.add(new NonCoffee("N001", "Matcha Latte", 30000));
        items.add(new NonCoffee("N002", "Strawberry Matcha", 35000));
        items.add(new NonCoffee("N003", "Hojicha Oat Latte", 33000));
        items.add(new NonCoffee("N004", "Sea Salt Chocolate", 32000));
        items.add(new NonCoffee("N005", "Peach Jasmine Tea", 25000));
        items.add(new NonCoffee("N006", "Strawberry Lemon Tea", 23000));
        items.add(new NonCoffee("N007", "Mango Coconut Frappe", 33000));
        items.add(new Pastry("P001", "Butter Croissant", 22000));
        items.add(new Pastry("P002", "Chocolate Danish", 25000));
        items.add(new Pastry("P003", "Cinnamon Roll", 24000));
        items.add(new Pastry("P004", "Banana Muffin", 20000));
        items.add(new Pastry("P005", "Cheese Bagel", 26000));
        return items;
    }
}
