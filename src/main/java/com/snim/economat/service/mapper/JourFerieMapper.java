package com.snim.economat.service.mapper;

import com.snim.economat.domain.JourFerie;
import com.snim.economat.service.dto.JourFerieDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link JourFerie} and its DTO {@link JourFerieDTO}.
 */
@Mapper(componentModel = "spring")
public interface JourFerieMapper extends EntityMapper<JourFerieDTO, JourFerie> {}
