
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class AddSupplier {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== ADD NEW SUPPLIER =====");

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

        String sql =
            "INSERT INTO suppliers (supplier_name, phone, address) " +
            "VALUES (?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("\nSupplier Added Successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error adding supplier:");
            e.printStackTrace();
        }

        sc.close();
    }
}
