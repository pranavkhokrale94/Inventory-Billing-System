
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LowStockReportFrame extends JFrame {

    private JTable stockTable;
    private DefaultTableModel model;

    public LowStockReportFrame() {

        setTitle("Low Stock Report");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel(
                "LOW STOCK REPORT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(700, 65));

        model = new DefaultTableModel(
                new String[]{
                    "Product ID", "Product Name",
                    "Category", "Price", "Quantity"
                }, 0) {

            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        stockTable = new JTable(model);
        stockTable.setFont(new Font("Arial", Font.PLAIN, 14));
        stockTable.setRowHeight(28);
        stockTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(stockTable);

        JButton refreshButton = new JButton("Refresh Report");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 16));
        refreshButton.setBackground(new Color(40, 90, 140));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadLowStock());

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(refreshButton, BorderLayout.SOUTH);

        add(mainPanel);

        loadLowStock();

        setVisible(true);
    }

    private void loadLowStock() {

        model.setRowCount(0);

        String sql =
                "SELECT product_id, product_name, category, price, quantity "
                + "FROM products "
                + "WHERE quantity <= 10 "
                + "ORDER BY quantity ASC";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                });

                count++;
            }

            if (count == 0) {
                JOptionPane.showMessageDialog(
                        this, "No Low Stock Products Found!");
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + ex.getMessage());
        }
    }
}
