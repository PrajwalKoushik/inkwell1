package com.tap.dao;

/** Wraps SQLException so servlets do not need try/catch around every call. */
public class DAOException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DAOException(String message, Throwable cause) { super(message, cause); }
}
