package com.snim.economat.service.impl;

import com.snim.economat.domain.LigneCommande;
import com.snim.economat.repository.LigneCommandeRepository;
import com.snim.economat.repository.search.LigneCommandeSearchRepository;
import com.snim.economat.service.LigneCommandeService;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.mapper.LigneCommandeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.LigneCommande}.
 */
@Service
@Transactional
public class LigneCommandeServiceImpl implements LigneCommandeService {

    private static final Logger LOG = LoggerFactory.getLogger(LigneCommandeServiceImpl.class);

    private final LigneCommandeRepository ligneCommandeRepository;

    private final LigneCommandeMapper ligneCommandeMapper;

    private final LigneCommandeSearchRepository ligneCommandeSearchRepository;

    public LigneCommandeServiceImpl(
        LigneCommandeRepository ligneCommandeRepository,
        LigneCommandeMapper ligneCommandeMapper,
        LigneCommandeSearchRepository ligneCommandeSearchRepository
    ) {
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.ligneCommandeMapper = ligneCommandeMapper;
        this.ligneCommandeSearchRepository = ligneCommandeSearchRepository;
    }

    @Override
    public LigneCommandeDTO save(LigneCommandeDTO ligneCommandeDTO) {
        LOG.debug("Request to save LigneCommande : {}", ligneCommandeDTO);
        LigneCommande ligneCommande = ligneCommandeMapper.toEntity(ligneCommandeDTO);
        ligneCommande = ligneCommandeRepository.save(ligneCommande);
        ligneCommandeSearchRepository.index(ligneCommande);
        return ligneCommandeMapper.toDto(ligneCommande);
    }

    @Override
    public LigneCommandeDTO update(LigneCommandeDTO ligneCommandeDTO) {
        LOG.debug("Request to update LigneCommande : {}", ligneCommandeDTO);
        LigneCommande ligneCommande = ligneCommandeMapper.toEntity(ligneCommandeDTO);
        ligneCommande = ligneCommandeRepository.save(ligneCommande);
        ligneCommandeSearchRepository.index(ligneCommande);
        return ligneCommandeMapper.toDto(ligneCommande);
    }

    @Override
    public Optional<LigneCommandeDTO> partialUpdate(LigneCommandeDTO ligneCommandeDTO) {
        LOG.debug("Request to partially update LigneCommande : {}", ligneCommandeDTO);

        return ligneCommandeRepository
            .findById(ligneCommandeDTO.getId())
            .map(existingLigneCommande -> {
                ligneCommandeMapper.partialUpdate(existingLigneCommande, ligneCommandeDTO);

                return existingLigneCommande;
            })
            .map(ligneCommandeRepository::save)
            .map(savedLigneCommande -> {
                ligneCommandeSearchRepository.index(savedLigneCommande);
                return savedLigneCommande;
            })
            .map(ligneCommandeMapper::toDto);
    }

    public Page<LigneCommandeDTO> findAllWithEagerRelationships(Pageable pageable) {
        return ligneCommandeRepository.findAllWithEagerRelationships(pageable).map(ligneCommandeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LigneCommandeDTO> findOne(Long id) {
        LOG.debug("Request to get LigneCommande : {}", id);
        return ligneCommandeRepository.findOneWithEagerRelationships(id).map(ligneCommandeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete LigneCommande : {}", id);
        ligneCommandeRepository.deleteById(id);
        ligneCommandeSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LigneCommandeDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of LigneCommandes for query {}", query);
        return ligneCommandeSearchRepository.search(query, pageable).map(ligneCommandeMapper::toDto);
    }
}
