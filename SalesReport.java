
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SalesReport {

    public static void main(String[] args) {

        String summarySql =
            "SELECT COUNT(*) AS total_bills, " +
            "COALESCE(SUM(subtotal), 0) AS subtotal, " +
            "COALESCE(SUM(gst), 0) AS total_gst, " +
            "COALESCE(SUM(total), 0) AS total_sales " +
            "FROM sales";

        String dailySql =
            "SELECT COUNT(*) AS bills, " +
            "COALESCE(SUM(total), 0) AS sales " +
            "FROM sales WHERE DATE(bill_date) = CURDATE()";

        String monthlySql =
            "SELECT COUNT(*) AS bills, " +
            "COALESCE(SUM(total), 0) AS sales " +
            "FROM sales " +
            "WHERE YEAR(bill_date) = YEAR(CURDATE()) " +
            "AND MONTH(bill_date) = MONTH(CURDATE())";

        try (Connection con = DBconnection.getConnection()) {

            System.out.println("\n========== SALES REPORT ==========");

            // Overall Sales
            try (PreparedStatement ps =
                     con.prepareStatement(summarySql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n--- OVERALL SALES ---");
                    System.out.println("Total Bills : "
                            + rs.getInt("total_bills"));

                    System.out.printf("Subtotal    : Rs. %.2f%n",
                            rs.getDouble("subtotal"));

                    System.out.printf("Total GST   : Rs. %.2f%n",
                            rs.getDouble("total_gst"));

                    System.out.printf("Total Sales : Rs. %.2f%n",
                            rs.getDouble("total_sales"));
                }
            }

            // Today's Sales
            try (PreparedStatement ps =
                     con.prepareStatement(dailySql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n--- TODAY'S SALES ---");
                    System.out.println("Bills Today : "
                            + rs.getInt("bills"));

                    System.out.printf("Sales Today : Rs. %.2f%n",
                            rs.getDouble("sales"));
                }
            }

            // Current Month Sales
            try (PreparedStatement ps =
                     con.prepareStatement(monthlySql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n--- THIS MONTH'S SALES ---");
                    System.out.println("Bills This Month : "
                            + rs.getInt("bills"));

                    System.out.printf("Sales This Month : Rs. %.2f%n",
                            rs.getDouble("sales"));
                }
            }

            System.out.println("\n==================================");

        } catch (SQLException e) {
            System.out.println("Error generating sales report:");
            e.printStackTrace();
        }
    }
}
