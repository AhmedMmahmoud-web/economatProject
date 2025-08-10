package com.snim.economat.service.impl;

import com.snim.economat.domain.Produit;
import com.snim.economat.repository.ProduitRepository;
import com.snim.economat.repository.search.ProduitSearchRepository;
import com.snim.economat.service.ProduitService;
import com.snim.economat.service.dto.ProduitDTO;
import com.snim.economat.service.mapper.ProduitMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.Produit}.
 */
@Service
@Transactional
public class ProduitServiceImpl implements ProduitService {

    private static final Logger LOG = LoggerFactory.getLogger(ProduitServiceImpl.class);

    private final ProduitRepository produitRepository;

    private final ProduitMapper produitMapper;

    private final ProduitSearchRepository produitSearchRepository;

    public ProduitServiceImpl(
        ProduitRepository produitRepository,
        ProduitMapper produitMapper,
        ProduitSearchRepository produitSearchRepository
    ) {
        this.produitRepository = produitRepository;
        this.produitMapper = produitMapper;
        this.produitSearchRepository = produitSearchRepository;
    }

    @Override
    public ProduitDTO save(ProduitDTO produitDTO) {
        LOG.debug("Request to save Produit : {}", produitDTO);
        Produit produit = produitMapper.toEntity(produitDTO);
        produit = produitRepository.save(produit);
        produitSearchRepository.index(produit);
        return produitMapper.toDto(produit);
    }

    @Override
    public ProduitDTO update(ProduitDTO produitDTO) {
        LOG.debug("Request to update Produit : {}", produitDTO);
        Produit produit = produitMapper.toEntity(produitDTO);
        produit = produitRepository.save(produit);
        produitSearchRepository.index(produit);
        return produitMapper.toDto(produit);
    }

    @Override
    public Optional<ProduitDTO> partialUpdate(ProduitDTO produitDTO) {
        LOG.debug("Request to partially update Produit : {}", produitDTO);

        return produitRepository
            .findById(produitDTO.getId())
            .map(existingProduit -> {
                produitMapper.partialUpdate(existingProduit, produitDTO);

                return existingProduit;
            })
            .map(produitRepository::save)
            .map(savedProduit -> {
                produitSearchRepository.index(savedProduit);
                return savedProduit;
            })
            .map(produitMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProduitDTO> findOne(Long id) {
        LOG.debug("Request to get Produit : {}", id);
        return produitRepository.findById(id).map(produitMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Produit : {}", id);
        produitRepository.deleteById(id);
        produitSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Produits for query {}", query);
        return produitSearchRepository.search(query, pageable).map(produitMapper::toDto);
    }
}
