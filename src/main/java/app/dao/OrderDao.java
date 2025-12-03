package app.dao;

import app.DB;
import app.model.CartItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {

    public boolean placeOrder(int userId, List<CartItem> items) throws SQLException {
        if (items == null || items.isEmpty()) return false;

        String reduce = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String selectPrice = "SELECT price FROM products WHERE id=?";
        String insertOrder = "INSERT INTO orders(user_id, total) VALUES(?, ?)";
        String insertItem  = "INSERT INTO order_items(order_id, product_id, qty, price) VALUES(?,?,?,?)";

        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);
            double total = 0.0;

            // reduce stock with checks and compute total
            List<Double> prices = new ArrayList<>();
            for (CartItem it : items) {
                try (PreparedStatement psR = c.prepareStatement(reduce)) {
                    psR.setInt(1, it.qty);
                    psR.setInt(2, it.product.id);
                    psR.setInt(3, it.qty);
                    if (psR.executeUpdate() == 0) {
                        c.rollback();
                        return false; // not enough stock
                    }
                }
                try (PreparedStatement psP = c.prepareStatement(selectPrice)) {
                    psP.setInt(1, it.product.id);
                    try (ResultSet rs = psP.executeQuery()) {
                        if (rs.next()) {
                            double price = rs.getDouble(1);
                            prices.add(price);
                            total += price * it.qty;
                        } else {
                            c.rollback();
                            return false;
                        }
                    }
                }
            }

            // create order
            int orderId = -1;
            try (PreparedStatement psO = c.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                psO.setInt(1, userId);
                psO.setDouble(2, total);
                psO.executeUpdate();
                try (ResultSet keys = psO.getGeneratedKeys()) {
                    if (keys.next()) orderId = keys.getInt(1);
                }
            }
            if (orderId == -1) { c.rollback(); return false; }

            // insert items
            for (int i = 0; i < items.size(); i++) {
                CartItem it = items.get(i);
                double price = prices.get(i);
                try (PreparedStatement psI = c.prepareStatement(insertItem)) {
                    psI.setInt(1, orderId);
                    psI.setInt(2, it.product.id);
                    psI.setInt(3, it.qty);
                    psI.setDouble(4, price);
                    psI.executeUpdate();
                }
            }

            c.commit();
            return true;
        }
    }

    public String myOrdersText(int userId) {
        StringBuilder sb = new StringBuilder();
        String ordersSql = "SELECT id, total, created_at FROM orders WHERE user_id=? ORDER BY id DESC";
        String itemsSql  = "SELECT oi.product_id, p.name, oi.qty, oi.price FROM order_items oi JOIN products p ON p.id = oi.product_id WHERE oi.order_id=?";
        try (Connection c = DB.getConnection();
             PreparedStatement psO = c.prepareStatement(ordersSql)) {
            psO.setInt(1, userId);
            try (ResultSet rsO = psO.executeQuery()) {
                boolean any = false;
                while (rsO.next()) {
                    any = true;
                    int oid = rsO.getInt("id");
                    double total = rsO.getDouble("total");
                    String created = rsO.getString("created_at");
                    sb.append("Order #").append(oid).append(" - Total: ").append(String.format("%.2f", total)).append(" - ").append(created).append("\n");
                    try (PreparedStatement psI = c.prepareStatement(itemsSql)) {
                        psI.setInt(1, oid);
                        try (ResultSet rsI = psI.executeQuery()) {
                            while (rsI.next()) {
                                sb.append("   • ")
                                  .append(rsI.getString("name"))
                                  .append(" x ")
                                  .append(rsI.getInt("qty"))
                                  .append(" @ ")
                                  .append(String.format("%.2f", rsI.getDouble("price")))
                                  .append("\n");
                            }
                        }
                    }
                    sb.append("\n");
                }
                if (!any) sb.append("(No orders yet)");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
        return sb.toString();
    }
}
