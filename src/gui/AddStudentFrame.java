package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.Student;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AddStudentFrame extends JFrame {

    private DatabaseHandler db;
    private MainMenuFrame parent;

    private JTextField nameField;
    private JPanel subjectsPanel;
    private List<JTextField> subjectFields;
    private List<JTextField> markFields;

    public AddStudentFrame(DatabaseHandler db, MainMenuFrame parent) {
        this.db = db;
        this.parent = parent;
        this.subjectFields = new ArrayList<>();
        this.markFields = new ArrayList<>();
        initComponents();
    }

    private void initComponents() {
        setTitle("Add Student");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Main Panel ──────────────────────────────────────────
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(30, 30, 47));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Add New Student", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ── Center Panel ────────────────────────────────────────
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(30, 30, 47));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name field
        JLabel nameLabel = new JLabel("Student Name:");
        nameLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(nameLabel, gbc);

        nameField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        centerPanel.add(nameField, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ── Subjects Panel (ديناميكي) ────────────────────────────
        subjectsPanel = new JPanel();
        subjectsPanel.setLayout(new BoxLayout(subjectsPanel, BoxLayout.Y_AXIS));
        subjectsPanel.setBackground(new Color(30, 30, 47));

        JScrollPane scrollPane = new JScrollPane(subjectsPanel);
        scrollPane.setBackground(new Color(30, 30, 47));
        scrollPane.setPreferredSize(new Dimension(400, 200));

        // أضف subject row أول واحدة افتراضياً
        addSubjectRow();

        // ── Bottom Panel ─────────────────────────────────────────
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        bottomPanel.setBackground(new Color(30, 30, 47));

        JButton addSubjectBtn = new JButton("+ Add Subject");
        styleButton(addSubjectBtn, new Color(70, 130, 180));
        addSubjectBtn.addActionListener(e -> addSubjectRow());

        JButton saveBtn = new JButton("Save Student");
        styleButton(saveBtn, new Color(60, 180, 100));
        saveBtn.addActionListener(e -> handleSave());

        JButton cancelBtn = new JButton("Cancel");
        styleButton(cancelBtn, new Color(180, 60, 60));
        cancelBtn.addActionListener(e -> dispose());

        bottomPanel.add(addSubjectBtn);
        bottomPanel.add(saveBtn);
        bottomPanel.add(cancelBtn);

        // ── Assemble ─────────────────────────────────────────────
        JPanel wrapPanel = new JPanel(new BorderLayout());
        wrapPanel.setBackground(new Color(30, 30, 47));
        wrapPanel.add(centerPanel, BorderLayout.NORTH);
        wrapPanel.add(scrollPane, BorderLayout.CENTER);
        wrapPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(wrapPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    // ── إضافة Row جديدة للمادة والدرجة ──────────────────────────
    private void addSubjectRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        row.setBackground(new Color(30, 30, 47));

        JLabel subLabel = new JLabel("Subject:");
        subLabel.setForeground(Color.WHITE);

        JTextField subField = new JTextField(10);
        subjectFields.add(subField);

        JLabel markLabel = new JLabel("Mark:");
        markLabel.setForeground(Color.WHITE);

        JTextField markField = new JTextField(5);
        markFields.add(markField);

        row.add(subLabel);
        row.add(subField);
        row.add(markLabel);
        row.add(markField);

        subjectsPanel.add(row);
        subjectsPanel.revalidate();
        subjectsPanel.repaint();
    }

    // ── Save Logic ───────────────────────────────────────────────
    private void handleSave() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter student name.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Save student في الـ DB وخد الـ ID
        int newId = db.saveStudent(name);
        if (newId == -1) {
            JOptionPane.showMessageDialog(this, "Failed to save student.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student student = new Student(newId, name);

        // Save كل المواد
        for (int i = 0; i < subjectFields.size(); i++) {
            String subject = subjectFields.get(i).getText().trim();
            String markText = markFields.get(i).getText().trim();

            if (!subject.isEmpty() && !markText.isEmpty()) {
                try {
                    double mark = Double.parseDouble(markText);
                    student.addMark(subject, mark);
                    db.saveMark(newId, subject, mark);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                        "Invalid mark for subject: " + subject,
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
        }

        parent.refreshStudents();
        JOptionPane.showMessageDialog(this, "Student added successfully! ID: " + newId);
        dispose();
    }

    // ── Style Helper ─────────────────────────────────────────────
    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}