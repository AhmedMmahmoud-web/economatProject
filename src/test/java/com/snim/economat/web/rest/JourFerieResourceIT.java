package com.snim.economat.web.rest;

import static com.snim.economat.domain.JourFerieAsserts.*;
import static com.snim.economat.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snim.economat.IntegrationTest;
import com.snim.economat.domain.JourFerie;
import com.snim.economat.repository.JourFerieRepository;
import com.snim.economat.repository.search.JourFerieSearchRepository;
import com.snim.economat.service.dto.JourFerieDTO;
import com.snim.economat.service.mapper.JourFerieMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link JourFerieResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class JourFerieResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE = LocalDate.ofEpochDay(-1L);

    private static final Boolean DEFAULT_RECURRENT = false;
    private static final Boolean UPDATED_RECURRENT = true;

    private static final String ENTITY_API_URL = "/api/jour-feries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/jour-feries/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private JourFerieRepository jourFerieRepository;

    @Autowired
    private JourFerieMapper jourFerieMapper;

    @Autowired
    private JourFerieSearchRepository jourFerieSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restJourFerieMockMvc;

    private JourFerie jourFerie;

    private JourFerie insertedJourFerie;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static JourFerie createEntity() {
        return new JourFerie().nom(DEFAULT_NOM).date(DEFAULT_DATE).recurrent(DEFAULT_RECURRENT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static JourFerie createUpdatedEntity() {
        return new JourFerie().nom(UPDATED_NOM).date(UPDATED_DATE).recurrent(UPDATED_RECURRENT);
    }

    @BeforeEach
    void initTest() {
        jourFerie = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedJourFerie != null) {
            jourFerieRepository.delete(insertedJourFerie);
            jourFerieSearchRepository.delete(insertedJourFerie);
            insertedJourFerie = null;
        }
    }

    @Test
    @Transactional
    void createJourFerie() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);
        var returnedJourFerieDTO = om.readValue(
            restJourFerieMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            JourFerieDTO.class
        );

        // Validate the JourFerie in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedJourFerie = jourFerieMapper.toEntity(returnedJourFerieDTO);
        assertJourFerieUpdatableFieldsEquals(returnedJourFerie, getPersistedJourFerie(returnedJourFerie));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedJourFerie = returnedJourFerie;
    }

    @Test
    @Transactional
    void createJourFerieWithExistingId() throws Exception {
        // Create the JourFerie with an existing ID
        jourFerie.setId(1L);
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restJourFerieMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isBadRequest());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        // set the field null
        jourFerie.setNom(null);

        // Create the JourFerie, which fails.
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        restJourFerieMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        // set the field null
        jourFerie.setDate(null);

        // Create the JourFerie, which fails.
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        restJourFerieMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRecurrentIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        // set the field null
        jourFerie.setRecurrent(null);

        // Create the JourFerie, which fails.
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        restJourFerieMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllJourFeries() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourFerie.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].recurrent").value(hasItem(DEFAULT_RECURRENT)));
    }

    @Test
    @Transactional
    void getJourFerie() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get the jourFerie
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL_ID, jourFerie.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(jourFerie.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()))
            .andExpect(jsonPath("$.recurrent").value(DEFAULT_RECURRENT));
    }

    @Test
    @Transactional
    void getJourFeriesByIdFiltering() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        Long id = jourFerie.getId();

        defaultJourFerieFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultJourFerieFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultJourFerieFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllJourFeriesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where nom equals to
        defaultJourFerieFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllJourFeriesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where nom in
        defaultJourFerieFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllJourFeriesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where nom is not null
        defaultJourFerieFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllJourFeriesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where nom contains
        defaultJourFerieFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllJourFeriesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where nom does not contain
        defaultJourFerieFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date equals to
        defaultJourFerieFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date in
        defaultJourFerieFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date is not null
        defaultJourFerieFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date is greater than or equal to
        defaultJourFerieFiltering("date.greaterThanOrEqual=" + DEFAULT_DATE, "date.greaterThanOrEqual=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date is less than or equal to
        defaultJourFerieFiltering("date.lessThanOrEqual=" + DEFAULT_DATE, "date.lessThanOrEqual=" + SMALLER_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date is less than
        defaultJourFerieFiltering("date.lessThan=" + UPDATED_DATE, "date.lessThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where date is greater than
        defaultJourFerieFiltering("date.greaterThan=" + SMALLER_DATE, "date.greaterThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllJourFeriesByRecurrentIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where recurrent equals to
        defaultJourFerieFiltering("recurrent.equals=" + DEFAULT_RECURRENT, "recurrent.equals=" + UPDATED_RECURRENT);
    }

    @Test
    @Transactional
    void getAllJourFeriesByRecurrentIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where recurrent in
        defaultJourFerieFiltering("recurrent.in=" + DEFAULT_RECURRENT + "," + UPDATED_RECURRENT, "recurrent.in=" + UPDATED_RECURRENT);
    }

    @Test
    @Transactional
    void getAllJourFeriesByRecurrentIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        // Get all the jourFerieList where recurrent is not null
        defaultJourFerieFiltering("recurrent.specified=true", "recurrent.specified=false");
    }

    private void defaultJourFerieFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultJourFerieShouldBeFound(shouldBeFound);
        defaultJourFerieShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultJourFerieShouldBeFound(String filter) throws Exception {
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourFerie.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].recurrent").value(hasItem(DEFAULT_RECURRENT)));

        // Check, that the count call also returns 1
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultJourFerieShouldNotBeFound(String filter) throws Exception {
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restJourFerieMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingJourFerie() throws Exception {
        // Get the jourFerie
        restJourFerieMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingJourFerie() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        jourFerieSearchRepository.save(jourFerie);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());

        // Update the jourFerie
        JourFerie updatedJourFerie = jourFerieRepository.findById(jourFerie.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedJourFerie are not directly saved in db
        em.detach(updatedJourFerie);
        updatedJourFerie.nom(UPDATED_NOM).date(UPDATED_DATE).recurrent(UPDATED_RECURRENT);
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(updatedJourFerie);

        restJourFerieMockMvc
            .perform(
                put(ENTITY_API_URL_ID, jourFerieDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourFerieDTO))
            )
            .andExpect(status().isOk());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedJourFerieToMatchAllProperties(updatedJourFerie);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<JourFerie> jourFerieSearchList = Streamable.of(jourFerieSearchRepository.findAll()).toList();
                JourFerie testJourFerieSearch = jourFerieSearchList.get(searchDatabaseSizeAfter - 1);

                assertJourFerieAllPropertiesEquals(testJourFerieSearch, updatedJourFerie);
            });
    }

    @Test
    @Transactional
    void putNonExistingJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(
                put(ENTITY_API_URL_ID, jourFerieDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourFerieDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourFerieDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateJourFerieWithPatch() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the jourFerie using partial update
        JourFerie partialUpdatedJourFerie = new JourFerie();
        partialUpdatedJourFerie.setId(jourFerie.getId());

        restJourFerieMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedJourFerie.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedJourFerie))
            )
            .andExpect(status().isOk());

        // Validate the JourFerie in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertJourFerieUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedJourFerie, jourFerie),
            getPersistedJourFerie(jourFerie)
        );
    }

    @Test
    @Transactional
    void fullUpdateJourFerieWithPatch() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the jourFerie using partial update
        JourFerie partialUpdatedJourFerie = new JourFerie();
        partialUpdatedJourFerie.setId(jourFerie.getId());

        partialUpdatedJourFerie.nom(UPDATED_NOM).date(UPDATED_DATE).recurrent(UPDATED_RECURRENT);

        restJourFerieMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedJourFerie.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedJourFerie))
            )
            .andExpect(status().isOk());

        // Validate the JourFerie in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertJourFerieUpdatableFieldsEquals(partialUpdatedJourFerie, getPersistedJourFerie(partialUpdatedJourFerie));
    }

    @Test
    @Transactional
    void patchNonExistingJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, jourFerieDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(jourFerieDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(jourFerieDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamJourFerie() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        jourFerie.setId(longCount.incrementAndGet());

        // Create the JourFerie
        JourFerieDTO jourFerieDTO = jourFerieMapper.toDto(jourFerie);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourFerieMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(jourFerieDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the JourFerie in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteJourFerie() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);
        jourFerieRepository.save(jourFerie);
        jourFerieSearchRepository.save(jourFerie);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the jourFerie
        restJourFerieMockMvc
            .perform(delete(ENTITY_API_URL_ID, jourFerie.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourFerieSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchJourFerie() throws Exception {
        // Initialize the database
        insertedJourFerie = jourFerieRepository.saveAndFlush(jourFerie);
        jourFerieSearchRepository.save(jourFerie);

        // Search the jourFerie
        restJourFerieMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + jourFerie.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourFerie.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())))
            .andExpect(jsonPath("$.[*].recurrent").value(hasItem(DEFAULT_RECURRENT)));
    }

    protected long getRepositoryCount() {
        return jourFerieRepository.count();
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

    protected JourFerie getPersistedJourFerie(JourFerie jourFerie) {
        return jourFerieRepository.findById(jourFerie.getId()).orElseThrow();
    }

    protected void assertPersistedJourFerieToMatchAllProperties(JourFerie expectedJourFerie) {
        assertJourFerieAllPropertiesEquals(expectedJourFerie, getPersistedJourFerie(expectedJourFerie));
    }

    protected void assertPersistedJourFerieToMatchUpdatableProperties(JourFerie expectedJourFerie) {
        assertJourFerieAllUpdatablePropertiesEquals(expectedJourFerie, getPersistedJourFerie(expectedJourFerie));
    }
}
