package com.snim.economat.web.rest;

import static com.snim.economat.domain.PopulationAsserts.*;
import static com.snim.economat.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snim.economat.IntegrationTest;
import com.snim.economat.domain.Population;
import com.snim.economat.repository.PopulationRepository;
import com.snim.economat.repository.search.PopulationSearchRepository;
import com.snim.economat.service.dto.PopulationDTO;
import com.snim.economat.service.mapper.PopulationMapper;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link PopulationResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class PopulationResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Integer DEFAULT_QUOTA_MENSUEL = 0;
    private static final Integer UPDATED_QUOTA_MENSUEL = 1;
    private static final Integer SMALLER_QUOTA_MENSUEL = 0 - 1;

    private static final String ENTITY_API_URL = "/api/populations";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/populations/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PopulationRepository populationRepository;

    @Autowired
    private PopulationMapper populationMapper;

    @Autowired
    private PopulationSearchRepository populationSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPopulationMockMvc;

    private Population population;

    private Population insertedPopulation;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Population createEntity() {
        return new Population().nom(DEFAULT_NOM).description(DEFAULT_DESCRIPTION).quotaMensuel(DEFAULT_QUOTA_MENSUEL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Population createUpdatedEntity() {
        return new Population().nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).quotaMensuel(UPDATED_QUOTA_MENSUEL);
    }

    @BeforeEach
    void initTest() {
        population = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedPopulation != null) {
            populationRepository.delete(insertedPopulation);
            populationSearchRepository.delete(insertedPopulation);
            insertedPopulation = null;
        }
    }

    @Test
    @Transactional
    void createPopulation() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);
        var returnedPopulationDTO = om.readValue(
            restPopulationMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(populationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PopulationDTO.class
        );

        // Validate the Population in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPopulation = populationMapper.toEntity(returnedPopulationDTO);
        assertPopulationUpdatableFieldsEquals(returnedPopulation, getPersistedPopulation(returnedPopulation));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedPopulation = returnedPopulation;
    }

    @Test
    @Transactional
    void createPopulationWithExistingId() throws Exception {
        // Create the Population with an existing ID
        population.setId(1L);
        PopulationDTO populationDTO = populationMapper.toDto(population);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPopulationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(populationDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        // set the field null
        population.setNom(null);

        // Create the Population, which fails.
        PopulationDTO populationDTO = populationMapper.toDto(population);

        restPopulationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(populationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuotaMensuelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        // set the field null
        population.setQuotaMensuel(null);

        // Create the Population, which fails.
        PopulationDTO populationDTO = populationMapper.toDto(population);

        restPopulationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(populationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPopulations() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(population.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].quotaMensuel").value(hasItem(DEFAULT_QUOTA_MENSUEL)));
    }

    @Test
    @Transactional
    void getPopulation() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get the population
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL_ID, population.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(population.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.quotaMensuel").value(DEFAULT_QUOTA_MENSUEL));
    }

    @Test
    @Transactional
    void getPopulationsByIdFiltering() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        Long id = population.getId();

        defaultPopulationFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPopulationFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPopulationFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPopulationsByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where nom equals to
        defaultPopulationFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPopulationsByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where nom in
        defaultPopulationFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPopulationsByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where nom is not null
        defaultPopulationFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllPopulationsByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where nom contains
        defaultPopulationFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllPopulationsByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where nom does not contain
        defaultPopulationFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllPopulationsByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where description equals to
        defaultPopulationFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllPopulationsByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where description in
        defaultPopulationFiltering(
            "description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION,
            "description.in=" + UPDATED_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllPopulationsByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where description is not null
        defaultPopulationFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    @Transactional
    void getAllPopulationsByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where description contains
        defaultPopulationFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllPopulationsByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where description does not contain
        defaultPopulationFiltering(
            "description.doesNotContain=" + UPDATED_DESCRIPTION,
            "description.doesNotContain=" + DEFAULT_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel equals to
        defaultPopulationFiltering("quotaMensuel.equals=" + DEFAULT_QUOTA_MENSUEL, "quotaMensuel.equals=" + UPDATED_QUOTA_MENSUEL);
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel in
        defaultPopulationFiltering(
            "quotaMensuel.in=" + DEFAULT_QUOTA_MENSUEL + "," + UPDATED_QUOTA_MENSUEL,
            "quotaMensuel.in=" + UPDATED_QUOTA_MENSUEL
        );
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel is not null
        defaultPopulationFiltering("quotaMensuel.specified=true", "quotaMensuel.specified=false");
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel is greater than or equal to
        defaultPopulationFiltering(
            "quotaMensuel.greaterThanOrEqual=" + DEFAULT_QUOTA_MENSUEL,
            "quotaMensuel.greaterThanOrEqual=" + UPDATED_QUOTA_MENSUEL
        );
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel is less than or equal to
        defaultPopulationFiltering(
            "quotaMensuel.lessThanOrEqual=" + DEFAULT_QUOTA_MENSUEL,
            "quotaMensuel.lessThanOrEqual=" + SMALLER_QUOTA_MENSUEL
        );
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel is less than
        defaultPopulationFiltering("quotaMensuel.lessThan=" + UPDATED_QUOTA_MENSUEL, "quotaMensuel.lessThan=" + DEFAULT_QUOTA_MENSUEL);
    }

    @Test
    @Transactional
    void getAllPopulationsByQuotaMensuelIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        // Get all the populationList where quotaMensuel is greater than
        defaultPopulationFiltering(
            "quotaMensuel.greaterThan=" + SMALLER_QUOTA_MENSUEL,
            "quotaMensuel.greaterThan=" + DEFAULT_QUOTA_MENSUEL
        );
    }

    private void defaultPopulationFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPopulationShouldBeFound(shouldBeFound);
        defaultPopulationShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPopulationShouldBeFound(String filter) throws Exception {
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(population.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].quotaMensuel").value(hasItem(DEFAULT_QUOTA_MENSUEL)));

        // Check, that the count call also returns 1
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPopulationShouldNotBeFound(String filter) throws Exception {
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPopulationMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPopulation() throws Exception {
        // Get the population
        restPopulationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPopulation() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        populationSearchRepository.save(population);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());

        // Update the population
        Population updatedPopulation = populationRepository.findById(population.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPopulation are not directly saved in db
        em.detach(updatedPopulation);
        updatedPopulation.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).quotaMensuel(UPDATED_QUOTA_MENSUEL);
        PopulationDTO populationDTO = populationMapper.toDto(updatedPopulation);

        restPopulationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, populationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(populationDTO))
            )
            .andExpect(status().isOk());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPopulationToMatchAllProperties(updatedPopulation);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Population> populationSearchList = Streamable.of(populationSearchRepository.findAll()).toList();
                Population testPopulationSearch = populationSearchList.get(searchDatabaseSizeAfter - 1);

                assertPopulationAllPropertiesEquals(testPopulationSearch, updatedPopulation);
            });
    }

    @Test
    @Transactional
    void putNonExistingPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, populationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(populationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(populationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(populationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePopulationWithPatch() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the population using partial update
        Population partialUpdatedPopulation = new Population();
        partialUpdatedPopulation.setId(population.getId());

        partialUpdatedPopulation.quotaMensuel(UPDATED_QUOTA_MENSUEL);

        restPopulationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPopulation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPopulation))
            )
            .andExpect(status().isOk());

        // Validate the Population in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPopulationUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPopulation, population),
            getPersistedPopulation(population)
        );
    }

    @Test
    @Transactional
    void fullUpdatePopulationWithPatch() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the population using partial update
        Population partialUpdatedPopulation = new Population();
        partialUpdatedPopulation.setId(population.getId());

        partialUpdatedPopulation.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).quotaMensuel(UPDATED_QUOTA_MENSUEL);

        restPopulationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPopulation.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPopulation))
            )
            .andExpect(status().isOk());

        // Validate the Population in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPopulationUpdatableFieldsEquals(partialUpdatedPopulation, getPersistedPopulation(partialUpdatedPopulation));
    }

    @Test
    @Transactional
    void patchNonExistingPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, populationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(populationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(populationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPopulation() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        population.setId(longCount.incrementAndGet());

        // Create the Population
        PopulationDTO populationDTO = populationMapper.toDto(population);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPopulationMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(populationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Population in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePopulation() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);
        populationRepository.save(population);
        populationSearchRepository.save(population);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the population
        restPopulationMockMvc
            .perform(delete(ENTITY_API_URL_ID, population.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(populationSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPopulation() throws Exception {
        // Initialize the database
        insertedPopulation = populationRepository.saveAndFlush(population);
        populationSearchRepository.save(population);

        // Search the population
        restPopulationMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + population.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(population.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].quotaMensuel").value(hasItem(DEFAULT_QUOTA_MENSUEL)));
    }

    protected long getRepositoryCount() {
        return populationRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Population getPersistedPopulation(Population population) {
        return populationRepository.findById(population.getId()).orElseThrow();
    }

    protected void assertPersistedPopulationToMatchAllProperties(Population expectedPopulation) {
        assertPopulationAllPropertiesEquals(expectedPopulation, getPersistedPopulation(expectedPopulation));
    }

    protected void assertPersistedPopulationToMatchUpdatableProperties(Population expectedPopulation) {
        assertPopulationAllUpdatablePropertiesEquals(expectedPopulation, getPersistedPopulation(expectedPopulation));
    }
}
