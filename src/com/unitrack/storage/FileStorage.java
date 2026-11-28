package com.unitrack.storage;

import com.unitrack.model.*;
import com.unitrack.service.*;
import com.unitrack.exception.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class FileStorage {
    private final Path dir;
    public FileStorage(String folder) { dir = Paths.get(folder); }

    public boolean hasData() { return Files.exists(dir.resolve("students.csv")); }

    public void save(University u) throws IOException {
        Files.createDirectories(dir);
        try (PrintWriter w = writer("admins.csv")) {
            for (Admin a : u.allAdmins())
                w.println(String.join("|", a.getId(), clean(a.getName()), a.getEmail(),
                        a.getPasswordSalt(), a.getPasswordHash()));
        }
        try (PrintWriter w = writer("students.csv")) {
            for (Student s : u.allStudents())
                w.println(String.join("|", s.getId(), clean(s.getName()), s.getEmail(), clean(s.getProgram()),
                        ""+s.getSemester(), s.getPasswordSalt(), s.getPasswordHash()));
        }
        try (PrintWriter w = writer("faculty.csv")) {
            for (Faculty f : u.allFaculty())
                w.println(String.join("|", f.getId(), clean(f.getName()), f.getEmail(), f.getDesignation().name(),
                        clean(f.getDepartment()), f.getPasswordSalt(), f.getPasswordHash()));
        }
        try (PrintWriter w = writer("courses.csv")) {
            for (Course c : u.allCourses()) {
                String prereq = String.join(";", c.getPrerequisites());
                String teacher = c.getInstructor() == null ? "" : c.getInstructor().getId();
                w.println(String.join("|", c.getType(), c.getCode(), clean(c.getTitle()), ""+c.getCredit(),
                        ""+c.getCapacity(), teacher, prereq));
            }
        }
        try (PrintWriter w = writer("enrollments.csv")) {
            for (Enrollment e : u.allEnrollments()) {
                String marks = e.getMarks().entrySet().stream()
                        .map(x -> x.getKey().replace(";", " ") + ":" + x.getValue())
                        .reduce((a,b) -> a + ";" + b).orElse("");
                String attendance = e.getAttendance().entrySet().stream()
                        .map(x -> x.getKey() + ":" + x.getValue())
                        .reduce((a,b) -> a + ";" + b).orElse("");
                String history = e.getMarkHistory().stream().map(revision -> revision.changedAt() + "~"
                        + revision.marks().entrySet().stream()
                        .map(x -> x.getKey() + ":" + x.getValue()).reduce((a,b) -> a + "," + b).orElse("")
                ).reduce((a,b) -> a + ";" + b).orElse("");
                w.println(String.join("|", e.getStudent().getId(), e.getCourse().getCode(),
                        e.getTerm(), marks, attendance, history));
            }
        }
        Files.writeString(dir.resolve("term.txt"), u.getCurrentTerm());
        Files.writeString(dir.resolve("drop-deadline.txt"), u.getDropDeadline().toString());
    }

    public University loadOrCreate() throws Exception {
        if (!hasData()) return SampleData.create();
        University u = new University();
        if (Files.exists(dir.resolve("term.txt"))) u.setCurrentTerm(Files.readString(dir.resolve("term.txt")).trim());
        Path adminFile = dir.resolve("admins.csv");
        boolean loadedAdmin = false;
        if (Files.exists(adminFile)) for (String line : Files.readAllLines(adminFile)) {
            String[] p = line.split("\\|", -1);
            if (p.length >= 3) {
                Admin a = new Admin(p[0], p[1], p[2]);
                if (p.length >= 5) a.restorePassword(p[3], p[4]);
                u.addAdmin(a);
                loadedAdmin = true;
            }
        }
        if (!loadedAdmin) u.addAdmin(new Admin("A001","System Admin","admin@unitrack.edu"));
        for (String line : Files.readAllLines(dir.resolve("faculty.csv"))) {
            String[] p = line.split("\\|",-1);
            if (p.length >= 5) {
                Faculty f = new Faculty(p[0],p[1],p[2],Designation.valueOf(p[3]),p[4]);
                if (p.length >= 7) f.restorePassword(p[5], p[6]);
                u.addFaculty(f);
            }
        }
        for (String line : Files.readAllLines(dir.resolve("students.csv"))) {
            String[] p = line.split("\\|",-1);
            if (p.length >= 5) {
                Student s = new Student(p[0],p[1],p[2],p[3],Integer.parseInt(p[4]));
                if (p.length >= 7) s.restorePassword(p[5], p[6]);
                u.addStudent(s);
            }
        }
        for (String line : Files.readAllLines(dir.resolve("courses.csv"))) {
            String[] p = line.split("\\|",-1);
            if (p.length >= 7) {
                Course c = p[0].equals("Lab") ? new LabCourse(p[1],p[2],Double.parseDouble(p[3]),Integer.parseInt(p[4]))
                        : new TheoryCourse(p[1],p[2],Double.parseDouble(p[3]),Integer.parseInt(p[4]));
                if (!p[6].isBlank()) for (String pre : p[6].split(";")) c.addPrerequisite(pre);
                u.addCourse(c);
                if (!p[5].isBlank()) u.assignInstructor(p[1],p[5]);
            }
        }
        Path enrollmentFile = dir.resolve("enrollments.csv");
        if (Files.exists(enrollmentFile)) for (String line : Files.readAllLines(enrollmentFile)) {
            String[] p = line.split("\\|",-1);
            if (p.length >= 3) {
                Student s = u.findStudent(p[0]); Course c = u.findCourse(p[1]);
                Enrollment e = new Enrollment(s,c,p[2]);
                if (p.length >= 4 && !p[3].isBlank()) {
                    Map<String,Double> marks = new LinkedHashMap<>();
                    for (String pair : p[3].split(";")) {
                        int k = pair.lastIndexOf(':');
                        if (k > 0) marks.put(pair.substring(0,k),Double.parseDouble(pair.substring(k+1)));
                    }
                    e.setMarks(marks);
                }
                if (p.length >= 5 && !p[4].isBlank()) {
                    for (String entry : p[4].split(";")) {
                        int k = entry.lastIndexOf(':');
                        if (k > 0) e.markAttendance(java.time.LocalDate.parse(entry.substring(0,k)),
                                Boolean.parseBoolean(entry.substring(k + 1)));
                    }
                }
                if (p.length >= 6 && !p[5].isBlank()) {
                    for (String revision : p[5].split(";")) {
                        String[] parts = revision.split("~", 2);
                        if (parts.length != 2) continue;
                        Map<String,Double> oldMarks = new LinkedHashMap<>();
                        for (String pair : parts[1].split(",")) {
                            int k = pair.lastIndexOf(':');
                            if (k > 0) oldMarks.put(pair.substring(0,k), Double.parseDouble(pair.substring(k+1)));
                        }
                        e.restoreMarkRevision(java.time.LocalDateTime.parse(parts[0]), oldMarks);
                    }
                }
                u.restoreEnrollment(e);
            }
        }
        Path dropDeadlineFile = dir.resolve("drop-deadline.txt");
        if (Files.exists(dropDeadlineFile)) u.setDropDeadline(java.time.LocalDate.parse(
                Files.readString(dropDeadlineFile).trim()));
        return u;
    }
    private PrintWriter writer(String name) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(dir.resolve(name)));
    }
    private String clean(String s) { return s.replace("|"," ").replace("\n"," ").trim(); }
}
