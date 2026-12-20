
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ViewSuppliers {

    public static void main(String[] args) {

        String sql =
            "SELECT supplier_id, supplier_name, phone, address " +
            "FROM suppliers ORDER BY supplier_id";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== SUPPLIER LIST ==========");
            System.out.printf("%-5s %-22s %-16s %-25s%n",
                    "ID", "Supplier Name", "Phone", "Address");
            System.out.println(
                    "-----------------------------------------------------------------------");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.printf("%-5d %-22s %-16s %-25s%n",
                        rs.getInt("supplier_id"),
                        rs.getString("supplier_name"),
                        rs.getString("phone"),
                        rs.getString("address"));
            }

            if (!found) {
                System.out.println("No suppliers found.");
            }

            System.out.println(
                    "==================================");

        } catch (SQLException e) {
            System.out.println("Error retrieving suppliers:");
            e.printStackTrace();
        }
    }
}
