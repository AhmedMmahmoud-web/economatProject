package com.snim.economat.repository;

import com.snim.economat.domain.Commande;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Commande entity.
 */
@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long>, JpaSpecificationExecutor<Commande> {
    default Optional<Commande> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Commande> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Commande> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select commande from Commande commande left join fetch commande.employee",
        countQuery = "select count(commande) from Commande commande"
    )
    Page<Commande> findAllWithToOneRelationships(Pageable pageable);

    @Query("select commande from Commande commande left join fetch commande.employee")
    List<Commande> findAllWithToOneRelationships();

    @Query("select distinct commande from Commande commande " +
           "left join fetch commande.employee " +
           "left join fetch commande.lignes ligne " +
           "left join fetch ligne.produit " +
           "where commande.id =:id")
    Optional<Commande> findOneWithToOneRelationships(@Param("id") Long id);
    
    @Query("select c from Commande c order by c.dateCommande desc")
    Optional<Commande> findTopByOrderByDateCommandeDesc();
    
    /**
     * Récupère le montant total des commandes d'un employé pour le mois en cours
     * @param employeeId ID de l'employé
     * @param startDate Date de début du mois
     * @param endDate Date de fin du mois
     * @return Montant total des commandes pour le mois en cours
     */
    @Query("""
        SELECT COALESCE(SUM(c.montantTotal), 0) 
        FROM Commande c 
        WHERE c.employee.id = :employeeId 
        AND c.dateCommande BETWEEN :startDate AND :endDate
    """)
    BigDecimal sumMontantTotalByEmployeeIdAndDateCommandeBetween(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}
