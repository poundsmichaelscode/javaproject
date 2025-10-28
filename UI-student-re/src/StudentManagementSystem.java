import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * StudentManagementSystem.java
 *
 * A single-file Swing application demonstrating:
 * - Add, Update, View students
 * - Enroll students in courses
 * - Assign grades
 * - Dynamic UI updates and error handling
 *
 * Build: javac StudentManagementSystem.java
 * Run:   java StudentManagementSystem
 *
 * Note: small demo dataset created at startup.
 */
public class StudentManagementSystem extends JFrame {

    // Models
    static class Student {
        String id;
        String name;
        String dob; // YYYY-MM-DD (simple)
        // Map of courseCode -> grade (grade can be null if not assigned)
        Map<String, String> enrollments = new HashMap<>();

        Student(String id, String name, String dob) {
            this.id = id;
            this.name = name;
            this.dob = dob;
        }

        Object[] toRow() {
            return new Object[]{id, name, dob, enrollments.size()};
        }
    }

    // Data stores (in-memory)
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, String> courses = new LinkedHashMap<>(); // code -> title

    // Swing components
    private final DefaultTableModel studentTableModel = new DefaultTableModel(
            new String[]{"Student ID", "Name", "DOB", "Courses Enrolled"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable studentTable = new JTable(studentTableModel);
    private final JButton btnAddStudent = new JButton("Add Student");
    private final JButton btnUpdateStudent = new JButton("Update Student");
    private final JButton btnViewDetails = new JButton("View Student Details");

    // Enrollment panel components
    private final JComboBox<String> cbCourses = new JComboBox<>();
    private final JComboBox<String> cbStudentsForEnroll = new JComboBox<>();
    private final JButton btnEnroll = new JButton("Enroll Student");

    // Grade panel components
    private final JComboBox<String> cbStudentsForGrades = new JComboBox<>();
    private final JComboBox<String> cbStudentCourses = new JComboBox<>();
    private final JTextField tfGrade = new JTextField();
    private final JButton btnAssignGrade = new JButton("Assign Grade");

    public StudentManagementSystem() {
        super("Student Management System - Admin");

        // Initialize demo courses
        courses.put("CSC101","Intro to Computer Science");
        courses.put("MTH101","Calculus I");
        courses.put("ENG101","English Composition");
        courses.put("HIS101","World History");

        // Demo students
        addStudentToModel(new Student("S001","Aisha Bello","2003-05-12"));
        addStudentToModel(new Student("S002","John Doe","2002-11-02"));

        initComponents();
        layoutComponents();
        attachHandlers();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        // Populate course combobox and student comboboxes
        refreshCourseComboBoxes();
        refreshStudentComboBoxes();

        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void layoutComponents() {
        // Top toolbar panel
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topBar.add(btnAddStudent);
        topBar.add(btnUpdateStudent);
        topBar.add(btnViewDetails);

        // Left: Student list
        JPanel leftPanel = new JPanel(new BorderLayout(6,6));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Students"));
        leftPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Right: Tabs for Enrollment and Grades
        JTabbedPane tabbedPane = new JTabbedPane();

        // Enrollment Tab
        JPanel enrollPanel = new JPanel();
        enrollPanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        enrollPanel.add(new JLabel("Select Course:"), c);
        c.gridx = 1; enrollPanel.add(cbCourses, c);
        c.gridx = 0; c.gridy = 1; enrollPanel.add(new JLabel("Select Student:"), c);
        c.gridx = 1; enrollPanel.add(cbStudentsForEnroll, c);
        c.gridx = 1; c.gridy = 2; enrollPanel.add(btnEnroll, c);

        tabbedPane.addTab("Enrollment", enrollPanel);

        // Grades Tab
        JPanel gradesPanel = new JPanel();
        gradesPanel.setLayout(new GridBagLayout());
        c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        gradesPanel.add(new JLabel("Student:"), c);
        c.gridx = 1; gradesPanel.add(cbStudentsForGrades, c);
        c.gridx = 0; c.gridy = 1; gradesPanel.add(new JLabel("Course:"), c);
        c.gridx = 1; gradesPanel.add(cbStudentCourses, c);
        c.gridx = 0; c.gridy = 2; gradesPanel.add(new JLabel("Grade (A-F):"), c);
        c.gridx = 1; tfGrade.setColumns(6); gradesPanel.add(tfGrade, c);
        c.gridx = 1; c.gridy = 3; gradesPanel.add(btnAssignGrade, c);

        tabbedPane.addTab("Grades", gradesPanel);

        // Right panel container
        JPanel rightPanel = new JPanel(new BorderLayout(6,6));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        rightPanel.add(tabbedPane, BorderLayout.CENTER);

        // Main layout
        JPanel main = new JPanel(new BorderLayout(8,8));
        main.add(topBar, BorderLayout.NORTH);
        main.add(leftPanel, BorderLayout.CENTER);
        main.add(rightPanel, BorderLayout.EAST);
        main.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        setContentPane(main);
    }

    private void attachHandlers() {
        // Add Student button
        btnAddStudent.addActionListener(e -> showAddStudentDialog());

        // Update Student button
        btnUpdateStudent.addActionListener(e -> showUpdateStudentDialog());

        // View Details button shows selected student in dialog
        btnViewDetails.addActionListener(e -> showStudentDetailsDialog());

        // Enrollment
        btnEnroll.addActionListener(e -> {
            String courseCode = getSelectedCourseCode();
            String studentId = getSelectedStudentId(cbStudentsForEnroll);
            if (studentId == null || courseCode == null) {
                showError("Please select both a course and a student.");
                return;
            }
            Student s = students.get(studentId);
            if (s.enrollments.containsKey(courseCode)) {
                showError("Student is already enrolled in this course.");
                return;
            }
            s.enrollments.put(courseCode, null); // enrolled, no grade yet
            refreshStudentTable();
            refreshStudentCourseComboForGrades(); // in case selected student is used in grades tab
            JOptionPane.showMessageDialog(this, "Enrolled " + s.name + " in " + courses.get(courseCode));
        });

        // When student selection changes in grades tab, update their course list
        cbStudentsForGrades.addActionListener(e -> refreshStudentCourseComboForGrades());

        // Assign grade
        btnAssignGrade.addActionListener(e -> {
            String sid = getSelectedStudentId(cbStudentsForGrades);
            if (sid == null) { showError("Select a student."); return; }
            String courseCode = getSelectedCourseCodeFromStudentCourses();
            if (courseCode == null) { showError("Select a course that the student is enrolled in."); return; }
            String grade = tfGrade.getText().trim().toUpperCase();
            if (!isValidGrade(grade)) { showError("Enter a valid grade (A, B, C, D, E, F or modifiers like A+, B- not required)."); return; }
            Student s = students.get(sid);
            s.enrollments.put(courseCode, grade);
            refreshStudentTable();
            JOptionPane.showMessageDialog(this, "Assigned grade " + grade + " to " + s.name + " for " + courses.get(courseCode));
        });

        // Table selection populates the update operation (optional UX)
        studentTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                    String sid = (String) studentTableModel.getValueAt(studentTable.getSelectedRow(), 0);
                    // set selection in comboboxes
                    cbStudentsForEnroll.setSelectedItem(formatStudentComboItem(sid));
                    cbStudentsForGrades.setSelectedItem(formatStudentComboItem(sid));
                }
            }
        });
    }

    // ----------------- Utility UI / Data methods -----------------

    private void addStudentToModel(Student s) {
        students.put(s.id, s);
        refreshStudentTable();
        refreshStudentComboBoxes();
    }

    private void refreshStudentTable() {
        // Clear and repopulate
        studentTableModel.setRowCount(0);
        for (Student s : students.values()) {
            studentTableModel.addRow(s.toRow());
        }
    }

    private void refreshCourseComboBoxes() {
        cbCourses.removeAllItems();
        for (Map.Entry<String, String> e : courses.entrySet()) {
            cbCourses.addItem(e.getKey() + " - " + e.getValue());
        }
    }

    private void refreshStudentComboBoxes() {
        cbStudentsForEnroll.removeAllItems();
        cbStudentsForGrades.removeAllItems();
        for (Student s : students.values()) {
            String item = formatStudentComboItem(s.id);
            cbStudentsForEnroll.addItem(item);
            cbStudentsForGrades.addItem(item);
        }
    }

    private String formatStudentComboItem(String studentId) {
        Student s = students.get(studentId);
        return studentId + " - " + s.name;
    }

    private String getSelectedCourseCode() {
        String item = (String) cbCourses.getSelectedItem();
        if (item == null) return null;
        return item.split(" - ")[0];
    }

    private String getSelectedStudentId(JComboBox<String> cb) {
        String sel = (String) cb.getSelectedItem();
        if (sel == null) return null;
        return sel.split(" - ")[0];
    }

    private void refreshStudentCourseComboForGrades() {
        cbStudentCourses.removeAllItems();
        String sid = getSelectedStudentId(cbStudentsForGrades);
        if (sid == null) return;
        Student s = students.get(sid);
        if (s == null) return;
        if (s.enrollments.isEmpty()) {
            cbStudentCourses.addItem("No courses enrolled");
            cbStudentCourses.setEnabled(false);
        } else {
            cbStudentCourses.setEnabled(true);
            for (String courseCode : s.enrollments.keySet()) {
                String grade = s.enrollments.get(courseCode);
                String display = courseCode + " - " + courses.get(courseCode) + (grade == null ? " (no grade)" : " (grade: " + grade + ")");
                cbStudentCourses.addItem(display);
            }
        }
    }

    private String getSelectedCourseCodeFromStudentCourses() {
        String item = (String) cbStudentCourses.getSelectedItem();
        if (item == null) return null;
        if (!cbStudentCourses.isEnabled()) return null;
        return item.split(" - ")[0];
    }

    private boolean isValidGrade(String grade) {
        if (grade == null || grade.isEmpty()) return false;
        // accept single letter A-F
        return grade.matches("[A-F]");
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ----------------- Dialogs for Add / Update / View -----------------

    private void showAddStudentDialog() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Student ID:"), c);
        c.gridx = 1; JTextField tfId = new JTextField(12); panel.add(tfId, c);
        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Full Name:"), c);
        c.gridx = 1; JTextField tfName = new JTextField(20); panel.add(tfName, c);
        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("DOB (YYYY-MM-DD):"), c);
        c.gridx = 1; JTextField tfDob = new JTextField(12); panel.add(tfDob, c);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String id = tfId.getText().trim();
            String name = tfName.getText().trim();
            String dob = tfDob.getText().trim();
            if (id.isEmpty() || name.isEmpty() || dob.isEmpty()) {
                showError("All fields are required.");
                return;
            }
            if (students.containsKey(id)) {
                showError("Student ID already exists.");
                return;
            }
            // Basic validation of DOB
            if (!dob.matches("\\d{4}-\\d{2}-\\d{2}")) {
                showError("DOB must be in format YYYY-MM-DD.");
                return;
            }
            Student s = new Student(id, name, dob);
            addStudentToModel(s);
            JOptionPane.showMessageDialog(this, "Student added: " + name);
        }
    }

    private void showUpdateStudentDialog() {
        // Choose student
        String[] ids = students.keySet().toArray(new String[0]);
        if (ids.length == 0) { showError("No students available to update."); return; }
        String selected = (String) JOptionPane.showInputDialog(this, "Select student to update:",
                "Update Student", JOptionPane.PLAIN_MESSAGE, null, ids, ids[0]);
        if (selected == null) return;
        Student s = students.get(selected);
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Student ID:"), c);
        c.gridx = 1; JTextField tfId = new JTextField(s.id, 12); tfId.setEditable(false); panel.add(tfId, c);
        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Full Name:"), c);
        c.gridx = 1; JTextField tfName = new JTextField(s.name, 20); panel.add(tfName, c);
        c.gridx = 0; c.gridy = 2; panel.add(new JLabel("DOB (YYYY-MM-DD):"), c);
        c.gridx = 1; JTextField tfDob = new JTextField(s.dob, 12); panel.add(tfDob, c);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String name = tfName.getText().trim();
            String dob = tfDob.getText().trim();
            if (name.isEmpty() || dob.isEmpty()) { showError("Fields cannot be empty."); return; }
            if (!dob.matches("\\d{4}-\\d{2}-\\d{2}")) { showError("DOB must be in format YYYY-MM-DD."); return; }
            s.name = name;
            s.dob = dob;
            refreshStudentTable();
            refreshStudentComboBoxes();
            JOptionPane.showMessageDialog(this, "Student updated.");
        }
    }

    private void showStudentDetailsDialog() {
        int sel = studentTable.getSelectedRow();
        if (sel == -1) {
            showError("Please select a student in the table first.");
            return;
        }
        String sid = (String) studentTableModel.getValueAt(sel, 0);
        Student s = students.get(sid);

        JPanel panel = new JPanel(new BorderLayout(8,8));
        JPanel top = new JPanel(new GridLayout(3,1));
        top.add(new JLabel("ID: " + s.id));
        top.add(new JLabel("Name: " + s.name));
        top.add(new JLabel("DOB: " + s.dob));
        panel.add(top, BorderLayout.NORTH);

        // Enrollment/grades
        DefaultTableModel detailsModel = new DefaultTableModel(new String[]{"Course Code", "Course Name", "Grade"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Map.Entry<String, String> e : s.enrollments.entrySet()) {
            detailsModel.addRow(new Object[]{e.getKey(), courses.get(e.getKey()), e.getValue() == null ? "(not assigned)" : e.getValue()});
        }
        JTable detailsTable = new JTable(detailsModel);
        panel.add(new JScrollPane(detailsTable), BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Student Details", JOptionPane.PLAIN_MESSAGE);
    }

    // ----------------- Main -----------------
    public static void main(String[] args) {
        // Create UI on Swing thread
        SwingUtilities.invokeLater(() -> {
            StudentManagementSystem app = new StudentManagementSystem();
            app.setVisible(true);
        });
    }
}
