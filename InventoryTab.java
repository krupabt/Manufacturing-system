import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class InventoryTab extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtQtyChange;
    private JTextArea txtNote;
    private LogsTab logsTab;
    private String userRole; // ✅ Added user role (Admin / Manager)

    public InventoryTab(LogsTab logsTab, String userRole) {
        this.logsTab = logsTab;
        this.userRole = userRole; // ✅ Store who is logged in
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // ----- Title -----
        JLabel lblTitle = new JLabel("Inventory");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(33, 64, 154));
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // ----- Table -----
        model = new DefaultTableModel(new String[]{"Product ID", "Product Name", "Stock"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ----- Controls -----
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtQtyChange = new JTextField(10);
        txtNote = new JTextArea(2, 15);
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);

        gbc.gridx = 0;
        gbc.gridy = 0;
        controlPanel.add(new JLabel("Qty Change:"), gbc);
        gbc.gridx = 1;
        controlPanel.add(txtQtyChange, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        controlPanel.add(new JLabel("Note:"), gbc);
        gbc.gridx = 1;
        controlPanel.add(new JScrollPane(txtNote), gbc);

        JButton btnIncrease = createStyledButton("⬆ Increase", new Color(46, 204, 113));
        JButton btnDecrease = createStyledButton("⬇ Decrease", new Color(231, 76, 60));
        JButton btnRefresh = createStyledButton("⟳ Refresh", new Color(52, 152, 219)); // ✅ New Refresh button

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel();
        btnPanel.add(btnIncrease);
        btnPanel.add(btnDecrease);
        btnPanel.add(btnRefresh); // ✅ Add refresh button to panel
        controlPanel.add(btnPanel, gbc);

        add(controlPanel, BorderLayout.SOUTH);

        // Load existing products
        loadInventory();

        // Button actions
        btnIncrease.addActionListener(e -> updateStock(true));
        btnDecrease.addActionListener(e -> updateStock(false));
        btnRefresh.addActionListener(e -> loadInventory()); // ✅ Refresh inventory
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(120, 35));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadInventory() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, quantity FROM products")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading inventory: " + e.getMessage());
        }
    }

    private void updateStock(boolean increase) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        String productName = model.getValueAt(row, 1).toString();
        String qtyText = txtQtyChange.getText().trim();

        if (qtyText.isEmpty() || !qtyText.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity!");
            return;
        }

        int qtyChange = Integer.parseInt(qtyText);
        if (!increase) qtyChange = -qtyChange;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Get current stock
            int currentStock = 0;
            PreparedStatement psGet = conn.prepareStatement("SELECT quantity FROM products WHERE id = ?");
            psGet.setInt(1, productId);
            ResultSet rs = psGet.executeQuery();
            if (rs.next()) currentStock = rs.getInt("quantity");

            int newStock = currentStock + qtyChange;
            if (newStock < 0) newStock = 0;

            // Update products table
            PreparedStatement psUpdate = conn.prepareStatement(
                    "UPDATE products SET quantity = ? WHERE id = ?");
            psUpdate.setInt(1, newStock);
            psUpdate.setInt(2, productId);
            psUpdate.executeUpdate();

            // Insert full stock value in inventory
            PreparedStatement psInsert = conn.prepareStatement(
                    "INSERT INTO inventory (product_id, product_name, stock) VALUES (?, ?, ?)");
            psInsert.setInt(1, productId);
            psInsert.setString(2, productName);
            psInsert.setInt(3, newStock);
            psInsert.executeUpdate();

            conn.commit();

            JOptionPane.showMessageDialog(this, "Stock updated successfully!");

            // ✅ Log the change
            logsTab.addLog(userRole,
                    (increase ? "Increased" : "Decreased") +
                            " stock for " + productName +
                            " to " + newStock);

            loadInventory();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
}
