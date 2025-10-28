/*
 * StudentRecordSystem.java
 *
 * Simple Student Record Management System (console-based).
 * - Student objects hold individual variables (name, id, age, grade).
 * - StudentManagement class uses only static variables and static methods (no instances).
 * - Administrator menu allows: Add student, Update student, View student, List all, Exit.
 *
 * Compile: javac StudentRecordSystem.java
 * Run:     java StudentRecordSystem
 *
 * Author: (you can put your name)
 * Date:   2025-09-24
 */

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class StudentRecordSystem {

    /* ---------------------------
       Inner Student data structure
       ---------------------------
       Each student uses individual variables (fields): name, id, age, grade.
       This is a plain data holder with constructors and a toString().
    */
    static class Student {
        private String id;     // unique student identifier (String to accept IDs like "S001")
        private String name;
        private int age;
        private String grade;  // flexible grade representation (e.g., "A", "B+", "Second Year")

        public Student(String id, String name, int age, String grade) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.grade = grade;
        }

        // getters & setters
        public String getId() { return id; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getGrade() { return grade; }

        public void setName(String name) { this.name = name; }
        public void setAge(int age) { this.age = age; }
        public void setGrade(String grade) { this.grade = grade; }

        @Override
        public String toString() {
            return "Student ID: " + id
                    + "\n  Name   : " + name
                    + "\n  Age    : " + age
                    + "\n  Grade  : " + grade;
        }
    }

    /* ----------------------------------------
       StudentManagement (static / classless-style)
       ----------------------------------------
       - Uses static variables and static methods only.
       - Stores an ArrayList<Student> as the student list.
       - Tracks totalStudents as an int (keeps in sync with list size).
    */
    static class StudentManagement {
        // static storage
        private static ArrayList<Student> students = new ArrayList<>();
        private static int totalStudents = 0;

        // find student by ID (returns null if not found)
        public static Student findStudentById(String id) {
            if (id == null) return null;
            for (Student s : students) {
                if (id.equalsIgnoreCase(s.getId())) return s;
            }
            return null;
        }

        // add a student. returns true if successful, false if duplicate ID
        public static boolean addStudent(String id, String name, int age, String grade) {
            // validation: unique ID
            if (findStudentById(id) != null) {
                return false; // duplicate ID
            }
            Student s = new Student(id, name, age, grade);
            students.add(s);
            totalStudents = students.size();
            return true;
        }

        // update an existing student. returns true if updated, false if not found
        public static boolean updateStudent(String id, String newName, Integer newAge, String newGrade) {
            Student s = findStudentById(id);
            if (s == null) return false;
            if (newName != null && !newName.isBlank()) s.setName(newName);
            if (newAge != null) s.setAge(newAge);
            if (newGrade != null && !newGrade.isBlank()) s.setGrade(newGrade);
            return true;
        }

        // view student details (returns String or null if not found)
        public static String viewStudent(String id) {
            Student s = findStudentById(id);
            return (s == null) ? null : s.toString();
        }

        // return list of all students summary
        public static String listAllStudents() {
            StringBuilder sb = new StringBuilder();
            sb.append("Total students: ").append(totalStudents).append("\n");
            if (students.isEmpty()) {
                sb.append("No students stored yet.\n");
            } else {
                for (Student s : students) {
                    sb.append("- ").append(s.getId())
                            .append(" | ").append(s.getName())
                            .append(" | Age: ").append(s.getAge())
                            .append(" | Grade: ").append(s.getGrade())
                            .append("\n");
                }
            }
            return sb.toString();
        }
    }

    /* -----------------------
       Administrator Interface
       - Menu-driven console UI using Scanner
       - Input validation & error handling included
    */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Student Record Management System ===");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Select option (1-5): ");
            String opt = sc.nextLine().trim();

            switch (opt) {
                case "1":
                    handleAddStudent(sc);
                    break;
                case "2":
                    handleUpdateStudent(sc);
                    break;
                case "3":
                    handleViewStudent(sc);
                    break;
                case "4":
                    System.out.println(StudentManagement.listAllStudents());
                    break;
                case "5":
                    System.out.println("Exiting. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please enter a number between 1 and 5.");
            }

            System.out.println(); // blank line for readability
        }

        sc.close();
    }

    private static void printMenu() {
        System.out.println("\nAdministrator Menu:");
        System.out.println("  1. Add new student");
        System.out.println("  2. Update student information");
        System.out.println("  3. View student details");
        System.out.println("  4. List all students");
        System.out.println("  5. Exit");
    }

    /* --------------------------
       Handler: Add new student
       - prompts for id, name, age, grade
       - validates age is an integer >= 0
    */
    private static void handleAddStudent(Scanner sc) {
        System.out.println("\n-- Add New Student --");
        System.out.print("Enter student ID: ");
        String id = sc.nextLine().trim();
        if (id.isBlank()) {
            System.out.println("Student ID cannot be blank. Operation cancelled.");
            return;
        }

        if (StudentManagement.findStudentById(id) != null) {
            System.out.println("A student with that ID already exists. Use update instead or choose a different ID.");
            return;
        }

        System.out.print("Enter full name: ");
        String name = sc.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("Name cannot be blank. Operation cancelled.");
            return;
        }

        Integer age = null;
        try {
            System.out.print("Enter age: ");
            String ageStr = sc.nextLine().trim();
            age = Integer.parseInt(ageStr);
            if (age < 0) {
                System.out.println("Age cannot be negative. Operation cancelled.");
                return;
            }
        } catch (NumberFormatException nfe) {
            System.out.println("Invalid age. Please enter a valid integer. Operation cancelled.");
            return;
        }

        System.out.print("Enter grade (e.g., A, B+, Year 2): ");
        String grade = sc.nextLine().trim();
        if (grade.isBlank()) grade = "N/A";

        boolean ok = StudentManagement.addStudent(id, name, age, grade);
        if (ok) {
            System.out.println("Student added successfully.");
        } else {
            System.out.println("Failed to add student — duplicate ID or other error.");
        }
    }

    /* --------------------------
       Handler: Update student information
       - prompts for ID, then for each field whether to update
       - robust to invalid age input
    */
    private static void handleUpdateStudent(Scanner sc) {
        System.out.println("\n-- Update Student --");
        System.out.print("Enter student ID to update: ");
        String id = sc.nextLine().trim();
        Student s = StudentManagement.findStudentById(id);
        if (s == null) {
            System.out.println("No student found with ID: " + id);
            return;
        }

        System.out.println("Current details:");
        System.out.println(s.toString());

        System.out.print("Enter new name (leave blank to keep current): ");
        String newName = sc.nextLine().trim();
        if (newName.isBlank()) newName = null;

        Integer newAge = null;
        System.out.print("Enter new age (leave blank to keep current): ");
        String ageStr = sc.nextLine().trim();
        if (!ageStr.isBlank()) {
            try {
                int parsed = Integer.parseInt(ageStr);
                if (parsed < 0) {
                    System.out.println("Age cannot be negative; update aborted.");
                    return;
                }
                newAge = parsed;
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid age input; update aborted.");
                return;
            }
        }

        System.out.print("Enter new grade (leave blank to keep current): ");
        String newGrade = sc.nextLine().trim();
        if (newGrade.isBlank()) newGrade = null;

        boolean updated = StudentManagement.updateStudent(id, newName, newAge, newGrade);
        if (updated) {
            System.out.println("Student updated successfully. New details:");
            System.out.println(StudentManagement.viewStudent(id));
        } else {
            System.out.println("Update failed — student not found.");
        }
    }

    /* --------------------------
       Handler: View student details
       - prompts for ID, displays details or error if not found
    */
    private static void handleViewStudent(Scanner sc) {
        System.out.println("\n-- View Student Details --");
        System.out.print("Enter student ID: ");
        String id = sc.nextLine().trim();
        String details = StudentManagement.viewStudent(id);
        if (details == null) {
            System.out.println("Student with ID '" + id + "' not found.");
        } else {
            System.out.println(details);
        }
    }
}
