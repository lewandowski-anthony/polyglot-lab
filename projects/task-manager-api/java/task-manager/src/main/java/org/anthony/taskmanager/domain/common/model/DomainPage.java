package org.anthony.taskmanager.domain.common.model;

import java.util.List;

public record DomainPage<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages
) {
    public DomainPage {
        content = List.copyOf(content);
    }
}
