package com.snim.economat.service.mapper;

import com.snim.economat.domain.Commande;
import com.snim.economat.domain.Facture;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.dto.FactureDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Facture} and its DTO {@link FactureDTO}.
 */
@Mapper(componentModel = "spring")
public interface FactureMapper extends EntityMapper<FactureDTO, Facture> {
    @Mapping(target = "commande", source = "commande", qualifiedByName = "commandeNumeroCommande")
    FactureDTO toDto(Facture s);

    @Named("commandeNumeroCommande")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "numeroCommande", source = "numeroCommande")
    CommandeDTO toDtoCommandeNumeroCommande(Commande commande);
}
