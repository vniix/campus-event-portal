package com.uqu.eventportal.exception;

/** 404 - requested item does not exist */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
