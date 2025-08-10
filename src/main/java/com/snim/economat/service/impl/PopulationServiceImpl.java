package com.snim.economat.service.impl;

import com.snim.economat.domain.Population;
import com.snim.economat.repository.PopulationRepository;
import com.snim.economat.repository.search.PopulationSearchRepository;
import com.snim.economat.service.PopulationService;
import com.snim.economat.service.dto.PopulationDTO;
import com.snim.economat.service.mapper.PopulationMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.Population}.
 */
@Service
@Transactional
public class PopulationServiceImpl implements PopulationService {

    private static final Logger LOG = LoggerFactory.getLogger(PopulationServiceImpl.class);

    private final PopulationRepository populationRepository;

    private final PopulationMapper populationMapper;

    private final PopulationSearchRepository populationSearchRepository;

    public PopulationServiceImpl(
        PopulationRepository populationRepository,
        PopulationMapper populationMapper,
        PopulationSearchRepository populationSearchRepository
    ) {
        this.populationRepository = populationRepository;
        this.populationMapper = populationMapper;
        this.populationSearchRepository = populationSearchRepository;
    }

    @Override
    public PopulationDTO save(PopulationDTO populationDTO) {
        LOG.debug("Request to save Population : {}", populationDTO);
        Population population = populationMapper.toEntity(populationDTO);
        population = populationRepository.save(population);
        populationSearchRepository.index(population);
        return populationMapper.toDto(population);
    }

    @Override
    public PopulationDTO update(PopulationDTO populationDTO) {
        LOG.debug("Request to update Population : {}", populationDTO);
        Population population = populationMapper.toEntity(populationDTO);
        population = populationRepository.save(population);
        populationSearchRepository.index(population);
        return populationMapper.toDto(population);
    }

    @Override
    public Optional<PopulationDTO> partialUpdate(PopulationDTO populationDTO) {
        LOG.debug("Request to partially update Population : {}", populationDTO);

        return populationRepository
            .findById(populationDTO.getId())
            .map(existingPopulation -> {
                populationMapper.partialUpdate(existingPopulation, populationDTO);

                return existingPopulation;
            })
            .map(populationRepository::save)
            .map(savedPopulation -> {
                populationSearchRepository.index(savedPopulation);
                return savedPopulation;
            })
            .map(populationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PopulationDTO> findOne(Long id) {
        LOG.debug("Request to get Population : {}", id);
        return populationRepository.findById(id).map(populationMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Population : {}", id);
        populationRepository.deleteById(id);
        populationSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PopulationDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Populations for query {}", query);
        return populationSearchRepository.search(query, pageable).map(populationMapper::toDto);
    }
}
