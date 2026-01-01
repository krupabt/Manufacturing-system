import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CategoriesTab extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtCategory;
    private LogsTab logsTab;

    public CategoriesTab(LogsTab logsTab) {
        this.logsTab = logsTab;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel("Categories");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(33, 64, 154));
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Category Name"}, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(245, 245, 245));
        txtCategory = new JTextField(15);
        JButton btnAdd = createButton("➕ Add", new Color(46, 204, 113));
        JButton btnUpdate = createButton("✏️ Update", new Color(52, 152, 219));
        JButton btnDelete = createButton("🗑 Delete", new Color(231, 76, 60));
        JButton btnLoad = createButton("🔄 Refresh", new Color(108, 117, 125));

        formPanel.add(new JLabel("Category:"));
        formPanel.add(txtCategory);
        formPanel.add(btnAdd);
        formPanel.add(btnUpdate);
        formPanel.add(btnDelete);
        formPanel.add(btnLoad);
        add(formPanel, BorderLayout.SOUTH);

        // --- Button Actions ---
        btnAdd.addActionListener(e -> addCategory());
        btnDelete.addActionListener(e -> deleteCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnLoad.addActionListener(e -> loadCategories());

        // Load on start
        loadCategories();
    }

    private void addCategory() {
        String cat = txtCategory.getText().trim();
        if (cat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter category");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO categories(name) VALUES(?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, cat);
            ps.executeUpdate();
            logsTab.addLog("Admin", "Added Category: " + cat);
            JOptionPane.showMessageDialog(this, "Category added!");
            txtCategory.setText("");
            loadCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateCategory() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to update");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        String newName = txtCategory.getText().trim();
        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter new category name");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE categories SET name=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newName);
            ps.setInt(2, id);
            ps.executeUpdate();
            logsTab.addLog("Admin", "Updated Category ID " + id + " to " + newName);
            JOptionPane.showMessageDialog(this, "Category updated!");
            loadCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteCategory() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete");
            return;
        }
        int id = (int) model.getValueAt(row, 0);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM categories WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            logsTab.addLog("Admin", "Deleted Category ID: " + id);
            JOptionPane.showMessageDialog(this, "Category deleted!");
            loadCategories();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadCategories() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM categories";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("id"), rs.getString("name")});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(120, 30));
        btn.setFocusPainted(false);
        return btn;
    }
}
