package com.unitrack.service;

import com.unitrack.model.*;
import com.unitrack.exception.*;
import java.time.LocalDate;
import java.util.*;

public class University {
    public static final double MAX_CREDITS = 15.0;
    private String currentTerm = "Spring-2027";
    private LocalDate dropDeadline = LocalDate.now().plusDays(14);
    private final Registry<Student> students = new Registry<>("Student");
    private final Registry<Faculty> faculty = new Registry<>("Faculty");
    private final Map<String,Course> courses = new LinkedHashMap<>();
    private final Map<String,Admin> admins = new LinkedHashMap<>();
    private final List<Enrollment> enrollments = new ArrayList<>();

    public String getCurrentTerm() { return currentTerm; }
    public void setCurrentTerm(String term) { if (term != null && !term.isBlank()) currentTerm = term.trim(); }
    public LocalDate getDropDeadline() { return dropDeadline; }
    public void setDropDeadline(LocalDate deadline) { dropDeadline = Objects.requireNonNull(deadline); }

    public void addAdmin(Admin a) throws UniTrackException {
        if (admins.putIfAbsent(a.getId(), a) != null) throw new UniTrackException("Admin already exists: " + a.getId());
    }
    public Collection<Admin> allAdmins() { return Collections.unmodifiableCollection(admins.values()); }
    public void addStudent(Student s) throws UniTrackException { students.add(s); }
    public void changeStudentId(String oldId, String newId) throws UniTrackException {
        Student target = findStudent(oldId);
        if (newId == null || newId.isBlank()) throw new UniTrackException("New student ID is required.");
        String key = newId.trim().toUpperCase();
        if (admins.containsKey(key) || faculty.all().stream().anyMatch(f -> f.getId().equals(key))
                || students.all().stream().anyMatch(s -> !s.equals(target) && s.getId().equals(key)))
            throw new UniTrackException("This ID is already used by another account: " + key);
        students.updateId(oldId, key);
    }
    public void addFaculty(Faculty f) throws UniTrackException { faculty.add(f); }
    public void addCourse(Course c) throws UniTrackException {
        if (courses.putIfAbsent(c.getCode(), c) != null) throw new UniTrackException("Course already exists: " + c.getCode());
    }
    public void updateCourseLimits(String courseCode, double credit, int capacity) throws UniTrackException {
        Course c = findCourse(courseCode);
        if (!Double.isFinite(credit) || credit <= 0 || credit > 10)
            throw new UniTrackException("Credit must be greater than 0 and no more than 10.");
        if (capacity <= 0 || capacity < c.getEnrollments().size())
            throw new UniTrackException("Capacity must be positive and at least the current enrollment count ("
                    + c.getEnrollments().size() + ").");
        double oldCredit = c.getCredit();
        for (Enrollment e : c.getEnrollments()) {
            double updated = e.getStudent().creditsIn(e.getTerm()) - oldCredit + credit;
            if (updated > MAX_CREDITS)
                throw new UniTrackException("Credit update would exceed the 15-credit limit for student "
                        + e.getStudent().getId() + " in " + e.getTerm() + ".");
        }
        c.setCredit(credit);
        c.setCapacity(capacity);
    }
    public Student findStudent(String id) throws NotFoundException { return students.find(id); }
    public Faculty findFaculty(String id) throws NotFoundException { return faculty.find(id); }
    public Course findCourse(String code) throws NotFoundException {
        if (code == null || code.isBlank()) throw new NotFoundException("Course code is required.");
        Course c = courses.get(code.trim().toUpperCase());
        if (c == null) throw new NotFoundException("Course not found: " + code);
        return c;
    }
    public Person login(String id) throws NotFoundException {
        String key = id.trim().toUpperCase();
        if (admins.containsKey(key)) return admins.get(key);
        try { return faculty.find(key); } catch (NotFoundException ignored) {}
        return students.find(key);
    }
    public void assignInstructor(String courseCode, String facultyId) throws NotFoundException {
        Course c = findCourse(courseCode);
        Faculty f = findFaculty(facultyId);
        c.setInstructor(f);
        f.addCourse(c);
    }
    public Enrollment enroll(String studentId, String courseCode) throws UniTrackException {
        return enroll(studentId, courseCode, currentTerm);
    }
    public Enrollment enroll(String studentId, String courseCode, String term) throws UniTrackException {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        if (s.isEnrolledIn(c.getCode(), term)) throw new DuplicateEnrollmentException(s.getId(), c.getCode());
        if (!c.hasSeat()) throw new CourseFullException(c.getCode());
        for (String pre : c.getPrerequisites()) if (!s.hasPassed(pre))
            throw new PrerequisiteNotMetException(c.getCode(), pre);
        double current = s.creditsIn(term);
        if (current + c.getCredit() > MAX_CREDITS) throw new CreditLimitException(current, c.getCredit(), MAX_CREDITS);
        Enrollment e = new Enrollment(s, c, term);
        s.addEnrollment(e);
        c.addEnrollment(e);
        enrollments.add(e);
        return e;
    }
    public void submitMarks(String facultyId, String studentId, String courseCode,
                            Map<String,Double> marks) throws UniTrackException {
        Faculty f = findFaculty(facultyId);
        Course c = findCourse(courseCode);
        if (!f.equals(c.getInstructor())) throw new UniTrackException("You do not teach " + c.getCode());
        Enrollment e = enrollments.stream().filter(x -> x.getStudent().getId().equalsIgnoreCase(studentId)
                        && x.getCourse().equals(c) && x.getTerm().equalsIgnoreCase(currentTerm))
                .findFirst().orElseThrow(() -> new NotFoundException(studentId + " is not enrolled in " + c.getCode()));
        e.updateMarks(marks);
    }
    public void dropCourse(String studentId, String courseCode) throws UniTrackException {
        if (LocalDate.now().isAfter(dropDeadline))
            throw new UniTrackException("Course drop deadline has passed (" + dropDeadline + ").");
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        Enrollment e = enrollments.stream().filter(x -> x.getStudent().equals(s) && x.getCourse().equals(c)
                        && x.getTerm().equalsIgnoreCase(currentTerm))
                .findFirst().orElseThrow(() -> new NotFoundException(
                        s.getId() + " is not enrolled in " + c.getCode() + " for " + currentTerm));
        if (e.isGraded()) throw new UniTrackException("A graded course cannot be dropped.");
        enrollments.remove(e);
        s.removeEnrollment(e);
        c.removeEnrollment(e);
    }
    public List<Enrollment> courseRoster(String facultyId, String courseCode) throws UniTrackException {
        requireInstructor(facultyId, courseCode);
        Course c = findCourse(courseCode);
        return enrollments.stream().filter(e -> e.getCourse().equals(c)
                && e.getTerm().equalsIgnoreCase(currentTerm)).toList();
    }
    public Enrollment findCurrentEnrollment(String studentId, String courseCode) throws UniTrackException {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        return enrollments.stream().filter(e -> e.getStudent().equals(s) && e.getCourse().equals(c)
                        && e.getTerm().equalsIgnoreCase(currentTerm))
                .findFirst().orElseThrow(() -> new NotFoundException(
                        s.getId() + " is not enrolled in " + c.getCode() + " for " + currentTerm));
    }
    public void requireInstructor(String facultyId, String courseCode) throws UniTrackException {
        Faculty f = findFaculty(facultyId);
        Course c = findCourse(courseCode);
        if (!f.equals(c.getInstructor())) throw new UniTrackException("You are not assigned to " + c.getCode());
    }
    public void markAttendance(String facultyId, String studentId, String courseCode,
                               LocalDate date, boolean present) throws UniTrackException {
        List<Enrollment> roster = courseRoster(facultyId, courseCode);
        Student s = findStudent(studentId);
        Enrollment e = roster.stream().filter(x -> x.getStudent().equals(s)).findFirst()
                .orElseThrow(() -> new NotFoundException(s.getId() + " is not enrolled in " + courseCode
                        + " for " + currentTerm));
        e.markAttendance(date, present);
    }
    public Collection<Student> allStudents() { return students.all(); }
    public Collection<Faculty> allFaculty() { return faculty.all(); }
    public Collection<Course> allCourses() { return Collections.unmodifiableCollection(courses.values()); }
    public List<Enrollment> allEnrollments() { return Collections.unmodifiableList(enrollments); }
    public List<Course> availableCourses() { return courses.values().stream().filter(Course::hasSeat).toList(); }
    public List<Course> coursesOf(String facultyId) throws NotFoundException { return findFaculty(facultyId).getCourses(); }
    public List<Student> rankByCgpa(int n) {
        return students.all().stream().sorted(Comparator.comparingDouble(Student::cgpa).reversed()).limit(n).toList();
    }
    public void restoreEnrollment(Enrollment e) {
        e.getStudent().addEnrollment(e);
        e.getCourse().addEnrollment(e);
        enrollments.add(e);
    }
}
