
import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.*;

public class PrintBillFrame extends JFrame {

    private JTextField billIdField;
    private JTextArea billArea;

    public PrintBillFrame() {

        setTitle("Print Sales Bill");
        setSize(700, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(new Color(240, 244, 248));

        JLabel heading = new JLabel(
                "PRINT SALES BILL", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(650, 60));

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.setBackground(new Color(240, 244, 248));

        JLabel idLabel = new JLabel("Enter Bill ID:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 15));

        billIdField = new JTextField(12);
        billIdField.setFont(new Font("Arial", Font.PLAIN, 15));

        JButton searchButton = new JButton("View Bill");
        searchButton.addActionListener(e -> loadBill());

        searchPanel.add(idLabel);
        searchPanel.add(billIdField);
        searchPanel.add(searchButton);

        billArea = new JTextArea();
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setEditable(false);
        billArea.setText("Enter Bill ID and click View Bill.");

        JScrollPane scrollPane = new JScrollPane(billArea);

        JButton previewButton = new JButton("Print Preview");
        JButton printButton = new JButton("Print Bill");

        previewButton.addActionListener(e -> showPreview());
        printButton.addActionListener(e -> printBill());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 244, 248));
        buttonPanel.add(previewButton);
        buttonPanel.add(printButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(240, 244, 248));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    private void loadBill() {

        String input = billIdField.getText().trim();

        try {

            int billId = Integer.parseInt(input);

            if (billId <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Enter a valid Bill ID.");
                return;
            }

            String billSql =
                    "SELECT sale_id, bill_date, subtotal, gst, total "
                    + "FROM sales WHERE sale_id = ?";

            String itemsSql =
                    "SELECT p.product_name, si.quantity, "
                    + "si.price, si.amount "
                    + "FROM sale_items si "
                    + "JOIN products p ON si.product_id = p.product_id "
                    + "WHERE si.sale_id = ?";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(billSql)) {

                ps.setInt(1, billId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        billArea.setText("");
                        JOptionPane.showMessageDialog(
                                this, "Bill ID not found.");
                        return;
                    }

                    StringBuilder bill = new StringBuilder();

                    bill.append("       INVENTORY & BILLING SYSTEM\n");
                    bill.append("========================================\n");
                    bill.append("             SALES BILL\n");
                    bill.append("========================================\n");

                    bill.append("Bill ID : ")
                        .append(rs.getInt("sale_id")).append("\n");

                    bill.append("Date    : ")
                        .append(rs.getTimestamp("bill_date")).append("\n");

                    bill.append("----------------------------------------\n");

                    bill.append(String.format(
                            "%-15s %4s %8s %10s%n",
                            "Product", "Qty", "Price", "Amount"));

                    bill.append("----------------------------------------\n");

                    try (PreparedStatement itemPs =
                            con.prepareStatement(itemsSql)) {

                        itemPs.setInt(1, billId);

                        try (ResultSet items = itemPs.executeQuery()) {

                            while (items.next()) {

                                bill.append(String.format(
                                        "%-15s %4d %8.2f %10.2f%n",
                                        items.getString("product_name"),
                                        items.getInt("quantity"),
                                        items.getDouble("price"),
                                        items.getDouble("amount")));
                            }
                        }
                    }

                    bill.append("----------------------------------------\n");

                    bill.append(String.format(
                            "Subtotal : Rs. %.2f%n",
                            rs.getDouble("subtotal")));

                    bill.append(String.format(
                            "GST      : Rs. %.2f%n",
                            rs.getDouble("gst")));

                    bill.append(String.format(
                            "TOTAL    : Rs. %.2f%n",
                            rs.getDouble("total")));

                    bill.append("========================================\n");
                    bill.append("          THANK YOU!\n");
                    bill.append("========================================\n");

                    billArea.setText(bill.toString());
                    billArea.setCaretPosition(0);
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Please enter a valid numeric Bill ID.");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this, "Database Error: " + ex.getMessage());
        }
    }

    private void showPreview() {

        if (!billArea.getText().contains("SALES BILL")) {
            JOptionPane.showMessageDialog(
                    this, "Please load a bill first.");
            return;
        }

        JTextArea previewArea = new JTextArea(billArea.getText());
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        previewArea.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(previewArea),
                "Bill Print Preview",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void printBill() {

        if (!billArea.getText().contains("SALES BILL")) {
            JOptionPane.showMessageDialog(
                    this, "Please load a bill first.");
            return;
        }

        try {

            boolean printed = billArea.print();

            if (printed) {
                JOptionPane.showMessageDialog(
                        this, "Bill sent to printer successfully.");
            } else {
                JOptionPane.showMessageDialog(
                        this, "Printing cancelled.");
            }

        } catch (PrinterException ex) {

            JOptionPane.showMessageDialog(
                    this, "Printing Error: " + ex.getMessage());
        }
    }
}
