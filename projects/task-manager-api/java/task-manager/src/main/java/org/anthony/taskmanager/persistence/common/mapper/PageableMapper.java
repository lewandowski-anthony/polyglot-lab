package org.anthony.taskmanager.persistence.common.mapper;

import org.anthony.taskmanager.domain.common.model.DomainPageable;
import org.mapstruct.Mapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Mapper(componentModel = "spring")
public interface PageableMapper {

    default Pageable toPageable(DomainPageable pageable) {
        return PageRequest.of(
            pageable.page(),
            pageable.size()
        );
    }
}
