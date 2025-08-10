package com.snim.economat.repository;

import com.snim.economat.domain.LigneCommande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the LigneCommande entity.
 */
@Repository
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long>, JpaSpecificationExecutor<LigneCommande> {
    default Optional<LigneCommande> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<LigneCommande> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<LigneCommande> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select ligneCommande from LigneCommande ligneCommande left join fetch ligneCommande.commande left join fetch ligneCommande.produit",
        countQuery = "select count(ligneCommande) from LigneCommande ligneCommande"
    )
    Page<LigneCommande> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select ligneCommande from LigneCommande ligneCommande left join fetch ligneCommande.commande left join fetch ligneCommande.produit"
    )
    List<LigneCommande> findAllWithToOneRelationships();

    @Query(
        "select ligneCommande from LigneCommande ligneCommande left join fetch ligneCommande.commande left join fetch ligneCommande.produit where ligneCommande.id =:id"
    )
    Optional<LigneCommande> findOneWithToOneRelationships(@Param("id") Long id);
    
    /**
     * Delete all LigneCommande entities associated with a specific Commande ID.
     *
     * @param commandeId the ID of the Commande whose LigneCommandes should be deleted
     */
    @Modifying
    @Query("DELETE FROM LigneCommande lc WHERE lc.commande.id = :commandeId")
    void deleteByCommandeId(@Param("commandeId") Long commandeId);
}
