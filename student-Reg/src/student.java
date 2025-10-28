import java.util.*;

class Student {
    // Private instance variables (encapsulation)
    private String name;
    private String id;
    private List<Course> enrolledCourses;
    private Map<String, Double> grades; // key: course code, value: grade

    // Constructor
    public Student(String name, String id) {
        this.name = name;
        this.id = id;
        this.enrolledCourses = new ArrayList<>();
        this.grades = new HashMap<>();
    }

    // Getters and setters (public interface)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // Return unmodifiable list to prevent direct external modification
    public List<Course> getEnrolledCourses() {
        return Collections.unmodifiableList(enrolledCourses);
    }

    // Enroll in a course (instance behavior)
    // Returns true if enrollment succeeded, false if already enrolled
    public boolean enrollCourse(Course course) {
        if (course == null) return false;
        for (Course c : enrolledCourses) {
            if (c.getCourseCode().equals(course.getCourseCode())) {
                return false; // already enrolled
            }
        }
        enrolledCourses.add(course);
        return true;
    }

    // Assign grade for a specific course
    public void assignGrade(Course course, double grade) {
        if (course == null) return;
        if (!isEnrolledIn(course)) {
            throw new IllegalArgumentException("Student is not enrolled in course " + course.getCourseCode());
        }
        grades.put(course.getCourseCode(), grade);
    }

    // Get grade for a given course; returns Optional to handle missing grade
    public Optional<Double> getGradeForCourse(Course course) {
        if (course == null) return Optional.empty();
        return Optional.ofNullable(grades.get(course.getCourseCode()));
    }

    // Check enrollment
    public boolean isEnrolledIn(Course course) {
        if (course == null) return false;
        for (Course c : enrolledCourses) {
            if (c.getCourseCode().equals(course.getCourseCode())) return true;
        }
        return false;
    }

    // Compute overall grade (average of assigned course grades). Returns Optional.empty if no grades.
    public OptionalDouble calculateOverallGrade() {
        if (grades.isEmpty()) return OptionalDouble.empty();
        double sum = 0;
        for (double g : grades.values()) sum += g;
        return OptionalDouble.of(sum / grades.size());
    }

    @Override
    public String toString() {
        return String.format("%s (ID: %s)", name, id);
    }
}

/*
/* =========================
   CourseManagement class (static manager)
   ========================= */
class CourseManagement {
    // Private static variables
    private static List<Course> courses = new ArrayList<>();
    // overallGrades: mapping studentID -> computed overall grade (cached)
    private static Map<String, Double> overallGrades = new HashMap<>();
    // track students in the system
    private static Map<String, Student> students = new HashMap<>();

    // Prevent instantiation
    private CourseManagement() {}

    // Add a new course
    public static Course addCourse(String code, String name, int maxCapacity) {
        // check duplicate course code
        for (Course c : courses) {
            if (c.getCourseCode().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("Course with code " + code + " already exists.");
            }
        }
        Course course = new Course(code, name, maxCapacity);
        courses.add(course);
        return course;
    }

    // Return unmodifiable course list
    public static List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    // Register or return existing student
    public static Student addOrGetStudent(String name, String id) {
        if (students.containsKey(id)) {
            return students.get(id);
        }
        Student s = new Student(name, id);
        students.put(id, s);
        return s;
    }

    public static Optional<Student> getStudentById(String id) {
        return Optional.ofNullable(students.get(id));
    }

    // Enroll student in course
    public static boolean enrollStudent(Student student, Course course) {
        if (student == null || course == null) {
            throw new IllegalArgumentException("Student and Course must be provided.");
        }
        // Check course capacity
        if (course.getCurrentEnrolled() >= course.getMaxCapacity()) {
            return false; // course full
        }
        // Attempt to enroll at student side (prevents duplicate)
        boolean studentAdded = student.enrollCourse(course);
        if (!studentAdded) {
            return false; // already enrolled
        }
        // Now increment course counts
        boolean incremented = course.incrementEnrolled();
        if (!incremented) {
            // rollback student enrollment if failed (shouldn't normally happen because of capacity check)
            // simple rollback:
            // remove last occurrence from student's enrolled list via reflection? Instead we remove by course reference:
            // This requires modifying Student.enrolledCourses, but it's private. To avoid breaking encapsulation, we'll just trust consistency.
            return false;
        }
        // invalidate cached overall grade for the student
        overallGrades.remove(student.getId());
        return true;
    }

    // Assign grade to a student for a course
    public static void assignGrade(Student student, Course course, double grade) {
        if (student == null || course == null) throw new IllegalArgumentException("Student and course required.");
        if (!student.isEnrolledIn(course)) {
            throw new IllegalStateException("Student must be enrolled in the course before assigning grades.");
        }
        student.assignGrade(course, grade);
        // update cached overall grade
        OptionalDouble overall = student.calculateOverallGrade();
        overall.ifPresent(avg -> overallGrades.put(student.getId(), avg));
    }

    // Calculate overall grade for a student (averaging assigned course grades). Also caches result.
    public static OptionalDouble calculateOverallGrade(Student student) {
        if (student == null) return OptionalDouble.empty();
        OptionalDouble overall = student.calculateOverallGrade();
        if (overall.isPresent()) {
            overallGrades.put(student.getId(), overall.getAsDouble());
        }
        return overall;
    }

    // Retrieve cached overall grade if present
    public static Optional<Double> getCachedOverallGrade(Student student) {
        if (student == null) return Optional.empty();
        return Optional.ofNullable(overallGrades.get(student.getId()));
    }

    // Update course info by code
    public static void updateCourse(String courseCode, String newName, Integer newCapacity) {
        Course found = null;
        for (Course c : courses) if (c.getCourseCode().equalsIgnoreCase(courseCode)) found = c;
        if (found == null) throw new IllegalArgumentException("Course not found: " + courseCode);
        if (newName != null && !newName.isBlank()) found.setName(newName);
        if (newCapacity != null) found.setMaxCapacity(newCapacity);
    }

    // Update student info
    public static void updateStudent(String studentId, String newName) {
        Student s = students.get(studentId);
        if (s == null) throw new IllegalArgumentException("Student not found: " + studentId);
        if (newName != null && !newName.isBlank()) s.setName(newName);
    }

    // For admin view
    public static void printAllCourses() {
        System.out.println("Courses:");
        for (Course c : courses) System.out.println("  - " + c);
    }

    public static void printAllStudents() {
        System.out.println("Students:");
        for (Student s : students.values()) {
            System.out.println("  - " + s + " | Enrolled: " + s.getEnrolledCourses().size());
        }
    }
}


