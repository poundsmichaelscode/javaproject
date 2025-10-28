import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Scanner;

public class  CourseManagementApp {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== University Course Enrollment & Grade Management System ===");
        boolean exit = false;

        // Seed sample data (optional)
        try {
            CourseManagement.addCourse("CS101", "Introduction to Programming", 30);
            CourseManagement.addCourse("MTH101", "Calculus I", 25);
        } catch (Exception e) {}

        while (!exit) {
            printMenu();
            System.out.print("Enter option: ");
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleAddCourse();
                    case "2" -> handleAddStudent();
                    case "3" -> handleEnrollStudent();
                    case "4" -> handleAssignGrade();
                    case "5" -> handleCalculateOverallGrade();
                    case "6" -> handleUpdateCourse();
                    case "7" -> handleUpdateStudent();
                    case "8" -> { CourseManagement.printAllCourses(); CourseManagement.printAllStudents(); }
                    case "9" -> {
                        System.out.println("Total enrolled across all courses: " + Course.getTotalEnrolledAcrossCourses());
                    }
                    case "0" -> exit = true;
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (Exception ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
            System.out.println();
        }

        System.out.println("Exiting. Goodbye.");
    }

    private static void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("1. Add new course");
        System.out.println("2. Add/Register student");
        System.out.println("3. Enroll student in course");
        System.out.println("4. Assign grade to student");
        System.out.println("5. Calculate overall grade for student");
        System.out.println("6. Update course info");
        System.out.println("7. Update student info");
        System.out.println("8. List all courses and students");
        System.out.println("9. Show total enrolled across all courses (static)");
        System.out.println("0. Exit");
    }

    private static void handleAddCourse() {
        System.out.print("Course code: ");
        String code = scanner.nextLine().trim();
        System.out.print("Course name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Max capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine().trim());
        Course c = CourseManagement.addCourse(code, name, capacity);
        System.out.println("Added: " + c);
    }

    private static void handleAddStudent() {
        System.out.print("Student name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        Student s = CourseManagement.addOrGetStudent(name, id);
        System.out.println("Registered/Found: " + s);
    }

    private static void handleEnrollStudent() {
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        Optional<Student> so = CourseManagement.getStudentById(id);
        if (so.isEmpty()) { System.out.println("Student not found. Use option 2 to register."); return; }
        Student s = so.get();

        System.out.print("Course code: ");
        String code = scanner.nextLine().trim();
        Course course = findCourseByCode(code);
        if (course == null) { System.out.println("Course not found."); return; }

        boolean ok = CourseManagement.enrollStudent(s, course);
        if (ok) System.out.println("Student enrolled successfully.");
        else System.out.println("Could not enroll student (maybe already enrolled or course full).");
    }

    private static void handleAssignGrade() {
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        Optional<Student> so = CourseManagement.getStudentById(id);
        if (so.isEmpty()) { System.out.println("Student not found."); return; }
        Student s = so.get();

        System.out.print("Course code: ");
        String code = scanner.nextLine().trim();
        Course course = findCourseByCode(code);
        if (course == null) { System.out.println("Course not found."); return; }

        if (!s.isEnrolledIn(course)) { System.out.println("Student is not enrolled in that course."); return; }

        System.out.print("Grade (0-100): ");
        double grade = Double.parseDouble(scanner.nextLine().trim());
        CourseManagement.assignGrade(s, course, grade);
        System.out.println("Grade assigned.");
    }

    private static void handleCalculateOverallGrade() {
        System.out.print("Student ID: ");
        String id = scanner.nextLine().trim();
        Optional<Student> so = CourseManagement.getStudentById(id);
        if (so.isEmpty()) { System.out.println("Student not found."); return; }
        Student s = so.get();

        OptionalDouble overall = CourseManagement.calculateOverallGrade(s);
        if (overall.isPresent()) {
            System.out.printf("Overall grade for %s: %.2f%n", s.getName(), overall.getAsDouble());
        } else {
            System.out.println("No grades assigned yet for this student.");
        }
    }

    private static void handleUpdateCourse() {
        System.out.print("Course code to update: ");
        String code = scanner.nextLine().trim();
        System.out.print("New name (leave blank to skip): ");
        String newName = scanner.nextLine();
        System.out.print("New capacity (leave blank to skip): ");
        String capStr = scanner.nextLine().trim();
        Integer cap = capStr.isBlank() ? null : Integer.parseInt(capStr);
        CourseManagement.updateCourse(code, newName.isBlank() ? null : newName, cap);
        System.out.println("Course updated.");
    }

    private static void handleUpdateStudent() {
        System.out.print("Student ID to update: ");
        String id = scanner.nextLine().trim();
        System.out.print("New name (leave blank to skip): ");
        String newName = scanner.nextLine();
        CourseManagement.updateStudent(id, newName.isBlank() ? null : newName);
        System.out.println("Student updated.");
    }

    private static Course findCourseByCode(String code) {
        for (Course c : CourseManagement.getCourses()) {
            if (c.getCourseCode().equalsIgnoreCase(code)) return c;
        }
        return null;
    }
}
