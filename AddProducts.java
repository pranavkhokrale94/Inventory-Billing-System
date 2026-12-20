

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class AddProducts {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Price: ");
        double price = sc.nextDouble();

        System.out.print("Enter Quantity: ");
        int quantity = sc.nextInt();

        String sql = "INSERT INTO products " +
                "(product_name, category, price, quantity) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setInt(4, quantity);

            ps.executeUpdate();
            System.out.println("Product Added Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }

        sc.close();
    }
}
