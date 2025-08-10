package com.snim.economat.repository;

import com.snim.economat.domain.JourFerie;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the JourFerie entity.
 */
@SuppressWarnings("unused")
@Repository
public interface JourFerieRepository extends JpaRepository<JourFerie, Long>, JpaSpecificationExecutor<JourFerie> {
    boolean existsByDate(java.time.LocalDate date);
}
