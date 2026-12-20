
import java.sql.*;
import java.util.*;

public class CreateMultiProductBill {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Map<Integer, Integer> cart = new LinkedHashMap<>();

        System.out.println("===== MULTI-PRODUCT BILLING =====");

        while (true) {
            System.out.print("Enter Product ID (0 to finish): ");
            int productId = sc.nextInt();

            if (productId == 0) {
                break;
            }

            System.out.print("Enter Quantity: ");
            int quantity = sc.nextInt();

            if (quantity <= 0) {
                System.out.println("Quantity must be greater than zero.");
                continue;
            }

            cart.merge(productId, quantity, Integer::sum);
            System.out.println("Product added to cart.");
        }

        if (cart.isEmpty()) {
            System.out.println("No products selected. Bill cancelled.");
            sc.close();
            return;
        }

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double subtotal = 0;
                int saleId;

                // Check products and available stock
                String productSql =
                    "SELECT product_name, price, quantity " +
                    "FROM products WHERE product_id = ? FOR UPDATE";

                for (Map.Entry<Integer, Integer> item : cart.entrySet()) {

                    try (PreparedStatement ps =
                             con.prepareStatement(productSql)) {

                        ps.setInt(1, item.getKey());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                    "Product ID not found: " + item.getKey());
                            }

                            int available = rs.getInt("quantity");

                            if (item.getValue() > available) {
                                throw new SQLException(
                                    "Insufficient stock for " +
                                    rs.getString("product_name") +
                                    ". Available: " + available);
                            }

                            subtotal += rs.getDouble("price")
                                      * item.getValue();
                        }
                    }
                }

                // Demo only: GST is currently 0
                double gst = 0.0;
                double total = subtotal + gst;

                String billSql =
                    "INSERT INTO sales (subtotal, gst, total) " +
                    "VALUES (?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(
                        billSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setDouble(1, subtotal);
                    ps.setDouble(2, gst);
                    ps.setDouble(3, total);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Bill ID not generated.");
                        }
                        saleId = rs.getInt(1);
                    }
                }

                String itemSql =
                    "INSERT INTO sale_items " +
                    "(sale_id, product_id, quantity, price, amount) " +
                    "VALUES (?, ?, ?, ?, ?)";

                String stockSql =
                    "UPDATE products SET quantity = quantity - ? " +
                    "WHERE product_id = ? AND quantity >= ?";

                for (Map.Entry<Integer, Integer> item : cart.entrySet()) {

                    int productId = item.getKey();
                    int quantity = item.getValue();

                    double price;

                    try (PreparedStatement ps =
                             con.prepareStatement(
                                 "SELECT price FROM products WHERE product_id = ?")) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            price = rs.getDouble("price");
                        }
                    }

                    double amount = price * quantity;

                    try (PreparedStatement ps =
                             con.prepareStatement(itemSql)) {

                        ps.setInt(1, saleId);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);
                        ps.setDouble(4, price);
                        ps.setDouble(5, amount);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps =
                             con.prepareStatement(stockSql)) {

                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                "Stock update failed for Product ID: " +
                                productId);
                        }
                    }
                }

                con.commit();

                System.out.println("\n========== SALES BILL ==========");
                System.out.println("Bill ID: " + saleId);
                System.out.println("--------------------------------");

                for (Map.Entry<Integer, Integer> item : cart.entrySet()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "SELECT product_name, price FROM products " +
                            "WHERE product_id = ?")) {

                        ps.setInt(1, item.getKey());

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                double price = rs.getDouble("price");
                                int qty = item.getValue();

                                System.out.printf(
                                    "%-15s Qty: %d  Amount: Rs. %.2f%n",
                                    rs.getString("product_name"),
                                    qty, price * qty);
                            }
                        }
                    }
                }

                System.out.println("--------------------------------");
                System.out.printf("Subtotal: Rs. %.2f%n", subtotal);
                System.out.printf("GST:      Rs. %.2f%n", gst);
                System.out.printf("TOTAL:    Rs. %.2f%n", total);
                System.out.println("Stock updated successfully.");
                System.out.println("================================");

            } catch (Exception e) {
                con.rollback();
                System.out.println("Bill failed. No changes were saved.");
                System.out.println(e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database connection error:");
            e.printStackTrace();
        }

        sc.close();
    }
}
