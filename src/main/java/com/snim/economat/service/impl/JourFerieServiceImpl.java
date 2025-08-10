package com.snim.economat.service.impl;

import com.snim.economat.domain.JourFerie;
import com.snim.economat.repository.JourFerieRepository;
import com.snim.economat.repository.search.JourFerieSearchRepository;
import com.snim.economat.service.JourFerieService;
import com.snim.economat.service.dto.JourFerieDTO;
import com.snim.economat.service.mapper.JourFerieMapper;
import java.time.LocalDate;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.JourFerie}.
 */
@Service
@Transactional
public class JourFerieServiceImpl implements JourFerieService {

    private static final Logger LOG = LoggerFactory.getLogger(JourFerieServiceImpl.class);

    private final JourFerieRepository jourFerieRepository;

    private final JourFerieMapper jourFerieMapper;

    private final JourFerieSearchRepository jourFerieSearchRepository;

    public JourFerieServiceImpl(
        JourFerieRepository jourFerieRepository,
        JourFerieMapper jourFerieMapper,
        JourFerieSearchRepository jourFerieSearchRepository
    ) {
        this.jourFerieRepository = jourFerieRepository;
        this.jourFerieMapper = jourFerieMapper;
        this.jourFerieSearchRepository = jourFerieSearchRepository;
    }

    @Override
    public JourFerieDTO save(JourFerieDTO jourFerieDTO) {
        LOG.debug("Request to save JourFerie : {}", jourFerieDTO);
        JourFerie jourFerie = jourFerieMapper.toEntity(jourFerieDTO);
        jourFerie = jourFerieRepository.save(jourFerie);
        jourFerieSearchRepository.index(jourFerie);
        return jourFerieMapper.toDto(jourFerie);
    }

    @Override
    public JourFerieDTO update(JourFerieDTO jourFerieDTO) {
        LOG.debug("Request to update JourFerie : {}", jourFerieDTO);
        JourFerie jourFerie = jourFerieMapper.toEntity(jourFerieDTO);
        jourFerie = jourFerieRepository.save(jourFerie);
        jourFerieSearchRepository.index(jourFerie);
        return jourFerieMapper.toDto(jourFerie);
    }

    @Override
    public Optional<JourFerieDTO> partialUpdate(JourFerieDTO jourFerieDTO) {
        LOG.debug("Request to partially update JourFerie : {}", jourFerieDTO);

        return jourFerieRepository
            .findById(jourFerieDTO.getId())
            .map(existingJourFerie -> {
                jourFerieMapper.partialUpdate(existingJourFerie, jourFerieDTO);

                return existingJourFerie;
            })
            .map(jourFerieRepository::save)
            .map(savedJourFerie -> {
                jourFerieSearchRepository.index(savedJourFerie);
                return savedJourFerie;
            })
            .map(jourFerieMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JourFerieDTO> findOne(Long id) {
        LOG.debug("Request to get JourFerie : {}", id);
        return jourFerieRepository.findById(id).map(jourFerieMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete JourFerie : {}", id);
        jourFerieRepository.deleteById(id);
        jourFerieSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JourFerieDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of JourFeries for query {}", query);
        return jourFerieSearchRepository.search(query, pageable).map(jourFerieMapper::toDto);
    }

    @Override
    public boolean isDateHoliday(LocalDate date) {
        LOG.debug("Request to check if date is a holiday: {}", date);
        // Vérifier si la date existe dans la table des jours fériés
        return jourFerieRepository.existsByDate(date);
    }
}
