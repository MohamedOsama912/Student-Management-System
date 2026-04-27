package studentmanagmentsystem.model;

import java.util.HashMap;

public class Student {

    private int studentId;
    private String name;
    private HashMap<String, Double> marks; // subject -> mark

    // Constructor
    public Student(int studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.marks = new HashMap<>();
    }

    // Add mark for a subject
    public void addMark(String subject, double mark) {
        marks.put(subject, mark);
    }

    // Calculate grade based on average
    public String calculateGrade() {
        if (marks.isEmpty()) return "N/A";

        double total = 0;
        for (double mark : marks.values()) {
            total += mark;
        }
        double average = total / marks.size();

        if (average >= 90) return "A+";
        else if (average >= 80) return "A";
        else if (average >= 70) return "B";
        else if (average >= 60) return "C";
        else if (average >= 50) return "D";
        else return "F";
    }

    // Getters & Setters
    public int getStudentId()                        { return studentId; }
    public String getName()                          { return name; }
    public void setName(String name)                 { this.name = name; }
    public HashMap<String, Double> getMarks()        { return marks; }
    public void setMarks(HashMap<String, Double> marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "ID: " + studentId + " | Name: " + name + " | Grade: " + calculateGrade();
    }
}