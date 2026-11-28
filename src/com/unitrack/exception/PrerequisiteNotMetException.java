package com.unitrack.exception;
public class PrerequisiteNotMetException extends UniTrackException { public PrerequisiteNotMetException(String c, String p) { super(c + " requires passed prerequisite " + p); } }
