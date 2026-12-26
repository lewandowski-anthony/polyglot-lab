package org.anthony.taskmanager.application.rest.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.anthony.taskmanager.application.rest.dto.PageDto;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class PageDtoMapperTest {

    private final PageDtoMapper mapper = Mappers.getMapper(PageDtoMapper.class);

    @Test
    void shouldMapDomainPageToPageDtoAndComputeFlags() {
        DomainPage<String> domainPage = new DomainPage<>(
            List.of("a", "b"),
            1,
            2,
            4L,
            2
        );

        PageDto<String> dto = mapper.toDto(domainPage, String::toUpperCase);

        assertThat(dto.content()).containsExactly("A", "B");
        assertThat(dto.page()).isEqualTo(1);
        assertThat(dto.size()).isEqualTo(2);
        assertThat(dto.totalElements()).isEqualTo(4L);
        assertThat(dto.totalPages()).isEqualTo(2);
        assertThat(dto.first()).isFalse();
        assertThat(dto.last()).isTrue();
    }

    @Test
    void shouldMarkEmptyPageAsFirstAndLast() {
        DomainPage<String> emptyPage = new DomainPage<>(List.of(), 0, 10, 0L, 0);

        PageDto<String> dto = mapper.toDto(emptyPage, s -> s);

        assertThat(dto.content()).isEmpty();
        assertThat(dto.first()).isTrue();
        assertThat(dto.last()).isTrue();
    }
}
