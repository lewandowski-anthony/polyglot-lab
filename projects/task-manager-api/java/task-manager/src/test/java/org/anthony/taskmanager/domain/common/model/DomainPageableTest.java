package org.anthony.taskmanager.domain.common.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DomainPageableTest {

    @Test
    void shouldCreatePageableAndComputeOffsetWhenArgumentsAreValid() {
        DomainPageable pageable = new DomainPageable(2, 15);

        assertThat(pageable.page()).isEqualTo(2);
        assertThat(pageable.size()).isEqualTo(15);
        assertThat(pageable.offset()).isEqualTo(30L);
    }

    @Test
    void shouldThrowExceptionWhenPageIndexIsNegative() {
        assertThatThrownBy(() -> new DomainPageable(-1, 10))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("negative");
    }

    @Test
    void shouldThrowExceptionWhenPageSizeIsZeroOrNegative() {
        assertThatThrownBy(() -> new DomainPageable(0, 0))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DomainPageable(0, -5))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
