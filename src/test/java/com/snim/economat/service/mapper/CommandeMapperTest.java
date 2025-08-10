package com.snim.economat.service.mapper;

import static com.snim.economat.domain.CommandeAsserts.*;
import static com.snim.economat.domain.CommandeTestSamples.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CommandeMapperTest {

    @Autowired
    private CommandeMapper commandeMapper;

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCommandeSample1();
        var actual = commandeMapper.toEntity(commandeMapper.toDto(expected));
        assertCommandeAllPropertiesEquals(expected, actual);
    }
}
