package com.unitrack.model;

import com.unitrack.exception.InvalidMarksException;
import java.util.*;

public abstract class Course implements Reportable {
    private final String code, title;
    private double credit;
    private int capacity;
    private Faculty instructor;
    private final Set<String> prerequisites = new LinkedHashSet<>();
    private final List<Enrollment> enrollments = new ArrayList<>();

    protected Course(String code, String title, double credit, int capacity) {
        if (code == null || code.isBlank() || title == null || title.isBlank())
            throw new IllegalArgumentException("Course code and title are required");
        if (credit <= 0 || capacity <= 0) throw new IllegalArgumentException("Credit and capacity must be positive");
        this.code = code.trim().toUpperCase();
        this.title = title.trim();
        this.credit = credit;
        this.capacity = capacity;
    }
    public abstract String getType();
    public abstract Map<String, Integer> markComponents();
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public double getCredit() { return credit; }
    public void setCredit(double credit) {
        if (!Double.isFinite(credit) || credit <= 0) throw new IllegalArgumentException("Credit must be positive");
        this.credit = credit;
    }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        if (capacity < enrollments.size()) throw new IllegalArgumentException("Capacity cannot be below current enrollment count (" + enrollments.size() + ")");
        this.capacity = capacity;
    }
    public Faculty getInstructor() { return instructor; }
    public void setInstructor(Faculty f) { instructor = f; }
    public Set<String> getPrerequisites() { return Collections.unmodifiableSet(prerequisites); }
    public void addPrerequisite(String code) { prerequisites.add(code.trim().toUpperCase()); }
    public void addEnrollment(Enrollment e) { enrollments.add(e); }
    public void removeEnrollment(Enrollment e) { enrollments.remove(e); }
    public List<Enrollment> getEnrollments() { return Collections.unmodifiableList(enrollments); }
    public boolean hasSeat() { return enrollments.size() < capacity; }
    public int seatsLeft() { return capacity - enrollments.size(); }
    public double total(Map<String, Double> marks) throws InvalidMarksException {
        double sum = 0;
        for (var component : markComponents().entrySet()) {
            Double value = marks.get(component.getKey());
            if (value == null) throw new InvalidMarksException("Missing marks for " + component.getKey());
            if (value < 0 || value > component.getValue())
                throw new InvalidMarksException(component.getKey() + " must be 0-" + component.getValue());
            sum += value;
        }
        if (marks.size() != markComponents().size()) throw new InvalidMarksException("Unexpected marks component");
        return sum;
    }
    @Override public String generateReport() {
        double[] values = enrollments.stream().filter(Enrollment::isGraded)
                .mapToDouble(Enrollment::getTotal).toArray();
        StringBuilder b = new StringBuilder("\nCourse report: ").append(code).append(" - ").append(title).append("\n");
        if (values.length == 0) return b.append("No graded enrollments yet.").toString();
        double avg = Arrays.stream(values).average().orElse(0);
        b.append(String.format("Students graded: %d | Average: %.2f | Highest: %.2f | Lowest: %.2f%n",
                values.length, avg, Arrays.stream(values).max().orElse(0), Arrays.stream(values).min().orElse(0)));
        Map<String, Long> distribution = new TreeMap<>();
        for (Enrollment e : enrollments) if (e.isGraded())
            distribution.merge(e.getLetter(), 1L, Long::sum);
        b.append("Grade distribution: ").append(distribution);
        return b.toString();
    }
    @Override public String toString() {
        return String.format("%-12s %-25s %-7s %5.1f credits | seats %d/%d | Teacher: %s",
                code, title, getType(), credit, seatsLeft(), capacity,
                instructor == null ? "Not assigned" : instructor.getName());
    }
}
