package com.snim.economat.service.mapper;

import com.snim.economat.domain.Population;
import com.snim.economat.service.dto.PopulationDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Population} and its DTO {@link PopulationDTO}.
 */
@Mapper(componentModel = "spring")
public interface PopulationMapper extends EntityMapper<PopulationDTO, Population> {}
