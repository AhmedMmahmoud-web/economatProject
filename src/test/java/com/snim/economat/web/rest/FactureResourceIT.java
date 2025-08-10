package com.snim.economat.web.rest;

import static com.snim.economat.domain.FactureAsserts.*;
import static com.snim.economat.web.rest.TestUtil.createUpdateProxyForBean;
import static com.snim.economat.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snim.economat.IntegrationTest;
import com.snim.economat.domain.Commande;
import com.snim.economat.domain.Facture;
import com.snim.economat.repository.FactureRepository;
import com.snim.economat.repository.search.FactureSearchRepository;
import com.snim.economat.service.FactureService;
import com.snim.economat.service.dto.FactureDTO;
import com.snim.economat.service.mapper.FactureMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link FactureResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class FactureResourceIT {

    private static final String DEFAULT_NUMERO_FACTURE = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_FACTURE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_FACTURE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_FACTURE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_FACTURE = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_MONTANT_HT = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTANT_HT = new BigDecimal(1);
    private static final BigDecimal SMALLER_MONTANT_HT = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_MONTANT_TTC = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTANT_TTC = new BigDecimal(1);
    private static final BigDecimal SMALLER_MONTANT_TTC = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_TAUX_TVA = new BigDecimal(0);
    private static final BigDecimal UPDATED_TAUX_TVA = new BigDecimal(1);
    private static final BigDecimal SMALLER_TAUX_TVA = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/factures";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/factures/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FactureRepository factureRepository;

    @Mock
    private FactureRepository factureRepositoryMock;

    @Autowired
    private FactureMapper factureMapper;

    @Mock
    private FactureService factureServiceMock;

    @Autowired
    private FactureSearchRepository factureSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFactureMockMvc;

    private Facture facture;

    private Facture insertedFacture;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Facture createEntity() {
        return new Facture()
            .numeroFacture(DEFAULT_NUMERO_FACTURE)
            .dateFacture(DEFAULT_DATE_FACTURE)
            .montantHT(DEFAULT_MONTANT_HT)
            .montantTTC(DEFAULT_MONTANT_TTC)
            .tauxTVA(DEFAULT_TAUX_TVA);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Facture createUpdatedEntity() {
        return new Facture()
            .numeroFacture(UPDATED_NUMERO_FACTURE)
            .dateFacture(UPDATED_DATE_FACTURE)
            .montantHT(UPDATED_MONTANT_HT)
            .montantTTC(UPDATED_MONTANT_TTC)
            .tauxTVA(UPDATED_TAUX_TVA);
    }

    @BeforeEach
    void initTest() {
        facture = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedFacture != null) {
            factureRepository.delete(insertedFacture);
            factureSearchRepository.delete(insertedFacture);
            insertedFacture = null;
        }
    }

    @Test
    @Transactional
    void createFacture() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);
        var returnedFactureDTO = om.readValue(
            restFactureMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FactureDTO.class
        );

        // Validate the Facture in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFacture = factureMapper.toEntity(returnedFactureDTO);
        assertFactureUpdatableFieldsEquals(returnedFacture, getPersistedFacture(returnedFacture));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedFacture = returnedFacture;
    }

    @Test
    @Transactional
    void createFactureWithExistingId() throws Exception {
        // Create the Facture with an existing ID
        facture.setId(1L);
        FactureDTO factureDTO = factureMapper.toDto(facture);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNumeroFactureIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // set the field null
        facture.setNumeroFacture(null);

        // Create the Facture, which fails.
        FactureDTO factureDTO = factureMapper.toDto(facture);

        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateFactureIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // set the field null
        facture.setDateFacture(null);

        // Create the Facture, which fails.
        FactureDTO factureDTO = factureMapper.toDto(facture);

        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantHTIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // set the field null
        facture.setMontantHT(null);

        // Create the Facture, which fails.
        FactureDTO factureDTO = factureMapper.toDto(facture);

        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantTTCIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // set the field null
        facture.setMontantTTC(null);

        // Create the Facture, which fails.
        FactureDTO factureDTO = factureMapper.toDto(facture);

        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTauxTVAIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        // set the field null
        facture.setTauxTVA(null);

        // Create the Facture, which fails.
        FactureDTO factureDTO = factureMapper.toDto(facture);

        restFactureMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllFactures() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList
        restFactureMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(facture.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroFacture").value(hasItem(DEFAULT_NUMERO_FACTURE)))
            .andExpect(jsonPath("$.[*].dateFacture").value(hasItem(DEFAULT_DATE_FACTURE.toString())))
            .andExpect(jsonPath("$.[*].montantHT").value(hasItem(sameNumber(DEFAULT_MONTANT_HT))))
            .andExpect(jsonPath("$.[*].montantTTC").value(hasItem(sameNumber(DEFAULT_MONTANT_TTC))))
            .andExpect(jsonPath("$.[*].tauxTVA").value(hasItem(sameNumber(DEFAULT_TAUX_TVA))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFacturesWithEagerRelationshipsIsEnabled() throws Exception {
        when(factureServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFactureMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(factureServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFacturesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(factureServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFactureMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(factureRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getFacture() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get the facture
        restFactureMockMvc
            .perform(get(ENTITY_API_URL_ID, facture.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(facture.getId().intValue()))
            .andExpect(jsonPath("$.numeroFacture").value(DEFAULT_NUMERO_FACTURE))
            .andExpect(jsonPath("$.dateFacture").value(DEFAULT_DATE_FACTURE.toString()))
            .andExpect(jsonPath("$.montantHT").value(sameNumber(DEFAULT_MONTANT_HT)))
            .andExpect(jsonPath("$.montantTTC").value(sameNumber(DEFAULT_MONTANT_TTC)))
            .andExpect(jsonPath("$.tauxTVA").value(sameNumber(DEFAULT_TAUX_TVA)));
    }

    @Test
    @Transactional
    void getFacturesByIdFiltering() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        Long id = facture.getId();

        defaultFactureFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultFactureFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultFactureFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllFacturesByNumeroFactureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where numeroFacture equals to
        defaultFactureFiltering("numeroFacture.equals=" + DEFAULT_NUMERO_FACTURE, "numeroFacture.equals=" + UPDATED_NUMERO_FACTURE);
    }

    @Test
    @Transactional
    void getAllFacturesByNumeroFactureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where numeroFacture in
        defaultFactureFiltering(
            "numeroFacture.in=" + DEFAULT_NUMERO_FACTURE + "," + UPDATED_NUMERO_FACTURE,
            "numeroFacture.in=" + UPDATED_NUMERO_FACTURE
        );
    }

    @Test
    @Transactional
    void getAllFacturesByNumeroFactureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where numeroFacture is not null
        defaultFactureFiltering("numeroFacture.specified=true", "numeroFacture.specified=false");
    }

    @Test
    @Transactional
    void getAllFacturesByNumeroFactureContainsSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where numeroFacture contains
        defaultFactureFiltering("numeroFacture.contains=" + DEFAULT_NUMERO_FACTURE, "numeroFacture.contains=" + UPDATED_NUMERO_FACTURE);
    }

    @Test
    @Transactional
    void getAllFacturesByNumeroFactureNotContainsSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where numeroFacture does not contain
        defaultFactureFiltering(
            "numeroFacture.doesNotContain=" + UPDATED_NUMERO_FACTURE,
            "numeroFacture.doesNotContain=" + DEFAULT_NUMERO_FACTURE
        );
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture equals to
        defaultFactureFiltering("dateFacture.equals=" + DEFAULT_DATE_FACTURE, "dateFacture.equals=" + UPDATED_DATE_FACTURE);
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture in
        defaultFactureFiltering(
            "dateFacture.in=" + DEFAULT_DATE_FACTURE + "," + UPDATED_DATE_FACTURE,
            "dateFacture.in=" + UPDATED_DATE_FACTURE
        );
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture is not null
        defaultFactureFiltering("dateFacture.specified=true", "dateFacture.specified=false");
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture is greater than or equal to
        defaultFactureFiltering(
            "dateFacture.greaterThanOrEqual=" + DEFAULT_DATE_FACTURE,
            "dateFacture.greaterThanOrEqual=" + UPDATED_DATE_FACTURE
        );
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture is less than or equal to
        defaultFactureFiltering(
            "dateFacture.lessThanOrEqual=" + DEFAULT_DATE_FACTURE,
            "dateFacture.lessThanOrEqual=" + SMALLER_DATE_FACTURE
        );
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture is less than
        defaultFactureFiltering("dateFacture.lessThan=" + UPDATED_DATE_FACTURE, "dateFacture.lessThan=" + DEFAULT_DATE_FACTURE);
    }

    @Test
    @Transactional
    void getAllFacturesByDateFactureIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where dateFacture is greater than
        defaultFactureFiltering("dateFacture.greaterThan=" + SMALLER_DATE_FACTURE, "dateFacture.greaterThan=" + DEFAULT_DATE_FACTURE);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT equals to
        defaultFactureFiltering("montantHT.equals=" + DEFAULT_MONTANT_HT, "montantHT.equals=" + UPDATED_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT in
        defaultFactureFiltering("montantHT.in=" + DEFAULT_MONTANT_HT + "," + UPDATED_MONTANT_HT, "montantHT.in=" + UPDATED_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT is not null
        defaultFactureFiltering("montantHT.specified=true", "montantHT.specified=false");
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT is greater than or equal to
        defaultFactureFiltering("montantHT.greaterThanOrEqual=" + DEFAULT_MONTANT_HT, "montantHT.greaterThanOrEqual=" + UPDATED_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT is less than or equal to
        defaultFactureFiltering("montantHT.lessThanOrEqual=" + DEFAULT_MONTANT_HT, "montantHT.lessThanOrEqual=" + SMALLER_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT is less than
        defaultFactureFiltering("montantHT.lessThan=" + UPDATED_MONTANT_HT, "montantHT.lessThan=" + DEFAULT_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantHTIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantHT is greater than
        defaultFactureFiltering("montantHT.greaterThan=" + SMALLER_MONTANT_HT, "montantHT.greaterThan=" + DEFAULT_MONTANT_HT);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC equals to
        defaultFactureFiltering("montantTTC.equals=" + DEFAULT_MONTANT_TTC, "montantTTC.equals=" + UPDATED_MONTANT_TTC);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC in
        defaultFactureFiltering("montantTTC.in=" + DEFAULT_MONTANT_TTC + "," + UPDATED_MONTANT_TTC, "montantTTC.in=" + UPDATED_MONTANT_TTC);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC is not null
        defaultFactureFiltering("montantTTC.specified=true", "montantTTC.specified=false");
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC is greater than or equal to
        defaultFactureFiltering(
            "montantTTC.greaterThanOrEqual=" + DEFAULT_MONTANT_TTC,
            "montantTTC.greaterThanOrEqual=" + UPDATED_MONTANT_TTC
        );
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC is less than or equal to
        defaultFactureFiltering("montantTTC.lessThanOrEqual=" + DEFAULT_MONTANT_TTC, "montantTTC.lessThanOrEqual=" + SMALLER_MONTANT_TTC);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC is less than
        defaultFactureFiltering("montantTTC.lessThan=" + UPDATED_MONTANT_TTC, "montantTTC.lessThan=" + DEFAULT_MONTANT_TTC);
    }

    @Test
    @Transactional
    void getAllFacturesByMontantTTCIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where montantTTC is greater than
        defaultFactureFiltering("montantTTC.greaterThan=" + SMALLER_MONTANT_TTC, "montantTTC.greaterThan=" + DEFAULT_MONTANT_TTC);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA equals to
        defaultFactureFiltering("tauxTVA.equals=" + DEFAULT_TAUX_TVA, "tauxTVA.equals=" + UPDATED_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsInShouldWork() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA in
        defaultFactureFiltering("tauxTVA.in=" + DEFAULT_TAUX_TVA + "," + UPDATED_TAUX_TVA, "tauxTVA.in=" + UPDATED_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA is not null
        defaultFactureFiltering("tauxTVA.specified=true", "tauxTVA.specified=false");
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA is greater than or equal to
        defaultFactureFiltering("tauxTVA.greaterThanOrEqual=" + DEFAULT_TAUX_TVA, "tauxTVA.greaterThanOrEqual=" + UPDATED_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA is less than or equal to
        defaultFactureFiltering("tauxTVA.lessThanOrEqual=" + DEFAULT_TAUX_TVA, "tauxTVA.lessThanOrEqual=" + SMALLER_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA is less than
        defaultFactureFiltering("tauxTVA.lessThan=" + UPDATED_TAUX_TVA, "tauxTVA.lessThan=" + DEFAULT_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByTauxTVAIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        // Get all the factureList where tauxTVA is greater than
        defaultFactureFiltering("tauxTVA.greaterThan=" + SMALLER_TAUX_TVA, "tauxTVA.greaterThan=" + DEFAULT_TAUX_TVA);
    }

    @Test
    @Transactional
    void getAllFacturesByCommandeIsEqualToSomething() throws Exception {
        Commande commande;
        if (TestUtil.findAll(em, Commande.class).isEmpty()) {
            factureRepository.saveAndFlush(facture);
            commande = CommandeResourceIT.createEntity();
        } else {
            commande = TestUtil.findAll(em, Commande.class).get(0);
        }
        em.persist(commande);
        em.flush();
        facture.setCommande(commande);
        factureRepository.saveAndFlush(facture);
        Long commandeId = commande.getId();
        // Get all the factureList where commande equals to commandeId
        defaultFactureShouldBeFound("commandeId.equals=" + commandeId);

        // Get all the factureList where commande equals to (commandeId + 1)
        defaultFactureShouldNotBeFound("commandeId.equals=" + (commandeId + 1));
    }

    private void defaultFactureFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultFactureShouldBeFound(shouldBeFound);
        defaultFactureShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultFactureShouldBeFound(String filter) throws Exception {
        restFactureMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(facture.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroFacture").value(hasItem(DEFAULT_NUMERO_FACTURE)))
            .andExpect(jsonPath("$.[*].dateFacture").value(hasItem(DEFAULT_DATE_FACTURE.toString())))
            .andExpect(jsonPath("$.[*].montantHT").value(hasItem(sameNumber(DEFAULT_MONTANT_HT))))
            .andExpect(jsonPath("$.[*].montantTTC").value(hasItem(sameNumber(DEFAULT_MONTANT_TTC))))
            .andExpect(jsonPath("$.[*].tauxTVA").value(hasItem(sameNumber(DEFAULT_TAUX_TVA))));

        // Check, that the count call also returns 1
        restFactureMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultFactureShouldNotBeFound(String filter) throws Exception {
        restFactureMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restFactureMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingFacture() throws Exception {
        // Get the facture
        restFactureMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFacture() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        factureSearchRepository.save(facture);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());

        // Update the facture
        Facture updatedFacture = factureRepository.findById(facture.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFacture are not directly saved in db
        em.detach(updatedFacture);
        updatedFacture
            .numeroFacture(UPDATED_NUMERO_FACTURE)
            .dateFacture(UPDATED_DATE_FACTURE)
            .montantHT(UPDATED_MONTANT_HT)
            .montantTTC(UPDATED_MONTANT_TTC)
            .tauxTVA(UPDATED_TAUX_TVA);
        FactureDTO factureDTO = factureMapper.toDto(updatedFacture);

        restFactureMockMvc
            .perform(
                put(ENTITY_API_URL_ID, factureDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO))
            )
            .andExpect(status().isOk());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFactureToMatchAllProperties(updatedFacture);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Facture> factureSearchList = Streamable.of(factureSearchRepository.findAll()).toList();
                Facture testFactureSearch = factureSearchList.get(searchDatabaseSizeAfter - 1);

                assertFactureAllPropertiesEquals(testFactureSearch, updatedFacture);
            });
    }

    @Test
    @Transactional
    void putNonExistingFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(
                put(ENTITY_API_URL_ID, factureDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(factureDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateFactureWithPatch() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the facture using partial update
        Facture partialUpdatedFacture = new Facture();
        partialUpdatedFacture.setId(facture.getId());

        partialUpdatedFacture
            .numeroFacture(UPDATED_NUMERO_FACTURE)
            .dateFacture(UPDATED_DATE_FACTURE)
            .montantHT(UPDATED_MONTANT_HT)
            .tauxTVA(UPDATED_TAUX_TVA);

        restFactureMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFacture.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFacture))
            )
            .andExpect(status().isOk());

        // Validate the Facture in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFactureUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedFacture, facture), getPersistedFacture(facture));
    }

    @Test
    @Transactional
    void fullUpdateFactureWithPatch() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the facture using partial update
        Facture partialUpdatedFacture = new Facture();
        partialUpdatedFacture.setId(facture.getId());

        partialUpdatedFacture
            .numeroFacture(UPDATED_NUMERO_FACTURE)
            .dateFacture(UPDATED_DATE_FACTURE)
            .montantHT(UPDATED_MONTANT_HT)
            .montantTTC(UPDATED_MONTANT_TTC)
            .tauxTVA(UPDATED_TAUX_TVA);

        restFactureMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFacture.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFacture))
            )
            .andExpect(status().isOk());

        // Validate the Facture in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFactureUpdatableFieldsEquals(partialUpdatedFacture, getPersistedFacture(partialUpdatedFacture));
    }

    @Test
    @Transactional
    void patchNonExistingFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, factureDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(factureDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(factureDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFacture() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        facture.setId(longCount.incrementAndGet());

        // Create the Facture
        FactureDTO factureDTO = factureMapper.toDto(facture);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFactureMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(factureDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Facture in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteFacture() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);
        factureRepository.save(facture);
        factureSearchRepository.save(facture);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the facture
        restFactureMockMvc
            .perform(delete(ENTITY_API_URL_ID, facture.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(factureSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchFacture() throws Exception {
        // Initialize the database
        insertedFacture = factureRepository.saveAndFlush(facture);
        factureSearchRepository.save(facture);

        // Search the facture
        restFactureMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + facture.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(facture.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroFacture").value(hasItem(DEFAULT_NUMERO_FACTURE)))
            .andExpect(jsonPath("$.[*].dateFacture").value(hasItem(DEFAULT_DATE_FACTURE.toString())))
            .andExpect(jsonPath("$.[*].montantHT").value(hasItem(sameNumber(DEFAULT_MONTANT_HT))))
            .andExpect(jsonPath("$.[*].montantTTC").value(hasItem(sameNumber(DEFAULT_MONTANT_TTC))))
            .andExpect(jsonPath("$.[*].tauxTVA").value(hasItem(sameNumber(DEFAULT_TAUX_TVA))));
    }

    protected long getRepositoryCount() {
        return factureRepository.count();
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

    protected Facture getPersistedFacture(Facture facture) {
        return factureRepository.findById(facture.getId()).orElseThrow();
    }

    protected void assertPersistedFactureToMatchAllProperties(Facture expectedFacture) {
        assertFactureAllPropertiesEquals(expectedFacture, getPersistedFacture(expectedFacture));
    }

    protected void assertPersistedFactureToMatchUpdatableProperties(Facture expectedFacture) {
        assertFactureAllUpdatablePropertiesEquals(expectedFacture, getPersistedFacture(expectedFacture));
    }
}
