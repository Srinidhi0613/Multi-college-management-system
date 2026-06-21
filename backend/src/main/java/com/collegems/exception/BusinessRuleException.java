package com.collegems.exception;

/**
 * Thrown when an operation violates a business rule,
 * e.g. deleting a college that still has dependent students.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
