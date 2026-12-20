
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class CreateBill {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Product ID: ");
        int productId = sc.nextInt();

        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            sc.close();
            return;
        }

        String productSql =
            "SELECT product_name, price, quantity FROM products WHERE product_id = ?";

        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                String productName;
                double price;
                int stock;

                try (PreparedStatement ps = con.prepareStatement(productSql)) {
                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Product ID not found.");
                        }

                        productName = rs.getString("product_name");
                        price = rs.getDouble("price");
                        stock = rs.getInt("quantity");
                    }
                }

                if (quantity > stock) {
                    throw new SQLException("Insufficient stock. Available: " + stock);
                }

                double subtotal = price * quantity;
                double gst = 0.0; // Demo: GST not applied yet
                double total = subtotal + gst;

                int saleId;

                String billSql =
                    "INSERT INTO sales (subtotal, gst, total) VALUES (?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(
                        billSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setDouble(1, subtotal);
                    ps.setDouble(2, gst);
                    ps.setDouble(3, total);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not generate bill ID.");
                        }
                        saleId = keys.getInt(1);
                    }
                }

                String itemSql =
                    "INSERT INTO sale_items (sale_id, product_id, quantity, price, amount) " +
                    "VALUES (?, ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                    ps.setInt(1, saleId);
                    ps.setInt(2, productId);
                    ps.setInt(3, quantity);
                    ps.setDouble(4, price);
                    ps.setDouble(5, subtotal);
                    ps.executeUpdate();
                }

                String stockSql =
                    "UPDATE products SET quantity = quantity - ? " +
                    "WHERE product_id = ? AND quantity >= ?";

                try (PreparedStatement ps = con.prepareStatement(stockSql)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, productId);
                    ps.setInt(3, quantity);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Stock update failed.");
                    }
                }

                con.commit();

                System.out.println("\n========== SALES BILL ==========");
                System.out.println("Bill ID   : " + saleId);
                System.out.println("Product   : " + productName);
                System.out.println("Price     : Rs. " + price);
                System.out.println("Quantity  : " + quantity);
                System.out.printf("Subtotal  : Rs. %.2f%n", subtotal);
                System.out.printf("GST       : Rs. %.2f%n", gst);
                System.out.printf("TOTAL     : Rs. %.2f%n", total);
                System.out.println("Stock updated successfully.");
                System.out.println("===============================");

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
