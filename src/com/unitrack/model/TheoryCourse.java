package com.unitrack.model;
import java.util.*;
public class TheoryCourse extends Course {
    public TheoryCourse(String code, String title, double credit, int capacity) { super(code, title, credit, capacity); }
    @Override public String getType() { return "Theory"; }
    @Override public Map<String,Integer> markComponents() {
        Map<String,Integer> m = new LinkedHashMap<>();
        m.put("Attendance",10); m.put("Class tests",15); m.put("Assignment",5);
        m.put("Mid term",30); m.put("Final",40); return m;
    }
}
