package com.unitrack.service;

import com.unitrack.model.*;
import com.unitrack.exception.UniTrackException;

public final class SampleData {
    private SampleData() {}
    public static University create() throws UniTrackException {
        University u = new University();
        u.addAdmin(new Admin("A001","System Admin","admin@unitrack.edu"));
        Faculty f1 = new Faculty("F001","Rahim Ahmed","rahim@unitrack.edu",Designation.ASSISTANT_PROFESSOR,"CSE");
        Faculty f2 = new Faculty("F002","Karim Hasan","karim@unitrack.edu",Designation.LECTURER,"CSE");
        Faculty f3 = new Faculty("F003","Nusrat Jahan","nusrat@unitrack.edu",Designation.SENIOR_LECTURER,"CSE");
        Faculty f4 = new Faculty("F004","Farhana Islam","farhana@unitrack.edu",Designation.ASSISTANT_PROFESSOR,"CSE");
        Faculty f5 = new Faculty("F005","Mahmudul Hasan","mahmud@unitrack.edu",Designation.LECTURER,"CSE");
        u.addFaculty(f1); u.addFaculty(f2); u.addFaculty(f3); u.addFaculty(f4); u.addFaculty(f5);
        u.addStudent(new Student("S001","Nadim Khan","nadim@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S002","Ayesha Rahman","ayesha@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S003","Sakib Hasan","sakib@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S004","Mim Akter","mim@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S005","Tanvir Islam","tanvir@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S006","Raisa Noor","raisa@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S007","Nabil Hossain","nabil@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S008","Tanjila Sultana","tanjila@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S009","Arif Mahmud","arif@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S010","Sadia Afrin","sadia@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S011","Imran Kabir","imran@unitrack.edu","B.Sc. in CSE",3));
        u.addStudent(new Student("S012","Nusrat Tanjim","nusrat.tanjim@unitrack.edu","B.Sc. in CSE",3));
        TheoryCourse c1 = new TheoryCourse("CSE-1101","Programming Fundamentals",3,40);
        TheoryCourse c2 = new TheoryCourse("CSE-1201","Object Oriented Programming",3,40); c2.addPrerequisite("CSE-1101");
        TheoryCourse c3 = new TheoryCourse("CSE-1301","Data Structures",3,35); c3.addPrerequisite("CSE-1201");
        TheoryCourse c4 = new TheoryCourse("MAT-1101","Calculus",3,40);
        LabCourse c5 = new LabCourse("CSE-1102","Programming Lab",1.5,25);
        LabCourse c6 = new LabCourse("CSE-1202","OOP Lab",1.5,25); c6.addPrerequisite("CSE-1102");
        TheoryCourse c7 = new TheoryCourse("CSE-1401","Algorithms",3,35); c7.addPrerequisite("CSE-1301");
        TheoryCourse c8 = new TheoryCourse("CSE-1501","Database Systems",3,40);
        TheoryCourse c9 = new TheoryCourse("CSE-2101","Operating Systems",3,35); c9.addPrerequisite("CSE-1301");
        LabCourse c10 = new LabCourse("CSE-2102","Database Systems Lab",1.5,25);
        for (Course c : new Course[]{c1,c2,c3,c4,c5,c6,c7,c8,c9,c10}) u.addCourse(c);
        u.assignInstructor("CSE-1101","F001"); u.assignInstructor("CSE-1201","F001");
        u.assignInstructor("CSE-1301","F002"); u.assignInstructor("MAT-1101","F003");
        u.assignInstructor("CSE-1102","F002"); u.assignInstructor("CSE-1202","F002");
        u.assignInstructor("CSE-1401","F004"); u.assignInstructor("CSE-1501","F005");
        u.assignInstructor("CSE-2101","F001"); u.assignInstructor("CSE-2102","F004");
        return u;
    }
}
