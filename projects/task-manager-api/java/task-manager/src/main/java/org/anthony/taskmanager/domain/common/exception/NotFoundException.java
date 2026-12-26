package org.anthony.taskmanager.domain.common.exception;

public class NotFoundException extends DomainException {

    private static final  String NOT_FOUND_MESSAGE = "Resource not found";

    public NotFoundException(String errorMessage) {
        super(NOT_FOUND_MESSAGE, errorMessage);
    }
}
