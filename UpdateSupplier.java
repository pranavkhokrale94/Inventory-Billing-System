
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class UpdateSupplier {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Supplier ID to Update: ");
        int supplierId = sc.nextInt();
        sc.nextLine();

        String checkSql =
            "SELECT * FROM suppliers WHERE supplier_id = ?";

        String updateSql =
            "UPDATE suppliers SET supplier_name = ?, " +
            "phone = ?, address = ? WHERE supplier_id = ?";

        try (Connection con = DBconnection.getConnection()) {

            try (PreparedStatement check =
                     con.prepareStatement(checkSql)) {

                check.setInt(1, supplierId);

                try (ResultSet rs = check.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Supplier ID not found.");
                        sc.close();
                        return;
                    }
                }
            }

            System.out.println("\nEnter New Supplier Details");

            System.out.print("Enter Supplier Name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter Phone Number: ");
            String phone = sc.nextLine().trim();

            System.out.print("Enter Address: ");
            String address = sc.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Supplier name cannot be empty.");
                sc.close();
                return;
            }

            try (PreparedStatement ps =
                     con.prepareStatement(updateSql)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, address);
                ps.setInt(4, supplierId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println(
                        "\nSupplier Updated Successfully!");
                } else {
                    System.out.println("Supplier update failed.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error:");
            e.printStackTrace();
        }

        sc.close();
    }
}
