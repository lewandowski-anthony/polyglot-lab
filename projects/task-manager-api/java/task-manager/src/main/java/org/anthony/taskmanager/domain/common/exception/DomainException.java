package org.anthony.taskmanager.domain.common.exception;

public abstract class DomainException extends RuntimeException {

    private final String errorType;

    public DomainException(String errorType, String errorMessage) {
        super(errorMessage);
        this.errorType = errorType;
    }
}
