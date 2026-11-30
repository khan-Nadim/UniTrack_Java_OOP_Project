package com.unitrack.exception;
public class CourseFullException extends UniTrackException { public CourseFullException(String code) { super("Course " + code + " is full"); } }
