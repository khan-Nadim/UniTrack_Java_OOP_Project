package com.unitrack.exception;
public class DuplicateEnrollmentException extends UniTrackException { public DuplicateEnrollmentException(String s, String c) { super(s + " is already enrolled in " + c); } }
