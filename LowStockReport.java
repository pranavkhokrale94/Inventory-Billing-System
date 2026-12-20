
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LowStockReport {

    public static void main(String[] args) {

        int threshold = 10;

        String sql =
            "SELECT product_id, product_name, category, quantity " +
            "FROM products " +
            "WHERE quantity <= ? " +
            "ORDER BY quantity ASC";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threshold);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== LOW STOCK REPORT ==========");
                System.out.println("Low stock threshold: " + threshold);
                System.out.println("--------------------------------------");

                System.out.printf("%-5s %-20s %-18s %-10s%n",
                        "ID", "Product", "Category", "Quantity");

                System.out.println(
                        "------------------------------------------------------");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.printf("%-5d %-20s %-18s %-10d%n",
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            rs.getInt("quantity"));
                }

                if (!found) {
                    System.out.println("No low-stock products found.");
                }

                System.out.println(
                        "======================================");

            }

        } catch (SQLException e) {
            System.out.println("Error generating low stock report:");
            e.printStackTrace();
        }
    }
}
