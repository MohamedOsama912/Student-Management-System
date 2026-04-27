package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JPasswordField passwordField;
    private JButton loginButton;
    private DatabaseHandler db;

    public LoginFrame() {
        this.db = new DatabaseHandler();
        db.initializeDatabase();
        initComponents();
    }

    private void initComponents() {
        setTitle("Student Management System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // في المنتصف
        setResizable(false);

        // ── Main Panel ──────────────────────────────────────────
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(30, 30, 47));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // ── Password Label ──────────────────────────────────────
        JLabel passLabel = new JLabel("Admin Password:");
        passLabel.setForeground(Color.WHITE);
        passLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(passLabel, gbc);

        // ── Password Field ──────────────────────────────────────
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = 1;
        mainPanel.add(passwordField, gbc);

        // ── Login Button ────────────────────────────────────────
        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(100, 200, 255));
        loginButton.setForeground(new Color(30, 30, 47));
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        mainPanel.add(loginButton, gbc);

        // ── Action ──────────────────────────────────────────────
        loginButton.addActionListener(e -> handleLogin());

        // Enter key يشتغل زي Login button
        passwordField.addActionListener(e -> handleLogin());

        add(mainPanel);
        setVisible(true);
    }

    private void handleLogin() {
        String password = new String(passwordField.getPassword());

        if (db.checkAdminPassword(password)) {
            dispose(); // اغلق الـ Login
            new MainMenuFrame(db); // افتح الـ Main Menu
        } else {
            JOptionPane.showMessageDialog(this,
                "Wrong password. Try again.",
                "Access Denied",
                JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}