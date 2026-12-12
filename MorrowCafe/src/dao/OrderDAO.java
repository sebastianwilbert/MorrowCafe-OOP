package dao;

import database.Database;
import model.Customer;
import model.IsDiscount;
import model.MenuItem;
import model.Order;
import model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    public boolean existsById(String orderId) throws SQLException {
        String sql = "SELECT 1 FROM Orders WHERE LOWER(order_id) = LOWER(?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public void saveOrder(Order order) throws SQLException {
        String insertOrderSql = "INSERT INTO Orders ("
                + "order_id, customer_id, customer_name, customer_type, "
                + "discount_name, discount_rate, subtotal, discount_amount, total"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertItemSql = "INSERT INTO OrderItems ("
                + "order_id, menu_id, item_name, category, unit_price, quantity, subtotal"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement orderStatement = connection.prepareStatement(insertOrderSql);
                 PreparedStatement itemStatement = connection.prepareStatement(insertItemSql)) {

                Customer customer = order.getCustomer();
                IsDiscount discount = order.getDiscount();

                orderStatement.setString(1, order.getOrderId());
                if (customer.hasCustomerId()) {
                    orderStatement.setString(2, customer.getCustomerId());
                } else {
                    orderStatement.setNull(2, Types.VARCHAR);
                }
                orderStatement.setString(3, customer.getName());
                orderStatement.setString(4, customer.getCustomerType());
                orderStatement.setString(5, discount.getDiscountName());
                orderStatement.setDouble(6, discount.getDiscountRate());
                orderStatement.setDouble(7, order.calculateSubtotal());
                orderStatement.setDouble(8, order.calculateDiscount());
                orderStatement.setDouble(9, order.calculateTotal());
                orderStatement.executeUpdate();

                for (OrderItem item : order.getOrderedItems()) {
                    MenuItem menuItem = item.getMenuItem();
                    itemStatement.setString(1, order.getOrderId());
                    itemStatement.setString(2, menuItem.getMenuId());
                    itemStatement.setString(3, menuItem.getName());
                    itemStatement.setString(4, menuItem.getCategory());
                    itemStatement.setDouble(5, menuItem.getPrice());
                    itemStatement.setInt(6, item.getQuantity());
                    itemStatement.setDouble(7, item.calculateSubtotal());
                    itemStatement.addBatch();
                }
                itemStatement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Order> getAllOrders() throws SQLException {
        String selectOrdersSql = "SELECT o.order_id, o.customer_id, "
                + "COALESCE(c.name, o.customer_name) AS customer_name, "
                + "COALESCE(c.customer_type, o.customer_type) AS customer_type, "
                + "o.discount_name "
                + "FROM Orders o "
                + "LEFT JOIN Customers c ON o.customer_id = c.customer_id "
                + "ORDER BY o.created_at ASC, o.order_id ASC";

        String selectItemsSql = "SELECT order_id, COALESCE(menu_id, '-') AS menu_id, "
                + "item_name, category, unit_price, quantity "
                + "FROM OrderItems ORDER BY id ASC";

        Map<String, Order> ordersById = new LinkedHashMap<>();

        try (Connection connection = Database.getConnection()) {
            try (Statement orderStatement = connection.createStatement();
                 ResultSet orderResult = orderStatement.executeQuery(selectOrdersSql)) {
                while (orderResult.next()) {
                    String orderId = orderResult.getString("order_id");
                    String customerId = orderResult.getString("customer_id");
                    String customerName = orderResult.getString("customer_name");
                    String customerType = orderResult.getString("customer_type");
                    String discountName = orderResult.getString("discount_name");

                    Customer customer = new Customer(customerName, customerType, customerId);
                    IsDiscount discount = IsDiscount.fromName(discountName);
                    ordersById.put(orderId, new Order(orderId, customer, discount));
                }
            }

            if (ordersById.isEmpty()) {
                return new ArrayList<>();
            }

            try (Statement itemStatement = connection.createStatement();
                 ResultSet itemResult = itemStatement.executeQuery(selectItemsSql)) {
                while (itemResult.next()) {
                    String orderId = itemResult.getString("order_id");
                    Order order = ordersById.get(orderId);
                    if (order == null) {
                        continue;
                    }

                    String menuId = itemResult.getString("menu_id");
                    String itemName = itemResult.getString("item_name");
                    String category = itemResult.getString("category");
                    double unitPrice = itemResult.getDouble("unit_price");
                    int quantity = itemResult.getInt("quantity");

                    try {
                        MenuItem menuItem = MenuItem.create(category, menuId, itemName, unitPrice);
                        order.addOrderItem(menuItem, quantity);
                    } catch (IllegalArgumentException e) {
                        throw new SQLException("Unknown menu category in OrderItems: " + category, e);
                    }
                }
            }
        }

        return new ArrayList<>(ordersById.values());
    }
}
