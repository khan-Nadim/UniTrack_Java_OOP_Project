package com.unitrack.model;

import com.unitrack.exception.InvalidMarksException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class Enrollment {
    private final Student student;
    private final Course course;
    private final String term;
    private Map<String,Double> marks = new LinkedHashMap<>();
    private double total = -1;
    private String letter = "-";
    private double gradePoint;
    private final Map<LocalDate,Boolean> attendance = new TreeMap<>();
    private final List<MarkRevision> markHistory = new ArrayList<>();

    public record MarkRevision(LocalDateTime changedAt, Map<String,Double> marks) {
        public MarkRevision {
            Objects.requireNonNull(changedAt);
            marks = Collections.unmodifiableMap(new LinkedHashMap<>(marks));
        }
    }

    public Enrollment(Student student, Course course, String term) {
        this.student = Objects.requireNonNull(student);
        this.course = Objects.requireNonNull(course);
        this.term = Objects.requireNonNull(term);
    }
    public void setMarks(Map<String,Double> newMarks) throws InvalidMarksException {
        double t = course.total(newMarks);
        GradeRow g = GradeScale.forMarks(t);
        marks = new LinkedHashMap<>(newMarks);
        total = t; letter = g.letter(); gradePoint = g.point();
    }
    public void updateMarks(Map<String,Double> newMarks) throws InvalidMarksException {
        course.total(newMarks); // Validate first so a failed edit does not create a history entry.
        if (isGraded()) markHistory.add(new MarkRevision(LocalDateTime.now(), marks));
        setMarks(newMarks);
    }
    public void restoreMarkRevision(LocalDateTime changedAt, Map<String,Double> oldMarks) {
        markHistory.add(new MarkRevision(changedAt, oldMarks));
    }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public String getTerm() { return term; }
    public Map<String,Double> getMarks() { return Collections.unmodifiableMap(marks); }
    public double getTotal() { return total; }
    public String getLetter() { return letter; }
    public double getGradePoint() { return gradePoint; }
    public boolean isGraded() { return total >= 0; }
    public void markAttendance(LocalDate date, boolean present) { attendance.put(Objects.requireNonNull(date), present); }
    public Map<LocalDate,Boolean> getAttendance() { return Collections.unmodifiableMap(attendance); }
    public List<MarkRevision> getMarkHistory() { return Collections.unmodifiableList(markHistory); }
    @Override public String toString() {
        return student.getId() + " | " + course.getCode() + " | " + term + " | " +
                (isGraded() ? String.format("%.1f (%s)", total, letter) : "Not graded") +
                " | Attendance: " + attendance.values().stream().filter(Boolean::booleanValue).count()
                + "/" + attendance.size() + " classes";
    }
}
