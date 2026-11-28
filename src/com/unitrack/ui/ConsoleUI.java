package com.unitrack.ui;

import com.unitrack.model.*;
import com.unitrack.service.*;
import com.unitrack.exception.*;
import java.util.*;

public class ConsoleUI {
    private final University uni;
    public ConsoleUI(University uni) { this.uni = uni; }

    public void start() {
        System.out.println("==============================================");
        System.out.println("   UniTrack - Course Registration & Results");
        System.out.println("==============================================");
        System.out.println("Demo IDs: Admin A001 | Faculty F001-F005 | Student S001-S012");
        while (true) {
            String id = Input.text("\nEnter your ID (RESET or EXIT): ").toUpperCase();
            if (id.equals("EXIT")) return;
            if (id.equals("RESET")) { resetPassword(); continue; }
            try {
                Person user = uni.login(id);
                if (!authenticate(user)) continue;
                System.out.println("\nWelcome, " + user.getName() + " (" + user.getRole() + ")");
                if (user instanceof Admin a) adminMenu(a);
                else if (user instanceof Faculty f) facultyMenu(f);
                else if (user instanceof Student s) studentMenu(s);
            } catch (NotFoundException e) { System.out.println(" " + e.getMessage()); }
        }
    }
    private boolean authenticate(Person user) {
        if (user.hasPassword()) {
            if (user.verifyPassword(Input.password("Password: "))) return true;
            System.out.println("Incorrect password.");
            return false;
        }
        System.out.println("First login: set a password with at least 8 characters, including a letter and number.");
        return setNewPassword(user, "Create password: ");
    }
    private void resetPassword() {
        try {
            Person user = uni.login(Input.text("Account ID: "));
            if (!user.getEmail().equalsIgnoreCase(Input.text("Registered email: "))) {
                System.out.println("Email does not match. Password was not reset.");
                return;
            }
            setNewPassword(user, "New password: ");
        } catch (NotFoundException e) { System.out.println(e.getMessage()); }
    }
    private boolean setNewPassword(Person user, String prompt) {
        while (true) {
            String password = Input.password(prompt);
            if (!password.equals(Input.password("Confirm password: "))) {
                System.out.println("Passwords do not match. Try again.");
                continue;
            }
            try {
                user.setPassword(password);
                System.out.println("Password saved when you exit the program.");
                return true;
            } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }
    private void changePassword(Person user) {
        if (!user.verifyPassword(Input.password("Current password: "))) {
            System.out.println("Current password is incorrect.");
            return;
        }
        setNewPassword(user, "New password: ");
    }

    private void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. List students  2. List faculty  3. List courses");
            System.out.println("4. Add student    5. Add faculty  6. Add course");
            System.out.println("7. Assign teacher 8. CGPA ranking 9. Search student");
            System.out.println("10. View enrollments 11. Search enrollment 12. Dashboard");
            System.out.println("13. Set drop deadline 14. Edit student 15. Edit faculty");
            System.out.println("16. Edit course limits 17. Change password 18. Change student ID");
            System.out.println("0. Logout");
            int ch = Input.integer("Choose: ", 0, 18);
            try {
                switch (ch) {
                    case 1 -> uni.allStudents().forEach(System.out::println);
                    case 2 -> uni.allFaculty().forEach(System.out::println);
                    case 3 -> uni.allCourses().forEach(System.out::println);
                    case 4 -> addStudent();
                    case 5 -> addFaculty();
                    case 6 -> addCourse();
                    case 7 -> { uni.assignInstructor(Input.text("Course code: "), Input.text("Faculty ID: ")); System.out.println("Teacher assigned."); }
                    case 8 -> uni.rankByCgpa(10).forEach(s -> System.out.printf("%s | %s | CGPA %.2f%n", s.getId(), s.getName(), s.cgpa()));
                    case 9 -> searchStudents();
                    case 10 -> viewEnrollments();
                    case 11 -> searchEnrollments();
                    case 12 -> showDashboard();
                    case 13 -> { uni.setDropDeadline(readDate("New drop deadline (YYYY-MM-DD): ")); System.out.println("Deadline updated."); }
                    case 14 -> editStudent();
                    case 15 -> editFaculty();
                    case 16 -> editCourseLimits();
                    case 17 -> changePassword(admin);
                    case 18 -> changeStudentId();
                    case 0 -> { return; }
                }
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
    }
    private void showDashboard() {
        System.out.println("Students: " + uni.allStudents().size() + " | Faculty: " + uni.allFaculty().size()
                + " | Courses: " + uni.allCourses().size() + " | Enrollments: " + uni.allEnrollments().size());
        System.out.println("Term: " + uni.getCurrentTerm() + " | Drop deadline: " + uni.getDropDeadline());
    }
    private void searchStudents() {
        String q = Input.text("Search by student ID or name: ").toLowerCase();
        List<Student> found = uni.allStudents().stream().filter(s -> s.getId().toLowerCase().contains(q)
                || s.getName().toLowerCase().contains(q)).toList();
        if (found.isEmpty()) System.out.println("No students found."); else found.forEach(System.out::println);
    }
    private void viewEnrollments() {
        if (uni.allEnrollments().isEmpty()) { System.out.println("No enrollments found."); return; }
        uni.allEnrollments().forEach(e -> System.out.println(e.getStudent().getId() + " | "
                + e.getStudent().getName() + " | " + e.getCourse().getCode() + " | " + e.getTerm()));
    }
    private void searchEnrollments() {
        String q = Input.text("Student ID or course code: ").toLowerCase();
        List<Enrollment> found = uni.allEnrollments().stream().filter(e ->
                e.getStudent().getId().toLowerCase().contains(q) || e.getCourse().getCode().toLowerCase().contains(q)).toList();
        if (found.isEmpty()) System.out.println("No matching enrollments."); else found.forEach(System.out::println);
    }
    private void addStudent() throws Exception {
        String id = Input.text("Student ID: ");
        try {
            Student existing = uni.findStudent(id);
            System.out.println("Student ID already exists: " + existing.getId() + ". Enter a different ID.");
            return;
        } catch (NotFoundException ignored) {
            // ID is available; continue collecting the new student's details.
        }
        uni.addStudent(new Student(id, Input.text("Name: "), readEmail("Email: "),
                Input.text("Program: "), Input.integer("Semester (1-12): ", 1, 12)));
        System.out.println("Student added.");
    }
    private void editStudent() throws Exception {
        Student s = uni.findStudent(Input.text("Student ID to edit: "));
        String name = Input.text("New name: "), email = readEmail("New email: "), program = Input.text("New program: ");
        int semester = Input.integer("New semester (1-12): ", 1, 12);
        s.setName(name); s.setEmail(email); s.setProgram(program); s.setSemester(semester);
        System.out.println("Student profile updated.");
    }
    private void addFaculty() throws Exception {
        String id = Input.text("Faculty ID: ");
        try {
            Faculty existing = uni.findFaculty(id);
            System.out.println("Faculty ID already exists: " + existing.getId() + ". Enter a different ID.");
            return;
        } catch (NotFoundException ignored) {
            // ID is available; continue collecting the new faculty member's details.
        }
        String name = Input.text("Name: "), email = readEmail("Email: ");
        Designation[] ds = Designation.values();
        for (int i = 0; i < ds.length; i++) System.out.println((i + 1) + ". " + ds[i]);
        uni.addFaculty(new Faculty(id, name, email, ds[Input.integer("Designation: ", 1, ds.length) - 1],
                Input.text("Department: ")));
        System.out.println("Faculty added.");
    }
    private void editFaculty() throws Exception {
        Faculty f = uni.findFaculty(Input.text("Faculty ID to edit: "));
        String name = Input.text("New name: "), email = readEmail("New email: ");
        Designation[] ds = Designation.values();
        for (int i = 0; i < ds.length; i++) System.out.println((i + 1) + ". " + ds[i]);
        Designation d = ds[Input.integer("Designation: ", 1, ds.length) - 1];
        String dept = Input.text("Department: ");
        f.setName(name); f.setEmail(email); f.setDesignation(d); f.setDepartment(dept);
        System.out.println("Faculty profile updated.");
    }
    private void editCourseLimits() throws Exception {
        String code = Input.text("Course code: ");
        Course c = uni.findCourse(code);
        double credit = Input.decimal("New credit (0.1-10): ", 0.1, 10);
        int capacity = Input.integer("New capacity: ", Math.max(1, c.getEnrollments().size()), 500);
        uni.updateCourseLimits(code, credit, capacity);
        System.out.println("Course credit and capacity updated.");
    }
    private void changeStudentId() throws Exception {
        uni.changeStudentId(Input.text("Current student ID: "), Input.text("New student ID: "));
        System.out.println("Student ID updated.");
    }
    private void addCourse() throws Exception {
        String code = Input.text("Course code: ");
        try {
            Course existing = uni.findCourse(code);
            System.out.println("Course code already exists: " + existing.getCode() + ". Enter a different code.");
            return;
        } catch (NotFoundException ignored) {
            // Code is available; continue collecting the course details.
        }
        String type;
        do { type = Input.text("Type (THEORY/LAB): ").toUpperCase(); }
        while (!type.equals("THEORY") && !type.equals("LAB"));
        String title = Input.text("Title: ");
        double credit = Input.decimal("Credit: ", 0.1, 10);
        int capacity = Input.integer("Capacity: ", 1, 500);
        Course c = type.equals("LAB") ? new LabCourse(code, title, credit, capacity)
                : new TheoryCourse(code, title, credit, capacity);
        String pre = Input.text("Prerequisite course code (or NONE): ");
        if (!pre.equalsIgnoreCase("NONE")) { uni.findCourse(pre); c.addPrerequisite(pre); }
        uni.addCourse(c);
        System.out.println("Course added.");
    }

    private void facultyMenu(Faculty f) {
        while (true) {
            System.out.println("\n--- FACULTY MENU ---");
            System.out.println("1. My courses 2. Course roster 3. Mark attendance 4. Enter/edit marks");
            System.out.println("5. Course report 6. Date attendance list 7. Marks history");
            System.out.println("8. Student marks & attendance report 9. Change password 10. Change student ID 0. Logout");
            int ch = Input.integer("Choose: ", 0, 10);
            try {
                switch (ch) {
                    case 1 -> uni.coursesOf(f.getId()).forEach(System.out::println);
                    case 2 -> showRoster(f);
                    case 3 -> takeAttendance(f);
                    case 4 -> enterMarks(f);
                    case 5 -> courseReport(f);
                    case 6 -> showAttendanceForDate(f);
                    case 7 -> showMarksHistory(f);
                    case 8 -> showFacultyStudentReport(f);
                    case 9 -> changePassword(f);
                    case 10 -> changeStudentId();
                    case 0 -> { return; }
                }
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        }
    }
    private void courseReport(Faculty f) throws Exception {
        String code = Input.text("Course code: "); uni.requireInstructor(f.getId(), code);
        System.out.println(uni.findCourse(code).generateReport());
    }
    private void showRoster(Faculty f) throws Exception {
        List<Enrollment> roster = uni.courseRoster(f.getId(), Input.text("Course code: "));
        if (roster.isEmpty()) System.out.println("No students enrolled for this term.");
        else roster.forEach(e -> System.out.println(e.getStudent().getId() + " | " + e.getStudent().getName()
                + " | Attendance: " + (e.getAttendance().isEmpty() ? "Not recorded" : e.getAttendance())));
    }
    private void takeAttendance(Faculty f) throws Exception {
        String code = Input.text("Course code: ");
        List<Enrollment> roster = uni.courseRoster(f.getId(), code);
        if (roster.isEmpty()) { System.out.println("No students enrolled for this term."); return; }
        java.time.LocalDate date = readDate("Date (YYYY-MM-DD): ");
        for (Enrollment e : roster) {
            int status = Input.integer(e.getStudent().getId() + " " + e.getStudent().getName()
                    + " (1=Present, 2=Absent): ", 1, 2);
            uni.markAttendance(f.getId(), e.getStudent().getId(), code, date, status == 1);
        }
        System.out.println("Attendance saved.");
    }
    private void showAttendanceForDate(Faculty f) throws Exception {
        String code = Input.text("Course code: "); uni.requireInstructor(f.getId(), code);
        java.time.LocalDate date = readDate("Date (YYYY-MM-DD): ");
        List<Enrollment> roster = uni.courseRoster(f.getId(), code);
        for (Enrollment e : roster) {
            Boolean present = e.getAttendance().get(date);
            System.out.println(e.getStudent().getId() + " | " + e.getStudent().getName() + " | "
                    + (present == null ? "Not marked" : present ? "Present" : "Absent"));
        }
    }
    private void enterMarks(Faculty f) throws Exception {
        String sid = Input.text("Student ID: "), code = Input.text("Course code: ");
        uni.requireInstructor(f.getId(), code);
        Enrollment e = uni.findCurrentEnrollment(sid, code);
        if (e.isGraded()) {
            System.out.println("Current marks: " + e.getMarks());
            if (Input.integer("Replace marks? (1=Yes, 2=Cancel): ", 1, 2) == 2) return;
        }
        Map<String,Double> marks = new LinkedHashMap<>();
        for (var component : uni.findCourse(code).markComponents().entrySet())
            marks.put(component.getKey(), Input.decimal(component.getKey() + " (0-" + component.getValue() + "): ", 0, component.getValue()));
        uni.submitMarks(f.getId(), sid, code, marks);
        System.out.println(e.getMarkHistory().isEmpty() ? "Marks saved." : "Marks updated; old version is in history.");
    }
    private void showMarksHistory(Faculty f) throws Exception {
        String sid = Input.text("Student ID: "), code = Input.text("Course code: ");
        uni.requireInstructor(f.getId(), code);
        Enrollment e = uni.findCurrentEnrollment(sid, code);
        System.out.println("Current marks: " + (e.isGraded() ? e.getMarks() + " | " + e.getLetter() : "Not entered"));
        if (e.getMarkHistory().isEmpty()) System.out.println("No previous marks.");
        for (Enrollment.MarkRevision r : e.getMarkHistory()) System.out.println(r.changedAt() + " | " + r.marks());
    }
    private void showFacultyStudentReport(Faculty f) throws Exception {
        String sid = Input.text("Student ID: "), code = Input.text("Course code: ");
        uni.requireInstructor(f.getId(), code);
        Enrollment e = uni.findCurrentEnrollment(sid, code);
        System.out.println(e.getStudent().getName() + " (" + sid + ") | " + code);
        System.out.println("Marks: " + (e.isGraded() ? e.getMarks() + " | Total " + e.getTotal() + " | Grade " + e.getLetter() : "Not entered"));
        int total = e.getAttendance().size();
        int present = (int)e.getAttendance().values().stream().filter(Boolean::booleanValue).count();
        System.out.printf("Attendance: %d/%d present | %d absent | %.1f%%%n", present, total,
                total - present, total == 0 ? 0 : 100.0 * present / total);
        e.getAttendance().forEach((date, status) -> System.out.println(date + " | " + (status ? "Present" : "Absent")));
    }

    private void studentMenu(Student s) {
        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. Available courses 2. Enroll 3. My courses 4. Transcript");
            System.out.println("5. Drop course 6. GPA & attendance report 7. View/update profile 8. Change password 0. Logout");
            int ch = Input.integer("Choose: ", 0, 8);
            try {
                switch (ch) {
                    case 1 -> uni.availableCourses().forEach(System.out::println);
                    case 2 -> { Enrollment e = uni.enroll(s.getId(), Input.text("Course code: ")); System.out.println("Enrolled in " + e.getCourse().getTitle()); }
                    case 3 -> { if (s.getEnrollments().isEmpty()) System.out.println("No enrollments."); else s.getEnrollments().forEach(System.out::println); }
                    case 4 -> System.out.println(s.generateReport());
                    case 5 -> { String code = Input.text("Course code to drop: "); uni.dropCourse(s.getId(), code); System.out.println("Course dropped."); }
                    case 6 -> showStudentProgress(s);
                    case 7 -> studentProfileMenu(s);
                    case 8 -> changePassword(s);
                    case 0 -> { return; }
                }
            } catch (UniTrackException e) { System.out.println("Cannot do that: " + e.getMessage()); }
        }
    }
    private void showStudentProgress(Student s) {
        System.out.printf("CGPA: %.2f%n", s.cgpa());
        int all = 0, presentAll = 0;
        for (Enrollment e : s.getEnrollments()) {
            int present = (int)e.getAttendance().values().stream().filter(Boolean::booleanValue).count();
            int total = e.getAttendance().size();
            System.out.printf("%s | %s | Classes %d | Present %d | Absent %d | %.1f%%%n",
                    e.getCourse().getCode(), e.getTerm(), total, present, total-present,
                    total == 0 ? 0 : 100.0*present/total);
            all += total; presentAll += present;
        }
        if (all == 0) System.out.println("No attendance recorded yet.");
        else System.out.printf("Overall attendance: %d/%d present | %.1f%%%n", presentAll, all, 100.0*presentAll/all);
    }
    private void studentProfileMenu(Student s) {
        System.out.println("ID: " + s.getId() + " | Name: " + s.getName() + " | Email: " + s.getEmail()
                + " | Program: " + s.getProgram() + " | Semester: " + s.getSemester());
        if (Input.integer("1. Update profile 0. Back: ", 0, 1) == 0) return;
        String name = Input.text("New name: "), email = readEmail("New email: "), program = Input.text("New program: ");
        int semester = Input.integer("New semester (1-12): ", 1, 12);
        s.setName(name); s.setEmail(email); s.setProgram(program); s.setSemester(semester);
        System.out.println("Profile updated. Student ID cannot be changed here.");
    }
    private java.time.LocalDate readDate(String prompt) {
        while (true) try { return java.time.LocalDate.parse(Input.text(prompt)); }
        catch (java.time.format.DateTimeParseException e) { System.out.println("Use date format YYYY-MM-DD."); }
    }
    private String readEmail(String prompt) {
        while (true) {
            String email = Input.text(prompt);
            if (email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) return email;
            System.out.println("Enter a valid email address.");
        }
    }
}
