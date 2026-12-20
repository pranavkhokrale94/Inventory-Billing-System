
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class DashboardFrame extends JFrame {

    JLabel productsLabel, suppliersLabel, billsLabel;
    JLabel salesLabel, lowStockLabel;

    ArrayList<String> monthNames = new ArrayList<>();
    ArrayList<Double> monthlySales = new ArrayList<>();

    ArrayList<String> productNames = new ArrayList<>();
    ArrayList<Integer> productQuantities = new ArrayList<>();

    public DashboardFrame() {

        setTitle("Inventory Management - Analytics Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("Dashboard Analytics");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(new Color(25, 55, 100));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.WEST);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 5, 12, 12));
        cardsPanel.setOpaque(false);

        productsLabel = createCard(cardsPanel, "Total Products");
        suppliersLabel = createCard(cardsPanel, "Total Suppliers");
        billsLabel = createCard(cardsPanel, "Total Bills");
        salesLabel = createCard(cardsPanel, "Total Revenue");
        lowStockLabel = createCard(cardsPanel, "Low Stock");

        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        chartsPanel.setOpaque(false);

        JPanel monthlyPanel = new JPanel(new BorderLayout());
        monthlyPanel.setBackground(Color.WHITE);
        monthlyPanel.setBorder(
            BorderFactory.createTitledBorder("Monthly Sales")
        );

        JPanel productsPanel = new JPanel(new BorderLayout());
        productsPanel.setBackground(Color.WHITE);
        productsPanel.setBorder(
            BorderFactory.createTitledBorder("Top 5 Selling Products")
        );

        chartsPanel.add(monthlyPanel);
        chartsPanel.add(productsPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(chartsPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        loadDashboardData();

        monthlyPanel.add(
            new BarChartPanel(monthNames, monthlySales),
            BorderLayout.CENTER
        );

        ArrayList<Double> quantities = new ArrayList<>();
        for (Integer q : productQuantities) {
            quantities.add(q.doubleValue());
        }

        productsPanel.add(
            new BarChartPanel(productNames, quantities),
            BorderLayout.CENTER
        );

        setVisible(true);
    }

    private JLabel createCard(JPanel panel, String title) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(new Color(35, 75, 135));
        card.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 21));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        panel.add(card);

        return valueLabel;
    }

    private void loadDashboardData() {

        String sql = """
            SELECT
                (SELECT COUNT(*) FROM products),
                (SELECT COUNT(*) FROM suppliers),
                (SELECT COUNT(*) FROM sales),
                (SELECT COALESCE(SUM(total), 0) FROM sales),
                (SELECT COUNT(*) FROM products WHERE quantity <= 10)
        """;

        try (Connection con = DBconnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                productsLabel.setText(String.valueOf(rs.getInt(1)));
                suppliersLabel.setText(String.valueOf(rs.getInt(2)));
                billsLabel.setText(String.valueOf(rs.getInt(3)));
                salesLabel.setText(
                    String.format("Rs. %.0f", rs.getDouble(4))
                );
                lowStockLabel.setText(String.valueOf(rs.getInt(5)));
            }

            loadMonthlySales(con);
            loadTopProducts(con);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    private void loadMonthlySales(Connection con) throws SQLException {

        String sql = """
            SELECT DATE_FORMAT(bill_date, '%b %Y') AS month_name,
                   SUM(total) AS revenue
            FROM sales
            WHERE bill_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
            GROUP BY YEAR(bill_date), MONTH(bill_date), month_name
            ORDER BY YEAR(bill_date), MONTH(bill_date)
        """;

        try (PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                monthNames.add(rs.getString("month_name"));
                monthlySales.add(rs.getDouble("revenue"));
            }
        }
    }

    private void loadTopProducts(Connection con) throws SQLException {

        String sql = """
            SELECT p.product_name, SUM(si.quantity) AS sold
            FROM sale_items si
            JOIN products p ON si.product_id = p.product_id
            GROUP BY p.product_id, p.product_name
            ORDER BY sold DESC
            LIMIT 5
        """;

        try (PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                productNames.add(rs.getString("product_name"));
                productQuantities.add(rs.getInt("sold"));
            }
        }
    }

    class BarChartPanel extends JPanel {

        ArrayList<String> names;
        ArrayList<Double> values;

        BarChartPanel(ArrayList<String> names,
                      ArrayList<Double> values) {
            this.names = names;
            this.values = values;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            int left = 45;
            int bottom = height - 55;
            int top = 35;

            g2.setColor(Color.GRAY);
            g2.drawLine(left, top, left, bottom);
            g2.drawLine(left, bottom, width - 15, bottom);

            if (values.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("No sales data available", 50, 100);
                return;
            }

            double max = 0;
            for (double v : values) {
                if (v > max) max = v;
            }

            if (max == 0) max = 1;

            int count = values.size();
            int availableWidth = width - left - 25;
            int gap = 12;
            int barWidth = Math.max(
                10, (availableWidth - gap * count) / count
            );

            for (int i = 0; i < count; i++) {

                int barHeight = (int)(
                    (values.get(i) / max) * (bottom - top - 15)
                );

                int x = left + gap + i * (barWidth + gap);
                int y = bottom - barHeight;

                g2.setColor(new Color(45, 115, 200));
                g2.fillRoundRect(
                    x, y, barWidth, barHeight, 8, 8
                );

                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));

                String name = names.get(i);
                if (name.length() > 10) {
                    name = name.substring(0, 10);
                }

                g2.drawString(name, x, bottom + 18);
                g2.drawString(
                    String.format("%.0f", values.get(i)),
                    x, Math.max(top + 10, y - 5)
                );
            }
        }
    }
}
