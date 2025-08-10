package com.snim.economat.web.rest;

import static com.snim.economat.domain.GroupeEmployeAsserts.*;
import static com.snim.economat.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.snim.economat.IntegrationTest;
import com.snim.economat.domain.GroupeEmploye;
import com.snim.economat.repository.GroupeEmployeRepository;
import com.snim.economat.repository.search.GroupeEmployeSearchRepository;
import com.snim.economat.service.dto.GroupeEmployeDTO;
import com.snim.economat.service.mapper.GroupeEmployeMapper;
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
 * Integration tests for the {@link GroupeEmployeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GroupeEmployeResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Integer DEFAULT_ORDRE_DISTRIBUTION = 1;
    private static final Integer UPDATED_ORDRE_DISTRIBUTION = 2;
    private static final Integer SMALLER_ORDRE_DISTRIBUTION = 1 - 1;

    private static final String ENTITY_API_URL = "/api/groupe-employes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/groupe-employes/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GroupeEmployeRepository groupeEmployeRepository;

    @Autowired
    private GroupeEmployeMapper groupeEmployeMapper;

    @Autowired
    private GroupeEmployeSearchRepository groupeEmployeSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGroupeEmployeMockMvc;

    private GroupeEmploye groupeEmploye;

    private GroupeEmploye insertedGroupeEmploye;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GroupeEmploye createEntity() {
        return new GroupeEmploye().nom(DEFAULT_NOM).description(DEFAULT_DESCRIPTION).ordreDistribution(DEFAULT_ORDRE_DISTRIBUTION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GroupeEmploye createUpdatedEntity() {
        return new GroupeEmploye().nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).ordreDistribution(UPDATED_ORDRE_DISTRIBUTION);
    }

    @BeforeEach
    void initTest() {
        groupeEmploye = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedGroupeEmploye != null) {
            groupeEmployeRepository.delete(insertedGroupeEmploye);
            groupeEmployeSearchRepository.delete(insertedGroupeEmploye);
            insertedGroupeEmploye = null;
        }
    }

    @Test
    @Transactional
    void createGroupeEmploye() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);
        var returnedGroupeEmployeDTO = om.readValue(
            restGroupeEmployeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(groupeEmployeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GroupeEmployeDTO.class
        );

        // Validate the GroupeEmploye in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGroupeEmploye = groupeEmployeMapper.toEntity(returnedGroupeEmployeDTO);
        assertGroupeEmployeUpdatableFieldsEquals(returnedGroupeEmploye, getPersistedGroupeEmploye(returnedGroupeEmploye));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedGroupeEmploye = returnedGroupeEmploye;
    }

    @Test
    @Transactional
    void createGroupeEmployeWithExistingId() throws Exception {
        // Create the GroupeEmploye with an existing ID
        groupeEmploye.setId(1L);
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restGroupeEmployeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(groupeEmployeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        // set the field null
        groupeEmploye.setNom(null);

        // Create the GroupeEmploye, which fails.
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        restGroupeEmployeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(groupeEmployeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkOrdreDistributionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        // set the field null
        groupeEmploye.setOrdreDistribution(null);

        // Create the GroupeEmploye, which fails.
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        restGroupeEmployeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(groupeEmployeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllGroupeEmployes() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(groupeEmploye.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].ordreDistribution").value(hasItem(DEFAULT_ORDRE_DISTRIBUTION)));
    }

    @Test
    @Transactional
    void getGroupeEmploye() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get the groupeEmploye
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL_ID, groupeEmploye.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(groupeEmploye.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.ordreDistribution").value(DEFAULT_ORDRE_DISTRIBUTION));
    }

    @Test
    @Transactional
    void getGroupeEmployesByIdFiltering() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        Long id = groupeEmploye.getId();

        defaultGroupeEmployeFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultGroupeEmployeFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultGroupeEmployeFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where nom equals to
        defaultGroupeEmployeFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where nom in
        defaultGroupeEmployeFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where nom is not null
        defaultGroupeEmployeFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where nom contains
        defaultGroupeEmployeFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where nom does not contain
        defaultGroupeEmployeFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where description equals to
        defaultGroupeEmployeFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where description in
        defaultGroupeEmployeFiltering(
            "description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION,
            "description.in=" + UPDATED_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where description is not null
        defaultGroupeEmployeFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where description contains
        defaultGroupeEmployeFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where description does not contain
        defaultGroupeEmployeFiltering(
            "description.doesNotContain=" + UPDATED_DESCRIPTION,
            "description.doesNotContain=" + DEFAULT_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution equals to
        defaultGroupeEmployeFiltering(
            "ordreDistribution.equals=" + DEFAULT_ORDRE_DISTRIBUTION,
            "ordreDistribution.equals=" + UPDATED_ORDRE_DISTRIBUTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution in
        defaultGroupeEmployeFiltering(
            "ordreDistribution.in=" + DEFAULT_ORDRE_DISTRIBUTION + "," + UPDATED_ORDRE_DISTRIBUTION,
            "ordreDistribution.in=" + UPDATED_ORDRE_DISTRIBUTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution is not null
        defaultGroupeEmployeFiltering("ordreDistribution.specified=true", "ordreDistribution.specified=false");
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution is greater than or equal to
        defaultGroupeEmployeFiltering(
            "ordreDistribution.greaterThanOrEqual=" + DEFAULT_ORDRE_DISTRIBUTION,
            "ordreDistribution.greaterThanOrEqual=" + UPDATED_ORDRE_DISTRIBUTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution is less than or equal to
        defaultGroupeEmployeFiltering(
            "ordreDistribution.lessThanOrEqual=" + DEFAULT_ORDRE_DISTRIBUTION,
            "ordreDistribution.lessThanOrEqual=" + SMALLER_ORDRE_DISTRIBUTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution is less than
        defaultGroupeEmployeFiltering(
            "ordreDistribution.lessThan=" + UPDATED_ORDRE_DISTRIBUTION,
            "ordreDistribution.lessThan=" + DEFAULT_ORDRE_DISTRIBUTION
        );
    }

    @Test
    @Transactional
    void getAllGroupeEmployesByOrdreDistributionIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        // Get all the groupeEmployeList where ordreDistribution is greater than
        defaultGroupeEmployeFiltering(
            "ordreDistribution.greaterThan=" + SMALLER_ORDRE_DISTRIBUTION,
            "ordreDistribution.greaterThan=" + DEFAULT_ORDRE_DISTRIBUTION
        );
    }

    private void defaultGroupeEmployeFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultGroupeEmployeShouldBeFound(shouldBeFound);
        defaultGroupeEmployeShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultGroupeEmployeShouldBeFound(String filter) throws Exception {
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(groupeEmploye.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].ordreDistribution").value(hasItem(DEFAULT_ORDRE_DISTRIBUTION)));

        // Check, that the count call also returns 1
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultGroupeEmployeShouldNotBeFound(String filter) throws Exception {
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingGroupeEmploye() throws Exception {
        // Get the groupeEmploye
        restGroupeEmployeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGroupeEmploye() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        groupeEmployeSearchRepository.save(groupeEmploye);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());

        // Update the groupeEmploye
        GroupeEmploye updatedGroupeEmploye = groupeEmployeRepository.findById(groupeEmploye.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGroupeEmploye are not directly saved in db
        em.detach(updatedGroupeEmploye);
        updatedGroupeEmploye.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).ordreDistribution(UPDATED_ORDRE_DISTRIBUTION);
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(updatedGroupeEmploye);

        restGroupeEmployeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, groupeEmployeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(groupeEmployeDTO))
            )
            .andExpect(status().isOk());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGroupeEmployeToMatchAllProperties(updatedGroupeEmploye);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<GroupeEmploye> groupeEmployeSearchList = Streamable.of(groupeEmployeSearchRepository.findAll()).toList();
                GroupeEmploye testGroupeEmployeSearch = groupeEmployeSearchList.get(searchDatabaseSizeAfter - 1);

                assertGroupeEmployeAllPropertiesEquals(testGroupeEmployeSearch, updatedGroupeEmploye);
            });
    }

    @Test
    @Transactional
    void putNonExistingGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, groupeEmployeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(groupeEmployeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(groupeEmployeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(groupeEmployeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateGroupeEmployeWithPatch() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the groupeEmploye using partial update
        GroupeEmploye partialUpdatedGroupeEmploye = new GroupeEmploye();
        partialUpdatedGroupeEmploye.setId(groupeEmploye.getId());

        partialUpdatedGroupeEmploye.nom(UPDATED_NOM).ordreDistribution(UPDATED_ORDRE_DISTRIBUTION);

        restGroupeEmployeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGroupeEmploye.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGroupeEmploye))
            )
            .andExpect(status().isOk());

        // Validate the GroupeEmploye in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGroupeEmployeUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedGroupeEmploye, groupeEmploye),
            getPersistedGroupeEmploye(groupeEmploye)
        );
    }

    @Test
    @Transactional
    void fullUpdateGroupeEmployeWithPatch() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the groupeEmploye using partial update
        GroupeEmploye partialUpdatedGroupeEmploye = new GroupeEmploye();
        partialUpdatedGroupeEmploye.setId(groupeEmploye.getId());

        partialUpdatedGroupeEmploye.nom(UPDATED_NOM).description(UPDATED_DESCRIPTION).ordreDistribution(UPDATED_ORDRE_DISTRIBUTION);

        restGroupeEmployeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGroupeEmploye.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGroupeEmploye))
            )
            .andExpect(status().isOk());

        // Validate the GroupeEmploye in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGroupeEmployeUpdatableFieldsEquals(partialUpdatedGroupeEmploye, getPersistedGroupeEmploye(partialUpdatedGroupeEmploye));
    }

    @Test
    @Transactional
    void patchNonExistingGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, groupeEmployeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(groupeEmployeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(groupeEmployeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGroupeEmploye() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        groupeEmploye.setId(longCount.incrementAndGet());

        // Create the GroupeEmploye
        GroupeEmployeDTO groupeEmployeDTO = groupeEmployeMapper.toDto(groupeEmploye);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGroupeEmployeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(groupeEmployeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GroupeEmploye in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteGroupeEmploye() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);
        groupeEmployeRepository.save(groupeEmploye);
        groupeEmployeSearchRepository.save(groupeEmploye);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the groupeEmploye
        restGroupeEmployeMockMvc
            .perform(delete(ENTITY_API_URL_ID, groupeEmploye.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(groupeEmployeSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchGroupeEmploye() throws Exception {
        // Initialize the database
        insertedGroupeEmploye = groupeEmployeRepository.saveAndFlush(groupeEmploye);
        groupeEmployeSearchRepository.save(groupeEmploye);

        // Search the groupeEmploye
        restGroupeEmployeMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + groupeEmploye.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(groupeEmploye.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].ordreDistribution").value(hasItem(DEFAULT_ORDRE_DISTRIBUTION)));
    }

    protected long getRepositoryCount() {
        return groupeEmployeRepository.count();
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

    protected GroupeEmploye getPersistedGroupeEmploye(GroupeEmploye groupeEmploye) {
        return groupeEmployeRepository.findById(groupeEmploye.getId()).orElseThrow();
    }

    protected void assertPersistedGroupeEmployeToMatchAllProperties(GroupeEmploye expectedGroupeEmploye) {
        assertGroupeEmployeAllPropertiesEquals(expectedGroupeEmploye, getPersistedGroupeEmploye(expectedGroupeEmploye));
    }

    protected void assertPersistedGroupeEmployeToMatchUpdatableProperties(GroupeEmploye expectedGroupeEmploye) {
        assertGroupeEmployeAllUpdatablePropertiesEquals(expectedGroupeEmploye, getPersistedGroupeEmploye(expectedGroupeEmploye));
    }
}
