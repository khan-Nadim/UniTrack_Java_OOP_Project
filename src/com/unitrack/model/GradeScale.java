package com.unitrack.model;
public final class GradeScale {
    private GradeScale() {}
    private static final GradeRow[] ROWS = {
        new GradeRow(80,"A+",4.00), new GradeRow(75,"A",3.75), new GradeRow(70,"A-",3.50),
        new GradeRow(65,"B+",3.25), new GradeRow(60,"B",3.00), new GradeRow(55,"B-",2.75),
        new GradeRow(50,"C+",2.50), new GradeRow(45,"C",2.25), new GradeRow(40,"D",2.00),
        new GradeRow(0,"F",0.00)
    };
    public static GradeRow forMarks(double marks) {
        if (marks < 0 || marks > 100) throw new IllegalArgumentException("Marks must be 0-100");
        for (GradeRow r : ROWS) if (marks >= r.minMarks()) return r;
        throw new IllegalArgumentException("Invalid marks");
    }
}
