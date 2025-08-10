package com.snim.economat.service.impl;

import com.snim.economat.domain.JourOuvrable;
import com.snim.economat.repository.JourOuvrableRepository;
import com.snim.economat.repository.search.JourOuvrableSearchRepository;
import com.snim.economat.service.JourOuvrableService;
import com.snim.economat.service.dto.JourOuvrableDTO;
import com.snim.economat.service.mapper.JourOuvrableMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.JourOuvrable}.
 */
@Service
@Transactional
public class JourOuvrableServiceImpl implements JourOuvrableService {

    private static final Logger LOG = LoggerFactory.getLogger(JourOuvrableServiceImpl.class);

    private final JourOuvrableRepository jourOuvrableRepository;

    private final JourOuvrableMapper jourOuvrableMapper;

    private final JourOuvrableSearchRepository jourOuvrableSearchRepository;

    public JourOuvrableServiceImpl(
        JourOuvrableRepository jourOuvrableRepository,
        JourOuvrableMapper jourOuvrableMapper,
        JourOuvrableSearchRepository jourOuvrableSearchRepository
    ) {
        this.jourOuvrableRepository = jourOuvrableRepository;
        this.jourOuvrableMapper = jourOuvrableMapper;
        this.jourOuvrableSearchRepository = jourOuvrableSearchRepository;
    }

    @Override
    public JourOuvrableDTO save(JourOuvrableDTO jourOuvrableDTO) {
        LOG.debug("Request to save JourOuvrable : {}", jourOuvrableDTO);
        JourOuvrable jourOuvrable = jourOuvrableMapper.toEntity(jourOuvrableDTO);
        jourOuvrable = jourOuvrableRepository.save(jourOuvrable);
        jourOuvrableSearchRepository.index(jourOuvrable);
        return jourOuvrableMapper.toDto(jourOuvrable);
    }

    @Override
    public JourOuvrableDTO update(JourOuvrableDTO jourOuvrableDTO) {
        LOG.debug("Request to update JourOuvrable : {}", jourOuvrableDTO);
        JourOuvrable jourOuvrable = jourOuvrableMapper.toEntity(jourOuvrableDTO);
        jourOuvrable = jourOuvrableRepository.save(jourOuvrable);
        jourOuvrableSearchRepository.index(jourOuvrable);
        return jourOuvrableMapper.toDto(jourOuvrable);
    }

    @Override
    public Optional<JourOuvrableDTO> partialUpdate(JourOuvrableDTO jourOuvrableDTO) {
        LOG.debug("Request to partially update JourOuvrable : {}", jourOuvrableDTO);

        return jourOuvrableRepository
            .findById(jourOuvrableDTO.getId())
            .map(existingJourOuvrable -> {
                jourOuvrableMapper.partialUpdate(existingJourOuvrable, jourOuvrableDTO);

                return existingJourOuvrable;
            })
            .map(jourOuvrableRepository::save)
            .map(savedJourOuvrable -> {
                jourOuvrableSearchRepository.index(savedJourOuvrable);
                return savedJourOuvrable;
            })
            .map(jourOuvrableMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<JourOuvrableDTO> findOne(Long id) {
        LOG.debug("Request to get JourOuvrable : {}", id);
        return jourOuvrableRepository.findById(id).map(jourOuvrableMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete JourOuvrable : {}", id);
        jourOuvrableRepository.deleteById(id);
        jourOuvrableSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JourOuvrableDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of JourOuvrables for query {}", query);
        return jourOuvrableSearchRepository.search(query, pageable).map(jourOuvrableMapper::toDto);
    }
}
