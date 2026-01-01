import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;

public class LogsTab extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private String userRole; // "Admin" or "Manager"

    public LogsTab(String userRole) {
        this.userRole = userRole;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel(" System Logs");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(33, 64, 154));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(245, 245, 245));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "User", "Action", "Time"}, 0) {
            // make cells not editable
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(33, 64, 154));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        if (userRole.equalsIgnoreCase("Admin") || userRole.equalsIgnoreCase("Manager")) {
            loadLogsFromDB();
        }
    }

    // Method to add a log entry
    public void addLog(String user, String action) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO logs (user, action, time) VALUES (?, ?, NOW())";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, action);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Failed to save log: " + e.getMessage());
            return;
        }

        refreshLogs(); // reload from DB after inserting
    }

    // Load logs from the database
    private void loadLogsFromDB() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, user, action, time FROM logs ORDER BY id DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            model.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("user"),
                        rs.getString("action"),
                        rs.getTimestamp("time").toLocalDateTime().format(formatter)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Error loading logs: " + e.getMessage());
        }
    }

    public void refreshLogs() {
        loadLogsFromDB();
    }
}
