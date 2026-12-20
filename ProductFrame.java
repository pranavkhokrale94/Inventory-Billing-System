
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductFrame extends JFrame {

    public ProductFrame() {

        setTitle("Product Management");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel(
            "PRODUCT MANAGEMENT",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(500, 65));

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 15, 15));
        buttonPanel.setBackground(new Color(240, 244, 248));

        String[] options = {
            "Add Product",
            "View Products",
            "Update Stock",
            "Delete Product"
        };

        for (String option : options) {

            JButton button = new JButton(option);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setBackground(new Color(40, 90, 140));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            button.addActionListener(e -> {

                switch (option) {

                    case "Add Product":
                        addProduct();
                        break;

                    case "View Products":
                        viewProducts();
                        break;

                    case "Update Stock":
                        updateStock();
                        break;

                    case "Delete Product":
                        deleteProduct();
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

    // ADD PRODUCT
    private void addProduct() {

        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField supplierField = new JTextField();

        Object[] fields = {
            "Product Name:", nameField,
            "Category:", categoryField,
            "Price:", priceField,
            "Quantity:", quantityField,
            "Supplier ID (optional):", supplierField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Add Product",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            String supplierText = supplierField.getText().trim();

            if (name.isEmpty() || category.isEmpty()
                    || price <= 0 || quantity < 0) {
                throw new IllegalArgumentException(
                    "Enter valid product details."
                );
            }

            String sql = "INSERT INTO products "
                + "(product_name, category, price, quantity, supplier_id) "
                + "VALUES (?, ?, ?, ?, ?)";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setString(2, category);
                pst.setDouble(3, price);
                pst.setInt(4, quantity);

                if (supplierText.isEmpty()) {
                    pst.setNull(5, Types.INTEGER);
                } else {
                    pst.setInt(5, Integer.parseInt(supplierText));
                }

                pst.executeUpdate();

                JOptionPane.showMessageDialog(
                    this, "Product Added Successfully!"
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Enter valid numeric values."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // VIEW PRODUCTS
    private void viewProducts() {

        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "ID", "Name", "Category",
                    "Price", "Quantity", "Supplier ID"
                }, 0
            );

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getObject("supplier_id")
                });
            }

            JTable table = new JTable(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(700, 300));

            JOptionPane.showMessageDialog(
                this, scrollPane, "Product List",
                JOptionPane.PLAIN_MESSAGE
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // UPDATE STOCK
    private void updateStock() {

        JTextField idField = new JTextField();
        JTextField quantityField = new JTextField();

        Object[] fields = {
            "Product ID:", idField,
            "New Stock Quantity:", quantityField
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Update Stock",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            int id = Integer.parseInt(idField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (id <= 0 || quantity < 0) {
                throw new IllegalArgumentException(
                    "Enter valid ID and quantity."
                );
            }

            String sql =
                "UPDATE products SET quantity = ? WHERE product_id = ?";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, quantity);
                pst.setInt(2, id);

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this, "Stock Updated Successfully!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Product ID Not Found!"
                    );
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Enter valid numeric values."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + ex.getMessage()
            );
        }
    }

    // DELETE PRODUCT
    private void deleteProduct() {

        String input = JOptionPane.showInputDialog(
            this, "Enter Product ID to Delete:"
        );

        if (input == null) return;

        try {

            int id = Integer.parseInt(input.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                    "Enter a valid Product ID."
                );
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete Product ID " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            String sql = "DELETE FROM products WHERE product_id = ?";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(sql)) {

                pst.setInt(1, id);

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this, "Product Deleted Successfully!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Product ID Not Found!"
                    );
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Enter a valid Product ID."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Cannot delete this product.\n"
                + "It may be linked to an existing bill.\n"
                + ex.getMessage()
            );
        }
    }
}
