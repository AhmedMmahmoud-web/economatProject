package com.snim.economat.repository;

import com.snim.economat.domain.GroupeEmploye;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the GroupeEmploye entity.
 */
@SuppressWarnings("unused")
@Repository
public interface GroupeEmployeRepository extends JpaRepository<GroupeEmploye, Long>, JpaSpecificationExecutor<GroupeEmploye> {}
