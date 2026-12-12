package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/CoffeeShop";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String ENV_URL = "MYSQL_URL";
    private static final String ENV_USER = "MYSQL_USER";
    private static final String ENV_PASSWORD = "MYSQL_PASSWORD";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv(ENV_URL);
        String username = System.getenv(ENV_USER);
        String password = System.getenv(ENV_PASSWORD);

        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }
        if (username == null || username.isBlank()) {
            username = DEFAULT_USER;
        }
        if (password == null) {
            password = DEFAULT_PASSWORD;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver (mysql-connector-j-8.0.33.jar) not found on classpath.", e);
        }

        return DriverManager.getConnection(url, username, password);
    }

    public static void initializeTables() throws SQLException {
        String createMenuItemsSql = "CREATE TABLE IF NOT EXISTS MenuItems ("
                + "menu_id VARCHAR(20) PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "category VARCHAR(30) NOT NULL, "
                + "price DECIMAL(10, 2) NOT NULL)";

        String createCustomersSql = "CREATE TABLE IF NOT EXISTS Customers ("
                + "customer_id VARCHAR(50) PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "customer_type VARCHAR(30) NOT NULL)";

        String createOrdersSql = "CREATE TABLE IF NOT EXISTS Orders ("
                + "order_id VARCHAR(20) PRIMARY KEY, "
                + "customer_id VARCHAR(50) NULL, "
                + "customer_name VARCHAR(100) NOT NULL, "
                + "customer_type VARCHAR(30) NOT NULL, "
                + "discount_name VARCHAR(30) NOT NULL, "
                + "discount_rate DECIMAL(5, 4) NOT NULL, "
                + "subtotal DECIMAL(12, 2) NOT NULL, "
                + "discount_amount DECIMAL(12, 2) NOT NULL, "
                + "total DECIMAL(12, 2) NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "CONSTRAINT fk_orders_customer "
                + "FOREIGN KEY (customer_id) REFERENCES Customers(customer_id) ON DELETE SET NULL)";

        String createOrderItemsSql = "CREATE TABLE IF NOT EXISTS OrderItems ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "order_id VARCHAR(20) NOT NULL, "
                + "menu_id VARCHAR(20) NULL, "
                + "item_name VARCHAR(100) NOT NULL, "
                + "category VARCHAR(30) NOT NULL, "
                + "unit_price DECIMAL(10, 2) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "subtotal DECIMAL(12, 2) NOT NULL, "
                + "CONSTRAINT fk_order_items_order "
                + "FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE, "
                + "CONSTRAINT fk_order_items_menu "
                + "FOREIGN KEY (menu_id) REFERENCES MenuItems(menu_id) ON DELETE SET NULL)";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(createMenuItemsSql);
            statement.execute(createCustomersSql);
            statement.execute(createOrdersSql);
            statement.execute(createOrderItemsSql);
        }
    }

    public static void resetDatabase() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS OrderItems");
            statement.execute("DROP TABLE IF EXISTS Orders");
            statement.execute("DROP TABLE IF EXISTS Customers");
            statement.execute("DROP TABLE IF EXISTS MenuItems");
        }
        initializeTables();
    }
}
