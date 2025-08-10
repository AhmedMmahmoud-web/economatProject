package com.snim.economat.web.rest;

import com.snim.economat.repository.JourFerieRepository;
import com.snim.economat.service.JourFerieQueryService;
import com.snim.economat.service.JourFerieService;
import com.snim.economat.service.criteria.JourFerieCriteria;
import com.snim.economat.service.dto.JourFerieDTO;
import com.snim.economat.web.rest.errors.BadRequestAlertException;
import com.snim.economat.web.rest.errors.ElasticsearchExceptionMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.snim.economat.domain.JourFerie}.
 */
@RestController
@RequestMapping("/api/jour-feries")
public class JourFerieResource {

    private static final Logger LOG = LoggerFactory.getLogger(JourFerieResource.class);

    private static final String ENTITY_NAME = "jourFerie";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;
    
    private static class IsHolidayResponse {
        private final boolean holiday;
        
        public IsHolidayResponse(boolean holiday) {
            this.holiday = holiday;
        }
        
        public boolean isHoliday() {
            return holiday;
        }
    }

    private final JourFerieService jourFerieService;

    private final JourFerieRepository jourFerieRepository;

    private final JourFerieQueryService jourFerieQueryService;

    public JourFerieResource(
        JourFerieService jourFerieService,
        JourFerieRepository jourFerieRepository,
        JourFerieQueryService jourFerieQueryService
    ) {
        this.jourFerieService = jourFerieService;
        this.jourFerieRepository = jourFerieRepository;
        this.jourFerieQueryService = jourFerieQueryService;
    }

    /**
     * {@code POST  /jour-feries} : Create a new jourFerie.
     *
     * @param jourFerieDTO the jourFerieDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new jourFerieDTO, or with status {@code 400 (Bad Request)} if the jourFerie has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<JourFerieDTO> createJourFerie(@Valid @RequestBody JourFerieDTO jourFerieDTO) throws URISyntaxException {
        LOG.debug("REST request to save JourFerie : {}", jourFerieDTO);
        if (jourFerieDTO.getId() != null) {
            throw new BadRequestAlertException("A new jourFerie cannot already have an ID", ENTITY_NAME, "idexists");
        }
        jourFerieDTO = jourFerieService.save(jourFerieDTO);
        return ResponseEntity.created(new URI("/api/jour-feries/" + jourFerieDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, jourFerieDTO.getId().toString()))
            .body(jourFerieDTO);
    }

    /**
     * {@code PUT  /jour-feries/:id} : Updates an existing jourFerie.
     *
     * @param id the id of the jourFerieDTO to save.
     * @param jourFerieDTO the jourFerieDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated jourFerieDTO,
     * or with status {@code 400 (Bad Request)} if the jourFerieDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the jourFerieDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<JourFerieDTO> updateJourFerie(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody JourFerieDTO jourFerieDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update JourFerie : {}, {}", id, jourFerieDTO);
        if (jourFerieDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, jourFerieDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!jourFerieRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        jourFerieDTO = jourFerieService.update(jourFerieDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, jourFerieDTO.getId().toString()))
            .body(jourFerieDTO);
    }

    /**
     * {@code PATCH  /jour-feries/:id} : Partial updates given fields of an existing jourFerie, field will ignore if it is null
     *
     * @param id the id of the jourFerieDTO to save.
     * @param jourFerieDTO the jourFerieDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated jourFerieDTO,
     * or with status {@code 400 (Bad Request)} if the jourFerieDTO is not valid,
     * or with status {@code 404 (Not Found)} if the jourFerieDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the jourFerieDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<JourFerieDTO> partialUpdateJourFerie(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody JourFerieDTO jourFerieDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update JourFerie partially : {}, {}", id, jourFerieDTO);
        if (jourFerieDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, jourFerieDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!jourFerieRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<JourFerieDTO> result = jourFerieService.partialUpdate(jourFerieDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, jourFerieDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /jour-feries} : get all the jourFeries.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of jourFeries in body.
     */
    @GetMapping("")
    public ResponseEntity<List<JourFerieDTO>> getAllJourFeries(
        JourFerieCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get JourFeries by criteria: {}", criteria);

        Page<JourFerieDTO> page = jourFerieQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /jour-feries/count} : count all the jourFeries.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countJourFeries(JourFerieCriteria criteria) {
        LOG.debug("REST request to count JourFeries by criteria: {}", criteria);
        return ResponseEntity.ok().body(jourFerieQueryService.countByCriteria(criteria));
    }

    /**
     * Vérifie si aujourd'hui est un jour férié
     * @return ResponseEntity avec un objet contenant un booléen indiquant si c'est un jour férié
     */
    @GetMapping("/today-is-holiday")
    public ResponseEntity<IsHolidayResponse> isTodayHoliday() {
        LOG.debug("REST request to check if today is a holiday");
        boolean isHoliday = jourFerieService.isDateHoliday(LocalDate.now());
        return ResponseEntity.ok(new IsHolidayResponse(isHoliday));
    }

    /**
     * {@code GET  /jour-feries/:id} : get the "id" jourFerie.
     *
     * @param id the id of the jourFerieDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the jourFerieDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<JourFerieDTO> getJourFerie(@PathVariable Long id) {
        LOG.debug("REST request to get JourFerie : {}", id);
        Optional<JourFerieDTO> jourFerieDTO = jourFerieService.findOne(id);
        return ResponseUtil.wrapOrNotFound(jourFerieDTO);
    }

    /**
     * {@code DELETE  /jour-feries/:id} : delete the "id" jourFerie.
     *
     * @param id the id of the jourFerieDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJourFerie(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete JourFerie : {}", id);
        jourFerieService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /jour-feries/_search?query=:query} : search for the jourFerie corresponding
     * to the query.
     *
     * @param query the query of the jourFerie search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<JourFerieDTO>> searchJourFeries(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of JourFeries for query {}", query);
        try {
            Page<JourFerieDTO> page = jourFerieService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
