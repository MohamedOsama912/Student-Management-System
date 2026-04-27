package studentmanagmentsystem.database;

import studentmanagmentsystem.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DatabaseHandler {

    private static final String DB_URL = "jdbc:sqlite:studentDB.db";

    // ─── فتح Connection ───────────────────────────────────────────────
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // ─── إنشاء الجداول لو مش موجودة ──────────────────────────────────
    public void initializeDatabase() {
        String createStudents = """
                CREATE TABLE IF NOT EXISTS Students (
                    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name       TEXT NOT NULL
                );
                """;

        String createMarks = """
                CREATE TABLE IF NOT EXISTS Marks (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id   INTEGER NOT NULL,
                    subject_name TEXT NOT NULL,
                    subject_mark REAL NOT NULL,
                    UNIQUE(student_id, subject_name),
                    FOREIGN KEY (student_id) REFERENCES Students(student_id) ON DELETE CASCADE
                );
                """;

        String createAdmin = """
                CREATE TABLE IF NOT EXISTS Admin (
                    id       INTEGER PRIMARY KEY,
                    password TEXT NOT NULL
                );
                """;

        String insertDefaultAdmin = "INSERT OR IGNORE INTO Admin (id, password) VALUES (1, 'admin123');";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createStudents);
            stmt.execute(createMarks);
            stmt.execute(createAdmin);
            stmt.execute(insertDefaultAdmin);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }

    // ─── SAVE: إضافة طالب جديد ────────────────────────────────────────
    public int saveStudent(String name) {
        String sql = "INSERT INTO Students (name) VALUES (?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, name);
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1); // return new student_id

        } catch (SQLException e) {
            System.out.println("Error saving student: " + e.getMessage());
        }
        return -1;
    }

    // ─── SAVE: إضافة درجة لطالب ──────────────────────────────────────
    public void saveMark(int studentId, String subject, double mark) {
        String sql = "INSERT OR REPLACE INTO Marks (student_id, subject_name, subject_mark) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setString(2, subject);
            pstmt.setDouble(3, mark);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error saving mark: " + e.getMessage());
        }
    }

    // ─── READ: قراءة كل الطلاب مع درجاتهم ───────────────────────────
    public List<Student> readAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM Students";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                String name = rs.getString("name");
                Student student = new Student(id, name);
                student.setMarks(readMarksForStudent(conn, id));
                students.add(student);
            }

        } catch (SQLException e) {
            System.out.println("Error reading students: " + e.getMessage());
        }
        return students;
    }

    // helper: قراءة درجات طالب معين
    private HashMap<String, Double> readMarksForStudent(Connection conn, int studentId) throws SQLException {
        HashMap<String, Double> marks = new HashMap<>();
        String sql = "SELECT subject_name, subject_mark FROM Marks WHERE student_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                marks.put(rs.getString("subject_name"), rs.getDouble("subject_mark"));
            }
        }
        return marks;
    }

    // ─── UPDATE: تعديل اسم طالب ──────────────────────────────────────
    public void updateStudentName(int studentId, String newName) {
        String sql = "UPDATE Students SET name = ? WHERE student_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newName);
            pstmt.setInt(2, studentId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
        }
    }

    // ─── DELETE: حذف طالب (الدرجات تتحذف تلقائياً بسبب CASCADE) ─────
   public void deleteStudent(int studentId) {
    String sql = "DELETE FROM Students WHERE student_id = ?";
    
    // السطر الجديد - بيعمل reset للـ sequence
    String resetSeq = "UPDATE sqlite_sequence SET seq = " +
                      "(SELECT MAX(student_id) FROM Students) " +
                      "WHERE name = 'Students'";

    try (Connection conn = getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, studentId);
        pstmt.executeUpdate();

        // بعد الحذف اعمل reset
        conn.createStatement().execute(resetSeq);

    } catch (SQLException e) {
        System.out.println("Error deleting student: " + e.getMessage());
    }
}

    // ─── ADMIN: التحقق من الباسورد ────────────────────────────────────
    public boolean checkAdminPassword(String password) {
        String sql = "SELECT password FROM Admin WHERE id = 1";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) return rs.getString("password").equals(password);

        } catch (SQLException e) {
            System.out.println("Error checking password: " + e.getMessage());
        }
        return false;
    }

    // ─── ADMIN: تغيير الباسورد ────────────────────────────────────────
    public void updateAdminPassword(String newPassword) {
        String sql = "UPDATE Admin SET password = ? WHERE id = 1";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error updating password: " + e.getMessage());
        }
    }
}