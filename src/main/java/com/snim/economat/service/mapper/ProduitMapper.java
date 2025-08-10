package com.snim.economat.service.mapper;

import com.snim.economat.domain.Produit;
import com.snim.economat.service.dto.ProduitDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Produit} and its DTO {@link ProduitDTO}.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProduitMapper extends EntityMapper<ProduitDTO, Produit> {
    
    @Named("toDto")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "prix", source = "prix")
    @Mapping(target = "stock", source = "stock")
    ProduitDTO toDto(Produit produit);
    
    @Named("toEntity")
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "prix", source = "prix")
    @Mapping(target = "stock", source = "stock")
    Produit toEntity(ProduitDTO produitDTO);
    
    @Named("partialUpdate")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(@MappingTarget Produit target, ProduitDTO source);
}
