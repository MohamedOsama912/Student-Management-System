package gui;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.Student;
import studentmanagmentsystem.search.SearchEngine;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchFrame extends JFrame {

    private DatabaseHandler db;
    private JRadioButton idRadio;
    private JRadioButton nameRadio;
    private JTextField inputField;
    private DefaultTableModel tableModel;

    public SearchFrame(DatabaseHandler db, List<Student> students) {
        this.db = db;
        initComponents();
    }

    private void initComponents() {
        setTitle("Search Student");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(30, 30, 47));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ── Title ───────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Search Student", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ── Search Panel ─────────────────────────────────────────
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(new Color(40, 40, 60));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Search by label
        JLabel searchByLabel = new JLabel("Search by:");
        searchByLabel.setForeground(Color.WHITE);
        searchByLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(searchByLabel, gbc);

        // Radio buttons
        idRadio = new JRadioButton("ID");
        nameRadio = new JRadioButton("Name");
        idRadio.setForeground(Color.WHITE);
        nameRadio.setForeground(Color.WHITE);
        idRadio.setBackground(new Color(40, 40, 60));
        nameRadio.setBackground(new Color(40, 40, 60));
        idRadio.setFont(new Font("SansSerif", Font.PLAIN, 13));
        nameRadio.setFont(new Font("SansSerif", Font.PLAIN, 13));
        idRadio.setSelected(true);

        ButtonGroup group = new ButtonGroup();
        group.add(idRadio);
        group.add(nameRadio);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        radioPanel.setBackground(new Color(40, 40, 60));
        radioPanel.add(idRadio);
        radioPanel.add(nameRadio);
        gbc.gridx = 1; gbc.gridy = 0;
        searchPanel.add(radioPanel, gbc);

        // Input label
        JLabel inputLabel = new JLabel("Input:");
        inputLabel.setForeground(Color.WHITE);
        inputLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 0; gbc.gridy = 1;
        searchPanel.add(inputLabel, gbc);

        // Input field
        inputField = new JTextField(20);
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        searchPanel.add(inputField, gbc);

        // Search button
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(100, 200, 255));
        searchBtn.setForeground(new Color(30, 30, 47));
        searchBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> handleSearch());

        // Enter key يشتغل زي Search
        inputField.addActionListener(e -> handleSearch());

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        searchPanel.add(searchBtn, gbc);

        mainPanel.add(searchPanel, BorderLayout.CENTER);

        // ── Table ────────────────────────────────────────────────
        String[] columns = {"ID", "Name", "Grade"};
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
        scrollPane.setPreferredSize(new Dimension(460, 150));

        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        add(mainPanel);
        setVisible(true);
    }

    // ── Search Logic ─────────────────────────────────────────────
    private void handleSearch() {
        String input = inputField.getText().trim();

        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a value to search.");
            return;
        }

        // دايماً بياخد أحدث بيانات من الـ DB
        List<Student> students = db.readAllStudents();
        SearchEngine engine = new SearchEngine(students);
        Student found = null;

        if (idRadio.isSelected()) {
            try {
                found = engine.searchById(Integer.parseInt(input));
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            found = engine.searchByName(input);
        }

        // امسح الجدول
        tableModel.setRowCount(0);

        if (found != null) {
            tableModel.addRow(new Object[]{
                found.getStudentId(),
                found.getName(),
                found.calculateGrade()
            });
        } else {
            JOptionPane.showMessageDialog(this, "Student not found.");
        }
    }
}