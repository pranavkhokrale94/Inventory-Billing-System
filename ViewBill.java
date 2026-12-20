
import java.sql.*;
import java.util.Scanner;

public class ViewBill {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Bill ID: ");
        int billId = sc.nextInt();

        String billSql =
            "SELECT sale_id, bill_date, subtotal, gst, total " +
            "FROM sales WHERE sale_id = ?";

        String itemsSql =
            "SELECT p.product_name, si.quantity, si.price, si.amount " +
            "FROM sale_items si " +
            "JOIN products p ON si.product_id = p.product_id " +
            "WHERE si.sale_id = ?";

        try (Connection con = DBconnection.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(billSql)) {

                ps.setInt(1, billId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Bill ID not found.");
                        sc.close();
                        return;
                    }

                    System.out.println("\n========== SALES BILL ==========");
                    System.out.println("Bill ID : " + rs.getInt("sale_id"));
                    System.out.println("Date    : " + rs.getTimestamp("bill_date"));
                    System.out.println("--------------------------------");

                    try (PreparedStatement itemPs =
                             con.prepareStatement(itemsSql)) {

                        itemPs.setInt(1, billId);

                        try (ResultSet items = itemPs.executeQuery()) {

                            System.out.printf(
                                "%-15s %5s %10s %12s%n",
                                "Product", "Qty", "Price", "Amount");

                            while (items.next()) {
                                System.out.printf(
                                    "%-15s %5d %10.2f %12.2f%n",
                                    items.getString("product_name"),
                                    items.getInt("quantity"),
                                    items.getDouble("price"),
                                    items.getDouble("amount"));
                            }
                        }
                    }

                    System.out.println("--------------------------------");
                    System.out.printf("Subtotal : Rs. %.2f%n",
                        rs.getDouble("subtotal"));
                    System.out.printf("GST      : Rs. %.2f%n",
                        rs.getDouble("gst"));
                    System.out.printf("TOTAL    : Rs. %.2f%n",
                        rs.getDouble("total"));
                    System.out.println("================================");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving bill:");
            e.printStackTrace();
        }

        sc.close();
    }
}
