
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AdvancedSalesFrame extends JFrame {

    JLabel dailyLabel, weeklyLabel, monthlyLabel;
    JLabel yearlyLabel, previousMonthLabel, comparisonLabel;

    public AdvancedSalesFrame() {

        setTitle("Advanced Sales Analytics");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel("Advanced Sales Analytics");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        add(heading, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        dailyLabel = createCard(mainPanel, "Today's Sales");
        weeklyLabel = createCard(mainPanel, "This Week's Sales");
        monthlyLabel = createCard(mainPanel, "This Month's Sales");
        yearlyLabel = createCard(mainPanel, "This Year's Sales");
        previousMonthLabel = createCard(mainPanel, "Previous Month's Sales");
        comparisonLabel = createCard(mainPanel, "Monthly Comparison");

        JButton refreshButton = new JButton("Refresh Analytics");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.addActionListener(e -> loadAnalytics());

        JPanel bottom = new JPanel();
        bottom.add(refreshButton);

        add(mainPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadAnalytics();
        setVisible(true);
    }

    private JLabel createCard(JPanel panel, String title) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(new Color(32, 42, 53));
        card.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel valueLabel = new JLabel("₹ 0.00");
        valueLabel.setForeground(new Color(21, 200, 140));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 23));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        panel.add(card);
        return valueLabel;
    }

    private double getSales(String sql) {

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return 0;
    }

    private void loadAnalytics() {

        double daily = getSales(
            "SELECT COALESCE(SUM(total),0) FROM sales " +
            "WHERE DATE(bill_date)=CURDATE()"
        );

        double weekly = getSales(
            "SELECT COALESCE(SUM(total),0) FROM sales " +
            "WHERE bill_date >= CURDATE() - INTERVAL WEEKDAY(CURDATE()) DAY " +
            "AND bill_date < CURDATE() + INTERVAL 1 DAY"
        );

        double monthly = getSales(
            "SELECT COALESCE(SUM(total),0) FROM sales " +
            "WHERE YEAR(bill_date)=YEAR(CURDATE()) " +
            "AND MONTH(bill_date)=MONTH(CURDATE())"
        );

        double yearly = getSales(
            "SELECT COALESCE(SUM(total),0) FROM sales " +
            "WHERE YEAR(bill_date)=YEAR(CURDATE())"
        );

        double previousMonth = getSales(
            "SELECT COALESCE(SUM(total),0) FROM sales " +
            "WHERE bill_date >= DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH,'%Y-%m-01') " +
            "AND bill_date < DATE_FORMAT(CURDATE(),'%Y-%m-01')"
        );

        dailyLabel.setText(String.format("₹ %.2f", daily));
        weeklyLabel.setText(String.format("₹ %.2f", weekly));
        monthlyLabel.setText(String.format("₹ %.2f", monthly));
        yearlyLabel.setText(String.format("₹ %.2f", yearly));
        previousMonthLabel.setText(String.format("₹ %.2f", previousMonth));

        if (previousMonth > 0) {

            double percentage =
                ((monthly - previousMonth) / previousMonth) * 100;

            comparisonLabel.setText(
                String.format("%.2f%% %s",
                    Math.abs(percentage),
                    percentage >= 0 ? "Increase" : "Decrease")
            );

        } else {
            comparisonLabel.setText(
                monthly > 0 ? "New Sales" : "No Sales"
            );
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdvancedSalesFrame());
    }
}
