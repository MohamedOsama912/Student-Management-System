package studentmanagmentsystem.system;

import studentmanagmentsystem.database.DatabaseHandler;
import studentmanagmentsystem.model.MarkSheet;
import studentmanagmentsystem.model.Student;
import studentmanagmentsystem.search.SearchEngine;

import java.util.List;
import java.util.Scanner;

public class StudentManagementSystem {

    private List<Student> students;
    private DatabaseHandler db;
    private Scanner scanner;

    // Constructor
    public StudentManagementSystem() {
        this.db = new DatabaseHandler();
        this.db.initializeDatabase();
        this.students = db.readAllStudents(); // تحميل البيانات من الـ DB
        this.scanner = new Scanner(System.in);
    }

    // ─── ADD ──────────────────────────────────────────────────────────
    public void addStudentRecord() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        int newId = db.saveStudent(name);
        if (newId == -1) {
            System.out.println("Failed to add student.");
            return;
        }

        Student student = new Student(newId, name);

        System.out.print("How many subjects? ");
        int numSubjects = Integer.parseInt(scanner.nextLine());

        for (int i = 0; i < numSubjects; i++) {
            System.out.print("Subject name: ");
            String subject = scanner.nextLine();
            System.out.print("Mark: ");
            double mark = Double.parseDouble(scanner.nextLine());

            student.addMark(subject, mark);
            db.saveMark(newId, subject, mark);
        }

        students.add(student);
        System.out.println("Student added successfully! ID: " + newId);
    }

    // ─── SEARCH ───────────────────────────────────────────────────────
    public void searchStudentRecord() {
        System.out.println("Search by: 1) ID   2) Name");
        String choice = scanner.nextLine();
        SearchEngine engine = new SearchEngine(students);
        Student found = null;

        if (choice.equals("1")) {
            System.out.print("Enter student ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            found = engine.searchById(id);
        } else if (choice.equals("2")) {
            System.out.print("Enter student name: ");
            String name = scanner.nextLine();
            found = engine.searchByName(name);
        }

        if (found != null) System.out.println("Found: " + found);
        else System.out.println("Student not found.");
    }

    // ─── MODIFY ───────────────────────────────────────────────────────
    public void modifyStudentRecord() {
        System.out.print("Enter student ID to modify: ");
        int id = Integer.parseInt(scanner.nextLine());

        SearchEngine engine = new SearchEngine(students);
        Student student = engine.searchById(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Current name: " + student.getName());
        System.out.print("New name (press Enter to skip): ");
        String newName = scanner.nextLine();

        if (!newName.isEmpty()) {
            student.setName(newName);
            db.updateStudentName(id, newName);
        }

        System.out.print("Update marks? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            System.out.print("Subject name: ");
            String subject = scanner.nextLine();
            System.out.print("New mark: ");
            double mark = Double.parseDouble(scanner.nextLine());

            student.addMark(subject, mark);
            db.saveMark(id, subject, mark);
        }

        System.out.println("Student updated successfully.");
    }

    // ─── MARK SHEET ───────────────────────────────────────────────────
    public void generateMarkSheet() {
        System.out.print("Enter student ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        SearchEngine engine = new SearchEngine(students);
        Student student = engine.searchById(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        MarkSheet sheet = new MarkSheet(student);
        sheet.generate();
        sheet.display();
    }

    // ─── DELETE ───────────────────────────────────────────────────────
    public void deleteStudentRecord() {
        System.out.print("Enter student ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());

        SearchEngine engine = new SearchEngine(students);
        Student student = engine.searchById(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        db.deleteStudent(id);
        students.remove(student);
        System.out.println("Student deleted successfully.");
    }

    // ─── CHANGE PASSWORD ──────────────────────────────────────────────
    public void changeAdminPassword() {
        System.out.print("Enter current password: ");
        String current = scanner.nextLine();

        if (!db.checkAdminPassword(current)) {
            System.out.println("Incorrect password.");
            return;
        }

        System.out.print("Enter new password: ");
        String newPass = scanner.nextLine();
        db.updateAdminPassword(newPass);
        System.out.println("Password changed successfully.");
    }

    // ─── DISPLAY ALL ──────────────────────────────────────────────────
    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println("========================================");
        System.out.println("           ALL STUDENTS                 ");
        System.out.println("========================================");
        for (Student s : students) {
            System.out.println(s);
        }
        System.out.println("========================================");
    }

    // ─── MAIN MENU ────────────────────────────────────────────────────
    public void displayMainMenu() {
        System.out.println("\n======= Student Management System =======");
        System.out.println("1. Add Student");
        System.out.println("2. Search Student");
        System.out.println("3. Modify Student");
        System.out.println("4. Generate Mark Sheet");
        System.out.println("5. Delete Student");
        System.out.println("6. Display All Students");
        System.out.println("7. Change Admin Password");
        System.out.println("0. Exit");
        System.out.print("Your choice: ");
    }

    // ─── RUN ──────────────────────────────────────────────────────────
    public void run() {
        // Admin login
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        if (!db.checkAdminPassword(password)) {
            System.out.println("Access denied. Wrong password.");
            return;
        }

        System.out.println("Access granted!");

        String choice;
        do {
            displayMainMenu();
            choice = scanner.nextLine();

            switch (choice) {
                case "1" -> addStudentRecord();
                case "2" -> searchStudentRecord();
                case "3" -> modifyStudentRecord();
                case "4" -> generateMarkSheet();
                case "5" -> deleteStudentRecord();
                case "6" -> displayAllStudents();
                case "7" -> changeAdminPassword();
                case "0" -> System.out.println("Goodbye!");
                default  -> System.out.println("Invalid choice.");
            }

        } while (!choice.equals("0"));
    }
}