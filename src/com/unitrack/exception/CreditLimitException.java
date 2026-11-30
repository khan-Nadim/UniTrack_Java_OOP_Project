package com.unitrack.exception;
public class CreditLimitException extends UniTrackException { public CreditLimitException(double current, double adding, double max) { super("Credit limit exceeded: " + current + " + " + adding + " > " + max); } }
