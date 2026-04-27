package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.Student;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import studentmanagmentsystem.model.Student;
import java.util.List;

public class MainMenuFrame extends JFrame {

    private DatabaseHandler db;
    private List<Student> students;

    public MainMenuFrame(DatabaseHandler db) {
        this.db = db;
        this.students = db.readAllStudents();
        initComponents();
    }

    private void initComponents() {
        setTitle("Student Management System - Main Menu");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Main Panel ──────────────────────────────────────────
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(30, 30, 47));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Main Menu", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        mainPanel.add(titleLabel, gbc);

        // ── Buttons ─────────────────────────────────────────────
        String[] btnLabels = {
            "Add Student",
            "Search Student",
            "Modify Student",
            "Generate Mark Sheet",
            "Delete Student",
            "Display All Students",
            "Change Admin Password"
        };

        for (int i = 0; i < btnLabels.length; i++) {
            JButton btn = createMenuButton(btnLabels[i]);
            final int index = i;
            btn.addActionListener(e -> handleChoice(index));
            gbc.gridy = i + 1;
            mainPanel.add(btn, gbc);
        }

        // ── Logout Button ────────────────────────────────────────
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(200, 60, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        gbc.gridy = btnLabels.length + 1;
        mainPanel.add(logoutBtn, gbc);

        add(mainPanel);
        setVisible(true);
    }

    // ── Helper: إنشاء زرار موحد الشكل ───────────────────────────
    private JButton createMenuButton(String label) {
        JButton btn = new JButton(label);
        btn.setBackground(new Color(50, 50, 75));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return btn;
    }

    // ── Handle Button Clicks ─────────────────────────────────────
    private void handleChoice(int index) {
        // refresh students قبل كل عملية
        students = db.readAllStudents();

        switch (index) {
            case 0 -> new AddStudentFrame(db, this);
            case 1 -> new SearchFrame(db, students);
            case 2 -> new ModifyFrame(db, students, this);
            case 3 -> new MarkSheetFrame(db, students);
            case 4 -> handleDelete();
            case 5 -> showAllStudents(); // Display All
            case 6 -> handleChangePassword();
        }
    }
    // display all 
    private void showAllStudents() {
    List<Student> all = db.readAllStudents();

    // ── Frame ────────────────────────────────
    JFrame frame = new JFrame("All Students");
    frame.setSize(500, 400);
    frame.setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    // ── Table ────────────────────────────────
    String[] columns = {"ID", "Name", "Grade"};
    DefaultTableModel model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };

    for (Student s : all) {
        model.addRow(new Object[]{
            s.getStudentId(),
            s.getName(),
            s.calculateGrade()
        });
    }

    JTable table = new JTable(model);
    table.setBackground(new Color(40, 40, 60));
    table.setForeground(Color.WHITE);
    table.setFont(new Font("SansSerif", Font.PLAIN, 13));
    table.setRowHeight(28);
    table.getTableHeader().setBackground(new Color(100, 200, 255));
    table.getTableHeader().setForeground(new Color(30, 30, 47));
    table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

    frame.add(new JScrollPane(table));
    frame.getContentPane().setBackground(new Color(30, 30, 47));
    frame.setVisible(true);
}

    // ── Delete مباشرة من الـ Menu ────────────────────────────────
    private void handleDelete() {
        String input = JOptionPane.showInputDialog(this, "Enter Student ID to delete:");
        if (input == null || input.isEmpty()) return;

        try {
            int id = Integer.parseInt(input);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student ID: " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                db.deleteStudent(id);
                students = db.readAllStudents();
                JOptionPane.showMessageDialog(this, "Student deleted successfully.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Change Password مباشرة من الـ Menu ──────────────────────
    private void handleChangePassword() {
        JPasswordField currentPass = new JPasswordField();
        JPasswordField newPass = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Current Password:"));
        panel.add(currentPass);
        panel.add(new JLabel("New Password:"));
        panel.add(newPass);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Change Admin Password", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String current = new String(currentPass.getPassword());
            String newPassword = new String(newPass.getPassword());

            if (db.checkAdminPassword(current)) {
                db.updateAdminPassword(newPassword);
                JOptionPane.showMessageDialog(this, "Password changed successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Wrong current password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── Refresh students list (تستدعيها الـ Frames التانية بعد التعديل)
    public void refreshStudents() {
        students = db.readAllStudents();
    }
}