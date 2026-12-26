package org.anthony.taskmanager.domain.common.model;

public record DomainPageable(
        int page,
        int size
) {
    public DomainPageable {
        if (page < 0) {
            throw new IllegalArgumentException("Page index cannot be negative");
        }

        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than zero");
        }
    }

    public long offset() {
        return (long) page * size;
    }
}