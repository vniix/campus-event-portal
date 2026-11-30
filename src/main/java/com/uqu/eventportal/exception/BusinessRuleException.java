package com.uqu.eventportal.exception;

/** 409/400 - a rule was broken (workshop full, already booked, already checked in...) */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) { super(message); }
}
