
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SupplierFrame extends JFrame {

    public SupplierFrame() {

        setTitle("Supplier Management");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel(
            "SUPPLIER MANAGEMENT",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(500, 65));

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        buttonPanel.setBackground(new Color(240, 244, 248));

        String[] options = {
            "Add Supplier",
            "View Suppliers",
            "Update Supplier"
        };

        for (String option : options) {

            JButton button = new JButton(option);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setBackground(new Color(40, 90, 140));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            button.addActionListener(e -> {

                switch (option) {

                    case "Add Supplier":
                        addSupplier();
                        break;

                    case "View Suppliers":
                        viewSuppliers();
                        break;

                    case "Update Supplier":
                        updateSupplier();
                        break;
                }
            });

            buttonPanel.add(button);
        }

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // ADD SUPPLIER
    private void addSupplier() {

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        Object[] fields = {
            "Supplier Name:", nameField,
            "Phone:", phoneField,
            "Address:", addressField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Add Supplier",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Supplier name is required!"
            );
            return;
        }

        String sql = "INSERT INTO suppliers "
                   + "(supplier_name, phone, address) VALUES (?, ?, ?)";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, phone);
            pst.setString(3, address);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Supplier Added Successfully!"
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // VIEW SUPPLIERS
    private void viewSuppliers() {

        String sql = "SELECT * FROM suppliers ORDER BY supplier_id";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Supplier ID", "Supplier Name", "Phone", "Address"
                }, 0
            );

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("supplier_id"),
                    rs.getString("supplier_name"),
                    rs.getString("phone"),
                    rs.getString("address")
                });
            }

            JTable table = new JTable(model);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(650, 300));

            JOptionPane.showMessageDialog(
                this, scrollPane, "Supplier List",
                JOptionPane.PLAIN_MESSAGE
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // UPDATE SUPPLIER
    private void updateSupplier() {

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();

        Object[] fields = {
            "Supplier ID:", idField,
            "New Supplier Name:", nameField,
            "New Phone:", phoneField,
            "New Address:", addressField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Update Supplier",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();

            if (id <= 0 || name.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Enter a valid ID and supplier name."
                );
                return;
            }

            String sql = "UPDATE suppliers SET "
                       + "supplier_name = ?, phone = ?, address = ? "
                       + "WHERE supplier_id = ?";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setString(2, phone);
                pst.setString(3, address);
                pst.setInt(4, id);

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this, "Supplier Updated Successfully!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Supplier ID Not Found!"
                    );
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid Supplier ID."
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }
}
