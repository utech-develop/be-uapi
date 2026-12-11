package com.unou.application.exception;

/**
 * Base class for application-level errors. Use cases translate DomainException into
 * subclasses of this type so that presentation never needs to know the domain.
 */
public class ApplicationException extends RuntimeException {

    public ApplicationException(String message) {
        super(message);
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}
