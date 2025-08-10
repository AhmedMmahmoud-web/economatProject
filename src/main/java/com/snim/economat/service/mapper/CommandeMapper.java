package com.snim.economat.service.mapper;

import com.snim.economat.domain.*;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.dto.EmployeeDTO;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.dto.ProduitDTO;
import org.mapstruct.AfterMapping;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.*;

/**
 * Mapper for the entity {@link Commande} and its DTO {@link CommandeDTO}.
 */
@Mapper(componentModel = "spring", uses = { EmployeeMapper.class })
public interface CommandeMapper extends EntityMapper<CommandeDTO, Commande> {
    
    @Override
    @Mapping(target = "lignes", ignore = true) // Will be handled manually
    @Mapping(target = "employee", source = "employee")
    abstract CommandeDTO toDto(Commande commande);
    
    @AfterMapping
    default void mapLignesToDto(Commande commande, @MappingTarget CommandeDTO commandeDTO) {
        if (commande.getLignes() != null) {
            commandeDTO.setLignes(
                commande.getLignes().stream()
                    .map(ligne -> {
                        LigneCommandeDTO dto = new LigneCommandeDTO();
                        dto.setId(ligne.getId());
                        dto.setQuantite(ligne.getQuantite());
                        dto.setPrixUnitaire(ligne.getPrixUnitaire());
                        dto.setMontantLigne(ligne.getMontantLigne());
                        if (ligne.getCommande() != null) {
                            dto.setCommandeId(ligne.getCommande().getId());
                        }
                        if (ligne.getProduit() != null) {
                            dto.setProduitId(ligne.getProduit().getId());
                        }
                        return dto;
                    })
                    .collect(Collectors.toList())
            );
        }
    }

    @Override
    @Mapping(target = "lignes", ignore = true) // Will be handled manually
    @Mapping(target = "employee", source = "employee")
    abstract Commande toEntity(CommandeDTO commandeDTO);
    
    @AfterMapping
    default void mapLignesToEntity(CommandeDTO commandeDTO, @MappingTarget Commande commande) {
        if (commandeDTO.getLignes() != null) {
            commande.setLignes(
                commandeDTO.getLignes().stream()
                    .map(ligneDTO -> {
                        LigneCommande ligne = new LigneCommande();
                        ligne.setId(ligneDTO.getId());
                        ligne.setQuantite(ligneDTO.getQuantite());
                        ligne.setPrixUnitaire(ligneDTO.getPrixUnitaire());
                        ligne.setMontantLigne(ligneDTO.getMontantLigne());
                        ligne.setCommande(commande);
                        
                        // Set the produit if produitId is provided
                        if (ligneDTO.getProduitId() != null) {
                            Produit produit = new Produit();
                            produit.setId(ligneDTO.getProduitId());
                            ligne.setProduit(produit);
                        }
                        
                        return ligne;
                    })
                    .collect(Collectors.toSet())
            );
        }
    }
    
    @Override
    default List<Commande> toEntity(List<CommandeDTO> dtoList) {
        if (dtoList == null) {
            return null;
        }
        return dtoList.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }
    
    @Override
    default List<CommandeDTO> toDto(List<Commande> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }
    
    default Commande fromId(Long id) {
        if (id == null) {
            return null;
        }
        Commande commande = new Commande();
        commande.setId(id);
        return commande;
    }
    
    @Named("employeeMatricule")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "matricule", source = "matricule")
    EmployeeDTO toDtoEmployeeMatricule(Employee employee);
    
    @Named("idToEmployee")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    default Employee toEntityId(EmployeeDTO employeeDTO) {
        if (employeeDTO == null) {
            return null;
        }
        Employee employee = new Employee();
        employee.setId(employeeDTO.getId());
        return employee;
    }
}
