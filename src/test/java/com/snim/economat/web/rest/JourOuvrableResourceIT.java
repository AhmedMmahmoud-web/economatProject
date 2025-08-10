package com.snim.economat.web.rest;

import static com.snim.economat.domain.JourOuvrableAsserts.*;
import static com.snim.economat.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snim.economat.IntegrationTest;
import com.snim.economat.domain.JourOuvrable;
import com.snim.economat.repository.JourOuvrableRepository;
import com.snim.economat.repository.search.JourOuvrableSearchRepository;
import com.snim.economat.service.dto.JourOuvrableDTO;
import com.snim.economat.service.mapper.JourOuvrableMapper;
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
 * Integration tests for the {@link JourOuvrableResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class JourOuvrableResourceIT {

    private static final Integer DEFAULT_MOIS = 1;
    private static final Integer UPDATED_MOIS = 2;
    private static final Integer SMALLER_MOIS = 1 - 1;

    private static final Integer DEFAULT_ANNEE = 2020;
    private static final Integer UPDATED_ANNEE = 2021;
    private static final Integer SMALLER_ANNEE = 2020 - 1;

    private static final String DEFAULT_JOURS_OUVRABLES = "AAAAAAAAAA";
    private static final String UPDATED_JOURS_OUVRABLES = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE = LocalDate.ofEpochDay(-1L);

    private static final String ENTITY_API_URL = "/api/jour-ouvrables";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/jour-ouvrables/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private JourOuvrableRepository jourOuvrableRepository;

    @Autowired
    private JourOuvrableMapper jourOuvrableMapper;

    @Autowired
    private JourOuvrableSearchRepository jourOuvrableSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restJourOuvrableMockMvc;

    private JourOuvrable jourOuvrable;

    private JourOuvrable insertedJourOuvrable;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static JourOuvrable createEntity() {
        return new JourOuvrable().mois(DEFAULT_MOIS).annee(DEFAULT_ANNEE).joursOuvrables(DEFAULT_JOURS_OUVRABLES).date(DEFAULT_DATE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static JourOuvrable createUpdatedEntity() {
        return new JourOuvrable().mois(UPDATED_MOIS).annee(UPDATED_ANNEE).joursOuvrables(UPDATED_JOURS_OUVRABLES).date(UPDATED_DATE);
    }

    @BeforeEach
    void initTest() {
        jourOuvrable = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedJourOuvrable != null) {
            jourOuvrableRepository.delete(insertedJourOuvrable);
            jourOuvrableSearchRepository.delete(insertedJourOuvrable);
            insertedJourOuvrable = null;
        }
    }

    @Test
    @Transactional
    void createJourOuvrable() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);
        var returnedJourOuvrableDTO = om.readValue(
            restJourOuvrableMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            JourOuvrableDTO.class
        );

        // Validate the JourOuvrable in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedJourOuvrable = jourOuvrableMapper.toEntity(returnedJourOuvrableDTO);
        assertJourOuvrableUpdatableFieldsEquals(returnedJourOuvrable, getPersistedJourOuvrable(returnedJourOuvrable));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedJourOuvrable = returnedJourOuvrable;
    }

    @Test
    @Transactional
    void createJourOuvrableWithExistingId() throws Exception {
        // Create the JourOuvrable with an existing ID
        jourOuvrable.setId(1L);
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restJourOuvrableMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isBadRequest());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMoisIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        // set the field null
        jourOuvrable.setMois(null);

        // Create the JourOuvrable, which fails.
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        restJourOuvrableMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkAnneeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        // set the field null
        jourOuvrable.setAnnee(null);

        // Create the JourOuvrable, which fails.
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        restJourOuvrableMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkJoursOuvrablesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        // set the field null
        jourOuvrable.setJoursOuvrables(null);

        // Create the JourOuvrable, which fails.
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        restJourOuvrableMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        // set the field null
        jourOuvrable.setDate(null);

        // Create the JourOuvrable, which fails.
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        restJourOuvrableMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllJourOuvrables() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourOuvrable.getId().intValue())))
            .andExpect(jsonPath("$.[*].mois").value(hasItem(DEFAULT_MOIS)))
            .andExpect(jsonPath("$.[*].annee").value(hasItem(DEFAULT_ANNEE)))
            .andExpect(jsonPath("$.[*].joursOuvrables").value(hasItem(DEFAULT_JOURS_OUVRABLES)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())));
    }

    @Test
    @Transactional
    void getJourOuvrable() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get the jourOuvrable
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL_ID, jourOuvrable.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(jourOuvrable.getId().intValue()))
            .andExpect(jsonPath("$.mois").value(DEFAULT_MOIS))
            .andExpect(jsonPath("$.annee").value(DEFAULT_ANNEE))
            .andExpect(jsonPath("$.joursOuvrables").value(DEFAULT_JOURS_OUVRABLES))
            .andExpect(jsonPath("$.date").value(DEFAULT_DATE.toString()));
    }

    @Test
    @Transactional
    void getJourOuvrablesByIdFiltering() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        Long id = jourOuvrable.getId();

        defaultJourOuvrableFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultJourOuvrableFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultJourOuvrableFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois equals to
        defaultJourOuvrableFiltering("mois.equals=" + DEFAULT_MOIS, "mois.equals=" + UPDATED_MOIS);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois in
        defaultJourOuvrableFiltering("mois.in=" + DEFAULT_MOIS + "," + UPDATED_MOIS, "mois.in=" + UPDATED_MOIS);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois is not null
        defaultJourOuvrableFiltering("mois.specified=true", "mois.specified=false");
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois is greater than or equal to
        defaultJourOuvrableFiltering("mois.greaterThanOrEqual=" + DEFAULT_MOIS, "mois.greaterThanOrEqual=" + (DEFAULT_MOIS + 1));
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois is less than or equal to
        defaultJourOuvrableFiltering("mois.lessThanOrEqual=" + DEFAULT_MOIS, "mois.lessThanOrEqual=" + SMALLER_MOIS);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois is less than
        defaultJourOuvrableFiltering("mois.lessThan=" + (DEFAULT_MOIS + 1), "mois.lessThan=" + DEFAULT_MOIS);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByMoisIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where mois is greater than
        defaultJourOuvrableFiltering("mois.greaterThan=" + SMALLER_MOIS, "mois.greaterThan=" + DEFAULT_MOIS);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee equals to
        defaultJourOuvrableFiltering("annee.equals=" + DEFAULT_ANNEE, "annee.equals=" + UPDATED_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee in
        defaultJourOuvrableFiltering("annee.in=" + DEFAULT_ANNEE + "," + UPDATED_ANNEE, "annee.in=" + UPDATED_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee is not null
        defaultJourOuvrableFiltering("annee.specified=true", "annee.specified=false");
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee is greater than or equal to
        defaultJourOuvrableFiltering("annee.greaterThanOrEqual=" + DEFAULT_ANNEE, "annee.greaterThanOrEqual=" + UPDATED_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee is less than or equal to
        defaultJourOuvrableFiltering("annee.lessThanOrEqual=" + DEFAULT_ANNEE, "annee.lessThanOrEqual=" + SMALLER_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee is less than
        defaultJourOuvrableFiltering("annee.lessThan=" + UPDATED_ANNEE, "annee.lessThan=" + DEFAULT_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByAnneeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where annee is greater than
        defaultJourOuvrableFiltering("annee.greaterThan=" + SMALLER_ANNEE, "annee.greaterThan=" + DEFAULT_ANNEE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByJoursOuvrablesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where joursOuvrables equals to
        defaultJourOuvrableFiltering(
            "joursOuvrables.equals=" + DEFAULT_JOURS_OUVRABLES,
            "joursOuvrables.equals=" + UPDATED_JOURS_OUVRABLES
        );
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByJoursOuvrablesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where joursOuvrables in
        defaultJourOuvrableFiltering(
            "joursOuvrables.in=" + DEFAULT_JOURS_OUVRABLES + "," + UPDATED_JOURS_OUVRABLES,
            "joursOuvrables.in=" + UPDATED_JOURS_OUVRABLES
        );
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByJoursOuvrablesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where joursOuvrables is not null
        defaultJourOuvrableFiltering("joursOuvrables.specified=true", "joursOuvrables.specified=false");
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByJoursOuvrablesContainsSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where joursOuvrables contains
        defaultJourOuvrableFiltering(
            "joursOuvrables.contains=" + DEFAULT_JOURS_OUVRABLES,
            "joursOuvrables.contains=" + UPDATED_JOURS_OUVRABLES
        );
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByJoursOuvrablesNotContainsSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where joursOuvrables does not contain
        defaultJourOuvrableFiltering(
            "joursOuvrables.doesNotContain=" + UPDATED_JOURS_OUVRABLES,
            "joursOuvrables.doesNotContain=" + DEFAULT_JOURS_OUVRABLES
        );
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date equals to
        defaultJourOuvrableFiltering("date.equals=" + DEFAULT_DATE, "date.equals=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date in
        defaultJourOuvrableFiltering("date.in=" + DEFAULT_DATE + "," + UPDATED_DATE, "date.in=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date is not null
        defaultJourOuvrableFiltering("date.specified=true", "date.specified=false");
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date is greater than or equal to
        defaultJourOuvrableFiltering("date.greaterThanOrEqual=" + DEFAULT_DATE, "date.greaterThanOrEqual=" + UPDATED_DATE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date is less than or equal to
        defaultJourOuvrableFiltering("date.lessThanOrEqual=" + DEFAULT_DATE, "date.lessThanOrEqual=" + SMALLER_DATE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date is less than
        defaultJourOuvrableFiltering("date.lessThan=" + UPDATED_DATE, "date.lessThan=" + DEFAULT_DATE);
    }

    @Test
    @Transactional
    void getAllJourOuvrablesByDateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        // Get all the jourOuvrableList where date is greater than
        defaultJourOuvrableFiltering("date.greaterThan=" + SMALLER_DATE, "date.greaterThan=" + DEFAULT_DATE);
    }

    private void defaultJourOuvrableFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultJourOuvrableShouldBeFound(shouldBeFound);
        defaultJourOuvrableShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultJourOuvrableShouldBeFound(String filter) throws Exception {
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourOuvrable.getId().intValue())))
            .andExpect(jsonPath("$.[*].mois").value(hasItem(DEFAULT_MOIS)))
            .andExpect(jsonPath("$.[*].annee").value(hasItem(DEFAULT_ANNEE)))
            .andExpect(jsonPath("$.[*].joursOuvrables").value(hasItem(DEFAULT_JOURS_OUVRABLES)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())));

        // Check, that the count call also returns 1
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultJourOuvrableShouldNotBeFound(String filter) throws Exception {
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restJourOuvrableMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingJourOuvrable() throws Exception {
        // Get the jourOuvrable
        restJourOuvrableMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingJourOuvrable() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        jourOuvrableSearchRepository.save(jourOuvrable);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());

        // Update the jourOuvrable
        JourOuvrable updatedJourOuvrable = jourOuvrableRepository.findById(jourOuvrable.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedJourOuvrable are not directly saved in db
        em.detach(updatedJourOuvrable);
        updatedJourOuvrable.mois(UPDATED_MOIS).annee(UPDATED_ANNEE).joursOuvrables(UPDATED_JOURS_OUVRABLES).date(UPDATED_DATE);
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(updatedJourOuvrable);

        restJourOuvrableMockMvc
            .perform(
                put(ENTITY_API_URL_ID, jourOuvrableDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourOuvrableDTO))
            )
            .andExpect(status().isOk());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedJourOuvrableToMatchAllProperties(updatedJourOuvrable);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<JourOuvrable> jourOuvrableSearchList = Streamable.of(jourOuvrableSearchRepository.findAll()).toList();
                JourOuvrable testJourOuvrableSearch = jourOuvrableSearchList.get(searchDatabaseSizeAfter - 1);

                assertJourOuvrableAllPropertiesEquals(testJourOuvrableSearch, updatedJourOuvrable);
            });
    }

    @Test
    @Transactional
    void putNonExistingJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(
                put(ENTITY_API_URL_ID, jourOuvrableDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourOuvrableDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(jourOuvrableDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateJourOuvrableWithPatch() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the jourOuvrable using partial update
        JourOuvrable partialUpdatedJourOuvrable = new JourOuvrable();
        partialUpdatedJourOuvrable.setId(jourOuvrable.getId());

        partialUpdatedJourOuvrable.joursOuvrables(UPDATED_JOURS_OUVRABLES).date(UPDATED_DATE);

        restJourOuvrableMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedJourOuvrable.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedJourOuvrable))
            )
            .andExpect(status().isOk());

        // Validate the JourOuvrable in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertJourOuvrableUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedJourOuvrable, jourOuvrable),
            getPersistedJourOuvrable(jourOuvrable)
        );
    }

    @Test
    @Transactional
    void fullUpdateJourOuvrableWithPatch() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the jourOuvrable using partial update
        JourOuvrable partialUpdatedJourOuvrable = new JourOuvrable();
        partialUpdatedJourOuvrable.setId(jourOuvrable.getId());

        partialUpdatedJourOuvrable.mois(UPDATED_MOIS).annee(UPDATED_ANNEE).joursOuvrables(UPDATED_JOURS_OUVRABLES).date(UPDATED_DATE);

        restJourOuvrableMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedJourOuvrable.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedJourOuvrable))
            )
            .andExpect(status().isOk());

        // Validate the JourOuvrable in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertJourOuvrableUpdatableFieldsEquals(partialUpdatedJourOuvrable, getPersistedJourOuvrable(partialUpdatedJourOuvrable));
    }

    @Test
    @Transactional
    void patchNonExistingJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, jourOuvrableDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(jourOuvrableDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(jourOuvrableDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamJourOuvrable() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        jourOuvrable.setId(longCount.incrementAndGet());

        // Create the JourOuvrable
        JourOuvrableDTO jourOuvrableDTO = jourOuvrableMapper.toDto(jourOuvrable);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restJourOuvrableMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(jourOuvrableDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the JourOuvrable in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteJourOuvrable() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);
        jourOuvrableRepository.save(jourOuvrable);
        jourOuvrableSearchRepository.save(jourOuvrable);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the jourOuvrable
        restJourOuvrableMockMvc
            .perform(delete(ENTITY_API_URL_ID, jourOuvrable.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(jourOuvrableSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchJourOuvrable() throws Exception {
        // Initialize the database
        insertedJourOuvrable = jourOuvrableRepository.saveAndFlush(jourOuvrable);
        jourOuvrableSearchRepository.save(jourOuvrable);

        // Search the jourOuvrable
        restJourOuvrableMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + jourOuvrable.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(jourOuvrable.getId().intValue())))
            .andExpect(jsonPath("$.[*].mois").value(hasItem(DEFAULT_MOIS)))
            .andExpect(jsonPath("$.[*].annee").value(hasItem(DEFAULT_ANNEE)))
            .andExpect(jsonPath("$.[*].joursOuvrables").value(hasItem(DEFAULT_JOURS_OUVRABLES)))
            .andExpect(jsonPath("$.[*].date").value(hasItem(DEFAULT_DATE.toString())));
    }

    protected long getRepositoryCount() {
        return jourOuvrableRepository.count();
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

    protected JourOuvrable getPersistedJourOuvrable(JourOuvrable jourOuvrable) {
        return jourOuvrableRepository.findById(jourOuvrable.getId()).orElseThrow();
    }

    protected void assertPersistedJourOuvrableToMatchAllProperties(JourOuvrable expectedJourOuvrable) {
        assertJourOuvrableAllPropertiesEquals(expectedJourOuvrable, getPersistedJourOuvrable(expectedJourOuvrable));
    }

    protected void assertPersistedJourOuvrableToMatchUpdatableProperties(JourOuvrable expectedJourOuvrable) {
        assertJourOuvrableAllUpdatablePropertiesEquals(expectedJourOuvrable, getPersistedJourOuvrable(expectedJourOuvrable));
    }
}
