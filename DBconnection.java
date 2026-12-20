
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnection {

public static java.sql.Connection getConnection()
        throws java.sql.SQLException {

    String url = "jdbc:mysql://localhost:3306/inventory_billing";
    String user = "root";
    String password = "root";

    return java.sql.DriverManager.getConnection(url, user, password);
}


    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/inventory_billing";
        String user = "root";
        String password = "root";

        try (Connection con = DriverManager.getConnection(url, user, password)) {

            System.out.println("MySQL Connection Successful!");
            System.out.println("Database: inventory_billing");

        } catch (SQLException e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
