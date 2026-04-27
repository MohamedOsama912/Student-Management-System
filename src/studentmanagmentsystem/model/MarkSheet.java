package studentmanagmentsystem.model;

import java.util.Map;

public class MarkSheet {

    private Student student;
    private double totalMarks;

    // Constructor
    public MarkSheet(Student student) {
        this.student = student;
        this.totalMarks = calculateTotal();
    }

    // Calculate total marks
    private double calculateTotal() {
        double total = 0;
        for (double mark : student.getMarks().values()) {
            total += mark;
        }
        return total;
    }

    // Generate = refresh data (لو اتعدلت الدرجات)
    public void generate() {
        this.totalMarks = calculateTotal();
    }

    // Display the mark sheet in console
    public void display() {
        System.out.println("========================================");
        System.out.println("             MARK SHEET                 ");
        System.out.println("========================================");
        System.out.println("Student ID : " + student.getStudentId());
        System.out.println("Name       : " + student.getName());
        System.out.println("----------------------------------------");
        System.out.printf("%-20s %-10s%n", "Subject", "Mark");
        System.out.println("----------------------------------------");

        for (Map.Entry<String, Double> entry : student.getMarks().entrySet()) {
            System.out.printf("%-20s %-10.1f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("----------------------------------------");
        System.out.printf("%-20s %-10.1f%n", "Total Marks:", totalMarks);
        System.out.printf("%-20s %-10s%n", "Grade:", student.calculateGrade());
        System.out.println("========================================");
    }
}