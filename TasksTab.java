import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class TasksTab extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtTask, txtAssign, txtStart, txtEnd;
    private JComboBox<String> cmbStatus;
    private LogsTab logsTab;
    private String currentUserRole; // 🔹 To store who is logged in (Admin / Manager)

    // Constructor now takes currentUserRole
    public TasksTab(LogsTab logsTab, String currentUserRole) {
        this.logsTab = logsTab;
        this.currentUserRole = currentUserRole;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel(" Task Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(33, 64, 154));
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        txtTask = new JTextField(12);
        txtAssign = new JTextField(12);
        txtStart = new JTextField(10);
        txtEnd = new JTextField(10);
        cmbStatus = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Task:"), gbc);
        gbc.gridx = 1; formPanel.add(txtTask, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Assign To:"), gbc);
        gbc.gridx = 1; formPanel.add(txtAssign, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; formPanel.add(cmbStatus, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; formPanel.add(txtStart, gbc);
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; formPanel.add(txtEnd, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        JButton btnAdd = createStyledButton("➕ Add", new Color(46, 204, 113));
        JButton btnUpdate = createStyledButton("✏️ Update", new Color(52, 152, 219));
        JButton btnDelete = createStyledButton("🗑 Delete", new Color(231, 76, 60));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        add(formPanel, BorderLayout.WEST);

        model = new DefaultTableModel(new String[]{"ID", "Task", "Assigned To", "Status", "Start Date", "End Date"}, 0);
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(33, 64, 154));
        header.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadTasks();

        btnAdd.addActionListener(e -> addTask());
        btnUpdate.addActionListener(e -> updateTask());
        btnDelete.addActionListener(e -> deleteTask());
    }

    private void loadTasks() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM tasks")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("task_name"),
                        rs.getString("assigned_to"),
                        rs.getString("status"),
                        rs.getString("start_date"),
                        rs.getString("end_date")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + e.getMessage());
        }
    }

    private void addTask() {
        if (txtTask.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task name cannot be empty!");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO tasks (task_name, assigned_to, status, start_date, end_date) VALUES (?, ?, ?, ?, ?)")) {

            ps.setString(1, txtTask.getText());
            ps.setString(2, txtAssign.getText());
            ps.setString(3, cmbStatus.getSelectedItem().toString());
            ps.setString(4, txtStart.getText());
            ps.setString(5, txtEnd.getText());
            ps.executeUpdate();

            logsTab.addLog(currentUserRole, "Added Task: " + txtTask.getText()); // 🔹 changed
            JOptionPane.showMessageDialog(this, "Task added successfully!");
            loadTasks();
            clearForm();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding task: " + e.getMessage());
        }
    }

    private void updateTask() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to update!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE tasks SET task_name=?, assigned_to=?, status=?, start_date=?, end_date=? WHERE id=?")) {

            ps.setString(1, txtTask.getText());
            ps.setString(2, txtAssign.getText());
            ps.setString(3, cmbStatus.getSelectedItem().toString());
            ps.setString(4, txtStart.getText());
            ps.setString(5, txtEnd.getText());
            ps.setInt(6, id);
            ps.executeUpdate();

            logsTab.addLog(currentUserRole, "Updated Task: " + txtTask.getText()); // 🔹 changed
            JOptionPane.showMessageDialog(this, "Task updated successfully!");
            loadTasks();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating task: " + e.getMessage());
        }
    }

    private void deleteTask() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to delete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM tasks WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

            logsTab.addLog(currentUserRole, "Deleted Task ID: " + id); // 🔹 changed
            JOptionPane.showMessageDialog(this, "Task deleted successfully!");
            loadTasks();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting task: " + e.getMessage());
        }
    }

    private void clearForm() {
        txtTask.setText("");
        txtAssign.setText("");
        txtStart.setText("");
        txtEnd.setText("");
        cmbStatus.setSelectedIndex(0);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(120, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
