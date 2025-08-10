package com.snim.economat.service.mapper;

import static com.snim.economat.domain.JourFerieAsserts.*;
import static com.snim.economat.domain.JourFerieTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JourFerieMapperTest {

    private JourFerieMapper jourFerieMapper;

    @BeforeEach
    void setUp() {
        jourFerieMapper = new JourFerieMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getJourFerieSample1();
        var actual = jourFerieMapper.toEntity(jourFerieMapper.toDto(expected));
        assertJourFerieAllPropertiesEquals(expected, actual);
    }
}
