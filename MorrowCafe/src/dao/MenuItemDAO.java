package dao;

import database.Database;
import model.MenuItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO {
    public void seedIfEmpty(List<MenuItem> defaultItems) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM MenuItems";
        String insertSql = "INSERT INTO MenuItems (menu_id, name, category, price) VALUES (?, ?, ?, ?)";

        try (Connection connection = Database.getConnection()) {
            int itemCount;
            try (Statement countStatement = connection.createStatement();
                 ResultSet resultSet = countStatement.executeQuery(countSql)) {
                resultSet.next();
                itemCount = resultSet.getInt(1);
            }
            if (itemCount != 0) {
                return;
            }

            connection.setAutoCommit(false);
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                for (MenuItem item : defaultItems) {
                    setMenuItemParameters(insertStatement, item);
                    insertStatement.addBatch();
                }
                insertStatement.executeBatch();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<MenuItem> getAllMenuItems() throws SQLException {
        return queryList("SELECT menu_id, name, category, price FROM MenuItems ORDER BY menu_id");
    }

    public List<MenuItem> getAllMenuItemsSortedByPrice() throws SQLException {
        return queryList("SELECT menu_id, name, category, price FROM MenuItems ORDER BY price ASC, menu_id ASC");
    }

    public MenuItem findById(String menuId) throws SQLException {
        String sql = "SELECT menu_id, name, category, price FROM MenuItems WHERE LOWER(menu_id) = LOWER(?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, menuId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapRow(resultSet) : null;
            }
        }
    }

    public List<MenuItem> searchMenuItems(String keyword) throws SQLException {
        String sql = "SELECT menu_id, name, category, price FROM MenuItems "
                + "WHERE LOWER(menu_id) = LOWER(?) OR LOWER(name) LIKE LOWER(?) "
                + "ORDER BY menu_id";
        List<MenuItem> items = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, keyword);
            statement.setString(2, "%" + keyword + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapRow(resultSet));
                }
            }
        }
        return items;
    }

    public void addMenuItem(MenuItem item) throws SQLException {
        String sql = "INSERT INTO MenuItems (menu_id, name, category, price) VALUES (?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setMenuItemParameters(statement, item);
            statement.executeUpdate();
        }
    }

    public void updateMenuItem(MenuItem item) throws SQLException {
        String sql = "UPDATE MenuItems SET name = ?, category = ?, price = ? WHERE menu_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getCategory());
            statement.setDouble(3, item.getPrice());
            statement.setString(4, item.getMenuId());
            statement.executeUpdate();
        }
    }

    public boolean deleteMenuItem(String menuId) throws SQLException {
        String sql = "DELETE FROM MenuItems WHERE menu_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, menuId);
            return statement.executeUpdate() > 0;
        }
    }

    private List<MenuItem> queryList(String sql) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                items.add(mapRow(resultSet));
            }
        }
        return items;
    }

    private MenuItem mapRow(ResultSet resultSet) throws SQLException {
        String menuId = resultSet.getString("menu_id");
        String name = resultSet.getString("name");
        String category = resultSet.getString("category");
        double price = resultSet.getDouble("price");

        try {
            return MenuItem.create(category, menuId, name, price);
        } catch (IllegalArgumentException e) {
            throw new SQLException("Unknown menu category in database: " + category, e);
        }
    }

    private void setMenuItemParameters(PreparedStatement statement, MenuItem item) throws SQLException {
        statement.setString(1, item.getMenuId());
        statement.setString(2, item.getName());
        statement.setString(3, item.getCategory());
        statement.setDouble(4, item.getPrice());
    }
}