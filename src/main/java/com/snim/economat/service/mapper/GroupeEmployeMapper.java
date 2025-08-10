package com.snim.economat.service.mapper;

import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.service.dto.GroupeEmployeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link GroupeEmploye} and its DTO {@link GroupeEmployeDTO}.
 */
@Mapper(componentModel = "spring")
public interface GroupeEmployeMapper extends EntityMapper<GroupeEmployeDTO, GroupeEmploye> {}
