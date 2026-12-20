
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class AdminSetup {

    public static void setupAdmin() {

        String createTable =
                "CREATE TABLE IF NOT EXISTS admins ("
                + "admin_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "username VARCHAR(50) UNIQUE NOT NULL, "
                + "password VARCHAR(255) NOT NULL"
                + ")";

        String checkAdmin =
                "SELECT admin_id FROM admins WHERE username = ?";

        String insertAdmin =
                "INSERT INTO admins (username, password) VALUES (?, ?)";

        try (Connection con = DBconnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate(createTable);

            try (PreparedStatement ps = con.prepareStatement(checkAdmin)) {

                ps.setString(1, "admin");

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        try (PreparedStatement insert =
                                con.prepareStatement(insertAdmin)) {

                            insert.setString(1, "admin");
                            insert.setString(2, "admin123");

                            insert.executeUpdate();
                        }
                    }
                }
            }

            System.out.println("Admin Setup Successful!");

        } catch (Exception e) {

            System.out.println("Admin Setup Failed!");
            e.printStackTrace();
        }
    }
}
