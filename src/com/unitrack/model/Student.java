package com.unitrack.model;

import java.util.*;

public class Student extends Person implements Reportable {
    private String program;
    private int semester;
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Student(String id, String name, String email, String program, int semester) {
        super(id, name, email);
        if (program == null || program.isBlank()) throw new IllegalArgumentException("Program is required");
        this.program = program.trim();
        setSemester(semester);
    }
    @Override public String getRole() { return "Student"; }
    public String getProgram() { return program; }
    public void setProgram(String program) {
        if (program == null || program.isBlank()) throw new IllegalArgumentException("Program is required");
        this.program = program.trim();
    }
    public int getSemester() { return semester; }
    public void setSemester(int semester) {
        if (semester < 1 || semester > 12) throw new IllegalArgumentException("Semester must be 1-12");
        this.semester = semester;
    }
    public void addEnrollment(Enrollment e) { enrollments.add(e); }
    public void removeEnrollment(Enrollment e) { enrollments.remove(e); }
    public List<Enrollment> getEnrollments() { return Collections.unmodifiableList(enrollments); }
    public boolean isEnrolledIn(String code, String term) {
        return enrollments.stream().anyMatch(e -> e.getCourse().getCode().equalsIgnoreCase(code)
                && e.getTerm().equalsIgnoreCase(term));
    }
    public boolean hasPassed(String code) {
        return enrollments.stream().anyMatch(e -> e.getCourse().getCode().equalsIgnoreCase(code)
                && e.isGraded() && e.getGradePoint() > 0);
    }
    public double creditsIn(String term) {
        return enrollments.stream().filter(e -> e.getTerm().equalsIgnoreCase(term))
                .mapToDouble(e -> e.getCourse().getCredit()).sum();
    }
    public double cgpa() {
        double points = 0, credits = 0;
        for (Enrollment e : enrollments) if (e.isGraded()) {
            points += e.getGradePoint() * e.getCourse().getCredit();
            credits += e.getCourse().getCredit();
        }
        return credits == 0 ? 0 : points / credits;
    }
    @Override public String generateReport() {
        StringBuilder b = new StringBuilder();
        b.append("\n===== STUDENT TRANSCRIPT =====\n")
         .append(getName()).append(" (").append(getId()).append(")\n")
         .append(program).append(" | Semester ").append(semester).append("\n")
         .append(String.format("%-12s %-24s %7s %7s %7s%n", "Code", "Course", "Credit", "Marks", "Grade"));
        for (Enrollment e : enrollments) {
            b.append(String.format("%-12s %-24s %7.1f %7s %7s%n",
                    e.getCourse().getCode(), e.getCourse().getTitle(), e.getCourse().getCredit(),
                    e.isGraded() ? String.format("%.1f", e.getTotal()) : "-",
                    e.isGraded() ? e.getLetter() : "-"));
        }
        return b.append(String.format("CGPA: %.2f%n", cgpa())).toString();
    }
}
