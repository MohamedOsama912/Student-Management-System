package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.MarkSheet;
import studentmanagmentsystem.model.Student;
import studentmanagmentsystem.search.SearchEngine;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class MarkSheetFrame extends JFrame {

    private DatabaseHandler db;
    private List<Student> students;

    private JTextField idField;
    private JLabel nameLabel;
    private JLabel gradeLabel;
    private JLabel totalLabel;
    private DefaultTableModel tableModel;

    public MarkSheetFrame(DatabaseHandler db, List<Student> students) {
        this.db = db;
        this.students = students;
        initComponents();
    }

    private void initComponents() {
        setTitle("Mark Sheet");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(30, 30, 47));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("MARK SHEET", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ── Search Panel ─────────────────────────────────────────
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        searchPanel.setBackground(new Color(30, 30, 47));

        JLabel idLabel = new JLabel("Student ID:");
        idLabel.setForeground(Color.WHITE);
        idField = new JTextField(10);

        JButton generateBtn = new JButton("Generate");
        generateBtn.setBackground(new Color(100, 200, 255));
        generateBtn.setForeground(new Color(30, 30, 47));
        generateBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        generateBtn.setFocusPainted(false);
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.addActionListener(e -> handleGenerate());

        searchPanel.add(idLabel);
        searchPanel.add(idField);
        searchPanel.add(generateBtn);

        // ── Info Panel ───────────────────────────────────────────
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        infoPanel.setBackground(new Color(40, 40, 60));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameTitleLabel = new JLabel("Name:");
        nameTitleLabel.setForeground(new Color(100, 200, 255));
        nameTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        nameLabel = new JLabel("---");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel gradeTitleLabel = new JLabel("Grade:");
        gradeTitleLabel.setForeground(new Color(100, 200, 255));
        gradeTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        gradeLabel = new JLabel("---");
        gradeLabel.setForeground(Color.WHITE);
        gradeLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        infoPanel.add(nameTitleLabel);
        infoPanel.add(nameLabel);
        infoPanel.add(gradeTitleLabel);
        infoPanel.add(gradeLabel);

        // ── Marks Table ──────────────────────────────────────────
        String[] columns = {"Subject", "Mark"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(new Color(40, 40, 60));
        table.setForeground(Color.WHITE);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setBackground(new Color(100, 200, 255));
        table.getTableHeader().setForeground(new Color(30, 30, 47));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);

        // ── Total Panel ──────────────────────────────────────────
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.setBackground(new Color(30, 30, 47));

        JLabel totalTitleLabel = new JLabel("Total Marks: ");
        totalTitleLabel.setForeground(new Color(100, 200, 255));
        totalTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        totalLabel = new JLabel("---");
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        totalPanel.add(totalTitleLabel);
        totalPanel.add(totalLabel);

        // ── Assemble ─────────────────────────────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(new Color(30, 30, 47));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(infoPanel, BorderLayout.CENTER);
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(totalPanel, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // ── Generate Mark Sheet ───────────────────────────────────────
    private void handleGenerate() {
        String input = idField.getText().trim();
        if (input.isEmpty()) return;

        try {
            int id = Integer.parseInt(input);
            SearchEngine engine = new SearchEngine(students);
            Student student = engine.searchById(id);

            if (student == null) {
                JOptionPane.showMessageDialog(this, "Student not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            MarkSheet sheet = new MarkSheet(student);
            sheet.generate();

            // Update UI
            nameLabel.setText(student.getName());
            gradeLabel.setText(student.calculateGrade());

            // Fill table
            tableModel.setRowCount(0);
            double total = 0;
            for (Map.Entry<String, Double> entry : student.getMarks().entrySet()) {
                tableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
                total += entry.getValue();
            }

            totalLabel.setText(String.format("%.1f", total));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}