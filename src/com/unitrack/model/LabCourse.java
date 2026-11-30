package com.unitrack.model;
import java.util.*;
public class LabCourse extends Course {
    public LabCourse(String code, String title, double credit, int capacity) { super(code, title, credit, capacity); }
    @Override public String getType() { return "Lab"; }
    @Override public Map<String,Integer> markComponents() {
        Map<String,Integer> m = new LinkedHashMap<>();
        m.put("Attendance",10); m.put("Lab reports",20);
        m.put("Performance & viva",30); m.put("Lab final",40); return m;
    }
}
