
class Course {
    private String courseCode;
    private String name;
    private int maxCapacity;
    private int currentEnrolled;

    // Static variable tracking total enrolled across all Course instances
    private static int totalEnrolledAcrossCourses = 0;

    // Constructor
    public Course(String courseCode, String name, int maxCapacity) {
        this.courseCode = courseCode;
        this.name = name;
        this.maxCapacity = Math.max(1, maxCapacity); // capacity at least 1
        this.currentEnrolled = 0;
    }

    // Getters (read-only public access to course info)
    public String getCourseCode() { return courseCode; }
    public String getName() { return name; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getCurrentEnrolled() { return currentEnrolled; }

    // Update methods for administrators
    public void setName(String name) { this.name = name; }
    public void setMaxCapacity(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("Capacity must be >= 1");
        this.maxCapacity = capacity;
    }

    // Called when a student enrolls successfully
    // Returns true if incremented, false if capacity reached
    public boolean incrementEnrolled() {
        if (currentEnrolled >= maxCapacity) return false;
        currentEnrolled++;
        totalEnrolledAcrossCourses++;
        return true;
    }

    // Called when a student is removed (not required in brief, but good to have)
    public boolean decrementEnrolled() {
        if (currentEnrolled <= 0) return false;
        currentEnrolled--;
        totalEnrolledAcrossCourses--;
        return true;
    }

    // Static method to retrieve total number of enrolled students across all course instances
    public static int getTotalEnrolledAcrossCourses() {
        return totalEnrolledAcrossCourses;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (Capacity: %d, Enrolled: %d)", courseCode, name, maxCapacity, currentEnrolled);
    }
}
