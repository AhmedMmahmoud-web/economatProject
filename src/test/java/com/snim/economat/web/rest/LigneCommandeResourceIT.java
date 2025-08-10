package com.snim.economat.web.rest;

import static com.snim.economat.domain.LigneCommandeAsserts.*;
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
import com.snim.economat.domain.LigneCommande;
import com.snim.economat.domain.Produit;
import com.snim.economat.repository.LigneCommandeRepository;
import com.snim.economat.repository.search.LigneCommandeSearchRepository;
import com.snim.economat.service.LigneCommandeService;
import com.snim.economat.service.dto.LigneCommandeDTO;
import com.snim.economat.service.mapper.LigneCommandeMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link LigneCommandeResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class LigneCommandeResourceIT {

    private static final Integer DEFAULT_QUANTITE = 1;
    private static final Integer UPDATED_QUANTITE = 2;
    private static final Integer SMALLER_QUANTITE = 1 - 1;

    private static final BigDecimal DEFAULT_PRIX_UNITAIRE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRIX_UNITAIRE = new BigDecimal(1);
    private static final BigDecimal SMALLER_PRIX_UNITAIRE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_MONTANT_LIGNE = new BigDecimal(0);
    private static final BigDecimal UPDATED_MONTANT_LIGNE = new BigDecimal(1);
    private static final BigDecimal SMALLER_MONTANT_LIGNE = new BigDecimal(0 - 1);

    private static final String ENTITY_API_URL = "/api/ligne-commandes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/ligne-commandes/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LigneCommandeRepository ligneCommandeRepository;

    @Mock
    private LigneCommandeRepository ligneCommandeRepositoryMock;

    @Autowired
    private LigneCommandeMapper ligneCommandeMapper;

    @Mock
    private LigneCommandeService ligneCommandeServiceMock;

    @Autowired
    private LigneCommandeSearchRepository ligneCommandeSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLigneCommandeMockMvc;

    private LigneCommande ligneCommande;

    private LigneCommande insertedLigneCommande;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LigneCommande createEntity() {
        return new LigneCommande().quantite(DEFAULT_QUANTITE).prixUnitaire(DEFAULT_PRIX_UNITAIRE).montantLigne(DEFAULT_MONTANT_LIGNE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LigneCommande createUpdatedEntity() {
        return new LigneCommande().quantite(UPDATED_QUANTITE).prixUnitaire(UPDATED_PRIX_UNITAIRE).montantLigne(UPDATED_MONTANT_LIGNE);
    }

    @BeforeEach
    void initTest() {
        ligneCommande = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedLigneCommande != null) {
            ligneCommandeRepository.delete(insertedLigneCommande);
            ligneCommandeSearchRepository.delete(insertedLigneCommande);
            insertedLigneCommande = null;
        }
    }

    @Test
    @Transactional
    void createLigneCommande() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);
        var returnedLigneCommandeDTO = om.readValue(
            restLigneCommandeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LigneCommandeDTO.class
        );

        // Validate the LigneCommande in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedLigneCommande = ligneCommandeMapper.toEntity(returnedLigneCommandeDTO);
        assertLigneCommandeUpdatableFieldsEquals(returnedLigneCommande, getPersistedLigneCommande(returnedLigneCommande));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedLigneCommande = returnedLigneCommande;
    }

    @Test
    @Transactional
    void createLigneCommandeWithExistingId() throws Exception {
        // Create the LigneCommande with an existing ID
        ligneCommande.setId(1L);
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restLigneCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkQuantiteIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        // set the field null
        ligneCommande.setQuantite(null);

        // Create the LigneCommande, which fails.
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        restLigneCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPrixUnitaireIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        // set the field null
        ligneCommande.setPrixUnitaire(null);

        // Create the LigneCommande, which fails.
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        restLigneCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantLigneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        // set the field null
        ligneCommande.setMontantLigne(null);

        // Create the LigneCommande, which fails.
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        restLigneCommandeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllLigneCommandes() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ligneCommande.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantite").value(hasItem(DEFAULT_QUANTITE)))
            .andExpect(jsonPath("$.[*].prixUnitaire").value(hasItem(sameNumber(DEFAULT_PRIX_UNITAIRE))))
            .andExpect(jsonPath("$.[*].montantLigne").value(hasItem(sameNumber(DEFAULT_MONTANT_LIGNE))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLigneCommandesWithEagerRelationshipsIsEnabled() throws Exception {
        when(ligneCommandeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLigneCommandeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(ligneCommandeServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllLigneCommandesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(ligneCommandeServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restLigneCommandeMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(ligneCommandeRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getLigneCommande() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get the ligneCommande
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL_ID, ligneCommande.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(ligneCommande.getId().intValue()))
            .andExpect(jsonPath("$.quantite").value(DEFAULT_QUANTITE))
            .andExpect(jsonPath("$.prixUnitaire").value(sameNumber(DEFAULT_PRIX_UNITAIRE)))
            .andExpect(jsonPath("$.montantLigne").value(sameNumber(DEFAULT_MONTANT_LIGNE)));
    }

    @Test
    @Transactional
    void getLigneCommandesByIdFiltering() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        Long id = ligneCommande.getId();

        defaultLigneCommandeFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultLigneCommandeFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultLigneCommandeFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite equals to
        defaultLigneCommandeFiltering("quantite.equals=" + DEFAULT_QUANTITE, "quantite.equals=" + UPDATED_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite in
        defaultLigneCommandeFiltering("quantite.in=" + DEFAULT_QUANTITE + "," + UPDATED_QUANTITE, "quantite.in=" + UPDATED_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite is not null
        defaultLigneCommandeFiltering("quantite.specified=true", "quantite.specified=false");
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite is greater than or equal to
        defaultLigneCommandeFiltering("quantite.greaterThanOrEqual=" + DEFAULT_QUANTITE, "quantite.greaterThanOrEqual=" + UPDATED_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite is less than or equal to
        defaultLigneCommandeFiltering("quantite.lessThanOrEqual=" + DEFAULT_QUANTITE, "quantite.lessThanOrEqual=" + SMALLER_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite is less than
        defaultLigneCommandeFiltering("quantite.lessThan=" + UPDATED_QUANTITE, "quantite.lessThan=" + DEFAULT_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByQuantiteIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where quantite is greater than
        defaultLigneCommandeFiltering("quantite.greaterThan=" + SMALLER_QUANTITE, "quantite.greaterThan=" + DEFAULT_QUANTITE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire equals to
        defaultLigneCommandeFiltering("prixUnitaire.equals=" + DEFAULT_PRIX_UNITAIRE, "prixUnitaire.equals=" + UPDATED_PRIX_UNITAIRE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire in
        defaultLigneCommandeFiltering(
            "prixUnitaire.in=" + DEFAULT_PRIX_UNITAIRE + "," + UPDATED_PRIX_UNITAIRE,
            "prixUnitaire.in=" + UPDATED_PRIX_UNITAIRE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire is not null
        defaultLigneCommandeFiltering("prixUnitaire.specified=true", "prixUnitaire.specified=false");
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire is greater than or equal to
        defaultLigneCommandeFiltering(
            "prixUnitaire.greaterThanOrEqual=" + DEFAULT_PRIX_UNITAIRE,
            "prixUnitaire.greaterThanOrEqual=" + UPDATED_PRIX_UNITAIRE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire is less than or equal to
        defaultLigneCommandeFiltering(
            "prixUnitaire.lessThanOrEqual=" + DEFAULT_PRIX_UNITAIRE,
            "prixUnitaire.lessThanOrEqual=" + SMALLER_PRIX_UNITAIRE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire is less than
        defaultLigneCommandeFiltering("prixUnitaire.lessThan=" + UPDATED_PRIX_UNITAIRE, "prixUnitaire.lessThan=" + DEFAULT_PRIX_UNITAIRE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByPrixUnitaireIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where prixUnitaire is greater than
        defaultLigneCommandeFiltering(
            "prixUnitaire.greaterThan=" + SMALLER_PRIX_UNITAIRE,
            "prixUnitaire.greaterThan=" + DEFAULT_PRIX_UNITAIRE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne equals to
        defaultLigneCommandeFiltering("montantLigne.equals=" + DEFAULT_MONTANT_LIGNE, "montantLigne.equals=" + UPDATED_MONTANT_LIGNE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne in
        defaultLigneCommandeFiltering(
            "montantLigne.in=" + DEFAULT_MONTANT_LIGNE + "," + UPDATED_MONTANT_LIGNE,
            "montantLigne.in=" + UPDATED_MONTANT_LIGNE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne is not null
        defaultLigneCommandeFiltering("montantLigne.specified=true", "montantLigne.specified=false");
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne is greater than or equal to
        defaultLigneCommandeFiltering(
            "montantLigne.greaterThanOrEqual=" + DEFAULT_MONTANT_LIGNE,
            "montantLigne.greaterThanOrEqual=" + UPDATED_MONTANT_LIGNE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne is less than or equal to
        defaultLigneCommandeFiltering(
            "montantLigne.lessThanOrEqual=" + DEFAULT_MONTANT_LIGNE,
            "montantLigne.lessThanOrEqual=" + SMALLER_MONTANT_LIGNE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne is less than
        defaultLigneCommandeFiltering("montantLigne.lessThan=" + UPDATED_MONTANT_LIGNE, "montantLigne.lessThan=" + DEFAULT_MONTANT_LIGNE);
    }

    @Test
    @Transactional
    void getAllLigneCommandesByMontantLigneIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        // Get all the ligneCommandeList where montantLigne is greater than
        defaultLigneCommandeFiltering(
            "montantLigne.greaterThan=" + SMALLER_MONTANT_LIGNE,
            "montantLigne.greaterThan=" + DEFAULT_MONTANT_LIGNE
        );
    }

    @Test
    @Transactional
    void getAllLigneCommandesByCommandeIsEqualToSomething() throws Exception {
        Commande commande;
        if (TestUtil.findAll(em, Commande.class).isEmpty()) {
            ligneCommandeRepository.saveAndFlush(ligneCommande);
            commande = CommandeResourceIT.createEntity();
        } else {
            commande = TestUtil.findAll(em, Commande.class).get(0);
        }
        em.persist(commande);
        em.flush();
        ligneCommande.setCommande(commande);
        ligneCommandeRepository.saveAndFlush(ligneCommande);
        Long commandeId = commande.getId();
        // Get all the ligneCommandeList where commande equals to commandeId
        defaultLigneCommandeShouldBeFound("commandeId.equals=" + commandeId);

        // Get all the ligneCommandeList where commande equals to (commandeId + 1)
        defaultLigneCommandeShouldNotBeFound("commandeId.equals=" + (commandeId + 1));
    }

    @Test
    @Transactional
    void getAllLigneCommandesByProduitIsEqualToSomething() throws Exception {
        Produit produit;
        if (TestUtil.findAll(em, Produit.class).isEmpty()) {
            ligneCommandeRepository.saveAndFlush(ligneCommande);
            produit = ProduitResourceIT.createEntity();
        } else {
            produit = TestUtil.findAll(em, Produit.class).get(0);
        }
        em.persist(produit);
        em.flush();
        ligneCommande.setProduit(produit);
        ligneCommandeRepository.saveAndFlush(ligneCommande);
        Long produitId = produit.getId();
        // Get all the ligneCommandeList where produit equals to produitId
        defaultLigneCommandeShouldBeFound("produitId.equals=" + produitId);

        // Get all the ligneCommandeList where produit equals to (produitId + 1)
        defaultLigneCommandeShouldNotBeFound("produitId.equals=" + (produitId + 1));
    }

    private void defaultLigneCommandeFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultLigneCommandeShouldBeFound(shouldBeFound);
        defaultLigneCommandeShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultLigneCommandeShouldBeFound(String filter) throws Exception {
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ligneCommande.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantite").value(hasItem(DEFAULT_QUANTITE)))
            .andExpect(jsonPath("$.[*].prixUnitaire").value(hasItem(sameNumber(DEFAULT_PRIX_UNITAIRE))))
            .andExpect(jsonPath("$.[*].montantLigne").value(hasItem(sameNumber(DEFAULT_MONTANT_LIGNE))));

        // Check, that the count call also returns 1
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultLigneCommandeShouldNotBeFound(String filter) throws Exception {
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restLigneCommandeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingLigneCommande() throws Exception {
        // Get the ligneCommande
        restLigneCommandeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLigneCommande() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        ligneCommandeSearchRepository.save(ligneCommande);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());

        // Update the ligneCommande
        LigneCommande updatedLigneCommande = ligneCommandeRepository.findById(ligneCommande.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLigneCommande are not directly saved in db
        em.detach(updatedLigneCommande);
        updatedLigneCommande.quantite(UPDATED_QUANTITE).prixUnitaire(UPDATED_PRIX_UNITAIRE).montantLigne(UPDATED_MONTANT_LIGNE);
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(updatedLigneCommande);

        restLigneCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ligneCommandeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ligneCommandeDTO))
            )
            .andExpect(status().isOk());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLigneCommandeToMatchAllProperties(updatedLigneCommande);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<LigneCommande> ligneCommandeSearchList = Streamable.of(ligneCommandeSearchRepository.findAll()).toList();
                LigneCommande testLigneCommandeSearch = ligneCommandeSearchList.get(searchDatabaseSizeAfter - 1);

                assertLigneCommandeAllPropertiesEquals(testLigneCommandeSearch, updatedLigneCommande);
            });
    }

    @Test
    @Transactional
    void putNonExistingLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, ligneCommandeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ligneCommandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(ligneCommandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateLigneCommandeWithPatch() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ligneCommande using partial update
        LigneCommande partialUpdatedLigneCommande = new LigneCommande();
        partialUpdatedLigneCommande.setId(ligneCommande.getId());

        partialUpdatedLigneCommande.quantite(UPDATED_QUANTITE);

        restLigneCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLigneCommande.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLigneCommande))
            )
            .andExpect(status().isOk());

        // Validate the LigneCommande in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLigneCommandeUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedLigneCommande, ligneCommande),
            getPersistedLigneCommande(ligneCommande)
        );
    }

    @Test
    @Transactional
    void fullUpdateLigneCommandeWithPatch() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the ligneCommande using partial update
        LigneCommande partialUpdatedLigneCommande = new LigneCommande();
        partialUpdatedLigneCommande.setId(ligneCommande.getId());

        partialUpdatedLigneCommande.quantite(UPDATED_QUANTITE).prixUnitaire(UPDATED_PRIX_UNITAIRE).montantLigne(UPDATED_MONTANT_LIGNE);

        restLigneCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLigneCommande.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLigneCommande))
            )
            .andExpect(status().isOk());

        // Validate the LigneCommande in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLigneCommandeUpdatableFieldsEquals(partialUpdatedLigneCommande, getPersistedLigneCommande(partialUpdatedLigneCommande));
    }

    @Test
    @Transactional
    void patchNonExistingLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, ligneCommandeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ligneCommandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(ligneCommandeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLigneCommande() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        ligneCommande.setId(longCount.incrementAndGet());

        // Create the LigneCommande
        LigneCommandeDTO ligneCommandeDTO = ligneCommandeMapper.toDto(ligneCommande);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLigneCommandeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(ligneCommandeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LigneCommande in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteLigneCommande() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);
        ligneCommandeRepository.save(ligneCommande);
        ligneCommandeSearchRepository.save(ligneCommande);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the ligneCommande
        restLigneCommandeMockMvc
            .perform(delete(ENTITY_API_URL_ID, ligneCommande.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(ligneCommandeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchLigneCommande() throws Exception {
        // Initialize the database
        insertedLigneCommande = ligneCommandeRepository.saveAndFlush(ligneCommande);
        ligneCommandeSearchRepository.save(ligneCommande);

        // Search the ligneCommande
        restLigneCommandeMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + ligneCommande.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(ligneCommande.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantite").value(hasItem(DEFAULT_QUANTITE)))
            .andExpect(jsonPath("$.[*].prixUnitaire").value(hasItem(sameNumber(DEFAULT_PRIX_UNITAIRE))))
            .andExpect(jsonPath("$.[*].montantLigne").value(hasItem(sameNumber(DEFAULT_MONTANT_LIGNE))));
    }

    protected long getRepositoryCount() {
        return ligneCommandeRepository.count();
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

    protected LigneCommande getPersistedLigneCommande(LigneCommande ligneCommande) {
        return ligneCommandeRepository.findById(ligneCommande.getId()).orElseThrow();
    }

    protected void assertPersistedLigneCommandeToMatchAllProperties(LigneCommande expectedLigneCommande) {
        assertLigneCommandeAllPropertiesEquals(expectedLigneCommande, getPersistedLigneCommande(expectedLigneCommande));
    }

    protected void assertPersistedLigneCommandeToMatchUpdatableProperties(LigneCommande expectedLigneCommande) {
        assertLigneCommandeAllUpdatablePropertiesEquals(expectedLigneCommande, getPersistedLigneCommande(expectedLigneCommande));
    }
}
