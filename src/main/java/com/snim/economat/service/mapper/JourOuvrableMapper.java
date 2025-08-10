package com.snim.economat.service.mapper;

import com.snim.economat.domain.JourOuvrable;
import com.snim.economat.service.dto.JourOuvrableDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link JourOuvrable} and its DTO {@link JourOuvrableDTO}.
 */
@Mapper(componentModel = "spring")
public interface JourOuvrableMapper extends EntityMapper<JourOuvrableDTO, JourOuvrable> {}
