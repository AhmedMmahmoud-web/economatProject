package com.snim.economat.service.impl;

import com.snim.economat.domain.Employee;
import com.snim.economat.repository.CommandeRepository;
import com.snim.economat.repository.EmployeeRepository;
import com.snim.economat.repository.search.EmployeeSearchRepository;
import com.snim.economat.service.EmployeeService;
import com.snim.economat.service.dto.EmployeeDTO;
import com.snim.economat.service.mapper.EmployeeMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.Employee}.
 */
@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger LOG = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;
    
    private final CommandeRepository commandeRepository;

    private final EmployeeMapper employeeMapper;

    private final EmployeeSearchRepository employeeSearchRepository;

    public EmployeeServiceImpl(
        EmployeeRepository employeeRepository,
        CommandeRepository commandeRepository,
        EmployeeMapper employeeMapper,
        EmployeeSearchRepository employeeSearchRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.commandeRepository = commandeRepository;
        this.employeeMapper = employeeMapper;
        this.employeeSearchRepository = employeeSearchRepository;
    }

    @Override
    public EmployeeDTO save(EmployeeDTO employeeDTO) {
        LOG.debug("Request to save Employee : {}", employeeDTO);
        Employee employee = employeeMapper.toEntity(employeeDTO);
        employee = employeeRepository.save(employee);
        employeeSearchRepository.index(employee);
        return employeeMapper.toDto(employee);
    }

    @Override
    public EmployeeDTO update(EmployeeDTO employeeDTO) {
        LOG.debug("Request to update Employee : {}", employeeDTO);
        Employee employee = employeeMapper.toEntity(employeeDTO);
        employee = employeeRepository.save(employee);
        employeeSearchRepository.index(employee);
        return employeeMapper.toDto(employee);
    }

    @Override
    public Optional<EmployeeDTO> partialUpdate(EmployeeDTO employeeDTO) {
        LOG.debug("Request to partially update Employee : {}", employeeDTO);

        return employeeRepository
            .findById(employeeDTO.getId())
            .map(existingEmployee -> {
                employeeMapper.partialUpdate(existingEmployee, employeeDTO);

                return existingEmployee;
            })
            .map(employeeRepository::save)
            .map(savedEmployee -> {
                employeeSearchRepository.index(savedEmployee);
                return savedEmployee;
            })
            .map(employeeMapper::toDto);
    }

    public Page<EmployeeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return employeeRepository.findAllWithEagerRelationships(pageable).map(employeeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmployeeDTO> findOne(Long id) {
        LOG.debug("Request to get Employee : {}", id);
        return employeeRepository.findOneWithToOneRelationships(id).map(employeeMapper::toDto);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculerDepensesMensuelles(Long employeeId) {
        LOG.debug("Calcul des dépenses mensuelles pour l'employé : {}", employeeId);
        
        // Obtenir la date actuelle
        LocalDate now = LocalDate.now();
        LocalDate debutMois = now.withDayOfMonth(1);
        LocalDate finMois = now.withDayOfMonth(now.lengthOfMonth());
        
        // Récupérer le montant total des commandes pour le mois en cours
        return commandeRepository.sumMontantTotalByEmployeeIdAndDateCommandeBetween(
            employeeId, 
            debutMois, 
            finMois
        );
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Employee : {}", id);
        employeeRepository.deleteById(id);
        employeeSearchRepository.deleteFromIndexById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Employees for query {}", query);
        return employeeSearchRepository.search(query, pageable).map(employeeMapper::toDto);
    }
}
