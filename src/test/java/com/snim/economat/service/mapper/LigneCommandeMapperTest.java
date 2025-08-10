package com.snim.economat.service.mapper;

import static com.snim.economat.domain.LigneCommandeAsserts.*;
import static com.snim.economat.domain.LigneCommandeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LigneCommandeMapperTest {

    private LigneCommandeMapper ligneCommandeMapper;

    @BeforeEach
    void setUp() {
        ligneCommandeMapper = new LigneCommandeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getLigneCommandeSample1();
        var actual = ligneCommandeMapper.toEntity(ligneCommandeMapper.toDto(expected));
        assertLigneCommandeAllPropertiesEquals(expected, actual);
    }
}
