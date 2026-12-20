
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ChangePasswordFrame extends JFrame {

    private static final String USERNAME = "admin";

    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public ChangePasswordFrame() {

        setTitle("Change Admin Password");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel("CHANGE PASSWORD", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(400, 65));

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 8, 8));
        formPanel.setBackground(new Color(240, 244, 248));

        oldPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        formPanel.add(createLabel("Username: " + USERNAME));
        formPanel.add(createLabel("Current Password:"));
        formPanel.add(oldPasswordField);
        formPanel.add(createLabel("New Password:"));
        formPanel.add(newPasswordField);
        formPanel.add(createLabel("Confirm New Password:"));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(new Color(240, 244, 248));
        bottomPanel.add(confirmPasswordField, BorderLayout.CENTER);

        JButton changeButton = new JButton("Change Password");
        changeButton.setFont(new Font("Arial", Font.BOLD, 16));
        changeButton.setBackground(new Color(40, 90, 140));
        changeButton.setForeground(Color.WHITE);
        changeButton.setFocusPainted(false);
        changeButton.addActionListener(e -> changePassword());

        bottomPanel.add(changeButton, BorderLayout.SOUTH);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }

    private void changePassword() {

        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (oldPassword.isEmpty() || newPassword.isEmpty()
                || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all password fields.");
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "New password must contain at least 6 characters.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "New password and confirm password do not match.");
            return;
        }

        if (oldPassword.equals(newPassword)) {
            JOptionPane.showMessageDialog(this,
                    "New password must be different.");
            return;
        }

        String checkSql = "SELECT admin_id FROM admins WHERE username = ? AND password = ?";
        String updateSql = "UPDATE admins SET password = ? WHERE username = ?";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement checkStmt = con.prepareStatement(checkSql)) {

            checkStmt.setString(1, USERNAME);
            checkStmt.setString(2, oldPassword);

            try (ResultSet rs = checkStmt.executeQuery()) {

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this,
                            "Current password is incorrect.");
                    oldPasswordField.setText("");
                    return;
                }
            }

            try (PreparedStatement updateStmt = con.prepareStatement(updateSql)) {

                updateStmt.setString(1, newPassword);
                updateStmt.setString(2, USERNAME);

                int rows = updateStmt.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Password Changed Successfully!");

                    oldPasswordField.setText("");
                    newPasswordField.setText("");
                    confirmPasswordField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Password update failed.");
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + ex.getMessage());
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChangePasswordFrame();
        });
    }
}
