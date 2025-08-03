package com.canteen.dao;

import com.canteen.model.MenuItem;
import com.canteen.model.Order;
import com.canteen.model.User;
import com.canteen.util.DatabaseConnector;

import java.sql.*;
import java.time.*;
import java.util.*;
import java.sql.Date;
import java.util.*;

public class OrderDAO {
    // Inside the OrderDAO class...
    // Inside the OrderDAO class...

    /**
     * Marks an order as COMPLETED, but only if its current status is READY.
     * This simulates a secure handover after QR code verification.
     * @param orderId The ID of the order to complete.
     * @return true if the order was successfully completed, false otherwise.
     */
    public boolean completeOrder(int orderId) {
        String sql = "UPDATE orders SET status = 'COMPLETED' WHERE order_id = ? AND status = 'READY'";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY order_timestamp ASC";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // Create Order objects and add them to the list
                // For now, a simplified Order object is fine
                Order order = new Order();
                order.setOrderId(rs.getInt("order_id"));
                order.setUserId(rs.getInt("user_id"));
                order.setOrderTimestamp(rs.getTimestamp("order_timestamp").toLocalDateTime());
                order.setStatus(rs.getString("status"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, orderId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // This method uses a Map to return item names and their quantities
// Don't forget to import java.util.Map and java.util.HashMap
    public Map<String, Integer> getOrderDetails(int orderId) {
        Map<String, Integer> orderDetails = new HashMap<>();
        String sql = "SELECT mi.name, oi.quantity FROM order_items oi " +
                "JOIN menu_items mi ON oi.item_id = mi.item_id " +
                "WHERE oi.order_id = ?";

        try (Connection conn = DatabaseConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                orderDetails.put(rs.getString("name"), rs.getInt("quantity"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderDetails;
    }
    /**
     * Places a new order into the database. This is a transactional operation.
     * It creates an order, adds order items, and updates menu stock.
     * @return The ID of the newly created order, or -1 if the transaction fails.
     */
    // Replace the old placeOrder method in OrderDAO.java with this one

    public int placeOrder(User user, List<MenuItem> cartItems, double totalAmount, LocalDate fulfillmentDate) {
        // Updated SQL to include total_amount
        String insertOrderSQL = "INSERT INTO orders (user_id, order_timestamp, status, fulfillment_date, total_amount) VALUES (?, ?, ?, ?, ?)";
        String insertOrderItemSQL = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
        String updateStockSQL = "UPDATE menu_items SET quantity_in_stock = quantity_in_stock - ? WHERE item_id = ?";

        Connection conn = null;
        int newOrderId = -1;

        try {
            conn = DatabaseConnector.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Insert into 'orders' table
            try (PreparedStatement orderPstmt = conn.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS)) {
                orderPstmt.setInt(1, user.getUserId());
                orderPstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                orderPstmt.setString(3, "PLACED");
                orderPstmt.setDate(4, Date.valueOf(fulfillmentDate)); // Use the provided fulfillment date
                orderPstmt.setDouble(5, totalAmount); // Use the provided final amount

                orderPstmt.executeUpdate();

                try (ResultSet generatedKeys = orderPstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        newOrderId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating order failed, no ID obtained.");
                    }
                }
            }

            // 2. Insert into 'order_items' and update stock
            try (PreparedStatement orderItemPstmt = conn.prepareStatement(insertOrderItemSQL);
                 PreparedStatement stockPstmt = conn.prepareStatement(updateStockSQL)) {

                for (MenuItem item : cartItems) {
                    orderItemPstmt.setInt(1, newOrderId);
                    orderItemPstmt.setInt(2, item.getItemId());
                    orderItemPstmt.setInt(3, 1);
                    orderItemPstmt.addBatch();

                    stockPstmt.setInt(1, 1);
                    stockPstmt.setInt(2, item.getItemId());
                    stockPstmt.addBatch();
                }
                orderItemPstmt.executeBatch();
                stockPstmt.executeBatch();
            }

            conn.commit(); // Commit the transaction

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return -1;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return newOrderId;
    }
}