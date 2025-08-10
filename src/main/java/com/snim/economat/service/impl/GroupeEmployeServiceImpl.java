package com.snim.economat.service.impl;

import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.repository.GroupeEmployeRepository;
import com.snim.economat.repository.search.GroupeEmployeSearchRepository;
import com.snim.economat.service.GroupeEmployeService;
import com.snim.economat.service.dto.GroupeEmployeDTO;
import com.snim.economat.service.mapper.GroupeEmployeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.GroupeEmploye}.
 */
@Service
@Transactional
public class GroupeEmployeServiceImpl implements GroupeEmployeService {

    private static final Logger LOG = LoggerFactory.getLogger(GroupeEmployeServiceImpl.class);

    private final GroupeEmployeRepository groupeEmployeRepository;

    private final GroupeEmployeMapper groupeEmployeMapper;

    private final GroupeEmployeSearchRepository groupeEmployeSearchRepository;

    public GroupeEmployeServiceImpl(
        GroupeEmployeRepository groupeEmployeRepository,
        GroupeEmployeMapper groupeEmployeMapper,
        GroupeEmployeSearchRepository groupeEmployeSearchRepository
    ) {
        this.groupeEmployeRepository = groupeEmployeRepository;
        this.groupeEmployeMapper = groupeEmployeMapper;
        this.groupeEmployeSearchRepository = groupeEmployeSearchRepository;
    }

    @Override
    public GroupeEmployeDTO save(GroupeEmployeDTO groupeEmployeDTO) {
        LOG.debug("Request to save GroupeEmploye : {}", groupeEmployeDTO);
        GroupeEmploye groupeEmploye = groupeEmployeMapper.toEntity(groupeEmployeDTO);
        groupeEmploye = groupeEmployeRepository.save(groupeEmploye);
        groupeEmployeSearchRepository.index(groupeEmploye);
        return groupeEmployeMapper.toDto(groupeEmploye);
    }

    @Override
    public GroupeEmployeDTO update(GroupeEmployeDTO groupeEmployeDTO) {
        LOG.debug("Request to update GroupeEmploye : {}", groupeEmployeDTO);
        GroupeEmploye groupeEmploye = groupeEmployeMapper.toEntity(groupeEmployeDTO);
        groupeEmploye = groupeEmployeRepository.save(groupeEmploye);
        groupeEmployeSearchRepository.index(groupeEmploye);
        return groupeEmployeMapper.toDto(groupeEmploye);
    }

    @Override
    public Optional<GroupeEmployeDTO> partialUpdate(GroupeEmployeDTO groupeEmployeDTO) {
        LOG.debug("Request to partially update GroupeEmploye : {}", groupeEmployeDTO);

        return groupeEmployeRepository
            .findById(groupeEmployeDTO.getId())
            .map(existingGroupeEmploye -> {
                groupeEmployeMapper.partialUpdate(existingGroupeEmploye, groupeEmployeDTO);

                return existingGroupeEmploye;
            })
            .map(groupeEmployeRepository::save)
            .map(savedGroupeEmploye -> {
                groupeEmployeSearchRepository.index(savedGroupeEmploye);
                return savedGroupeEmploye;
            })
            .map(groupeEmployeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GroupeEmployeDTO> findOne(Long id) {
        LOG.debug("Request to get GroupeEmploye : {}", id);
        return groupeEmployeRepository.findById(id).map(groupeEmployeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete GroupeEmploye : {}", id);
        groupeEmployeRepository.deleteById(id);
        groupeEmployeSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroupeEmployeDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of GroupeEmployes for query {}", query);
        return groupeEmployeSearchRepository.search(query, pageable).map(groupeEmployeMapper::toDto);
    }
}
