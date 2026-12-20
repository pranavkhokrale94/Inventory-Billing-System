
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewProducts {

    public static void main(String[] args) {

        String query = "SELECT * FROM products";

        try (Connection con = DBconnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("========== PRODUCT LIST ==========");
            System.out.printf("%-5s %-20s %-15s %-10s %-10s%n",
                    "ID", "Product", "Category", "Price", "Quantity");

            while (rs.next()) {
                System.out.printf("%-5d %-20s %-15s %-10.2f %-10d%n",
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
