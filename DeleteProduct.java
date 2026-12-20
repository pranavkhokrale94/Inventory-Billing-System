
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class DeleteProduct {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Product ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Product Deleted Successfully!");
            } else {
                System.out.println("Product ID Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Unable to delete product.");
            e.printStackTrace();
        }

        sc.close();
    }
}
