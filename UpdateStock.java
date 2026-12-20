
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class UpdateStock {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();

        System.out.print("Enter New Quantity: ");
        int quantity = sc.nextInt();

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative!");
            sc.close();
            return;
        }

        String sql = "UPDATE products SET quantity = ? WHERE product_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Stock Updated Successfully!");
            } else {
                System.out.println("Product ID Not Found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        sc.close();
    }
}
