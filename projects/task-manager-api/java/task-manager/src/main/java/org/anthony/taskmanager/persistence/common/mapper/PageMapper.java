package org.anthony.taskmanager.persistence.common.mapper;

import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class PageMapper {

    public <T> DomainPage<T> toDomainPage(Page<T> page) {
        return new DomainPage<>(
            page.getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }
}
