import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private LogsTab logsTab; // single instance for logging

    public MainFrame(String role) {
        setTitle("Manufacturing System - " + role);
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ----- Top Panel -----
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(59, 89, 182));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblWelcome = new JLabel("Welcome, " + role);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblWelcome.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Logout");
        styleButton(btnLogout);

        topPanel.add(lblWelcome, BorderLayout.WEST);
        topPanel.add(btnLogout, BorderLayout.EAST);

        // ----- Tabs -----
        JTabbedPane tabs = new JTabbedPane();

        // create LogsTab with role (so it can filter/format if needed)
        logsTab = new LogsTab(role);

        // Role-based tabs — CALL CONSTRUCTORS WITH CORRECT PARAMETERS
        if (role.equalsIgnoreCase("Admin")) {
            // Admin: all tabs (Categories only for Admin)
            tabs.addTab("Categories", new CategoriesTab(logsTab));               // CategoriesTab(LogsTab)
            tabs.addTab("Products", new ProductsTab(logsTab, role));           // ProductsTab(LogsTab, String)
            tabs.addTab("Inventory", new InventoryTab(logsTab, role));         // InventoryTab(LogsTab, String)
            tabs.addTab("Tasks", new TasksTab(logsTab, role));                 // TasksTab(LogsTab, String)
            tabs.addTab("Logs", logsTab);
        } 
        else if (role.equalsIgnoreCase("Manager")) {
            // Manager: same as Admin except Categories
            tabs.addTab("Products", new ProductsTab(logsTab, role));
            tabs.addTab("Inventory", new InventoryTab(logsTab, role));
            tabs.addTab("Tasks", new TasksTab(logsTab, role));
            tabs.addTab("Logs", logsTab);
        } 
        else if (role.equalsIgnoreCase("Operator")) {
            // Operator: only Tasks
            tabs.addTab("Tasks", new TasksTab(logsTab, role));
        }

        // ----- Add components -----
        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // ----- Logout Action -----
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    // ----- Button styling helper -----
    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBackground(new Color(220, 53, 69));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(100, 35));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 35, 50));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(220, 53, 69));
            }
        });
    }

    // ----- Test Main -----
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame("Admin").setVisible(true); // change role to test Manager/Operator
        });
    }
}
