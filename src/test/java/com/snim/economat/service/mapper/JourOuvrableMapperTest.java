package com.snim.economat.service.mapper;

import static com.snim.economat.domain.JourOuvrableAsserts.*;
import static com.snim.economat.domain.JourOuvrableTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JourOuvrableMapperTest {

    private JourOuvrableMapper jourOuvrableMapper;

    @BeforeEach
    void setUp() {
        jourOuvrableMapper = new JourOuvrableMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getJourOuvrableSample1();
        var actual = jourOuvrableMapper.toEntity(jourOuvrableMapper.toDto(expected));
        assertJourOuvrableAllPropertiesEquals(expected, actual);
    }
}
