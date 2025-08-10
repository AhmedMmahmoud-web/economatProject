package com.snim.economat.web.rest;

import static com.snim.economat.domain.CommandeAsserts.*;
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
import com.snim.economat.domain.Employee;
import com.snim.economat.repository.CommandeRepository;
import com.snim.economat.repository.search.CommandeSearchRepository;
import com.snim.economat.service.CommandeService;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.mapper.CommandeMapper;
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
 * Integration tests for the {@link CommandeResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CommandeResourceIT {

    private static final String DEFAULT_NUMERO_COMMANDE = "AAAAAAAAAA";
    private static final String UPDATED_NUMERO_COMMANDE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_COMMANDE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_COMMANDE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_COMMANDE = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_MONTANT_TOTAL = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTANT_TOTAL = new BigDecimal(1);
    private static final BigDecimal SMALLER_MONTANT_TOTAL = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/commandes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/commandes/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CommandeRepository commandeRepository;

    @Mock
    private CommandeRepository commandeRepositoryMock;

    @Autowired
    private CommandeMapper commandeMapper;

    @Mock
    private CommandeService commandeServiceMock;

    @Autowired
    private CommandeSearchRepository commandeSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCommandeMockMvc;

    private Commande commande;

    private Commande insertedCommande;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Commande createEntity() {
        return new Commande()
            .numeroCommande(DEFAULT_NUMERO_COMMANDE)
            .dateCommande(DEFAULT_DATE_COMMANDE)
            .montantTotal(DEFAULT_MONTANT_TOTAL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Commande createUpdatedEntity() {
        return new Commande()
            .numeroCommande(UPDATED_NUMERO_COMMANDE)
            .dateCommande(UPDATED_DATE_COMMANDE)
            .montantTotal(UPDATED_MONTANT_TOTAL);
    }

    @BeforeEach
    void initTest() {
        commande = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCommande != null) {
            commandeRepository.delete(insertedCommande);
            commandeSearchRepository.delete(insertedCommande);
            insertedCommande = null;
        }
    }

    @Test
    @Transactional
    void createCommande() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);
        var returnedCommandeDTO = om.readValue(
            restCommandeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CommandeDTO.class
        );

        // Validate the Commande in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCommande = commandeMapper.toEntity(returnedCommandeDTO);
        assertCommandeUpdatableFieldsEquals(returnedCommande, getPersistedCommande(returnedCommande));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedCommande = returnedCommande;
    }

    @Test
    @Transactional
    void createCommandeWithExistingId() throws Exception {
        // Create the Commande with an existing ID
        commande.setId(1L);
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNumeroCommandeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        // set the field null
        commande.setNumeroCommande(null);

        // Create the Commande, which fails.
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        restCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateCommandeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        // set the field null
        commande.setDateCommande(null);

        // Create the Commande, which fails.
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        restCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantTotalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        // set the field null
        commande.setMontantTotal(null);

        // Create the Commande, which fails.
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        restCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllCommandes() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(commande.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroCommande").value(hasItem(DEFAULT_NUMERO_COMMANDE)))
            .andExpect(jsonPath("$.[*].dateCommande").value(hasItem(DEFAULT_DATE_COMMANDE.toString())))
            .andExpect(jsonPath("$.[*].montantTotal").value(hasItem(sameNumber(DEFAULT_MONTANT_TOTAL))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCommandesWithEagerRelationshipsIsEnabled() throws Exception {
        when(commandeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCommandeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(commandeServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCommandesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(commandeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCommandeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(commandeRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCommande() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get the commande
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL_ID, commande.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(commande.getId().intValue()))
            .andExpect(jsonPath("$.numeroCommande").value(DEFAULT_NUMERO_COMMANDE))
            .andExpect(jsonPath("$.dateCommande").value(DEFAULT_DATE_COMMANDE.toString()))
            .andExpect(jsonPath("$.montantTotal").value(sameNumber(DEFAULT_MONTANT_TOTAL)));
    }

    @Test
    @Transactional
    void getCommandesByIdFiltering() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        Long id = commande.getId();

        defaultCommandeFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCommandeFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCommandeFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCommandesByNumeroCommandeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where numeroCommande equals to
        defaultCommandeFiltering("numeroCommande.equals=" + DEFAULT_NUMERO_COMMANDE, "numeroCommande.equals=" + UPDATED_NUMERO_COMMANDE);
    }

    @Test
    @Transactional
    void getAllCommandesByNumeroCommandeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where numeroCommande in
        defaultCommandeFiltering(
            "numeroCommande.in=" + DEFAULT_NUMERO_COMMANDE + "," + UPDATED_NUMERO_COMMANDE,
            "numeroCommande.in=" + UPDATED_NUMERO_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByNumeroCommandeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where numeroCommande is not null
        defaultCommandeFiltering("numeroCommande.specified=true", "numeroCommande.specified=false");
    }

    @Test
    @Transactional
    void getAllCommandesByNumeroCommandeContainsSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where numeroCommande contains
        defaultCommandeFiltering(
            "numeroCommande.contains=" + DEFAULT_NUMERO_COMMANDE,
            "numeroCommande.contains=" + UPDATED_NUMERO_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByNumeroCommandeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where numeroCommande does not contain
        defaultCommandeFiltering(
            "numeroCommande.doesNotContain=" + UPDATED_NUMERO_COMMANDE,
            "numeroCommande.doesNotContain=" + DEFAULT_NUMERO_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande equals to
        defaultCommandeFiltering("dateCommande.equals=" + DEFAULT_DATE_COMMANDE, "dateCommande.equals=" + UPDATED_DATE_COMMANDE);
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande in
        defaultCommandeFiltering(
            "dateCommande.in=" + DEFAULT_DATE_COMMANDE + "," + UPDATED_DATE_COMMANDE,
            "dateCommande.in=" + UPDATED_DATE_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande is not null
        defaultCommandeFiltering("dateCommande.specified=true", "dateCommande.specified=false");
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande is greater than or equal to
        defaultCommandeFiltering(
            "dateCommande.greaterThanOrEqual=" + DEFAULT_DATE_COMMANDE,
            "dateCommande.greaterThanOrEqual=" + UPDATED_DATE_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande is less than or equal to
        defaultCommandeFiltering(
            "dateCommande.lessThanOrEqual=" + DEFAULT_DATE_COMMANDE,
            "dateCommande.lessThanOrEqual=" + SMALLER_DATE_COMMANDE
        );
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande is less than
        defaultCommandeFiltering("dateCommande.lessThan=" + UPDATED_DATE_COMMANDE, "dateCommande.lessThan=" + DEFAULT_DATE_COMMANDE);
    }

    @Test
    @Transactional
    void getAllCommandesByDateCommandeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where dateCommande is greater than
        defaultCommandeFiltering("dateCommande.greaterThan=" + SMALLER_DATE_COMMANDE, "dateCommande.greaterThan=" + DEFAULT_DATE_COMMANDE);
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal equals to
        defaultCommandeFiltering("montantTotal.equals=" + DEFAULT_MONTANT_TOTAL, "montantTotal.equals=" + UPDATED_MONTANT_TOTAL);
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal in
        defaultCommandeFiltering(
            "montantTotal.in=" + DEFAULT_MONTANT_TOTAL + "," + UPDATED_MONTANT_TOTAL,
            "montantTotal.in=" + UPDATED_MONTANT_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal is not null
        defaultCommandeFiltering("montantTotal.specified=true", "montantTotal.specified=false");
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal is greater than or equal to
        defaultCommandeFiltering(
            "montantTotal.greaterThanOrEqual=" + DEFAULT_MONTANT_TOTAL,
            "montantTotal.greaterThanOrEqual=" + UPDATED_MONTANT_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal is less than or equal to
        defaultCommandeFiltering(
            "montantTotal.lessThanOrEqual=" + DEFAULT_MONTANT_TOTAL,
            "montantTotal.lessThanOrEqual=" + SMALLER_MONTANT_TOTAL
        );
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal is less than
        defaultCommandeFiltering("montantTotal.lessThan=" + UPDATED_MONTANT_TOTAL, "montantTotal.lessThan=" + DEFAULT_MONTANT_TOTAL);
    }

    @Test
    @Transactional
    void getAllCommandesByMontantTotalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        // Get all the commandeList where montantTotal is greater than
        defaultCommandeFiltering("montantTotal.greaterThan=" + SMALLER_MONTANT_TOTAL, "montantTotal.greaterThan=" + DEFAULT_MONTANT_TOTAL);
    }

    @Test
    @Transactional
    void getAllCommandesByEmployeeIsEqualToSomething() throws Exception {
        Employee employee;
        if (TestUtil.findAll(em, Employee.class).isEmpty()) {
            commandeRepository.saveAndFlush(commande);
            employee = EmployeeResourceIT.createEntity();
        } else {
            employee = TestUtil.findAll(em, Employee.class).get(0);
        }
        em.persist(employee);
        em.flush();
        commande.setEmployee(employee);
        commandeRepository.saveAndFlush(commande);
        Long employeeId = employee.getId();
        // Get all the commandeList where employee equals to employeeId
        defaultCommandeShouldBeFound("employeeId.equals=" + employeeId);

        // Get all the commandeList where employee equals to (employeeId + 1)
        defaultCommandeShouldNotBeFound("employeeId.equals=" + (employeeId + 1));
    }

    private void defaultCommandeFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCommandeShouldBeFound(shouldBeFound);
        defaultCommandeShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCommandeShouldBeFound(String filter) throws Exception {
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(commande.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroCommande").value(hasItem(DEFAULT_NUMERO_COMMANDE)))
            .andExpect(jsonPath("$.[*].dateCommande").value(hasItem(DEFAULT_DATE_COMMANDE.toString())))
            .andExpect(jsonPath("$.[*].montantTotal").value(hasItem(sameNumber(DEFAULT_MONTANT_TOTAL))));

        // Check, that the count call also returns 1
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCommandeShouldNotBeFound(String filter) throws Exception {
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCommandeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCommande() throws Exception {
        // Get the commande
        restCommandeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCommande() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        commandeSearchRepository.save(commande);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());

        // Update the commande
        Commande updatedCommande = commandeRepository.findById(commande.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCommande are not directly saved in db
        em.detach(updatedCommande);
        updatedCommande.numeroCommande(UPDATED_NUMERO_COMMANDE).dateCommande(UPDATED_DATE_COMMANDE).montantTotal(UPDATED_MONTANT_TOTAL);
        CommandeDTO commandeDTO = commandeMapper.toDto(updatedCommande);

        restCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, commandeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(commandeDTO))
            )
            .andExpect(status().isOk());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCommandeToMatchAllProperties(updatedCommande);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Commande> commandeSearchList = Streamable.of(commandeSearchRepository.findAll()).toList();
                Commande testCommandeSearch = commandeSearchList.get(searchDatabaseSizeAfter - 1);

                assertCommandeAllPropertiesEquals(testCommandeSearch, updatedCommande);
            });
    }

    @Test
    @Transactional
    void putNonExistingCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, commandeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(commandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(commandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateCommandeWithPatch() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the commande using partial update
        Commande partialUpdatedCommande = new Commande();
        partialUpdatedCommande.setId(commande.getId());

        partialUpdatedCommande.dateCommande(UPDATED_DATE_COMMANDE);

        restCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCommande.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCommande))
            )
            .andExpect(status().isOk());

        // Validate the Commande in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCommandeUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedCommande, commande), getPersistedCommande(commande));
    }

    @Test
    @Transactional
    void fullUpdateCommandeWithPatch() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the commande using partial update
        Commande partialUpdatedCommande = new Commande();
        partialUpdatedCommande.setId(commande.getId());

        partialUpdatedCommande
            .numeroCommande(UPDATED_NUMERO_COMMANDE)
            .dateCommande(UPDATED_DATE_COMMANDE)
            .montantTotal(UPDATED_MONTANT_TOTAL);

        restCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCommande.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCommande))
            )
            .andExpect(status().isOk());

        // Validate the Commande in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCommandeUpdatableFieldsEquals(partialUpdatedCommande, getPersistedCommande(partialUpdatedCommande));
    }

    @Test
    @Transactional
    void patchNonExistingCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, commandeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(commandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(commandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        commande.setId(longCount.incrementAndGet());

        // Create the Commande
        CommandeDTO commandeDTO = commandeMapper.toDto(commande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCommandeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(commandeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Commande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteCommande() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);
        commandeRepository.save(commande);
        commandeSearchRepository.save(commande);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the commande
        restCommandeMockMvc
            .perform(delete(ENTITY_API_URL_ID, commande.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(commandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchCommande() throws Exception {
        // Initialize the database
        insertedCommande = commandeRepository.saveAndFlush(commande);
        commandeSearchRepository.save(commande);

        // Search the commande
        restCommandeMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + commande.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(commande.getId().intValue())))
            .andExpect(jsonPath("$.[*].numeroCommande").value(hasItem(DEFAULT_NUMERO_COMMANDE)))
            .andExpect(jsonPath("$.[*].dateCommande").value(hasItem(DEFAULT_DATE_COMMANDE.toString())))
            .andExpect(jsonPath("$.[*].montantTotal").value(hasItem(sameNumber(DEFAULT_MONTANT_TOTAL))));
    }

    protected long getRepositoryCount() {
        return commandeRepository.count();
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

    protected Commande getPersistedCommande(Commande commande) {
        return commandeRepository.findById(commande.getId()).orElseThrow();
    }

    protected void assertPersistedCommandeToMatchAllProperties(Commande expectedCommande) {
        assertCommandeAllPropertiesEquals(expectedCommande, getPersistedCommande(expectedCommande));
    }

    protected void assertPersistedCommandeToMatchUpdatableProperties(Commande expectedCommande) {
        assertCommandeAllUpdatablePropertiesEquals(expectedCommande, getPersistedCommande(expectedCommande));
    }
}
