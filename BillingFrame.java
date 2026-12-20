
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class BillingFrame extends JFrame {

    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;

    private JComboBox<CustomerItem> customerCombo;
    private Map<Integer, Integer> cart = new LinkedHashMap<>();

    public BillingFrame() {

        setTitle("Billing Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );
        mainPanel.setBackground(new Color(240, 244, 248));

        // HEADING
        JLabel heading = new JLabel(
            "BILLING MANAGEMENT",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 60, 100));
        heading.setPreferredSize(new Dimension(800, 60));

        // CUSTOMER SELECTION
        JPanel customerPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        customerPanel.setBackground(new Color(240, 244, 248));

        JLabel customerLabel = new JLabel("Select Customer:");
        customerLabel.setFont(new Font("Arial", Font.BOLD, 14));

        customerCombo = new JComboBox<>();
        customerCombo.setPreferredSize(new Dimension(250, 32));

        JButton addCustomerButton = new JButton("Add New Customer");

        addCustomerButton.addActionListener(e -> addNewCustomer());

        customerPanel.add(customerLabel);
        customerPanel.add(customerCombo);
        customerPanel.add(addCustomerButton);

        loadCustomers();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 244, 248));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(customerPanel, BorderLayout.CENTER);

        // CART TABLE
        cartModel = new DefaultTableModel(
            new String[]{
                "Product ID", "Product", "Quantity", "Price", "Amount"
            }, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(cartTable);

        // BUTTONS
        JPanel inputPanel = new JPanel(
            new GridLayout(1, 4, 10, 10)
        );

        inputPanel.setBackground(new Color(240, 244, 248));

        JButton addButton = new JButton("Add Product");
        JButton removeButton = new JButton("Remove Product");
        JButton billButton = new JButton("Confirm Bill");
        JButton viewButton = new JButton("View Existing Bill");

        JButton[] buttons = {
            addButton, removeButton, billButton, viewButton
        };

        for (JButton button : buttons) {

            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBackground(new Color(40, 90, 140));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            inputPanel.add(button);
        }

        // TOTAL
        totalLabel = new JLabel(
            "Subtotal: Rs. 0.00 | GST: Rs. 0.00 | Total: Rs. 0.00"
        );

        totalLabel.setFont(new Font("Arial", Font.BOLD, 17));

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeFromCart());
        billButton.addActionListener(e -> confirmBill());
        viewButton.addActionListener(e -> viewExistingBill());

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(new Color(240, 244, 248));

        bottomPanel.add(totalLabel, BorderLayout.NORTH);
        bottomPanel.add(inputPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }

    // CUSTOMER ITEM
    class CustomerItem {

        int id;
        String name;

        CustomerItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public String toString() {
            return name;
        }
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        customerCombo.removeAllItems();

        customerCombo.addItem(
            new CustomerItem(0, "Walk-in Customer")
        );

        String sql =
            "SELECT customer_id, customer_name FROM customers ORDER BY customer_name";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                customerCombo.addItem(
                    new CustomerItem(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name")
                    )
                );
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ADD NEW CUSTOMER
    private void addNewCustomer() {

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField addressField = new JTextField();

        Object[] fields = {
            "Customer Name:", nameField,
            "Phone:", phoneField,
            "Email:", emailField,
            "Address:", addressField
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Add New Customer",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Customer Name and Phone are required."
            );

            return;
        }

        String sql = """
            INSERT INTO customers
            (customer_name, phone, email, address)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, address);

            ps.executeUpdate();

            loadCustomers();

            for (int i = 0; i < customerCombo.getItemCount(); i++) {

                CustomerItem item = customerCombo.getItemAt(i);

                if (item.name.equals(name)) {
                    customerCombo.setSelectedIndex(i);
                    break;
                }
            }

            JOptionPane.showMessageDialog(
                this,
                "Customer Added Successfully!"
            );

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ADD PRODUCT TO CART
    private void addToCart() {

        JTextField idField = new JTextField();
        JTextField qtyField = new JTextField();

        Object[] fields = {
            "Product ID:", idField,
            "Quantity:", qtyField
        };

        int result = JOptionPane.showConfirmDialog(
            this,
            fields,
            "Add Product To Bill",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        try {

            int id = Integer.parseInt(idField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());

            if (id <= 0 || qty <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter valid ID and quantity."
                );

                return;
            }

            String sql =
                "SELECT product_name, price, quantity FROM products WHERE product_id = ?";

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Product ID not found."
                        );

                        return;
                    }

                    int alreadyAdded = cart.getOrDefault(id, 0);
                    int newQuantity = alreadyAdded + qty;

                    if (newQuantity > rs.getInt("quantity")) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Insufficient stock. Available: "
                            + rs.getInt("quantity")
                        );

                        return;
                    }

                    cart.put(id, newQuantity);
                }
            }

            refreshCart();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Enter valid numeric values."
            );

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // REFRESH CART
    private void refreshCart() {

        cartModel.setRowCount(0);

        double subtotal = 0;

        try (Connection con = DBconnection.getConnection()) {

            for (Map.Entry<Integer, Integer> item : cart.entrySet()) {

                String sql =
                    "SELECT product_name, price FROM products WHERE product_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, item.getKey());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            double price = rs.getDouble("price");
                            int qty = item.getValue();
                            double amount = price * qty;

                            subtotal += amount;

                            cartModel.addRow(new Object[]{
                                item.getKey(),
                                rs.getString("product_name"),
                                qty,
                                price,
                                amount
                            });
                        }
                    }
                }
            }

            double gst = 0.0;
            double total = subtotal + gst;

            totalLabel.setText(String.format(
                "Subtotal: Rs. %.2f | GST: Rs. %.2f | Total: Rs. %.2f",
                subtotal, gst, total
            ));

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // REMOVE PRODUCT
    private void removeFromCart() {

        int row = cartTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Select a product from the cart."
            );

            return;
        }

        int productId = (int) cartModel.getValueAt(row, 0);

        cart.remove(productId);

        refreshCart();
    }

    // CONFIRM BILL
    private void confirmBill() {

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please add products first."
            );

            return;
        }

        CustomerItem selectedCustomer =
            (CustomerItem) customerCombo.getSelectedItem();

        int customerId = selectedCustomer == null
            ? 0
            : selectedCustomer.id;

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Customer: "
            + (selectedCustomer == null
                ? "Walk-in Customer"
                : selectedCustomer.name)
            + "\nConfirm this bill?",
            "Confirm Bill",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBconnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                double subtotal = 0;

                String productSql =
                    "SELECT product_name, price, quantity "
                    + "FROM products WHERE product_id = ? FOR UPDATE";

                for (Map.Entry<Integer, Integer> item : cart.entrySet()) {

                    try (PreparedStatement ps =
                         con.prepareStatement(productSql)) {

                        ps.setInt(1, item.getKey());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                    "Product not found: " + item.getKey()
                                );
                            }

                            int available = rs.getInt("quantity");

                            if (item.getValue() > available) {
                                throw new SQLException(
                                    "Insufficient stock for "
                                    + rs.getString("product_name")
                                    + ". Available: " + available
                                );
                            }

                            subtotal += rs.getDouble("price")
                                * item.getValue();
                        }
                    }
                }

                double gst = 0.0;
                double total = subtotal + gst;

                // INSERT BILL WITH CUSTOMER ID
                String billSql = """
                    INSERT INTO sales
                    (customer_id, subtotal, gst, total)
                    VALUES (?, ?, ?, ?)
                """;

                int saleId;

                try (PreparedStatement ps = con.prepareStatement(
                    billSql,
                    Statement.RETURN_GENERATED_KEYS
                )) {

                    if (customerId == 0) {
                        ps.setNull(1, Types.INTEGER);
                    } else {
                        ps.setInt(1, customerId);
                    }

                    ps.setDouble(2, subtotal);
                    ps.setDouble(3, gst);
                    ps.setDouble(4, total);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException("Bill ID not generated.");
                        }

                        saleId = rs.getInt(1);
                    }
                }

                String itemSql = """
                    INSERT INTO sale_items
                    (sale_id, product_id, quantity, price, amount)
                    VALUES (?, ?, ?, ?, ?)
                """;

                String stockSql =
                    "UPDATE products SET quantity = quantity - ? "
                    + "WHERE product_id = ? AND quantity >= ?";

                for (Map.Entry<Integer, Integer> item : cart.entrySet()) {

                    int productId = item.getKey();
                    int quantity = item.getValue();

                    double price;

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT price FROM products WHERE product_id = ?"
                    )) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException("Product not found.");
                            }

                            price = rs.getDouble("price");
                        }
                    }

                    double amount = price * quantity;

                    try (PreparedStatement ps =
                         con.prepareStatement(itemSql)) {

                        ps.setInt(1, saleId);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);
                        ps.setDouble(4, price);
                        ps.setDouble(5, amount);

                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps =
                         con.prepareStatement(stockSql)) {

                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                "Stock update failed for ID: " + productId
                            );
                        }
                    }
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "Bill Created Successfully!\n"
                    + "Bill ID: " + saleId
                    + "\nCustomer: "
                    + (selectedCustomer == null
                        ? "Walk-in Customer"
                        : selectedCustomer.name)
                    + "\nSubtotal: Rs. " + String.format("%.2f", subtotal)
                    + "\nGST: Rs. " + String.format("%.2f", gst)
                    + "\nTotal: Rs. " + String.format("%.2f", total)
                    + "\nStock Updated Successfully!"
                );

                cart.clear();
                refreshCart();

            } catch (Exception ex) {

                con.rollback();

                JOptionPane.showMessageDialog(
                    this,
                    "Bill Failed. No changes were saved.\n"
                    + ex.getMessage()
                );
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // VIEW EXISTING BILL
    private void viewExistingBill() {

        String input = JOptionPane.showInputDialog(
            this,
            "Enter Bill ID:"
        );

        if (input == null) return;

        try {

            int billId = Integer.parseInt(input.trim());

            if (billId <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid Bill ID."
                );

                return;
            }

            String billSql = """
                SELECT s.sale_id, s.bill_date, s.subtotal,
                       s.gst, s.total,
                       COALESCE(c.customer_name, 'Walk-in Customer') AS customer_name
                FROM sales s
                LEFT JOIN customers c ON s.customer_id = c.customer_id
                WHERE s.sale_id = ?
            """;

            String itemsSql = """
                SELECT p.product_name, si.quantity, si.price, si.amount
                FROM sale_items si
                JOIN products p ON si.product_id = p.product_id
                WHERE si.sale_id = ?
            """;

            try (Connection con = DBconnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(billSql)) {

                ps.setInt(1, billId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Bill ID not found."
                        );

                        return;
                    }

                    StringBuilder bill = new StringBuilder();

                    bill.append("========== SALES BILL ==========\n");
                    bill.append("Bill ID: ")
                        .append(rs.getInt("sale_id")).append("\n");

                    bill.append("Date: ")
                        .append(rs.getTimestamp("bill_date")).append("\n");

                    bill.append("Customer: ")
                        .append(rs.getString("customer_name")).append("\n");

                    bill.append("--------------------------------\n");

                    try (PreparedStatement itemPs =
                         con.prepareStatement(itemsSql)) {

                        itemPs.setInt(1, billId);

                        try (ResultSet items = itemPs.executeQuery()) {

                            while (items.next()) {

                                bill.append(items.getString("product_name"))
                                    .append(" | Qty: ")
                                    .append(items.getInt("quantity"))
                                    .append(" | Price: Rs. ")
                                    .append(items.getDouble("price"))
                                    .append(" | Amount: Rs. ")
                                    .append(items.getDouble("amount"))
                                    .append("\n");
                            }
                        }
                    }

                    bill.append("--------------------------------\n");

                    bill.append("Subtotal: Rs. ")
                        .append(rs.getDouble("subtotal")).append("\n");

                    bill.append("GST: Rs. ")
                        .append(rs.getDouble("gst")).append("\n");

                    bill.append("TOTAL: Rs. ")
                        .append(rs.getDouble("total")).append("\n");

                    bill.append("================================");

                    JTextArea area = new JTextArea(bill.toString());

                    area.setFont(
                        new Font("Monospaced", Font.PLAIN, 14)
                    );

                    area.setEditable(false);

                    JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(area),
                        "Bill Details",
                        JOptionPane.PLAIN_MESSAGE
                    );
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Enter a valid Bill ID."
            );

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // DATABASE ERROR
    private void showError(SQLException ex) {

        JOptionPane.showMessageDialog(
            this,
            "Database Error: " + ex.getMessage()
        );
    }
}
