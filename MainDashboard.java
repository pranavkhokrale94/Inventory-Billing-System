
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

public class MainDashboard extends JFrame {

    private final Color BLUE = new Color(32, 42, 53);
    private final Color GREEN = new Color(21, 150, 107);
    private final Color LIGHT_BG = new Color(243, 245, 247);
    private final Color TEXT = new Color(40, 50, 60);

    JLabel productsValue, suppliersValue, billsValue;
    JLabel revenueValue, lowStockValue;

    ArrayList<String> monthNames = new ArrayList<>();
    ArrayList<Double> monthlySales = new ArrayList<>();
    ArrayList<String> productNames = new ArrayList<>();
    ArrayList<Integer> productQuantities = new ArrayList<>();
    ArrayList<Double> topProductValues = new ArrayList<>();

    DefaultTableModel recentModel;
    BarChartPanel monthlyChart;
    BarChartPanel topProductsChart;

    public MainDashboard() {

        setTitle("Inventory & Billing Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(225, 750));
        sidebar.setBackground(BLUE);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 12, 20, 12));

        JLabel logo = new JLabel(
            "<html><center>INVENTORY & BILLING<br>MANAGEMENT SYSTEM</center></html>"
        );
        logo.setFont(new Font("Arial", Font.BOLD, 16));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("ADMIN PANEL");
        subtitle.setForeground(new Color(210, 220, 225));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(35));

        String[] options = {
            "Dashboard",
            "Products",
            "Suppliers",
            "Customers",
            "Billing",
            "Sales Report",
            "Advanced Sales Analytics",
            "Low Stock Report",
            "Print Bill",
            "Change Password"
        };

        for (String option : options) {

            JButton button = new JButton(option);
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setForeground(Color.WHITE);
            button.setBackground(BLUE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setMaximumSize(new Dimension(210, 45));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    button.setBackground(GREEN);
                }

                public void mouseExited(MouseEvent e) {
                    button.setBackground(BLUE);
                }
            });

            button.addActionListener(e -> openModule(option));

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(7));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(180, 55, 55));
        logoutButton.setFocusPainted(false);
        logoutButton.setMaximumSize(new Dimension(210, 42));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        sidebar.add(logoutButton);

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(LIGHT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel("Dashboard Analytics");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(TEXT);

        JLabel welcome = new JLabel("Welcome, Admin");
        welcome.setFont(new Font("Arial", Font.PLAIN, 15));
        welcome.setForeground(GREEN);

        // REFRESH BUTTON
        JButton refreshButton = new JButton("Refresh Dashboard");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setBackground(GREEN);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> refreshDashboard());

        JPanel rightPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 15, 0)
        );
        rightPanel.setOpaque(false);
        rightPanel.add(refreshButton);
        rightPanel.add(welcome);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // STATISTICS CARDS
        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 12));
        cards.setOpaque(false);

        productsValue = createCard(cards, "Total Products");
        suppliersValue = createCard(cards, "Total Suppliers");
        billsValue = createCard(cards, "Total Bills");
        revenueValue = createCard(cards, "Total Revenue");
        lowStockValue = createCard(cards, "Low Stock");

        // CHARTS
        JPanel charts = new JPanel(new GridLayout(1, 2, 15, 15));
        charts.setOpaque(false);

        JPanel monthlyPanel = new JPanel(new BorderLayout());
        monthlyPanel.setBackground(Color.WHITE);
        monthlyPanel.setBorder(
            BorderFactory.createTitledBorder("Monthly Sales")
        );

        JPanel topProductsPanel = new JPanel(new BorderLayout());
        topProductsPanel.setBackground(Color.WHITE);
        topProductsPanel.setBorder(
            BorderFactory.createTitledBorder("Top 5 Selling Products")
        );

        charts.add(monthlyPanel);
        charts.add(topProductsPanel);

        // RECENT SALES TABLE
        String[] columns = {"Bill ID", "Date", "Total Amount"};

        recentModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable recentTable = new JTable(recentModel);
        recentTable.setRowHeight(25);
        recentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        recentTable.setBackground(Color.WHITE);
        recentTable.setForeground(TEXT);

        recentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        recentTable.getTableHeader().setBackground(
            new Color(230, 240, 235)
        );

        JPanel recentPanel = new JPanel(new BorderLayout());
        recentPanel.setBackground(Color.WHITE);
        recentPanel.setBorder(
            BorderFactory.createTitledBorder("Recent 5 Bills")
        );

        recentPanel.add(new JScrollPane(recentTable));

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(charts, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout());
        lower.setOpaque(false);
        lower.add(recentPanel, BorderLayout.CENTER);
        lower.setPreferredSize(new Dimension(100, 155));

        JPanel dashboardBody = new JPanel(new BorderLayout(15, 15));
        dashboardBody.setOpaque(false);
        dashboardBody.add(center, BorderLayout.CENTER);
        dashboardBody.add(lower, BorderLayout.SOUTH);

        content.add(topPanel, BorderLayout.NORTH);
        content.add(dashboardBody, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // INITIAL DATA LOAD
        loadDashboardData();

        monthlyChart = new BarChartPanel(
            monthNames, monthlySales, true
        );

        updateTopProductValues();

        topProductsChart = new BarChartPanel(
            productNames, topProductValues, false
        );

        monthlyPanel.add(monthlyChart, BorderLayout.CENTER);
        topProductsPanel.add(topProductsChart, BorderLayout.CENTER);

        loadRecentSales();

        setVisible(true);
    }

    // UPDATE TOP PRODUCT CHART VALUES
    private void updateTopProductValues() {

        topProductValues.clear();

        for (int quantity : productQuantities) {
            topProductValues.add((double) quantity);
        }
    }

    // REFRESH DASHBOARD
    private void refreshDashboard() {

        monthNames.clear();
        monthlySales.clear();
        productNames.clear();
        productQuantities.clear();
        topProductValues.clear();

        recentModel.setRowCount(0);

        loadDashboardData();
        updateTopProductValues();
        loadRecentSales();

        monthlyChart.repaint();
        topProductsChart.repaint();

        revalidate();
        repaint();

        JOptionPane.showMessageDialog(
            this,
            "Dashboard Updated Successfully!"
        );
    }

    // STATISTICS CARDS
    private JLabel createCard(JPanel panel, String title) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(GREEN);
        card.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel valueLabel = new JLabel("0", SwingConstants.CENTER);
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 19));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        panel.add(card);

        return valueLabel;
    }

    // LOAD DASHBOARD STATISTICS
    private void loadDashboardData() {

        String sql = """
            SELECT
                (SELECT COUNT(*) FROM products),
                (SELECT COUNT(*) FROM suppliers),
                (SELECT COUNT(*) FROM sales),
                (SELECT COALESCE(SUM(total), 0) FROM sales),
                (SELECT COUNT(*) FROM products WHERE quantity <= 10)
            """;

        try (
            Connection con = DBconnection.getConnection();
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            if (rs.next()) {

                productsValue.setText(String.valueOf(rs.getInt(1)));
                suppliersValue.setText(String.valueOf(rs.getInt(2)));
                billsValue.setText(String.valueOf(rs.getInt(3)));

                revenueValue.setText(
                    String.format("Rs. %.0f", rs.getDouble(4))
                );

                lowStockValue.setText(String.valueOf(rs.getInt(5)));
            }

            loadMonthlySales(con);
            loadTopProducts(con);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Dashboard Database Error: " + e.getMessage()
            );
        }
    }

    // MONTHLY SALES
    private void loadMonthlySales(Connection con) throws SQLException {

        String sql = """
            SELECT DATE_FORMAT(bill_date, '%b %Y') AS month_name,
                   SUM(total) AS revenue
            FROM sales
            WHERE bill_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
            GROUP BY YEAR(bill_date), MONTH(bill_date), month_name
            ORDER BY YEAR(bill_date), MONTH(bill_date)
            """;

        try (
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            while (rs.next()) {
                monthNames.add(rs.getString("month_name"));
                monthlySales.add(rs.getDouble("revenue"));
            }
        }
    }

    // TOP 5 SELLING PRODUCTS
    private void loadTopProducts(Connection con) throws SQLException {

        String sql = """
            SELECT p.product_name, SUM(si.quantity) AS sold
            FROM sale_items si
            JOIN products p ON si.product_id = p.product_id
            GROUP BY p.product_id, p.product_name
            ORDER BY sold DESC, p.product_name ASC
            LIMIT 5
            """;

        try (
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            while (rs.next()) {
                productNames.add(rs.getString("product_name"));
                productQuantities.add(rs.getInt("sold"));
            }
        }
    }

    // RECENT SALES
    private void loadRecentSales() {

        String sql = """
            SELECT sale_id, bill_date, total
            FROM sales
            ORDER BY sale_id DESC
            LIMIT 5
            """;

        try (
            Connection con = DBconnection.getConnection();
            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            SimpleDateFormat sdf =
                new SimpleDateFormat("dd-MM-yyyy");

            while (rs.next()) {

                recentModel.addRow(new Object[] {
                    rs.getInt("sale_id"),
                    sdf.format(rs.getTimestamp("bill_date")),
                    String.format("Rs. %.2f", rs.getDouble("total"))
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Recent Sales Error: " + e.getMessage()
            );
        }
    }

    // BAR CHART
    class BarChartPanel extends JPanel {

        ArrayList<String> names;
        ArrayList<Double> values;
        boolean showCurrency;

        BarChartPanel(
            ArrayList<String> names,
            ArrayList<Double> values,
            boolean showCurrency
        ) {
            this.names = names;
            this.values = values;
            this.showCurrency = showCurrency;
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
            int bottom = height - 45;
            int top = 30;

            g2.setColor(Color.GRAY);
            g2.drawLine(left, top, left, bottom);
            g2.drawLine(left, bottom, width - 15, bottom);

            if (values.isEmpty()) {

                g2.setColor(Color.GRAY);
                g2.drawString("No sales data available", 55, 100);
                return;
            }

            double max = 0;

            for (double value : values) {
                max = Math.max(max, value);
            }

            if (max <= 0) {
                max = 1;
            }

            int gap = 12;
            int availableWidth = width - left - 25;

            int barWidth = Math.max(
                8,
                (availableWidth - gap * values.size()) / values.size()
            );

            for (int i = 0; i < values.size(); i++) {

                int barHeight = (int) (
                    values.get(i) / max * (bottom - top - 15)
                );

                int x = left + gap + i * (barWidth + gap);
                int y = bottom - barHeight;

                g2.setColor(GREEN);

                g2.fillRoundRect(
                    x, y, barWidth, barHeight, 8, 8
                );

                g2.setColor(TEXT);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));

                String name = names.get(i);

                if (name.length() > 10) {
                    name = name.substring(0, 10);
                }

                g2.drawString(name, x, bottom + 17);

                String amount = showCurrency
                    ? String.format("%.0f", values.get(i))
                    : String.valueOf(values.get(i).intValue());

                g2.drawString(
                    amount,
                    x,
                    Math.max(top + 10, y - 5)
                );
            }
        }
    }

    // OPEN MODULES
    private void openModule(String option) {

        switch (option) {

            case "Dashboard":
                refreshDashboard();
                break;

            case "Products":
                new ProductFrame();
                break;

            case "Suppliers":
                new SupplierFrame();
                break;

            case "Customers":
                new CustomerFrame();
                break;

            case "Billing":
                new BillingFrame();
                break;

            case "Sales Report":
                new SalesReportFrame();
                break;

            case "Advanced Sales Analytics":
                new AdvancedSalesFrame();
                break;

            case "Low Stock Report":
                new LowStockReportFrame();
                break;

            case "Print Bill":
                new PrintBillFrame();
                break;

            case "Change Password":
                new ChangePasswordFrame();
                break;
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
