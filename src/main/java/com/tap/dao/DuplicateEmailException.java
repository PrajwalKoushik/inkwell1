package com.tap.dao;

public class DuplicateEmailException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DuplicateEmailException() { super("That email is already registered."); }
}
