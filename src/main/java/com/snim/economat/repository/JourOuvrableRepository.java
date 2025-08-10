package com.snim.economat.repository;

import com.snim.economat.domain.JourOuvrable;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the JourOuvrable entity.
 */
@SuppressWarnings("unused")
@Repository
public interface JourOuvrableRepository extends JpaRepository<JourOuvrable, Long>, JpaSpecificationExecutor<JourOuvrable> {}
