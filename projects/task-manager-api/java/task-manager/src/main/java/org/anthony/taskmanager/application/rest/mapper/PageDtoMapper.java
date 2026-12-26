package org.anthony.taskmanager.application.rest.mapper;

import java.util.function.Function;

import org.anthony.taskmanager.application.rest.dto.PageDto;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
    public interface PageDtoMapper {

        default <S, T> PageDto<T> toDto(
            DomainPage<S> page,
            Function<S, T> mapper
        ) {
            return new PageDto<>(
                page.content().stream()
                .map(mapper)
                .toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages(),
                page.page() == 0,
                page.totalPages() == 0
                || page.page() >= page.totalPages() - 1
            );
        }
    }
