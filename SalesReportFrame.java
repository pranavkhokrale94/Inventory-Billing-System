
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SalesReportFrame extends JFrame {

    private JLabel totalBillsLabel;
    private JLabel totalSalesLabel;
    private JLabel todaySalesLabel;
    private JLabel monthSalesLabel;

    public SalesReportFrame() {

        setTitle("Sales Report");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35));
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel(
                "SALES REPORT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(600, 65));

        JPanel reportPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        reportPanel.setBackground(new Color(240, 244, 248));

        totalBillsLabel = new JLabel("Total Bills: Loading...");
        totalSalesLabel = new JLabel("Total Sales: Loading...");
        todaySalesLabel = new JLabel("Today's Sales: Loading...");
        monthSalesLabel = new JLabel("This Month's Sales: Loading...");

        JLabel[] labels = {
                totalBillsLabel,
                totalSalesLabel,
                todaySalesLabel,
                monthSalesLabel
        };

        for (JLabel label : labels) {
            label.setFont(new Font("Arial", Font.BOLD, 18));
            label.setBorder(
                    BorderFactory.createEmptyBorder(10, 15, 10, 10));
            label.setOpaque(true);
            label.setBackground(Color.WHITE);
            reportPanel.add(label);
        }

        JButton refreshButton = new JButton("Refresh Report");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 16));
        refreshButton.setBackground(new Color(40, 90, 140));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadReport());

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(reportPanel, BorderLayout.CENTER);
        mainPanel.add(refreshButton, BorderLayout.SOUTH);

        add(mainPanel);

        loadReport();

        setVisible(true);
    }

    private void loadReport() {

        String sql =
                "SELECT COUNT(*) AS total_bills, "
                + "COALESCE(SUM(total), 0) AS total_sales, "
                + "COALESCE(SUM(CASE WHEN DATE(bill_date) = CURDATE() "
                + "THEN total ELSE 0 END), 0) AS today_sales, "
                + "COALESCE(SUM(CASE WHEN YEAR(bill_date) = YEAR(CURDATE()) "
                + "AND MONTH(bill_date) = MONTH(CURDATE()) "
                + "THEN total ELSE 0 END), 0) AS month_sales "
                + "FROM sales";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                totalBillsLabel.setText(
                        "Total Bills: " + rs.getInt("total_bills"));

                totalSalesLabel.setText(String.format(
                        "Total Sales: Rs. %.2f",
                        rs.getDouble("total_sales")));

                todaySalesLabel.setText(String.format(
                        "Today's Sales: Rs. %.2f",
                        rs.getDouble("today_sales")));

                monthSalesLabel.setText(String.format(
                        "This Month's Sales: Rs. %.2f",
                        rs.getDouble("month_sales")));
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + ex.getMessage());
        }
    }
}
