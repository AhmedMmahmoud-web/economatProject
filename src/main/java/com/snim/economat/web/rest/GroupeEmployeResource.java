package com.snim.economat.web.rest;

import com.snim.economat.repository.GroupeEmployeRepository;
import com.snim.economat.service.GroupeEmployeQueryService;
import com.snim.economat.service.GroupeEmployeService;
import com.snim.economat.service.criteria.GroupeEmployeCriteria;
import com.snim.economat.service.dto.GroupeEmployeDTO;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.snim.economat.domain.GroupeEmploye}.
 */
@RestController
@RequestMapping("/api/groupe-employes")
public class GroupeEmployeResource {

    private static final Logger LOG = LoggerFactory.getLogger(GroupeEmployeResource.class);

    private static final String ENTITY_NAME = "groupeEmploye";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GroupeEmployeService groupeEmployeService;

    private final GroupeEmployeRepository groupeEmployeRepository;

    private final GroupeEmployeQueryService groupeEmployeQueryService;

    public GroupeEmployeResource(
        GroupeEmployeService groupeEmployeService,
        GroupeEmployeRepository groupeEmployeRepository,
        GroupeEmployeQueryService groupeEmployeQueryService
    ) {
        this.groupeEmployeService = groupeEmployeService;
        this.groupeEmployeRepository = groupeEmployeRepository;
        this.groupeEmployeQueryService = groupeEmployeQueryService;
    }

    /**
     * {@code POST  /groupe-employes} : Create a new groupeEmploye.
     *
     * @param groupeEmployeDTO the groupeEmployeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new groupeEmployeDTO, or with status {@code 400 (Bad Request)} if the groupeEmploye has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GroupeEmployeDTO> createGroupeEmploye(@Valid @RequestBody GroupeEmployeDTO groupeEmployeDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save GroupeEmploye : {}", groupeEmployeDTO);
        if (groupeEmployeDTO.getId() != null) {
            throw new BadRequestAlertException("A new groupeEmploye cannot already have an ID", ENTITY_NAME, "idexists");
        }
        groupeEmployeDTO = groupeEmployeService.save(groupeEmployeDTO);
        return ResponseEntity.created(new URI("/api/groupe-employes/" + groupeEmployeDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, groupeEmployeDTO.getId().toString()))
            .body(groupeEmployeDTO);
    }

    /**
     * {@code PUT  /groupe-employes/:id} : Updates an existing groupeEmploye.
     *
     * @param id the id of the groupeEmployeDTO to save.
     * @param groupeEmployeDTO the groupeEmployeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated groupeEmployeDTO,
     * or with status {@code 400 (Bad Request)} if the groupeEmployeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the groupeEmployeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GroupeEmployeDTO> updateGroupeEmploye(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GroupeEmployeDTO groupeEmployeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update GroupeEmploye : {}, {}", id, groupeEmployeDTO);
        if (groupeEmployeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, groupeEmployeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!groupeEmployeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        groupeEmployeDTO = groupeEmployeService.update(groupeEmployeDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, groupeEmployeDTO.getId().toString()))
            .body(groupeEmployeDTO);
    }

    /**
     * {@code PATCH  /groupe-employes/:id} : Partial updates given fields of an existing groupeEmploye, field will ignore if it is null
     *
     * @param id the id of the groupeEmployeDTO to save.
     * @param groupeEmployeDTO the groupeEmployeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated groupeEmployeDTO,
     * or with status {@code 400 (Bad Request)} if the groupeEmployeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the groupeEmployeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the groupeEmployeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GroupeEmployeDTO> partialUpdateGroupeEmploye(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GroupeEmployeDTO groupeEmployeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update GroupeEmploye partially : {}, {}", id, groupeEmployeDTO);
        if (groupeEmployeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, groupeEmployeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!groupeEmployeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GroupeEmployeDTO> result = groupeEmployeService.partialUpdate(groupeEmployeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, groupeEmployeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /groupe-employes} : get all the groupeEmployes.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of groupeEmployes in body.
     */
    @GetMapping("")
    public ResponseEntity<List<GroupeEmployeDTO>> getAllGroupeEmployes(
        GroupeEmployeCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get GroupeEmployes by criteria: {}", criteria);

        Page<GroupeEmployeDTO> page = groupeEmployeQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /groupe-employes/count} : count all the groupeEmployes.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countGroupeEmployes(GroupeEmployeCriteria criteria) {
        LOG.debug("REST request to count GroupeEmployes by criteria: {}", criteria);
        return ResponseEntity.ok().body(groupeEmployeQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /groupe-employes/:id} : get the "id" groupeEmploye.
     *
     * @param id the id of the groupeEmployeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the groupeEmployeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GroupeEmployeDTO> getGroupeEmploye(@PathVariable("id") Long id) {
        LOG.debug("REST request to get GroupeEmploye : {}", id);
        Optional<GroupeEmployeDTO> groupeEmployeDTO = groupeEmployeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(groupeEmployeDTO);
    }

    /**
     * {@code DELETE  /groupe-employes/:id} : delete the "id" groupeEmploye.
     *
     * @param id the id of the groupeEmployeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroupeEmploye(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete GroupeEmploye : {}", id);
        groupeEmployeService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    /**
     * {@code SEARCH  /groupe-employes/_search?query=:query} : search for the groupeEmploye corresponding
     * to the query.
     *
     * @param query the query of the groupeEmploye search.
     * @param pageable the pagination information.
     * @return the result of the search.
     */
    @GetMapping("/_search")
    public ResponseEntity<List<GroupeEmployeDTO>> searchGroupeEmployes(
        @RequestParam("query") String query,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to search for a page of GroupeEmployes for query {}", query);
        try {
            Page<GroupeEmployeDTO> page = groupeEmployeService.search(query, pageable);
            HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
            return ResponseEntity.ok().headers(headers).body(page.getContent());
        } catch (RuntimeException e) {
            throw ElasticsearchExceptionMapper.mapException(e);
        }
    }
}
