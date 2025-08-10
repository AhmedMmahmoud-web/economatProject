package com.snim.economat.service.impl;

import com.snim.economat.domain.Commande;
import com.snim.economat.domain.LigneCommande;
import com.snim.economat.repository.CommandeRepository;
import com.snim.economat.repository.LigneCommandeRepository;
import com.snim.economat.repository.search.CommandeSearchRepository;
import com.snim.economat.service.CommandeService;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.mapper.CommandeMapper;
import com.snim.economat.service.mapper.LigneCommandeMapper;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.math.BigDecimal;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.snim.economat.domain.Commande}.
 */
@Service
@Transactional
public class CommandeServiceImpl implements CommandeService {

    private final Logger log = LoggerFactory.getLogger(CommandeServiceImpl.class);
    
    private final CommandeRepository commandeRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final CommandeSearchRepository commandeSearchRepository;
    private final CommandeMapper commandeMapper;
    private final LigneCommandeMapper ligneCommandeMapper;
    private final com.snim.economat.repository.JourFerieRepository jourFerieRepository;

    public CommandeServiceImpl(
        CommandeRepository commandeRepository,
        LigneCommandeRepository ligneCommandeRepository,
        CommandeSearchRepository commandeSearchRepository,
        CommandeMapper commandeMapper,
        LigneCommandeMapper ligneCommandeMapper,
        com.snim.economat.repository.JourFerieRepository jourFerieRepository
    ) {
        this.commandeRepository = commandeRepository;
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.commandeSearchRepository = commandeSearchRepository;
        this.commandeMapper = commandeMapper;
        this.ligneCommandeMapper = ligneCommandeMapper;
        this.jourFerieRepository = jourFerieRepository;
    }

    @Override
    @Transactional
    public CommandeDTO save(CommandeDTO commandeDTO) {
    // Vérification si aujourd'hui est un jour férié
    java.time.LocalDate today = java.time.LocalDate.now();
    if (jourFerieRepository.existsByDate(today)) {
        throw new com.snim.economat.web.rest.errors.BadRequestAlertException(
            "🚫 Aujourd’hui est un jour férié. La création de commande est désactivée.",
            "commande",
            "jourferie"
        );
    }
        log.debug("Request to save Commande : {}", commandeDTO);
        
        // Convertir le DTO en entité
        Commande commande = commandeMapper.toEntity(commandeDTO);
        
        // Sauvegarder la commande d'abord pour obtenir un ID
        Commande savedCommande = commandeRepository.save(commande);
        
        // Gérer les lignes de commande
        if (commandeDTO.getLignes() != null && !commandeDTO.getLignes().isEmpty()) {
            // Create a final reference to use in the lambda
            final Commande finalSavedCommande = savedCommande;
            Set<LigneCommande> lignes = commandeDTO.getLignes().stream()
                .map(ligneDTO -> {
                    LigneCommande ligne = ligneCommandeMapper.toEntity(ligneDTO);
                    ligne.setCommande(finalSavedCommande);
                    return ligne;
                })
                .collect(Collectors.toSet());
            
            // Sauvegarder les lignes de commande
            List<LigneCommande> savedLignes = ligneCommandeRepository.saveAll(lignes);
            savedCommande.setLignes(new HashSet<>(savedLignes));
            
            // Mettre à jour le montant total de la commande
            BigDecimal montantTotal = lignes.stream()
                .map(LigneCommande::getMontantLigne)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            savedCommande.setMontantTotal(montantTotal);
            
            // Mettre à jour la commande
            Commande updatedCommande = commandeRepository.save(savedCommande);
            updatedCommande.setLignes(lignes);
            savedCommande = updatedCommande;
        }
        
        // Index for search
        commandeSearchRepository.index(savedCommande);
        return commandeMapper.toDto(savedCommande);
    }
    
    @Override
    public CommandeDTO update(CommandeDTO commandeDTO) {
        log.debug("Request to update Commande : {}", commandeDTO);
        
        // Delete existing lignes
        ligneCommandeRepository.deleteByCommandeId(commandeDTO.getId());
        
        // Save the updated commande and its lignes
        Commande commande = commandeMapper.toEntity(commandeDTO);
        Commande savedCommande = commandeRepository.save(commande);
        
        // Save the new lignes
        if (commandeDTO.getLignes() != null && !commandeDTO.getLignes().isEmpty()) {
            Set<LigneCommande> lignes = commandeDTO.getLignes().stream()
                .map(ligneDTO -> {
                    LigneCommande ligne = ligneCommandeMapper.toEntity(ligneDTO);
                    ligne.setCommande(savedCommande);
                    return ligne;
                })
                .collect(Collectors.toSet());
            
            List<LigneCommande> savedLignes = ligneCommandeRepository.saveAll(lignes);
            savedCommande.setLignes(new HashSet<>(savedLignes));
            
            // Update the commande with the saved lignes
            commandeRepository.save(savedCommande);
        }
        
        // Update search index
        commandeSearchRepository.index(savedCommande);
        return commandeMapper.toDto(savedCommande);
    }

    @Override
    public Optional<CommandeDTO> partialUpdate(CommandeDTO commandeDTO) {
        log.debug("Request to partially update Commande : {}", commandeDTO);

        return commandeRepository
            .findById(commandeDTO.getId())
            .map(existingCommande -> {
                commandeMapper.partialUpdate(existingCommande, commandeDTO);
                return existingCommande;
            })
            .map(commandeRepository::save)
            .map(savedCommande -> {
                commandeSearchRepository.index(savedCommande);
                return savedCommande;
            })
            .map(commandeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommandeDTO> findAllWithEagerRelationships(Pageable pageable) {
        log.debug("Request to get all Commandes with eager relationships");
        return commandeRepository.findAllWithEagerRelationships(pageable).map(commandeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CommandeDTO> findOne(Long id) {
        log.debug("Request to get Commande : {}", id);
        return commandeRepository.findOneWithEagerRelationships(id).map(commandeMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete Commande : {}", id);
        
        // First delete the lignes
        ligneCommandeRepository.deleteByCommandeId(id);
        
        // Then delete the commande
        commandeRepository.deleteById(id);
        commandeSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommandeDTO> search(String query, Pageable pageable) {
        log.debug("Request to search for a page of Commandes for query {}", query);
        return commandeSearchRepository.search(query, pageable).map(commandeMapper::toDto);
    }
}
