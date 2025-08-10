package com.snim.economat.service.mapper;

import com.snim.economat.domain.Employee;
import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.domain.Population;
import com.snim.economat.service.dto.EmployeeDTO;
import com.snim.economat.service.dto.GroupeEmployeDTO;
import com.snim.economat.service.dto.PopulationDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Employee} and its DTO {@link EmployeeDTO}.
 */
@Mapper(componentModel = "spring")
public interface EmployeeMapper extends EntityMapper<EmployeeDTO, Employee> {
    @Mapping(target = "population", source = "population", qualifiedByName = "populationNom")
    @Mapping(target = "groupe", source = "groupe", qualifiedByName = "groupeEmployeNom")
    EmployeeDTO toDto(Employee s);

    @Named("populationNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    PopulationDTO toDtoPopulationNom(Population population);

    @Named("groupeEmployeNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    GroupeEmployeDTO toDtoGroupeEmployeNom(GroupeEmploye groupeEmploye);
}
