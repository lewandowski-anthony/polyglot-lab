package org.anthony.taskmanager.persistence.common.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.anthony.taskmanager.domain.common.model.DomainPage;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class PageMapperTest {

    private final PageMapper mapper = new PageMapper();

    @Test
    void shouldConvertSpringPageToDomainPage() {
        var springPage = new PageImpl<>(
            List.of("task-1"),
            PageRequest.of(0, 10),
            1L
        );

        DomainPage<String> result = mapper.toDomainPage(springPage);

        assertThat(result.content()).containsExactly("task-1");
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(1L);
        assertThat(result.totalPages()).isEqualTo(1);
    }
}
