package canteen.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import canteen.db.DBConnection;
import canteen.model.FoodItem;
import canteen.model.OrderItem;

public class OrderService {
    private static final double TAX_PERCENT = 0.05;

    public List<FoodItem> fetchAvailableItems() {
        List<FoodItem> items = new ArrayList<>();
        String sql = "SELECT id, item_name, price, stock FROM inventory ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                items.add(new FoodItem(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Unable to fetch inventory.", ex);
        }

        return items;
    }

    public double calculateSubTotal(List<OrderItem> orderItems) {
        return orderItems.stream().mapToDouble(OrderItem::getLineTotal).sum();
    }

    public double calculateTax(double subTotal) {
        return subTotal * TAX_PERCENT;
    }

    public double calculateGrandTotal(double subTotal) {
        return subTotal + calculateTax(subTotal);
    }

    public void placeOrder(String studentId, List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one item.");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required.");
        }

        String insertTxSql = "INSERT INTO transactions(student_id, total_amount, order_date) VALUES(?, ?, ?)";
        String insertTxItemSql = "INSERT INTO transaction_items(transaction_id, item_id, quantity, line_total) VALUES(?, ?, ?, ?)";
        String updateStockSql = "UPDATE inventory SET stock = stock - ? WHERE id = ? AND stock >= ?";

        double subTotal = calculateSubTotal(orderItems);
        double grandTotal = calculateGrandTotal(subTotal);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int transactionId;
            try (PreparedStatement insertTx = conn.prepareStatement(insertTxSql, Statement.RETURN_GENERATED_KEYS)) {
                insertTx.setString(1, studentId.trim());
                insertTx.setDouble(2, grandTotal);
                insertTx.setDate(3, Date.valueOf(LocalDate.now()));
                insertTx.executeUpdate();

                try (ResultSet keys = insertTx.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to create transaction record.");
                    }
                    transactionId = keys.getInt(1);
                }
            }

            try (PreparedStatement insertTxItem = conn.prepareStatement(insertTxItemSql);
                    PreparedStatement updateStock = conn.prepareStatement(updateStockSql)) {

                for (OrderItem orderItem : orderItems) {
                    insertTxItem.setInt(1, transactionId);
                    insertTxItem.setInt(2, orderItem.getFoodItem().getId());
                    insertTxItem.setInt(3, orderItem.getQuantity());
                    insertTxItem.setDouble(4, orderItem.getLineTotal());
                    insertTxItem.addBatch();

                    updateStock.setInt(1, orderItem.getQuantity());
                    updateStock.setInt(2, orderItem.getFoodItem().getId());
                    updateStock.setInt(3, orderItem.getQuantity());
                    updateStock.addBatch();
                }

                insertTxItem.executeBatch();
                int[] updatedRows = updateStock.executeBatch();

                for (int rowCount : updatedRows) {
                    if (rowCount == 0) {
                        throw new SQLException("Not enough stock for one or more items.");
                    }
                }
            }

            conn.commit();
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    throw new RuntimeException("Order rollback failed: " + rollbackEx.getMessage(), rollbackEx);
                }
            }
            throw new RuntimeException("Order placement failed: " + ex.getMessage(), ex);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    public String getDatabaseSnapshotText() {
        String txSql = "SELECT id, student_id, total_amount, order_date FROM transactions ORDER BY id DESC LIMIT 10";
        String inventorySql = "SELECT id, item_name, price, stock FROM inventory ORDER BY id";
        StringBuilder sb = new StringBuilder();

        try (Connection conn = DBConnection.getConnection()) {
            sb.append("Recent Transactions (Latest 10)\n");
            sb.append("ID | Student ID | Total | Date\n");
            sb.append("---------------------------------------\n");
            try (PreparedStatement ps = conn.prepareStatement(txSql);
                    ResultSet rs = ps.executeQuery()) {
                boolean hasRows = false;
                while (rs.next()) {
                    hasRows = true;
                    sb.append(rs.getInt("id")).append(" | ")
                            .append(rs.getString("student_id")).append(" | ")
                            .append(rs.getDouble("total_amount")).append(" | ")
                            .append(rs.getDate("order_date")).append("\n");
                }
                if (!hasRows) {
                    sb.append("No transactions found.\n");
                }
            }

            sb.append("\nCurrent Inventory\n");
            sb.append("ID | Item | Price | Stock\n");
            sb.append("---------------------------------------\n");
            try (PreparedStatement ps = conn.prepareStatement(inventorySql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sb.append(rs.getInt("id")).append(" | ")
                            .append(rs.getString("item_name")).append(" | ")
                            .append(rs.getDouble("price")).append(" | ")
                            .append(rs.getInt("stock")).append("\n");
                }
            }

            return sb.toString();
        } catch (SQLException ex) {
            throw new RuntimeException("Unable to fetch database snapshot.", ex);
        }
    }
}
