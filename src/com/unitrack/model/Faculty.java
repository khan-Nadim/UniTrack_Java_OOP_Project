package com.unitrack.model;

import java.util.*;

public class Faculty extends Person {
    private Designation designation;
    private String department;
    private final List<Course> courses = new ArrayList<>();

    public Faculty(String id, String name, String email, Designation designation, String department) {
        super(id, name, email);
        this.designation = Objects.requireNonNull(designation);
        this.department = department;
    }
    @Override public String getRole() { return "Faculty"; }
    public Designation getDesignation() { return designation; }
    public String getDepartment() { return department; }
    public void setDesignation(Designation designation) { this.designation = Objects.requireNonNull(designation); }
    public void setDepartment(String department) {
        if (department == null || department.isBlank()) throw new IllegalArgumentException("Department is required");
        this.department = department.trim();
    }
    public void addCourse(Course c) { if (!courses.contains(c)) courses.add(c); }
    public List<Course> getCourses() { return Collections.unmodifiableList(courses); }
}
