package com.snim.economat.service.mapper;

import com.snim.economat.domain.*;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.dto.ProduitDTO;

import org.mapstruct.*;
import org.mapstruct.AfterMapping;
import org.mapstruct.MappingTarget;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for the entity {@link LigneCommande} and its DTO {@link LigneCommandeDTO}.
 */
@Mapper(componentModel = "spring", uses = {ProduitMapper.class})
public interface LigneCommandeMapper extends EntityMapper<LigneCommandeDTO, LigneCommande> {
    
    @Override
    @Mapping(target = "commandeId", source = "commande.id")
    @Mapping(target = "produitId", source = "produit.id")
    @Mapping(target = "produit", ignore = true) // We'll handle this manually to avoid circular reference
    @Mapping(target = "commande", ignore = true) // We'll handle this manually to avoid circular reference
    LigneCommandeDTO toDto(LigneCommande ligneCommande);

    @Override
    @Mapping(target = "commande", ignore = true) // Will be set manually
    @Mapping(target = "produit", ignore = true) // Will be set manually
    LigneCommande toEntity(LigneCommandeDTO ligneCommandeDTO);
    
    @AfterMapping
    default void mapCommandeToEntity(LigneCommandeDTO ligneCommandeDTO, @MappingTarget LigneCommande ligneCommande) {
        if (ligneCommandeDTO.getCommandeId() != null) {
            Commande commande = new Commande();
            commande.setId(ligneCommandeDTO.getCommandeId());
            ligneCommande.setCommande(commande);
        }
        
        if (ligneCommandeDTO.getProduitId() != null) {
            Produit produit = new Produit();
            produit.setId(ligneCommandeDTO.getProduitId());
            ligneCommande.setProduit(produit);
        }
    }
    
    @AfterMapping
    default void handleRemoveLigne(Commande commande, @MappingTarget CommandeDTO commandeDTO) {
        // This is a no-op method to handle the removeLigne property
        // The actual implementation would depend on your business logic
    }
    
    @Override
    default List<LigneCommande> toEntity(List<LigneCommandeDTO> dtoList) {
        if (dtoList == null) {
            return null;
        }
        return dtoList.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }
    
    @Override
    default List<LigneCommandeDTO> toDto(List<LigneCommande> entityList) {
        if (entityList == null) {
            return null;
        }
        return entityList.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }
    
    default LigneCommande fromId(Long id) {
        if (id == null) {
            return null;
        }
        LigneCommande ligneCommande = new LigneCommande();
        ligneCommande.setId(id);
        return ligneCommande;
    }
}
