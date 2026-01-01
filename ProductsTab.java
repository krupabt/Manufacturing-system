import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class ProductsTab extends JPanel {
    private JTextField txtName, txtPrice, txtQuantity;
    private JTextArea txtDescription;
    private JComboBox<String> cmbCategory;
    private DefaultTableModel model;
    private JTable table;
    private LogsTab logsTab;
    private String userRole; // 👈 NEW — to identify Admin/Manager

    // Constructor now takes userRole
    public ProductsTab(LogsTab logsTab, String userRole) {
        this.logsTab = logsTab;
        this.userRole = userRole;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel("Products");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(33, 64, 154));
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        // ----- Form -----
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(15);
        txtDescription = new JTextArea(3,15);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtPrice = new JTextField(15);
        txtQuantity = new JTextField(15);
        cmbCategory = new JComboBox<>(new String[]{"Electronics", "Furniture", "Raw Material"});

        gbc.gridx=0; gbc.gridy=0; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx=1; formPanel.add(txtName, gbc);
        gbc.gridx=0; gbc.gridy=1; formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx=1; formPanel.add(new JScrollPane(txtDescription), gbc);
        gbc.gridx=0; gbc.gridy=2; formPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx=1; formPanel.add(txtPrice, gbc);
        gbc.gridx=0; gbc.gridy=3; formPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx=1; formPanel.add(txtQuantity, gbc);
        gbc.gridx=0; gbc.gridy=4; formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx=1; formPanel.add(cmbCategory, gbc);

        // ----- Table -----
        model = new DefaultTableModel(new String[]{"ID", "Name", "Description", "Price", "Qty", "Category"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));

        // ----- Buttons -----
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(245,245,245));
        JButton btnAdd = createStyledButton("➕ Add", new Color(46,204,113));
        JButton btnUpdate = createStyledButton("✏️ Update", new Color(52,152,219));
        JButton btnDelete = createStyledButton("🗑 Delete", new Color(231,76,60));
        JButton btnRefresh = createStyledButton("🔄 Refresh", new Color(108,117,125));
        buttonPanel.add(btnAdd); buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete); buttonPanel.add(btnRefresh);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, scrollPane);
        splitPane.setDividerLocation(320);
        splitPane.setResizeWeight(0.3);
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadProducts();

        // ----- Actions -----
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnRefresh.addActionListener(e -> loadProducts());
    }

    // Create Styled Button
    private JButton createStyledButton(String text, Color color){
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI",Font.BOLD,14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(120,35));
        button.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ----- BACKEND FUNCTIONS -----

    private void loadProducts() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getString("category")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + ex.getMessage());
        }
    }

    private void addProduct() {
        String name = txtName.getText();
        String desc = txtDescription.getText();
        String price = txtPrice.getText();
        String qty = txtQuantity.getText();
        String category = (String)cmbCategory.getSelectedItem();

        if (name.isEmpty() || price.isEmpty() || qty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all required fields!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO products (name, description, price, quantity, category) VALUES (?,?,?,?,?)")) {
            ps.setString(1, name);
            ps.setString(2, desc);
            ps.setDouble(3, Double.parseDouble(price));
            ps.setInt(4, Integer.parseInt(qty));
            ps.setString(5, category);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product added successfully!");
            logsTab.addLog(userRole, userRole + " added product: " + name); // 👈 FIXED
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = txtName.getText();
        String desc = txtDescription.getText();
        String price = txtPrice.getText();
        String qty = txtQuantity.getText();
        String category = (String) cmbCategory.getSelectedItem();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE products SET name=?, description=?, price=?, quantity=?, category=? WHERE id=?")) {
            ps.setString(1, name);
            ps.setString(2, desc);
            ps.setDouble(3, Double.parseDouble(price));
            ps.setInt(4, Integer.parseInt(qty));
            ps.setString(5, category);
            ps.setInt(6, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product updated successfully!");
            logsTab.addLog(userRole, userRole + " updated product: " + name); // 👈 FIXED
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to delete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = model.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Delete " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            logsTab.addLog(userRole, userRole + " deleted product: " + name); // 👈 FIXED
            loadProducts();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
        }
    }
}
