
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Dashboard {

    public static void main(String[] args) {

        String sql =
            "SELECT " +
            "(SELECT COUNT(*) FROM products) AS total_products, " +
            "(SELECT COUNT(*) FROM suppliers) AS total_suppliers, " +
            "(SELECT COUNT(*) FROM sales) AS total_bills, " +
            "(SELECT COALESCE(SUM(total), 0) FROM sales) AS total_sales, " +
            "(SELECT COUNT(*) FROM products WHERE quantity <= 10) AS low_stock";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                System.out.println("\n");
                System.out.println("==============================================");
                System.out.println("          INVENTORY MANAGEMENT SYSTEM");
                System.out.println("                 DASHBOARD");
                System.out.println("==============================================");

                System.out.println("\n             BUSINESS OVERVIEW");
                System.out.println("----------------------------------------------");

                System.out.printf("%-25s : %d%n",
                    "Total Products", rs.getInt("total_products"));

                System.out.printf("%-25s : %d%n",
                    "Total Suppliers", rs.getInt("total_suppliers"));

                System.out.printf("%-25s : %d%n",
                    "Total Bills", rs.getInt("total_bills"));

                System.out.printf("%-25s : Rs. %.2f%n",
                    "Total Sales", rs.getDouble("total_sales"));

                System.out.printf("%-25s : %d%n",
                    "Low Stock Products", rs.getInt("low_stock"));

                System.out.println("----------------------------------------------");
                System.out.println("          DASHBOARD LOADED SUCCESSFULLY");
                System.out.println("==============================================");
            }

        } catch (SQLException e) {
            System.out.println("Dashboard Error:");
            e.printStackTrace();
        }
    }
}
