package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.Student;
import studentmanagmentsystem.search.SearchEngine;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ModifyFrame extends JFrame {

    private DatabaseHandler db;
    private List<Student> students;
    private MainMenuFrame parent;

    private JTextField idField;
    private JTextField nameField;
    private JTextField subjectField;
    private JTextField markField;
    private Student currentStudent;

    public ModifyFrame(DatabaseHandler db, List<Student> students, MainMenuFrame parent) {
        this.db = db;
        this.students = students;
        this.parent = parent;
        initComponents();
    }

    private void initComponents() {
        setTitle("Modify Student");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(30, 30, 47));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Modify Student Record", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // ── ID Field ─────────────────────────────────────────────
        gbc.gridwidth = 1;
        addLabel(mainPanel, gbc, "Student ID:", 0, 1);
        idField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        mainPanel.add(idField, gbc);

        // ── Load Button ──────────────────────────────────────────
        JButton loadBtn = new JButton("Load Student");
        styleButton(loadBtn, new Color(70, 130, 180));
        loadBtn.addActionListener(e -> handleLoad());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        mainPanel.add(loadBtn, gbc);

        // ── Name Field ───────────────────────────────────────────
        gbc.gridwidth = 1;
        addLabel(mainPanel, gbc, "New Name:", 0, 3);
        nameField = new JTextField(15);
        nameField.setEnabled(false);
        gbc.gridx = 1; gbc.gridy = 3;
        mainPanel.add(nameField, gbc);

        // ── Subject & Mark ───────────────────────────────────────
        addLabel(mainPanel, gbc, "Subject:", 0, 4);
        subjectField = new JTextField(15);
        subjectField.setEnabled(false);
        gbc.gridx = 1; gbc.gridy = 4;
        mainPanel.add(subjectField, gbc);

        addLabel(mainPanel, gbc, "New Mark:", 0, 5);
        markField = new JTextField(15);
        markField.setEnabled(false);
        gbc.gridx = 1; gbc.gridy = 5;
        mainPanel.add(markField, gbc);

        // ── Buttons ──────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(new Color(30, 30, 47));

        JButton saveBtn = new JButton("Save Changes");
        styleButton(saveBtn, new Color(60, 180, 100));
        saveBtn.addActionListener(e -> handleSave());

        JButton cancelBtn = new JButton("Cancel");
        styleButton(cancelBtn, new Color(180, 60, 60));
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        mainPanel.add(btnPanel, gbc);

        add(mainPanel);
        setVisible(true);
    }

    // ── Load Student ──────────────────────────────────────────────
    private void handleLoad() {
        String input = idField.getText().trim();
        if (input.isEmpty()) return;

        try {
            int id = Integer.parseInt(input);
            SearchEngine engine = new SearchEngine(students);
            currentStudent = engine.searchById(id);

            if (currentStudent == null) {
                JOptionPane.showMessageDialog(this, "Student not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // تحميل البيانات الحالية
            nameField.setText(currentStudent.getName());
            nameField.setEnabled(true);
            subjectField.setEnabled(true);
            markField.setEnabled(true);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Save Changes ──────────────────────────────────────────────
    private void handleSave() {
        if (currentStudent == null) {
            JOptionPane.showMessageDialog(this, "Please load a student first.");
            return;
        }

        // Update name
        String newName = nameField.getText().trim();
        if (!newName.isEmpty() && !newName.equals(currentStudent.getName())) {
            currentStudent.setName(newName);
            db.updateStudentName(currentStudent.getStudentId(), newName);
        }

        // Update mark
        String subject = subjectField.getText().trim();
        String markText = markField.getText().trim();

        if (!subject.isEmpty() && !markText.isEmpty()) {
            try {
                double mark = Double.parseDouble(markText);
                currentStudent.addMark(subject, mark);
                db.saveMark(currentStudent.getStudentId(), subject, mark);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid mark.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        parent.refreshStudents();
        JOptionPane.showMessageDialog(this, "Student updated successfully.");
        dispose();
    }

    // ── Helpers ──────────────────────────────────────────────────
    private void addLabel(JPanel panel, GridBagConstraints gbc, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = x; gbc.gridy = y;
        panel.add(label, gbc);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}