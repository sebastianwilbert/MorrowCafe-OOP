package dao;

import database.Database;
import model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {
    public List<Customer> getAllCustomers() throws SQLException {
        String sql = "SELECT customer_id, name, customer_type FROM Customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                customers.add(mapRow(resultSet));
            }
        }
        return customers;
    }

    public Customer findById(String customerId) throws SQLException {
        String sql = "SELECT customer_id, name, customer_type FROM Customers WHERE LOWER(customer_id) = LOWER(?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : null;
            }
        }
    }

    public List<Customer> searchCustomers(String keyword) throws SQLException {
        String sql = "SELECT customer_id, name, customer_type FROM Customers "
                + "WHERE LOWER(customer_id) = LOWER(?) OR LOWER(name) LIKE LOWER(?) "
                + "ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, keyword);
            statement.setString(2, "%" + keyword + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    customers.add(mapRow(resultSet));
                }
            }
        }
        return customers;
    }

    public void addCustomer(Customer customer) throws SQLException {
        String sql = "INSERT INTO Customers (customer_id, name, customer_type) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getCustomerId());
            statement.setString(2, customer.getName());
            statement.setString(3, customer.getCustomerType());
            statement.executeUpdate();
        }
    }

    public void updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE Customers SET name = ?, customer_type = ? WHERE customer_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getCustomerType());
            statement.setString(3, customer.getCustomerId());
            statement.executeUpdate();
        }
    }

    public boolean deleteCustomer(String customerId) throws SQLException {
        String sql = "DELETE FROM Customers WHERE customer_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customerId);
            return statement.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet resultSet) throws SQLException {
        String customerId = resultSet.getString("customer_id");
        String name = resultSet.getString("name");
        String customerType = resultSet.getString("customer_type");
        return new Customer(name, customerType, customerId);
    }
}
