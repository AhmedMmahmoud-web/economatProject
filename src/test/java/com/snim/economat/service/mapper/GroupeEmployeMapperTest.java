package com.snim.economat.service.mapper;

import static com.snim.economat.domain.GroupeEmployeAsserts.*;
import static com.snim.economat.domain.GroupeEmployeTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GroupeEmployeMapperTest {

    private GroupeEmployeMapper groupeEmployeMapper;

    @BeforeEach
    void setUp() {
        groupeEmployeMapper = new GroupeEmployeMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGroupeEmployeSample1();
        var actual = groupeEmployeMapper.toEntity(groupeEmployeMapper.toDto(expected));
        assertGroupeEmployeAllPropertiesEquals(expected, actual);
    }
}
