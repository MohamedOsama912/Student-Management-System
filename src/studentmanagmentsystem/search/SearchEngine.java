package studentmanagmentsystem.search;

import studentmanagmentsystem.model.Student;
import java.util.List;

public class SearchEngine {

    private List<Student> students;

    public SearchEngine(List<Student> students) {
        this.students = students;
    }

    // Search by ID
    public Student searchById(int studentId) {
        for (Student s : students) {
            if (s.getStudentId() == studentId) return s;
        }
        return null; // مش موجود
    }

    // Search by Name (case-insensitive)
    public Student searchByName(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null; // مش موجود
    }
}